package org.slavicmyths.entity.boss.desert.ai;

import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.targeting.BossThreat;
import org.slavicmyths.entity.boss.targeting.LivingThreatBoss;

/** Shared desert target acquisition. The queen's local-candidate contract is distinct. */
public final class DesertTargeting {
    private DesertTargeting() {}

    public static <T extends Mob & LivingThreatBoss> LivingEntity acquire(T boss, ServerLevel w, double radius) {
        BossThreat.selectLivingBoss(boss);
        LivingEntity t = boss.getTarget();
        if (!boss.validThreatTarget(t)) {
            boss.setTarget(null);
            if (boss.tickCount % 10 == 0) {
                t = w.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(radius),
                        p -> boss.validThreatTarget(p) && boss.hasLineOfSight(p))
                        .stream().min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null);
                if (t != null) boss.setTarget(t);
            }
        }
        // Native target events can reject or replace a target.
        return boss.getTarget();
    }

    public static <T extends Mob & LivingThreatBoss> LivingEntity acquireQueen(T boss, ServerLevel w, double radius) {
        BossThreat.selectLivingBoss(boss);
        LivingEntity t = boss.getTarget();
        if (!boss.validThreatTarget(t)) {
            boss.setTarget(null);
            if (boss.tickCount % 10 == 0) {
                t = w.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(radius),
                        p -> boss.validThreatTarget(p) && boss.hasLineOfSight(p))
                        .stream().min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null);
            } else t = null;
            if (t != null) boss.setTarget(t);
        }
        // The original queen evaluates its local candidate, not a second getTarget().
        return t;
    }
}
