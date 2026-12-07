package org.slavicmyths.badlands.light;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
/** Shared, persistent invisible nodes; no forced chunk loading. */
@EventBusSubscriber(modid="slavicmyths")
public final class ExtendedLightData extends SavedData {
    private final Map<Long,Set<Long>> sources=new HashMap<>(),owners=new HashMap<>(),sourceChunks=new HashMap<>(),airChunks=new HashMap<>();
    private final Map<Long,Integer> air=new HashMap<>();
    private final LinkedHashSet<Long> active=new LinkedHashSet<>(),urgent=new LinkedHashSet<>();
    private final LinkedHashMap<Long,Integer> scans=new LinkedHashMap<>();
    public static ExtendedLightData get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(ExtendedLightData::new,(n,r)->load(n)),"slavicmyths_extended_lights");}
    public void changed(BlockPos p){urgent.addFirst(p.asLong());}
    private void invalidateNear(BlockPos p){
        int cx=p.getX()>>4,cz=p.getZ()>>4;
        for(int x=cx-2;x<=cx+2;x++)for(int z=cz-2;z<=cz+2;z++)for(long id:sourceChunks.getOrDefault(ChunkPos.asLong(x,z),Set.of())){
            BlockPos s=BlockPos.of(id);if(Math.abs(s.getX()-p.getX())+Math.abs(s.getY()-p.getY())+Math.abs(s.getZ()-p.getZ())<=18)urgent.add(id);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void placed(BlockEvent.EntityPlaceEvent e){if(!e.isCanceled()&&e.getLevel() instanceof ServerLevel w)get(w).invalidateNear(e.getPos());}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void broken(BlockEvent.BreakEvent e){if(!e.isCanceled()&&e.getLevel() instanceof ServerLevel w)get(w).invalidateNear(e.getPos());}
    private static long chunk(long id){BlockPos p=BlockPos.of(id);return ChunkPos.asLong(p.getX()>>4,p.getZ()>>4);}
    private static void index(Map<Long,Set<Long>> map,long id){map.computeIfAbsent(chunk(id),k->new HashSet<>()).add(id);}
    private static void unindex(Map<Long,Set<Long>> map,long id){long key=chunk(id);var set=map.get(key);if(set!=null){set.remove(id);if(set.isEmpty())map.remove(key);}}
    private static boolean loaded(ServerLevel w,BlockPos p){return p.getY()>=w.getMinBuildHeight()&&p.getY()<w.getMaxBuildHeight()&&w.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null;}
    private static boolean passable(ServerLevel w,BlockPos p){
        if(!loaded(w,p))return false;
        BlockState s=w.getBlockState(p);
        return (s.isAir()||s.is(BadlandsLights.NODE.get()))&&w.getFluidState(p).isEmpty();
    }
    private static int airKind(BlockState s){return s.is(Blocks.CAVE_AIR)?1:s.is(Blocks.VOID_AIR)?2:0;}
    private void cleanup(ServerLevel w,long node){
        if(owners.containsKey(node))return;
        BlockPos p=BlockPos.of(node);if(!loaded(w,p))return;
        int kind=air.getOrDefault(node,0);
        if(w.getBlockState(p).is(BadlandsLights.NODE.get()))w.setBlock(p,(kind==1?Blocks.CAVE_AIR:kind==2?Blocks.VOID_AIR:Blocks.AIR).defaultBlockState(),3);
        if(air.remove(node)!=null){unindex(airChunks,node);setDirty();}
    }
    private void detach(ServerLevel w,long source,long node){
        Set<Long> set=owners.get(node);if(set!=null){set.remove(source);if(set.isEmpty())owners.remove(node);}cleanup(w,node);
    }
    private void refresh(ServerLevel w,long id){
        BlockPos source=BlockPos.of(id);
        if(!loaded(w,source)){active.remove(id);return;}
        int reach=BadlandsLights.reach(w.getBlockState(source));
        Set<Long> old=sources.getOrDefault(id,Set.of()),next=new LinkedHashSet<>();
        if(reach>0)for(BlockPos p:ExtendedLightGeometry.targets(source,reach,q->passable(w,q))){
            BlockState s=w.getBlockState(p);long k=p.asLong();
            if(s.isAir()){
                if(!w.setBlock(p,BadlandsLights.NODE.get().defaultBlockState(),3))continue;
                air.put(k,airKind(s));index(airChunks,k);setDirty();
            }
            if(w.getBlockState(p).is(BadlandsLights.NODE.get())){next.add(k);owners.computeIfAbsent(k,x->new HashSet<>()).add(id);}
        }
        for(long k:old)if(!next.contains(k))detach(w,id,k);
        if(reach==0){if(sources.remove(id)!=null){unindex(sourceChunks,id);setDirty();}active.remove(id);}
        else{
            if(!old.equals(next)||!sources.containsKey(id)){sources.put(id,next);index(sourceChunks,id);setDirty();}
            active.remove(id);active.add(id);
        }
    }
    private void scan(ServerLevel w,long key){
        ChunkPos cp=new ChunkPos(key);LevelChunk chunk=w.getChunkSource().getChunkNow(cp.x,cp.z);
        if(chunk==null){int retries=scans.getOrDefault(key,0);if(retries<20)scans.put(key,retries+1);else scans.remove(key);return;}
        scans.remove(key);var sections=chunk.getSections();
        Set<Long> discovered=new HashSet<>();
        for(int i=0;i<sections.length;i++){
            var section=sections[i];
            if(!section.maybeHas(s->BadlandsLights.reach(s)>0||s.is(BadlandsLights.NODE.get())))continue;
            int base=chunk.getSectionYFromSectionIndex(i)<<4;
            for(int x=0;x<16;x++)for(int y=0;y<16;y++)for(int z=0;z<16;z++){
                BlockState s=section.getBlockState(x,y,z);int reach=BadlandsLights.reach(s);
                if(reach==0&&!s.is(BadlandsLights.NODE.get()))continue;
                long id=new BlockPos(cp.getMinBlockX()+x,base+y,cp.getMinBlockZ()+z).asLong();
                if(reach>0){discovered.add(id);urgent.add(id);}else if(!owners.containsKey(id))cleanup(w,id);
            }
        }
        for(long id:new ArrayList<>(sourceChunks.getOrDefault(key,Set.of())))if(!discovered.contains(id))urgent.add(id);
        for(long id:new ArrayList<>(airChunks.getOrDefault(key,Set.of())))if(!owners.containsKey(id))cleanup(w,id);
    }
    @SubscribeEvent public static void chunk(ChunkEvent.Load e){
        if(e.getLevel() instanceof ServerLevel w&&e.getChunk() instanceof LevelChunk){
            long key=e.getChunk().getPos().toLong();w.getServer().execute(()->get(w).scans.putIfAbsent(key,0));
        }
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel w))return;
        ExtendedLightData d=get(w);
        for(int i=0;i<2&&!d.scans.isEmpty();i++){
            long key=d.scans.keySet().iterator().next();d.scan(w,key);
            if(d.scans.containsKey(key)){int tries=d.scans.remove(key);d.scans.put(key,tries);}
        }
        Set<Long> done=new HashSet<>();
        for(int i=0;i<3&&!d.urgent.isEmpty();i++){
            long key=d.urgent.iterator().next();d.urgent.remove(key);d.refresh(w,key);done.add(key);
        }
        if(w.getGameTime()%4==0&&!d.active.isEmpty()){
            long key=d.active.iterator().next();d.active.remove(key);
            if(!done.contains(key))d.refresh(w,key);else d.active.add(key);
        }
    }
    private static ExtendedLightData load(CompoundTag n){
        ExtendedLightData d=new ExtendedLightData();
        for(Tag tag:n.getList("Sources",10)){
            CompoundTag t=(CompoundTag)tag;long s=t.getLong("Source");Set<Long> set=new HashSet<>();
            for(long p:t.getLongArray("Nodes")){set.add(p);d.owners.computeIfAbsent(p,k->new HashSet<>()).add(s);}
            d.sources.put(s,set);index(d.sourceChunks,s);
        }
        for(Tag tag:n.getList("Air",10)){CompoundTag t=(CompoundTag)tag;long p=t.getLong("Pos");d.air.put(p,t.getInt("Kind"));index(d.airChunks,p);}
        return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(var e:sources.entrySet()){CompoundTag t=new CompoundTag();t.putLong("Source",e.getKey());t.putLongArray("Nodes",e.getValue().stream().mapToLong(Long::longValue).toArray());list.add(t);}
        n.put("Sources",list);ListTag original=new ListTag();
        for(var e:air.entrySet()){CompoundTag t=new CompoundTag();t.putLong("Pos",e.getKey());t.putInt("Kind",e.getValue());original.add(t);}
        n.put("Air",original);return n;
    }
}
