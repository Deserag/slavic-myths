package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.core.BlockPos;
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
public final class MagisterEncounter {
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||w.getDifficulty()==Difficulty.PEACEFUL)return;
        for(var site:ManualStructureRecords.get(w).entries()){
            if(!site.family().equals("site/academy")&&!site.family().equals("site/academy_main"))continue;
            BlockPos center=site.arrival().offset(0,50,-39);Vec3 home=Vec3.atBottomCenterOf(center);
            if(w.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&p.position().distanceToSqr(home)<24*24)||!w.hasChunkAt(center))continue;
            var ledger=w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Ledger::new,(tag,lookup)->Ledger.load(tag),null),"slavicmyths_academy_magister");
            if(ledger.spawned.getBoolean(site.id().toString()))continue;
            var b=MagisterContent.TYPE.get().create(w);if(b==null)continue;b.moveTo(home.x,home.y,home.z,0,0);
            if(!w.getBlockState(center.below()).isFaceSturdy(w,center.below(),net.minecraft.core.Direction.UP)||!w.noCollision(b,b.getBoundingBox()))continue;
            b.bind(center);if(w.addFreshEntity(b)){ledger.spawned.putBoolean(site.id().toString(),true);ledger.setDirty();}
        }
    }
    static final class Ledger extends SavedData{
        final CompoundTag spawned=new CompoundTag();static Ledger load(CompoundTag t){var l=new Ledger();l.spawned.merge(t.getCompound("Spawned"));return l;}
        @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider p){t.put("Spawned",spawned.copy());return t;}
    }
}
