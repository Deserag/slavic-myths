package org.slavicmyths.badlands.workshop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.zip.InflaterInputStream;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Exact 45 x 49 x 40 X/Z/Y voxel import from the approved Ivan workshop prototype. */
@EventBusSubscriber(modid="slavicmyths")
public final class IvanWorkshop {
    public static final int WIDTH=45, DEPTH=49, HEIGHT=40;
    private static final int VOLUME=WIDTH*DEPTH*HEIGHT;
    private static final int BATCH=1024;
    private static final String[] IDS={
        "minecraft:air","minecraft:deepslate_bricks","slavicmyths:terracotta_bricks",
        "slavicmyths:cracked_terracotta_bricks","minecraft:smooth_sandstone","minecraft:red_terracotta",
        "minecraft:orange_terracotta","minecraft:polished_deepslate","minecraft:cut_copper",
        "minecraft:oxidized_cut_copper","minecraft:dark_oak_planks","minecraft:dark_oak_log",
        "minecraft:iron_bars","minecraft:orange_stained_glass","minecraft:stone_bricks",
        "minecraft:bricks","minecraft:magma_block","minecraft:blast_furnace",
        "minecraft:decorated_pot","minecraft:barrel","minecraft:chain","slavicmyths:sun_heart",
        "slavicmyths:glowing_coal_block","slavicmyths:fire_torch","minecraft:chest",
        "minecraft:crafting_table","minecraft:yellow_terracotta","minecraft:polished_blackstone_bricks",
        "minecraft:dark_oak_fence","minecraft:stone_brick_stairs","minecraft:deepslate_tile_stairs",
        "minecraft:deepslate_tiles","minecraft:cracked_stone_bricks","minecraft:coal_block",
        "minecraft:cut_copper_stairs","minecraft:polished_deepslate_wall","slavicmyths:wall_fire_torch"
    };
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    private IvanWorkshop(){}

    public static byte[] load() throws IOException {
        try(var in=IvanWorkshop.class.getResourceAsStream("/data/slavicmyths/ivan_workshop/approved_voxels.b64")){
            if(in==null)throw new IOException("Missing approved workshop voxel resource");
            byte[] compressed=Base64.getMimeDecoder().decode(new String(in.readAllBytes(),StandardCharsets.US_ASCII));
            try(var decoded=new InflaterInputStream(new java.io.ByteArrayInputStream(compressed))){
                byte[] cells=decoded.readNBytes(VOLUME+1);
                if(cells.length!=VOLUME)throw new IOException("Invalid workshop volume: "+cells.length);
                int nonAir=0;
                for(byte cell:cells){
                    int id=Byte.toUnsignedInt(cell);
                    if(id>=IDS.length)throw new IOException("Invalid workshop palette index "+id);
                    if(id!=0)nonAir++;
                }
                if(nonAir!=19296)throw new IOException("Invalid workshop non-air count: "+nonAir);
                return cells;
            }
        }
    }

    private static BlockState[] palette(byte[] cells){
        BlockState[] states=new BlockState[IDS.length];
        for(byte cell:cells){
            int id=Byte.toUnsignedInt(cell);
            if(states[id]!=null)continue;
            var key=ResourceLocation.parse(IDS[id]);
            if(!BuiltInRegistries.BLOCK.containsKey(key))throw new IllegalStateException("Missing block "+key);
            states[id]=BuiltInRegistries.BLOCK.get(key).defaultBlockState();
        }
        return states;
    }

