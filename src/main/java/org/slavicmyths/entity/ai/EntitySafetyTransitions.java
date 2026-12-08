package org.slavicmyths.entity.ai;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Native encounter and control cleanup invoked only after the common safety admission. */
public final class EntitySafetyTransitions {
    private EntitySafetyTransitions() {}

    public static boolean peacefulExempt(Mob e) {
        if(e instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity g&&g.state()>=org.slavicmyths.guardians.GuardianRules.PURIFY)return true;
        if(e instanceof org.slavicmyths.entity.boss.serpent.gorynych.Gorynych g&&g.state()>=org.slavicmyths.gorynych.GorynychRules.EXHAUSTED)return true;
        if(e instanceof org.slavicmyths.entity.boss.winter.karachun.NightRaven r&&r.allied())return true;
        return false;
    }

    public static void cancelEncounter(Mob mob, ServerLevel w) {
        if(mob instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko frost)frost.cancelPeacefully();
        else if(mob instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun night)night.cancelPeacefully();
        else if(mob instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz poloz)poloz.cancel();
        else if(mob instanceof org.slavicmyths.entity.boss.serpent.gorynych.Gorynych dragon)dragon.cancelPeacefully();
        else if(mob instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity guardian)guardian.cancelPeacefully();
        else if(mob instanceof org.slavicmyths.entity.boss.elemental.EarthSpirit earth)earth.cancelPeacefully();
        else {
            if(mob instanceof org.slavicmyths.entity.boss.hunt.HuntMob hunt&&hunt.owner!=null)org.slavicmyths.hunt.HuntRecords.get(w).finish(hunt.owner,hunt.getUUID(),org.slavicmyths.hunt.HuntRecords.Status.FAILED);
            if(mob instanceof org.slavicmyths.entity.boss.hunt.WorldBoss boss&&!boss.encounter.isEmpty()){
                var data=org.slavicmyths.hunt.HuntRecords.get(w);var row=data.bosses.get(boss.encounter);
                if(row!=null&&mob.getUUID().equals(row.target)){row.active=false;row.ready=w.getGameTime();data.setDirty();}
            }
            if(mob instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit)spirit.mor.cleanup();
            if(mob instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity kartaus){if(kartaus.encounter!=null){var data=org.slavicmyths.finist.KartausEncounter.get(w);var row=data.entries.get(kartaus.encounter);if(row!=null)data.finish(w,row,false);}kartaus.cleanup();}
            if(mob instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity kalin){var row=kalin.entry();if(row!=null)org.slavicmyths.kalin.KalinEncounter.get(w).finish(w,row,false);kalin.cleanup();}
            if(mob instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity witch){var row=witch.yard();if(row!=null)org.slavicmyths.marinka.WitchYard.fail(w,row);witch.cleanup();}
            if(mob instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity skim){skim.release();var row=skim.valley();if(row!=null)org.slavicmyths.skim.SkimValley.abort(w,row);}
            mob.discard(); // Never die/kill: no victory, death loot or death advancements.
        }
    }

    public static void collectSessionIds(Mob m, Set<UUID> ids) {
        if(m instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko f&&f.session!=null)ids.add(f.session);
        if(m instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun n&&n.session!=null)ids.add(n.session);
    }

    public static void clearControlled(LivingEntity player){
        org.slavicmyths.karachun.NightStatus.clearAll(player);
        for(String key:new ArrayList<>(player.getPersistentData().getCompound("Night192Effects").getAllKeys()))try{org.slavicmyths.karachun.NightEffects.clear(player,UUID.fromString(key));}catch(IllegalArgumentException ignored){}
        org.slavicmyths.morozko.FrostCold.stop(player);
        if(player.getVehicle() instanceof org.slavicmyths.entity.boss.hunt.CursedVolkolak)player.stopRiding();
        player.getPersistentData().remove("VolkolakHolder");player.getPersistentData().remove("VolkolakHeldUntil");
    }

    public static void cancelTarget(Mob m, ServerPlayer p) {
        if(m instanceof org.slavicmyths.entity.boss.serpent.gorynych.Gorynych g)g.cancelTarget(p);
        if(m instanceof org.slavicmyths.entity.boss.hunt.WorldBoss boss)boss.cancelTarget(p);
        if(m instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity skim&&skim.victim!=null&&skim.victim.equals(p.getUUID()))skim.release();
    }
}
