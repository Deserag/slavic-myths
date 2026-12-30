package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.worldgen.ManualStructureRecords;
@EventBusSubscriber(modid="slavicmyths")
public final class ArchalchemistEncounter {
    private static boolean academy(ManualStructureRecords.Entry e){return e.family().equals("site/academy");}
    private static BlockPos center(ServerLevel w,ManualStructureRecords.Entry e){var origin=e.arrival().offset(0,-1,-55);var plan=new org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan(w.getSeed()^origin.asLong());return origin.offset(-19,plan.alchemyHeight()-9,org.slavicmyths.world.dimensions.end.academy.AcademyCampusPlan.ALCHEMY_Z-19);}
    private static Ledger ledger(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Ledger::new,(tag,lookup)->Ledger.load(tag),null),"slavicmyths_academy_archalchemist");}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof Archalchemist b)||!(b.level() instanceof ServerLevel w))return;
        var ledger=ledger(w);for(var site:ManualStructureRecords.get(w).entries()){
            if(!academy(site)||!center(w,site).equals(b.arena()))continue;String key=site.id().toString();
            if(b.siteId()==null||!site.id().equals(b.siteId())||!ledger.residents.hasUUID(key)||!ledger.residents.getUUID(key).equals(b.getUUID()))continue;
            var progress=AcademyProgress.get(w);
            if(!(e.getSource().getEntity() instanceof ServerPlayer player)||!AcademyVictory.participant(player,b)||!b.eligible(player)){
                if(!progress.has(site.id(),AcademyProgress.Seal.ALCHEMIST)){ledger.spawned.remove(key);ledger.residents.remove(key);ledger.setDirty();}return;
            }
            if(progress.record(site.id(),AcademyProgress.Seal.ALCHEMIST)){
                AcademyVictory.confirm(b,player);
                ledger.residents.putUUID(key,b.getUUID());ledger.setDirty();
                for(var p:w.players())if(b.eligible(p))p.displayClientMessage(Component.translatable("slavicmyths.academy.seal.archalchemist",progress.count(site.id())),false);
            }return;
        }
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||w.getDifficulty()==Difficulty.PEACEFUL)return;
        for(var site:ManualStructureRecords.get(w).entries()){
            if(!academy(site)||AcademyProgress.get(w).has(site.id(),AcademyProgress.Seal.ALCHEMIST))continue;
            BlockPos center=center(w,site);Vec3 home=Vec3.atBottomCenterOf(center);
            if(w.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator()&&p.position().distanceToSqr(home)<18*18)||!w.hasChunkAt(center))continue;
            var ledger=ledger(w);
            if(ledger.spawned.getBoolean(site.id().toString()))continue;
            var b=ArchalchemistContent.TYPE.get().create(w);if(b==null)continue;b.moveTo(home.x,home.y,home.z,0,0);
            if(!w.getBlockState(center.below()).isFaceSturdy(w,center.below(),net.minecraft.core.Direction.UP)||!w.noCollision(b,b.getBoundingBox()))continue;
            b.bindSite(site.id(),center);if(w.addFreshEntity(b)){ledger.spawned.putBoolean(site.id().toString(),true);ledger.residents.putUUID(site.id().toString(),b.getUUID());ledger.setDirty();}
        }
    }
    @SubscribeEvent public static void expireExperiment(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof net.minecraft.world.entity.monster.Endermite m)||!(m.level() instanceof ServerLevel w)||!m.getTags().contains("slavicmyths_archalchemist_experiment"))return;
        var data=m.getPersistentData();if(!data.hasUUID("ArchalchemistOwner")||w.getGameTime()>=data.getLong("ArchalchemistExpiry")||!(w.getEntity(data.getUUID("ArchalchemistOwner")) instanceof Archalchemist owner)||!owner.isAlive()||!owner.active()||owner.phase()==3)m.discard();
    }
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(!(e.getLevel() instanceof ServerLevel w)||!(e.getEntity() instanceof Archalchemist b)||b.siteId()==null)return;
        var reason=b.getRemovalReason();if(reason==null||!reason.shouldDestroy())return;
        var l=ledger(w);String key=b.siteId().toString();
        if(!l.residents.hasUUID(key)||!l.residents.getUUID(key).equals(b.getUUID())||AcademyProgress.get(w).has(b.siteId(),AcademyProgress.Seal.ALCHEMIST))return;
        l.residents.remove(key);l.spawned.remove(key);l.setDirty();
    }
    static final class Ledger extends SavedData{
        final CompoundTag spawned=new CompoundTag(),residents=new CompoundTag();static Ledger load(CompoundTag t){var l=new Ledger();l.spawned.merge(t.getCompound("Spawned"));l.residents.merge(t.getCompound("Residents"));return l;}
        @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider p){t.put("Spawned",spawned.copy());t.put("Residents",residents.copy());return t;}
    }
}