    private static BlockState state(BlockState[] palette,int id,int x,int z){
        BlockState state=palette[id];
        if(state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)){
            Direction direction=switch(id){
                case 29 -> Direction.SOUTH;
                case 30 -> x<22?Direction.EAST:Direction.WEST;
                case 36 -> x==2?Direction.EAST:Direction.WEST;
                case 24 -> x<22?Direction.EAST:x>22?Direction.WEST:Direction.NORTH;
                default -> Direction.NORTH;
            };
            state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,direction);
        }
        return state;
    }

    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("slavicmyths")
            .then(Commands.literal("dev").requires(s->s.hasPermission(2))
                .then(Commands.literal("ivan_workshop")
                    .then(Commands.literal("generate").executes(c->start(c.getSource()))))));
    }

    private static int start(CommandSourceStack source){
        ServerLevel world=source.getLevel();
        if(JOBS.containsKey(world)){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.active","Генерация гончарной фабрики уже выполняется."));return 0;
        }
        BlockPos at=BlockPos.containing(source.getPosition());
        // The player stands outside the front doorway, facing the positive-Z build area.
        BlockPos origin=at.offset(-22,-1,5);
        BlockPos far=origin.offset(WIDTH-1,HEIGHT-1,DEPTH-1);
        if(origin.getY()<world.getMinBuildHeight()||far.getY()>=world.getMaxBuildHeight()
            ||!world.getWorldBorder().isWithinBounds(origin)||!world.getWorldBorder().isWithinBounds(far)){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.bounds","Гончарная фабрика выходит за границы мира."));return 0;
        }
        try{
            byte[] cells=load();
            JOBS.put(world,new Job(world,source,origin,cells,palette(cells)));
        }catch(IOException|RuntimeException ex){
            source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.import_error","Ошибка загрузки фабрики: %s",String.valueOf(ex.getMessage())));return 0;
        }
        source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.workshop.start_volume","Начата генерация гончарной фабрики: %s. Заменяются блоки в объёме 45×49×40.",origin.toShortString()),true);
        return 1;
    }

    private static final class Job {
        final ServerLevel world;
        final CommandSourceStack source;
        final BlockPos origin;
        final byte[] cells;
        final BlockState[] palette;
        int cursor,phase;
        Job(ServerLevel world,CommandSourceStack source,BlockPos origin,byte[] cells,BlockState[] palette){
            this.world=world;this.source=source;this.origin=origin;this.cells=cells;this.palette=palette;
        }
        boolean step(){
            int end=Math.min(VOLUME,cursor+BATCH);
            for(;cursor<end;cursor++){
                int x=cursor/(DEPTH*HEIGHT), z=(cursor/HEIGHT)%DEPTH, y=cursor%HEIGHT;
                int id=Byte.toUnsignedInt(cells[cursor]);
                BlockPos pos=origin.offset(x,y,z);
                // Install solid backing and clear interior first; attach torches after their walls exist.
                if(phase==0){
                    if(id==36)world.setBlock(pos,palette[0],Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
                    else world.setBlock(pos,state(palette,id,x,z),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
                }else if(phase==1){
                    if(id==36)world.setBlock(pos,state(palette,id,x,z),Block.UPDATE_ALL);
                }else if(id==12||id==28||id==29||id==30||id==35){
                    BlockState old=world.getBlockState(pos);
                    BlockState updated=Block.updateFromNeighbourShapes(old,world,pos);
                    if(updated!=old)world.setBlock(pos,updated,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
                }
            }
            if(cursor<VOLUME)return true;
            cursor=0;
            return ++phase<3;
        }
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            Job job=it.next().getValue();
            if(job.world.getServer()!=event.getServer())continue;
            try{
                if(!job.step()){
                    it.remove();
                    boolean spawned=IvanWorkshopRecords.get(job.world).complete(job.world,job.origin);
                    job.source.sendSuccess(()->spawned?Component.translatableWithFallback("commands.slavicmyths.workshop.boss_ready","Глиняный Иванушка появился в главном зале."):Component.translatableWithFallback("commands.slavicmyths.workshop.boss_pending","Глиняный Иванушка появится при посещении фабрики. Сложность должна быть выше мирной."),false);
                    job.source.sendSuccess(()->Component.translatableWithFallback("commands.slavicmyths.workshop.complete_origin","Гончарная фабрика построена: %s.",job.origin.toShortString()),true);
                }
            }catch(RuntimeException ex){
                it.remove();
                job.source.sendFailure(Component.translatableWithFallback("commands.slavicmyths.workshop.error","Ошибка генерации гончарной фабрики: %s",String.valueOf(ex.getMessage())));
                org.slf4j.LoggerFactory.getLogger(IvanWorkshop.class).error("Workshop placement failed",ex);
            }
        }
    }

    @SubscribeEvent public static void stopped(ServerStoppedEvent event){
        JOBS.entrySet().removeIf(entry->entry.getKey().getServer()==event.getServer());
    }
}
