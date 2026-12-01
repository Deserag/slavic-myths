package org.slavicmyths.badlands.workshop;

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
import org.slavicmyths.badlands.ClayGolem;
import org.slavicmyths.badlands.light.BadlandsLights;
import org.slavicmyths.registry.ModEntities;

/** One persistent encounter per completed factory. Unloading never counts as victory. */
@EventBusSubscriber(modid="slavicmyths")
public final class IvanWorkshopRecords extends SavedData {
    private static final String ORIGIN="SlavicIvanWorkshopOrigin";
    private static final class Site {
        final BlockPos origin; UUID boss; boolean dead;
        Site(BlockPos o){origin=o.immutable();}
    }
    private final Map<BlockPos,Site> sites=new HashMap<>();
    public static IvanWorkshopRecords get(ServerLevel w){
        return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(IvanWorkshopRecords::new,(n,r)->load(n)),"slavicmyths_ivan_workshops");
    }
    public static BlockPos center(BlockPos o){return o.offset(22,1,24);}
    public static boolean inside(BlockPos o,BlockPos p){
        int x=p.getX()-o.getX(),y=p.getY()-o.getY(),z=p.getZ()-o.getZ();
        return x>=0&&x<IvanWorkshopPlan.W&&y>=0&&y<IvanWorkshopPlan.H&&z>=0&&z<IvanWorkshopPlan.D;
    }
    public static boolean allows(Entity boss,Entity target){
        return !boss.getPersistentData().contains(ORIGIN)||inside(BlockPos.of(boss.getPersistentData().getLong(ORIGIN)),target.blockPosition());
    }
    boolean complete(ServerLevel w,BlockPos o){
        Site site=sites.computeIfAbsent(o.immutable(),Site::new);setDirty();
        return spawn(w,site);
    }
    private boolean spawn(ServerLevel w,Site site){
        if(site.dead||site.boss!=null||w.getDifficulty()==Difficulty.PEACEFUL)return false;
        BlockPos at=center(site.origin);
        for(int x=(at.getX()-3)>>4;x<=(at.getX()+3)>>4;x++)for(int z=(at.getZ()-3)>>4;z<=(at.getZ()+3)>>4;z++)if(!w.hasChunk(x,z))return false;
        var state=w.getBlockState(at);
        if(!w.getBlockState(at.below()).isSolidRender(w,at.below())||(!state.isAir()&&!state.is(BadlandsLights.NODE.get())))return false;
        ClayGolem boss=ModEntities.CLAY_GOLEM.get().create(w);if(boss==null)return false;
        boss.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,180,0);
        boss.setPersistenceRequired();boss.setHealth(boss.getMaxHealth());
        boss.getPersistentData().putLong(ORIGIN,site.origin.asLong());
        if(!w.noCollision(boss)||!w.addFreshEntity(boss))return false;
        site.boss=boss.getUUID();setDirty();return true;
    }
    @SubscribeEvent public static void visit(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||p.tickCount%20!=0)return;
        var data=get(p.serverLevel());
        for(Site s:data.sites.values())if(!s.dead&&s.boss==null&&inside(s.origin,p.blockPosition()))data.spawn(p.serverLevel(),s);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ClayGolem boss)||!(boss.level() instanceof ServerLevel w)||!boss.getPersistentData().contains(ORIGIN))return;
        var data=get(w);var s=data.sites.get(BlockPos.of(boss.getPersistentData().getLong(ORIGIN)));
        if(s!=null&&boss.getUUID().equals(s.boss)){s.dead=true;data.setDirty();}
    }
    private static IvanWorkshopRecords load(CompoundTag n){
        var data=new IvanWorkshopRecords();
        for(Tag item:n.getList("Sites",10)){
            var t=(CompoundTag)item;var site=new Site(BlockPos.of(t.getLong("Origin")));
            site.dead=t.getBoolean("Dead");if(t.hasUUID("Boss"))site.boss=t.getUUID("Boss");data.sites.put(site.origin,site);
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var list=new ListTag();
        for(Site s:sites.values()){
            var t=new CompoundTag();t.putLong("Origin",s.origin.asLong());t.putBoolean("Dead",s.dead);
            if(s.boss!=null)t.putUUID("Boss",s.boss);list.add(t);
        }
        n.put("Sites",list);return n;
    }
}
