package org.slavicmyths.village;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.CombatTargeting.Intent;
import org.slavicmyths.industry.ChudPerson;
import org.slavicmyths.military.GuardBehavior;
import org.slavicmyths.military.Military;

/** Native settlement combat adapter. No trading, equipment or event ownership. */
public final class SettlementCombatPolicy {
    private SettlementCombatPolicy() {}

    /** Null leaves classification to the remaining common intent rules. */
    public static Intent intent(LivingEntity e) {
        if (e instanceof ChudPerson p) return p.role() == 3 ? Intent.DEFENDER : Intent.PEACEFUL;
        if (e instanceof Villager v) return Military.guard(v) ? Intent.DEFENDER : Intent.PEACEFUL;
        if (e instanceof WanderingTrader) return Intent.PEACEFUL;
        return null;
    }

    public static boolean recordedAggressor(LivingEntity observer, LivingEntity target) {
        return observer instanceof ChudPerson chud && chud.recordedAggressor(target);
    }

    /** Null leaves threat resolution to the native last-hurt fallback; false is terminal. */
    public static Boolean threatToResident(LivingEntity observer, LivingEntity victim) {
        if (observer instanceof ChudPerson a && victim instanceof ChudPerson b) return a.sameSettlement(b);
        if (observer instanceof Villager || observer instanceof IronGolem) return victim instanceof AbstractVillager;
        return null;
    }

    public static boolean vanillaGuard(LivingEntity owner) {
        return owner instanceof Villager v && Military.guard(v);
    }

    public static boolean allowsTarget(LivingEntity actor, LivingEntity target) {
        boolean allowed = true;
        if (actor instanceof ChudPerson c && c.role() == 3) allowed = CombatTargeting.isThreatToSettlement(c, target);
        else if (actor instanceof Villager v && Military.guard(v)) allowed = GuardBehavior.hostile(v, target);
        else if (actor instanceof IronGolem g) allowed = target instanceof Player
                ? CombatTargeting.canAttack(g, target) : CombatTargeting.isThreatToSettlement(g, target);
        return allowed;
    }
}
