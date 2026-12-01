package org.slavicmyths.badlands.temple;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slavicmyths.badlands.Basilisk;
import org.slavicmyths.registry.ModEntities;
@EventBusSubscriber(modid="slavicmyths")
public final class BasiliskTempleRecords extends SavedData {
    private static final String ORIGIN="SlavicBasiliskTempleOrigin";
    private static final class Site{
        final BlockPos origin;boolean ready,dead;UUID boss;
        Site(BlockPos o){origin=o.immutable();}
    }
    private final Map<BlockPos,Site> sites=new HashMap<>();
    public static BasiliskTempleRecords get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(BasiliskTempleRecords::new,(n,r)->load(n)),"slavicmyths_basilisk_temples");}
    boolean reserve(BlockPos o){
        for(Site s:sites.values())if(Math.abs(s.origin.getX()-o.getX())<60&&Math.abs(s.origin.getZ()-o.getZ())<60)return false;
        sites.put(o.immutable(),new Site(o));setDirty();return true;
    }
    void complete(BlockPos o){var s=sites.get(o);if(s!=null){s.ready=true;setDirty();}}
    void abort(BlockPos o){var s=sites.get(o);if(s!=null&&!s.ready){sites.remove(o);setDirty();}}
    void natural(BlockPos o){if(!sites.containsKey(o)&&reserve(o))complete(o);}
    public static boolean bound(Entity boss){return boss.getPersistentData().contains(ORIGIN);}
    public static BlockPos origin(Entity boss){return BlockPos.of(boss.getPersistentData().getLong(ORIGIN));}
    static boolean inside(BlockPos o,BlockPos p){int x=p.getX()-o.getX(),y=p.getY()-o.getY(),z=p.getZ()-o.getZ();return Math.abs(x)<=23&&z>=-18&&z<=25&&y>=0&&y<=15;}
    public static boolean allows(Entity boss,Entity target){return !bound(boss)||inside(origin(boss),target.blockPosition());}
    public static BlockPos center(BlockPos o){return o.offset(0,2,BasiliskTemplePlan.CZ);}
    boolean spawn(ServerLevel w,BlockPos o){
        Site s=sites.get(o);if(s==null||!s.ready||s.dead||s.boss!=null||w.getDifficulty()==Difficulty.PEACEFUL)return false;
        BlockPos center=center(o);
        for(int x=(center.getX()-4)>>4;x<=(center.getX()+4)>>4;x++)for(int z=(center.getZ()-4)>>4;z<=(center.getZ()+4)>>4;z++)if(!w.hasChunk(x,z))return false;
        BlockPos at=center(o);if(!w.getBlockState(at.below()).isSolidRender(w,at.below())||(!w.isEmptyBlock(at)&&!w.getBlockState(at).is(org.slavicmyths.badlands.light.BadlandsLights.NODE.get())))return false;
        Basilisk b=ModEntities.BASILISK.get().create(w);if(b==null)return false;
        b.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,180,0);b.setPersistenceRequired();b.getPersistentData().putLong(ORIGIN,o.asLong());
        if(!w.noCollision(b)||!w.addFreshEntity(b))return false;
        s.boss=b.getUUID();setDirty();return true;
    }
    @SubscribeEvent public static void visit(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||p.tickCount%20!=0)return;
        var r=get(p.serverLevel());for(var s:r.sites.values())if(s.ready&&!s.dead&&s.boss==null&&inside(s.origin,p.blockPosition()))r.spawn(p.serverLevel(),s.origin);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(!e.isCanceled()&&e.getEntity() instanceof Basilisk b&&b.level() instanceof ServerLevel w&&bound(b)){
            var r=get(w);var s=r.sites.get(origin(b));if(s!=null&&b.getUUID().equals(s.boss)){s.dead=true;r.setDirty();}
        }
    }
    private static BasiliskTempleRecords load(CompoundTag n){
        var r=new BasiliskTempleRecords();for(Tag t:n.getList("Sites",10)){
            var q=(CompoundTag)t;var s=new Site(BlockPos.of(q.getLong("Origin")));s.ready=q.getBoolean("Ready");s.dead=q.getBoolean("Dead");if(q.hasUUID("Boss"))s.boss=q.getUUID("Boss");
            if(s.ready)r.sites.put(s.origin,s);
        }return r;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var l=new ListTag();for(var s:sites.values()){var t=new CompoundTag();t.putLong("Origin",s.origin.asLong());t.putBoolean("Ready",s.ready);t.putBoolean("Dead",s.dead);if(s.boss!=null)t.putUUID("Boss",s.boss);l.add(t);}n.put("Sites",l);return n;
    }
}
