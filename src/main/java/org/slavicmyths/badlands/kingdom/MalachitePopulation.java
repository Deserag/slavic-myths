package org.slavicmyths.badlands.kingdom;

import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;


import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static org.slavicmyths.badlands.kingdom.MalachitePlan.*;

/** Initial population is server-owned and persistent: no new residents are manufactured on re-entry. */
@EventBusSubscriber(modid="slavicmyths")
public final class MalachitePopulation extends SavedData {
    private record Slot(int x,int y,int z,int type){}
    private static final List<Slot> SLOTS;
    static {
        var slots=new ArrayList<Slot>();
        for(Home h:HOMES){slots.add(new Slot(h.x()+4,h.y()+2,h.z()+5,0));slots.add(new Slot(h.x()+7,h.y()+2,h.z()+5,0));}
        for(int i=0;i<GUARD_POINTS.length;i++){int[] a=GUARD_POINTS[i];slots.add(new Slot(a[0],a[2],a[1],i<2?1:2));}
        slots.add(new Slot(96,5,116,3));
        SLOTS=List.copyOf(slots);
    }
    private static final class Site {
        final BlockPos origin;final Set<Long> ready=new HashSet<>();boolean manual;long spawned;
        Site(BlockPos o){origin=o.immutable();}
    }
    private final Map<BlockPos,Site> sites=new HashMap<>();
    public static MalachitePopulation get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MalachitePopulation::new,(n,r)->load(n)),"slavicmyths_malachite_kingdom");}
    static boolean hasSlot(BlockPos o,ChunkPos c){for(Slot s:SLOTS)if(new ChunkPos(o.offset(s.x,s.y,s.z)).equals(c))return true;return false;}
    void natural(BlockPos o,ChunkPos c){Site s=sites.computeIfAbsent(o.immutable(),Site::new);if(s.ready.add(c.toLong()))setDirty();}
    void manual(BlockPos o){Site s=sites.computeIfAbsent(o.immutable(),Site::new);if(!s.manual){s.manual=true;setDirty();}}
    boolean overlaps(BlockPos o){for(Site s:sites.values())if(Math.abs(s.origin.getX()-o.getX())<W+RING*2&&Math.abs(s.origin.getZ()-o.getZ())<D+RING*2)return true;return false;}
    public static int residentCount(){return HOMES.size()*2;}
    public static int guardCount(){return GUARD_POINTS.length;}
    private UUID uuid(ServerLevel w,Site site,int i){
        return UUID.nameUUIDFromBytes(("slavicmyths:malachite:"+w.dimension().location()+":"+w.getSeed()+":"+site.origin.asLong()+":"+i).getBytes(StandardCharsets.UTF_8));
    }
    private static boolean spawnAir(ServerLevel w,BlockPos pos){
        var state=w.getBlockState(pos);
        return (state.isAir()||state.is(org.slavicmyths.badlands.light.BadlandsLights.NODE.get()))&&w.getFluidState(pos).isEmpty();
    }
    private void populate(ServerPlayer p,Site site){
        ServerLevel w=p.serverLevel();
        for(int i=0;i<SLOTS.size();i++){
            long bit=1L<<i;if((site.spawned&bit)!=0)continue;
            Slot slot=SLOTS.get(i);BlockPos at=site.origin.offset(slot.x,slot.y,slot.z);
            ChunkPos chunk=new ChunkPos(at);
            if(!site.manual&&!site.ready.contains(chunk.toLong())&&slot.type!=3||!w.hasChunk(chunk.x,chunk.z)||p.distanceToSqr(at.getX()+.5,at.getY(),at.getZ()+.5)>72*72)continue;
            if(!spawnAir(w,at)||!spawnAir(w,at.above())||!w.getBlockState(at.below()).isSolidRender(w,at.below()))continue;
            UUID uuid=uuid(w,site,i);
            if(w.getEntity(uuid)!=null){site.spawned|=bit;setDirty();continue;}
            Mob mob=switch(slot.type){case 0->EntityType.VILLAGER.create(w);case 1->EntityType.IRON_GOLEM.create(w);case 3->org.slavicmyths.registry.ModEntities.COPPER_MISTRESS.get().create(w);default->MalachiteGuard.TYPE.get().create(w);};
            if(mob==null)continue;
            mob.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
            mob.setUUID(uuid);mob.setPersistenceRequired();
            if(mob instanceof Villager villager)villager.finalizeSpawn(w,w.getCurrentDifficultyAt(at),MobSpawnType.STRUCTURE,null);
            if(mob instanceof IronGolem golem){golem.setPlayerCreated(true);golem.restrictTo(at,42);}
            mob.getPersistentData().putLong("SlavicMalachiteOrigin",site.origin.asLong());
            if(!w.noCollision(mob)||!w.addFreshEntity(mob))continue;
            site.spawned|=bit;setDirty();
        }
    }
    @SubscribeEvent public static void visit(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||p.tickCount%20!=0)return;
        var data=get(p.serverLevel());long all=(1L<<SLOTS.size())-1;
        for(Site s:data.sites.values())if(s.spawned!=all&&Math.abs(p.getX()-s.origin.getX()-W/2)<W/2+80&&Math.abs(p.getZ()-s.origin.getZ()-D/2)<D/2+80)data.populate(p,s);
    }
    private static MalachitePopulation load(CompoundTag n){
        var data=new MalachitePopulation();
        for(Tag item:n.getList("Sites",10)){
            var t=(CompoundTag)item;var site=new Site(BlockPos.of(t.getLong("Origin")));site.spawned=t.getLong("Spawned");site.manual=t.getBoolean("Manual");
            for(long c:t.getLongArray("Ready"))site.ready.add(c);data.sites.put(site.origin,site);
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var list=new ListTag();for(Site s:sites.values()){
            var t=new CompoundTag();t.putLong("Origin",s.origin.asLong());t.putLong("Spawned",s.spawned);t.putBoolean("Manual",s.manual);
            t.putLongArray("Ready",s.ready.stream().mapToLong(Long::longValue).toArray());list.add(t);
        }n.put("Sites",list);return n;
    }
}
