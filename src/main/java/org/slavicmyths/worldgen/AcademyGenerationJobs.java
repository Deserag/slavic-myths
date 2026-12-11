package org.slavicmyths.worldgen;

import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan;
import org.slavicmyths.world.structures.SiteFootprint;

/** Operator-only central-island preview. Two passes: verify the entire volume, then place only in air. */
@EventBusSubscriber(modid="slavicmyths")
public final class AcademyGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
    public static BlockPos defaultOrigin(CommandSourceStack s){return BlockPos.containing(s.getPosition()).atY(s.getLevel().dimension().equals(Level.END)?150:200);}
    public static int start(CommandSourceStack s,BlockPos origin){
        var w=s.getLevel();
        if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD)){s.sendFailure(Component.literal("Академия: доступно в Крае и обычном мире."));return 0;}
        if(busy(w)||ManualStructureJobs.active(w)||ObservatoryGenerationJobs.busy(w)||LighthouseGenerationJobs.busy(w)){s.sendFailure(Component.literal("Уже выполняется генерация сооружения."));return 0;}
        try{var j=new Job(s,origin);ACTIVE.put(w,j);s.sendSuccess(()->Component.literal("Академия: проверка площадки главного корпуса "+origin.toShortString()),false);return 1;}
        catch(RuntimeException e){s.sendFailure(Component.literal("Академия: "+e.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack s,boolean cancel){var j=ACTIVE.get(s.getLevel());if(j==null)return 0;if(cancel)j.finish(false,"Отменено.");else s.sendSuccess(()->Component.literal(j.progress()),false);return 1;}
    private static BlockState door(Direction facing,DoubleBlockHalf half){return Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HALF,half);}
    private static BlockState seat(Direction facing){return Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,facing);}
    private static BlockState state(AcademyMainPlan.Material m){return switch(m){
        case ROCK -> Blocks.DEEPSLATE.defaultBlockState();case LAND -> Blocks.END_STONE.defaultBlockState();
        case BRICK -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();case TRIM -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        case COLUMN -> Blocks.POLISHED_BASALT.defaultBlockState();case ROOF -> Blocks.DEEPSLATE_TILES.defaultBlockState();
        case GLASS -> Blocks.PURPLE_STAINED_GLASS.defaultBlockState();case FLOOR -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        case WOOD -> Blocks.DARK_OAK_PLANKS.defaultBlockState();case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
        case DESK -> Blocks.DARK_OAK_PLANKS.defaultBlockState();case SEAT -> Blocks.DARK_OAK_STAIRS.defaultBlockState();
        case LECTERN -> Blocks.LECTERN.defaultBlockState();case BARREL -> Blocks.BARREL.defaultBlockState();
        case BOARD -> Blocks.BLACK_CONCRETE.defaultBlockState();case CARPET -> Blocks.PURPLE_CARPET.defaultBlockState();
        case LIGHT -> Blocks.SOUL_LANTERN.defaultBlockState();case CRYSTAL -> Blocks.AMETHYST_BLOCK.defaultBlockState();
        case FENCE -> Blocks.DARK_OAK_FENCE.defaultBlockState();
        case STAIR_SOUTH -> Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH);
        case STAIR_NORTH -> Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH);
        case STAIR_EAST -> Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST);
        case STAIR_WEST -> Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.WEST);
        case MULLION -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        case DESK_LEG -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
        case DESK_TOP -> Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP);
        case SEAT_NORTH -> seat(Direction.NORTH);case SEAT_SOUTH -> seat(Direction.SOUTH);
        case SEAT_EAST -> seat(Direction.EAST);case SEAT_WEST -> seat(Direction.WEST);
        case DOOR_NORTH_LOWER -> door(Direction.NORTH,DoubleBlockHalf.LOWER);
        case DOOR_NORTH_UPPER -> door(Direction.NORTH,DoubleBlockHalf.UPPER);
        case DOOR_SOUTH_LOWER -> door(Direction.SOUTH,DoubleBlockHalf.LOWER);
        case DOOR_SOUTH_UPPER -> door(Direction.SOUTH,DoubleBlockHalf.UPPER);
        case DOOR_EAST_LOWER -> door(Direction.EAST,DoubleBlockHalf.LOWER);
        case DOOR_EAST_UPPER -> door(Direction.EAST,DoubleBlockHalf.UPPER);
        case DOOR_WEST_LOWER -> door(Direction.WEST,DoubleBlockHalf.LOWER);
        case DOOR_WEST_UPPER -> door(Direction.WEST,DoubleBlockHalf.UPPER);
        case CANDLE_LIGHT -> Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT,true);
        case UNLIT_CANDLE -> Blocks.CANDLE.defaultBlockState();
        case SOUL_LIGHT -> Blocks.SOUL_LANTERN.defaultBlockState();
        case SOUL_WALL_NORTH -> Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,Direction.NORTH);
        case SOUL_WALL_SOUTH -> Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING,Direction.SOUTH);
        case CHAIN -> Blocks.CHAIN.defaultBlockState();
        case CAULDRON -> Blocks.CAULDRON.defaultBlockState();
        case BREWING -> Blocks.BREWING_STAND.defaultBlockState();
        case ENCHANT -> Blocks.ENCHANTING_TABLE.defaultBlockState();
        case AMETHYST -> Blocks.AMETHYST_BLOCK.defaultBlockState();
        case IRON_BARS -> Blocks.IRON_BARS.defaultBlockState();
        case BRASS -> Blocks.WAXED_CUT_COPPER.defaultBlockState();
        case CHISELED -> Blocks.CHISELED_DEEPSLATE.defaultBlockState();
    };}
    private static final class Job {
        final CommandSourceStack s;final ServerLevel w;final BlockPos origin;final BoundingBox box;
        final AcademyMainPlan plan;final UUID token=UUID.randomUUID();final List<ChunkPos> footprint=new ArrayList<>();
        final EnumMap<AcademyMainPlan.Material,BlockState> palette=new EnumMap<>(AcademyMainPlan.Material.class);
        final SiteChunks chunks;int phase,index,column,y;long changed,nextNotice;boolean reserved;
        Job(CommandSourceStack s,BlockPos origin){
            this.s=s;w=s.getLevel();this.origin=origin.immutable();
            box=new BoundingBox(origin.getX()-AcademyMainPlan.RX,origin.getY()+AcademyMainPlan.BOTTOM,origin.getZ()-AcademyMainPlan.RZ,origin.getX()+AcademyMainPlan.RX,origin.getY()+AcademyMainPlan.TOP,origin.getZ()+AcademyMainPlan.RZ);
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Корпус не помещается по высоте.");
            if(w.dimension().equals(Level.END)&&Math.hypot(origin.getX(),origin.getZ())<2000)throw new IllegalArgumentException("Выберите место вне центрального острова и входного кольца (не менее 2000 блоков от центра).");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||!w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))throw new IllegalArgumentException("Площадка за границей мира.");
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalArgumentException("Площадка занята.");
            plan=new AcademyMainPlan(w.getSeed()^origin.asLong());for(var m:AcademyMainPlan.Material.values())palette.put(m,state(m));
            SiteFootprint.appendChunks(box,footprint);chunks=new SiteChunks(w);y=box.minY();
        }
        String progress(){return "Академия: "+(phase==0?"загрузка":phase==1?"проверка":"строительство")+" "+index+"/"+footprint.size()+", блоков: "+changed;}
        void step(){
            try{
                if(w.getGameTime()>=nextNotice){nextNotice=w.getGameTime()+100;s.sendSuccess(()->Component.literal(progress()),false);}
                if(phase==0){chunks.prefetch(footprint,index);if(chunks.ready(footprint.get(index))&&++index==footprint.size()){phase=1;index=0;}return;}
                long deadline=System.nanoTime()+Math.min(3_000_000L,chunks.budgetNanos());var pos=new BlockPos.MutableBlockPos();
                for(int ops=0;index<footprint.size()&&ops<4096&&(ops%32!=0||System.nanoTime()<deadline);ops++){
                    var cp=footprint.get(index);int x=(cp.x<<4)+(column&15),z=(cp.z<<4)+(column>>4);
                    if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Чанк недоступен.");
                    if(x>=box.minX()&&x<=box.maxX()&&z>=box.minZ()&&z<=box.maxZ()){
                        pos.set(x,y,z);
                        if(phase==1){if(!w.getBlockState(pos).isAir()||w.getBlockEntity(pos)!=null)throw new IllegalStateException("Площадка не свободна: "+pos.toShortString());}
                        else{var m=plan.material(x-origin.getX(),y-origin.getY(),z-origin.getZ());
                            if(m!=null){if(!w.getBlockState(pos).isAir())throw new IllegalStateException("Новое препятствие: "+pos.toShortString());
                                if(!w.setBlock(pos,palette.get(m),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE))throw new IllegalStateException("Не удалось поставить блок: "+pos.toShortString());changed++;}}
                    }
                    if(++y>box.maxY()){y=box.minY();if(++column==256){column=0;index++;}}
                }
                if(index==footprint.size()){
                    if(phase==1){if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Площадка занята при проверке.");ManualStructureRecords.get(w).add(token,"construction",0,origin.offset(0,1,55),box);reserved=true;phase=2;index=0;}
                    else {ManualStructureRecords.get(w).replace(token,"site/academy_main",0,origin.offset(0,1,55),box);finish(true,"Главный корпус создан. Вход: "+origin.offset(0,1,55).toShortString());}
                }
            }catch(RuntimeException e){finish(false,e.getMessage());}
        }
        void finish(boolean ok,String message){chunks.close();ACTIVE.remove(w,this);if(ok)s.sendSuccess(()->Component.literal("Академия: "+message),true);else s.sendFailure(Component.literal("Академия: "+message+(reserved?" Частичная площадка сохранена и зарезервирована.":"")));}
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){var j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    private AcademyGenerationJobs(){}
}
