package org.slavicmyths.entity.creatures.spirits;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Shared native spirit melee geometry and pursuit cadence; subtype attackability overrides remain effective. */
final class SpiritCombatGeometry {
    private final LandSpiritEntity spirit;
    SpiritCombatGeometry(LandSpiritEntity spirit){this.spirit=spirit;}
    boolean attackable(LivingEntity target,double range){return target!=null&&target.isAlive()
        &&(!(target instanceof Player p)||!p.isCreative()&&!p.isSpectator())
        &&spirit.distanceToSqr(target)<=range*range&&spirit.hasLineOfSight(target);}
    void faceTarget(){if(spirit.getTarget()==null)return;var delta=spirit.getTarget().position().subtract(spirit.position());float yaw=(float)(Math.atan2(delta.z,delta.x)*180/Math.PI)-90;spirit.setYRot(yaw);spirit.setYHeadRot(yaw);spirit.getLookControl().setLookAt(spirit.getTarget(),30,30);}
    boolean strikeTarget(float damage,double range,float knockback){var target=spirit.getTarget();if(!spirit.attackable(target,range))return false;
        var direction=target.position().subtract(spirit.position()).multiply(1,0,1).normalize();if(direction.dot(spirit.getLookAngle().multiply(1,0,1).normalize())<.25)return false;
        boolean hit=target.hurt(spirit.damageSources().mobAttack(spirit),damage);if(hit&&knockback>0)target.knockback(knockback,spirit.getX()-target.getX(),spirit.getZ()-target.getZ());return hit;}
    void chase(double speed){if(spirit.getTarget()!=null&&(spirit.tickCount+spirit.getId())%8==0)spirit.getNavigation().moveTo(spirit.getTarget(),speed);}
}
