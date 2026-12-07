package org.slavicmyths.entity.boss.sisters.combat;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.entity.boss.sisters.AgneyaBoss;

/** Authored mace/shield reach, impact geometry, damage and knockback. */
public final class AgneyaCombat {
    private AgneyaCombat(){}
    public static double reachSq(AgneyaBoss boss,LivingEntity target) {
        double reach = boss.getBbWidth()*.5D + target.getBbWidth()*.5D + 1.65D;
        return reach*reach;
    }
    public static void impact(AgneyaBoss boss){
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1F, .7F);
                if(boss.level() instanceof net.minecraft.server.level.ServerLevel world){
                    var front=net.minecraft.world.phys.Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
                    for(var target:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(3,1.5,3),p->org.slavicmyths.combat.CombatTargeting.canAttack(boss,p,org.slavicmyths.combat.CombatTargeting.Context.AREA))){
                        var delta=target.position().subtract(boss.position()).multiply(1,0,1);if(boss.distanceToSqr(target)>reachSq(boss,target)||delta.lengthSqr()<.001||delta.normalize().dot(front)<(boss.shieldStrike()?.65:.25)||!boss.getSensing().hasLineOfSight(target))continue;
                        if(target.hurt(boss.damageSources().mobAttack(boss),boss.shieldStrike()?10F:(float)boss.getAttributeValue(Attributes.ATTACK_DAMAGE))){if(boss.shieldStrike()&&org.slavicmyths.combat.CombatTargeting.canControl(boss,target))target.knockback(1.0,boss.getX()-target.getX(),boss.getZ()-target.getZ());boss.playSound(boss.shieldStrike()?SoundEvents.SHIELD_BLOCK:SoundEvents.PLAYER_ATTACK_STRONG,1F,.8F);}
                    }
                }
            }
}
