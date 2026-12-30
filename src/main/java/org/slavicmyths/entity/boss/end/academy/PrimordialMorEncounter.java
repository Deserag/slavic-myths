package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slavicmyths.worldgen.ManualStructureRecords;
@EventBusSubscriber(modid="slavicmyths")
public final class PrimordialMorEncounter {
    public static BlockPos center(ManualStructureRecords.Entry e){return e.arrival().offset(0,-48,-65);}
    private static boolean academy(ManualStructureRecords.Entry e){return e.family().equals("site/academy");}
    private static Ledger ledger(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Ledger::new,(tag,lookup)->Ledger.load(tag),null),"slavicmyths_academy_primordial_mor");}
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){if(!(e.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||w.getDifficulty()==Difficulty.PEACEFUL)return;
        for(var site:ManualStructureRecords.get(w).entries()){if(!academy(site))continue;String key=site.id().toString();var l=ledger(w);if(l.defeated.getBoolean(key)||l.residents.hasUUID(key))continue;BlockPos at=center(site);Vec3 v=Vec3.atBottomCenterOf(at);boolean ready=AcademyProgress.get(w).complete(site.id());
            if(w.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator()&&(ready||p.isCreative())&&p.position().distanceToSqr(v)<40*40)||!w.hasChunkAt(at))continue;
            var b=PrimordialMorContent.TYPE.get().create(w);if(b==null)continue;b.moveTo(v.x,v.y,v.z,0,0);if(!w.getBlockState(at.below()).isFaceSturdy(w,at.below(),Direction.UP)||!w.noCollision(b,b.getBoundingBox()))continue;b.bindSite(site.id(),at);if(w.addFreshEntity(b)){l.residents.putUUID(key,b.getUUID());l.setDirty();}
        }}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void death(LivingDeathEvent e){if(e.isCanceled()||!(e.getEntity() instanceof PrimordialMor b)||!(b.level() instanceof ServerLevel w)||b.siteId()==null)return;var l=ledger(w);String key=b.siteId().toString();if(!l.residents.hasUUID(key)||!l.residents.getUUID(key).equals(b.getUUID()))return;l.residents.remove(key);if(AcademyProgress.get(w).complete(b.siteId())&&e.getSource().getEntity() instanceof ServerPlayer p&&AcademyVictory.participant(p,b)&&b.eligible(p)){l.defeated.putBoolean(key,true);AcademyVictory.confirm(b,p);for(var q:w.players())if(b.eligible(q))q.displayClientMessage(Component.translatable("slavicmyths.academy.primordial_mor.victory"),false);}l.setDirty();}
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(!(e.getLevel() instanceof ServerLevel w)||!(e.getEntity() instanceof PrimordialMor b)||b.siteId()==null)return;
        var reason=b.getRemovalReason();if(reason==null||!reason.shouldDestroy())return;
        var l=ledger(w);String key=b.siteId().toString();
        if(!l.residents.hasUUID(key)||!l.residents.getUUID(key).equals(b.getUUID())||l.defeated.getBoolean(key))return;
        l.residents.remove(key);l.setDirty();
    }
    static final class Ledger extends SavedData {final CompoundTag residents=new CompoundTag(),defeated=new CompoundTag();static Ledger load(CompoundTag t){var l=new Ledger();l.residents.merge(t.getCompound("Residents"));l.defeated.merge(t.getCompound("Defeated"));return l;}@Override public CompoundTag save(CompoundTag t,HolderLookup.Provider p){t.put("Residents",residents.copy());t.put("Defeated",defeated.copy());return t;}}
}
