package org.slavicmyths.buyan;

import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.worldgen.SiteChunks;

/** Select before spawn generation; prepare the exact preflight footprint without blocking chunk loads. */
@EventBusSubscriber(modid="slavicmyths")
public final class BuyanNaturalSpawn {
    private static final int STEP=1024,RINGS=16,MAX_VALIDATIONS=4;
    private static final Map<ServerLevel,Preparation> PREPARING=new IdentityHashMap<>();
    private static final class SearchRecord extends SavedData {
        boolean attempted;final List<Long> pending=new ArrayList<>();
        static SearchRecord load(CompoundTag tag,HolderLookup.Provider lookup){var record=new SearchRecord();record.attempted=tag.getBoolean("Attempted");for(long at:tag.getLongArray("Pending"))record.pending.add(at);return record;}
        static SearchRecord get(ServerLevel world){return world.getDataStorage().computeIfAbsent(new Factory<>(SearchRecord::new,SearchRecord::load),"slavicmyths_buyan_natural_search");}
        @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){tag.putBoolean("Attempted",attempted);tag.putLongArray("Pending",pending);return tag;}
        void next(){pending.removeFirst();setDirty();}
        void complete(){pending.clear();setDirty();}
    }
    @SubscribeEvent public static void load(LevelEvent.Load event){if(event.getLevel() instanceof ServerLevel world&&world.dimension()==Level.OVERWORLD)prepare(world);}
    static void prepare(ServerLevel world){
        if(world.getChunkSource().getGenerator() instanceof FlatLevelSource||org.slavicmyths.winter.WinterWorld.isTest(world))return;
        var state=BuyanState.get(world);if(state.active||!state.completedSites().isEmpty())return;
        var record=SearchRecord.get(world);
        if(!record.attempted){
            long started=System.nanoTime();int candidates=0;record.attempted=true;record.setDirty();
            var generator=world.getChunkSource().getGenerator();var random=world.getChunkSource().randomState();
            int sea=world.getSeaLevel();var origin=world.getSharedSpawnPos().offset(4096,0,4096);
            search:for(int ring=0;ring<=RINGS;ring++)for(int dz=-ring;dz<=ring;dz++)for(int dx=-ring;dx<=ring;dx++){
                if(Math.max(Math.abs(dx),Math.abs(dz))!=ring)continue;candidates++;
                int x=origin.getX()+dx*STEP,z=origin.getZ()+dz*STEP;var pos=new BlockPos(x,sea,z);
                if(!world.getWorldBorder().isWithinBounds(pos.offset(450,0,450))||!world.getWorldBorder().isWithinBounds(pos.offset(-450,0,-450)))continue;
                if(!generator.getBiomeSource().getNoiseBiome(x>>2,sea>>2,z>>2,random.sampler()).is(BiomeTags.IS_DEEP_OCEAN))continue;
                if(!BuyanOceanSite.suitable(world,x,z))continue;
                record.pending.add(pos.asLong());if(record.pending.size()>=MAX_VALIDATIONS)break search;
            }
            record.setDirty();
            LogUtils.getLogger().info("Natural Buyan ocean search finished before spawn generation: candidates={}, selected={}, elapsedMs={}, first={}",candidates,record.pending.size(),(System.nanoTime()-started)/1_000_000L,record.pending.isEmpty()?"none":BlockPos.of(record.pending.getFirst()));
        }
        if(!record.pending.isEmpty()&&!PREPARING.containsKey(world))PREPARING.put(world,new Preparation(world,record));
    }
    private static final class Preparation {
        final ServerLevel world;final SearchRecord record;SiteChunks chunks;List<ChunkPos> footprint;int cursor;
        Preparation(ServerLevel world,SearchRecord record){this.world=world;this.record=record;}
        void release(){if(chunks!=null)chunks.close();chunks=null;footprint=null;cursor=0;}
        void close(){release();PREPARING.remove(world,this);}
        void step(){
            try{
                var state=BuyanState.get(world);
                if(state.active||!state.completedSites().isEmpty()){record.complete();close();return;}
                if(record.pending.isEmpty()){close();return;}
                var at=BlockPos.of(record.pending.getFirst());
                if(chunks==null){
                    footprint=BuyanCityPlan.preflightChunks(world,new BuyanState.Site(at.getX(),at.getZ(),BuyanTerrain.MAX_RADIUS,world.getSeaLevel()));
                    if(footprint.isEmpty()){record.next();return;}chunks=new SiteChunks(world);
                }
                long deadline=System.nanoTime()+chunks.budgetNanos();
                while(cursor<footprint.size()&&System.nanoTime()<deadline){chunks.prefetch(footprint,cursor);if(!chunks.ready(footprint.get(cursor)))return;cursor++;}
                if(cursor<footprint.size())return;
                // Every native preflight chunk is now FULL and held; all water,
                // city, world-border and protected-block validation remains intact.
                int result=BuyanGenerator.generate(world.getServer().createCommandSourceStack().withLevel(world).withPosition(Vec3.atCenterOf(at)));
                if(result>0){LogUtils.getLogger().info("Natural Buyan preflight passed after bounded chunk preparation at {}: chunks={}",at,footprint.size());record.complete();close();}
                else{record.next();release();}
            }catch(RuntimeException failure){
                // Keep the saved selection for next load; never spin on a failed
                // chunk request every tick or restart the expensive ocean search.
                LogUtils.getLogger().warn("Natural Buyan preparation paused safely; saved selection will resume on the next load",failure);close();
            }
        }
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){if(event.getLevel() instanceof ServerLevel world){var job=PREPARING.get(world);if(job!=null)job.step();}}
    @SubscribeEvent public static void unload(LevelEvent.Unload event){if(event.getLevel() instanceof ServerLevel world){var job=PREPARING.get(world);if(job!=null)job.close();}}
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppingEvent event){for(var job:new ArrayList<>(PREPARING.values()))if(job.world.getServer()==event.getServer())job.close();}
    private BuyanNaturalSpawn(){}
}
