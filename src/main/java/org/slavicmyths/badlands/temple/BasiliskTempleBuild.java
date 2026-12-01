package org.slavicmyths.badlands.temple;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slavicmyths.badlands.BadlandsBlocks;
import static org.slavicmyths.badlands.temple.BasiliskTemplePlan.*;
@EventBusSubscriber(modid="slavicmyths")
public final class BasiliskTempleBuild {
    private static final Map<ServerLevel,Job> JOBS=new IdentityHashMap<>();
    private static BlockState mod(String name){return BadlandsBlocks.get(name).defaultBlockState();}
    private static BlockState[] palette(){return new BlockState[]{Blocks.AIR.defaultBlockState(),Blocks.RED_TERRACOTTA.defaultBlockState(),
        Blocks.STONE_BRICKS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),mod("terracotta_bricks"),Blocks.RED_TERRACOTTA.defaultBlockState(),
        Blocks.YELLOW_TERRACOTTA.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState(),Blocks.CHISELED_SANDSTONE.defaultBlockState(),
        mod("terracotta_pillar"),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),
        Blocks.AMETHYST_BLOCK.defaultBlockState(),Blocks.COBBLESTONE.defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),
        Blocks.DARK_OAK_FENCE.defaultBlockState(),Blocks.CHEST.defaultBlockState(),Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH),
        Blocks.OXIDIZED_COPPER.defaultBlockState(),
        org.slavicmyths.badlands.light.BadlandsLights.GLOWING_COAL.get().defaultBlockState(),
        org.slavicmyths.badlands.light.BadlandsLights.SUN_HEART.get().defaultBlockState(),
        org.slavicmyths.badlands.light.BadlandsLights.FIRE_TORCH.get().defaultBlockState()};}
    static BoundingBox bounds(BlockPos o){return new BoundingBox(o.getX()+MIN,o.getY()-12,o.getZ()+MIN,o.getX()+MAX,o.getY()+H-1,o.getZ()+MAX);}
    static void render(WorldGenLevel w,BlockPos o,BasiliskTemplePlan plan,BoundingBox clip,Set<Long> initialized){
        BlockState[] p=palette();var pos=new BlockPos.MutableBlockPos();
        for(int x=Math.max(MIN,clip.minX()-o.getX());x<=Math.min(MAX,clip.maxX()-o.getX());x++)for(int z=Math.max(MIN,clip.minZ()-o.getZ());z<=Math.min(MAX,clip.maxZ()-o.getZ());z++){
            if(!plan.authored(x,z))continue;
            int wx=o.getX()+x,wz=o.getZ()+z,base=o.getY();
            for(int y=base-1;y>=Math.max(Math.max(base-12,clip.minY()),w.getMinBuildHeight()+1);y--){
                pos.set(wx,y,wz);if(w.getBlockState(pos).isSolidRender(w,pos))break;
                w.setBlock(pos,p[Material.BRICK.ordinal()],2);
            }
            for(int y=Math.max(0,clip.minY()-base);y<Math.min(H,clip.maxY()-base+1);y++){
                pos.set(wx,base+y,wz);
                if(w.getBlockState(pos).is(Blocks.BEDROCK)||w.getBlockEntity(pos)!=null)continue;
                BlockState state=p[plan.at(x,y,z).ordinal()];
                if(!w.getBlockState(pos).equals(state))w.setBlock(pos,state,2);
            }
        }
        for(var c:plan.caches){
            BlockPos at=o.offset(c.x(),c.y(),c.z());
            if(clip.isInside(at)&&!initialized.contains(at.asLong())&&w.getBlockEntity(at) instanceof RandomizableContainerBlockEntity chest){
                chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("slavicmyths","chests/basilisk_temple_"+c.loot())),plan.seed^at.asLong());
                initialized.add(at.asLong());
            }
        }
    }
    private static final class Job {
        final ServerLevel w;final BlockPos o;final BasiliskTemplePlan plan;final Set<Long> initialized=new HashSet<>();final java.util.function.Consumer<Boolean> done;
        int x=MIN,z=MIN;
        Job(ServerLevel w,BlockPos o,long seed,java.util.function.Consumer<Boolean> done){this.w=w;this.o=o;plan=new BasiliskTemplePlan(seed);this.done=done;}
        boolean step(){
            int wx=o.getX()+x,wz=o.getZ()+z;
            int end=Math.min(o.getX()+MAX,wx|15);
            w.getChunk(wx>>4,wz>>4);
            render(w,o,plan,new BoundingBox(wx,o.getY()-12,wz,end,o.getY()+H-1,wz),initialized);
            x=end-o.getX()+1;if(x>MAX){x=MIN;z++;}return z<=MAX;
        }
    }
    static boolean start(ServerLevel w,BlockPos o,long seed,java.util.function.Consumer<Boolean> done){
        var b=bounds(o);
        if(JOBS.containsKey(w)||o.getY()<w.getMinBuildHeight()+1||b.maxY()>=w.getMaxBuildHeight()
            ||!w.getWorldBorder().isWithinBounds(new BlockPos(b.minX(),b.minY(),b.minZ()))||!w.getWorldBorder().isWithinBounds(new BlockPos(b.maxX(),b.maxY(),b.maxZ()))
            ||!BasiliskTempleRecords.get(w).reserve(o))return false;
        JOBS.put(w,new Job(w,o,seed,done));return true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var it=JOBS.entrySet().iterator();it.hasNext();){
            var j=it.next().getValue();if(j.w.getServer()!=e.getServer())continue;
            try{boolean more=true;for(int i=0;i<2&&more;i++)more=j.step();
                if(!more){it.remove();var r=BasiliskTempleRecords.get(j.w);r.complete(j.o);j.done.accept(r.spawn(j.w,j.o));}
            }catch(RuntimeException ex){it.remove();BasiliskTempleRecords.get(j.w).abort(j.o);org.slf4j.LoggerFactory.getLogger(BasiliskTempleBuild.class).error("Basilisk temple placement failed",ex);}
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){JOBS.keySet().removeIf(w->w.getServer()==e.getServer());}
    private BasiliskTempleBuild(){}
}
