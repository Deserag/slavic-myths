package org.slavicmyths.badlands.mine;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slavicmyths.entity.boss.badlands.Aspid;
import org.slavicmyths.badlands.StructureBossSpawn;
import org.slavicmyths.registry.ModEntities;

/** One encounter in the reserved final cavern, manual and natural generation. */
@EventBusSubscriber(modid="slavicmyths")
public final class AspidLairRecords extends SavedData {
    private static final String CENTER="SlavicAspidLairCenter";
    private static final class Site{final BlockPos center;UUID boss;boolean dead;Site(BlockPos p){center=p.immutable();}}
    private final Map<BlockPos,Site> sites=new HashMap<>();
    public static AspidLairRecords get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(AspidLairRecords::new,(n,r)->load(n)),"slavicmyths_aspid_lairs");}
    public static BlockPos center(BlockPos origin,MountainMinePlan plan){return origin.offset(plan.lair.x(),plan.lair.y()+1,plan.lair.z());}
    public static boolean bound(Aspid a){return a.getPersistentData().contains(CENTER);}
    private static boolean inside(BlockPos c,Vec3 p){
        double x=(p.x-c.getX()-.5)/38,z=(p.z-c.getZ()-.5)/32;
        return x*x+z*z<=1&&p.y>=c.getY()-2&&p.y<=c.getY()+40;
    }
    public static boolean allows(Aspid a,Vec3 p){return !bound(a)||inside(BlockPos.of(a.getPersistentData().getLong(CENTER)),p);}
    void register(BlockPos p){if(!sites.containsKey(p)){sites.put(p.immutable(),new Site(p));setDirty();}}
    private boolean spawn(ServerLevel w,Site s){
        if(s.dead||s.boss!=null||w.getDifficulty()==Difficulty.PEACEFUL)return false;
        // Wait for the central body and wing footprint to be generated/loaded.
        for(int x=(s.center.getX()-22)>>4;x<=(s.center.getX()+22)>>4;x++)
            for(int z=(s.center.getZ()-22)>>4;z<=(s.center.getZ()+22)>>4;z++)if(!w.hasChunk(x,z))return false;
        Aspid a=ModEntities.ASPID.get().create(w);if(a==null||!StructureBossSpawn.place(w,a,s.center,6))return false;
        a.getPersistentData().putLong(CENTER,s.center.asLong());a.setPersistenceRequired();a.setHealth(a.getMaxHealth());
        if(!w.addFreshEntity(a))return false;
        s.boss=a.getUUID();setDirty();return true;
    }
    @SubscribeEvent public static void visit(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||p.tickCount%20!=0)return;
        var r=get(p.serverLevel());for(Site s:r.sites.values())if(inside(s.center,p.position()))r.spawn(p.serverLevel(),s);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof Aspid a)||!(a.level() instanceof ServerLevel w)||!bound(a))return;
        var r=get(w);Site s=r.sites.get(BlockPos.of(a.getPersistentData().getLong(CENTER)));
        if(s!=null&&a.getUUID().equals(s.boss)){s.dead=true;r.setDirty();}
    }
    private static AspidLairRecords load(CompoundTag n){
        var r=new AspidLairRecords();for(Tag t:n.getList("Sites",10)){var q=(CompoundTag)t;var s=new Site(BlockPos.of(q.getLong("Center")));s.dead=q.getBoolean("Dead");if(q.hasUUID("Boss"))s.boss=q.getUUID("Boss");r.sites.put(s.center,s);}return r;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var list=new ListTag();for(Site s:sites.values()){var t=new CompoundTag();t.putLong("Center",s.center.asLong());t.putBoolean("Dead",s.dead);if(s.boss!=null)t.putUUID("Boss",s.boss);list.add(t);}n.put("Sites",list);return n;
    }
}
