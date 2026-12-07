package org.slavicmyths.entity.boss.mor.ninemor.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.mor.ninemor.NineMorSerpent;
import org.slavicmyths.combat.CombatTargeting;

/** Separate attack, primary-target and observer admission; creative gaze is intentional. */
public final class NineMorTargeting {
    private NineMorTargeting() {}

    public static boolean validVictim(NineMorSerpent boss, LivingEntity e) {
        return e!=null&&e!=boss&&!(e instanceof NineMorSerpent)&&e.isAlive()&&!e.isRemoved()
            &&e.level()==boss.level()&&e.distanceToSqr(boss)<=64*64
            &&CombatTargeting.canAttack(boss,e,CombatTargeting.Context.DIRECT);
    }

    public static LivingEntity primary(NineMorSerpent boss) {
        LivingEntity target = boss.getTarget();
        if (target == null || !target.isAlive()
                || target instanceof Player player && (player.isCreative() || player.isSpectator())
                || target.distanceToSqr(boss) > 80 * 80) target = null;
        return target;
    }

    public static LivingEntity gaze(NineMorSerpent boss, ServerLevel server, LivingEntity enemy) {
        LivingEntity focus = enemy;
        if (focus == null) {
            double nearest = 56D * 56D;
            for (ServerPlayer observer : server.players()) {
                double dist = observer.distanceToSqr(boss);
                if (observer.isAlive() && !observer.isSpectator() && dist < nearest) {
                    nearest = dist;
                    focus = observer;
                }
            }
        }
        return focus == null || focus.distanceToSqr(boss) > 56D * 56D ? null : focus;
    }
}
