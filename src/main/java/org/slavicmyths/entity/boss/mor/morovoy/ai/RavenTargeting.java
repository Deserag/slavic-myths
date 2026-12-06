package org.slavicmyths.entity.boss.mor.morovoy.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven;

/** Original Raven boss target guard and bounded nearest-player refresh. */
public final class RavenTargeting {
    private RavenTargeting() {}
    public static boolean valid(MorovoyRaven boss,LivingEntity target) {
        return target instanceof Player p && p.isAlive() && !p.isSpectator() && !p.isCreative() && !boss.isAlliedTo(p)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,p,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE);
    }
    public static void refresh(MorovoyRaven boss,ServerLevel world) {
        if (boss.tickCount % 20 == 0) {
            LivingEntity current = boss.getTarget();
            if (!valid(boss,current) || boss.distanceToSqr(current) > 72 * 72) {
                ServerPlayer chosen = world.getEntitiesOfClass(ServerPlayer.class, boss.getBoundingBox().inflate(64, 35, 64), p -> valid(boss,p)).stream().min((a,b) -> Double.compare(boss.distanceToSqr(a), boss.distanceToSqr(b))).orElse(null);
                boss.setTarget(chosen);
            }
        }
    }
}
