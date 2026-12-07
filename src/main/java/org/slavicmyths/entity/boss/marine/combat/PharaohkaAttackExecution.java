package org.slavicmyths.entity.boss.marine.combat;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.ai.MarineMovement;
import org.slavicmyths.entity.boss.marine.rules.PharaohkaRules;

/** Dash and shield impact; countdowns and synchronized action remain on the entity. */
public final class PharaohkaAttackExecution {
    private PharaohkaAttackExecution() {}

    public static void dash(Monster owner,Predicate<LivingEntity> inWater,BooleanSupplier leader,
            MarineMovement.MeleeRange meleeRange,IntSupplier ticks,IntSupplier decrement,Runnable clearTicks,
            BooleanSupplier alreadyHit,Runnable markHit,Runnable idle) {
        LivingEntity target=owner.getTarget();
        if (target==null || !owner.isInWater() || !inWater.test(target)) {clearTicks.run();idle.run();return;}
        owner.getLookControl().setLookAt(target,30,30);
        if (ticks.getAsInt()>17) {
            owner.setDeltaMovement(owner.getDeltaMovement().scale(.8));
            decrement.getAsInt();
            return;
        }
        Vec3 direction=target.getEyePosition().subtract(owner.getEyePosition());
        if (direction.lengthSqr()>.1) {
            Vec3 impulse=direction.normalize().scale(leader.getAsBoolean()?.57:.4);
            owner.setDeltaMovement(org.slavicmyths.combat.LargeMobClearance.steer(owner,owner.getDeltaMovement().scale(.24).add(impulse)));
            owner.hasImpulse=true;
        }
        if (!alreadyHit.getAsBoolean() && meleeRange.test(target,1.5) && owner.hasLineOfSight(target)) {
            target.hurt(owner.damageSources().mobAttack(owner),PharaohkaRules.DASH_DAMAGE);
            target.push(target.getX()-owner.getX(),.12,target.getZ()-owner.getZ());
            markHit.run();
        }
        if (decrement.getAsInt()<=0) idle.run();
    }

    public static void shieldBash(Monster owner,LivingEntity target) {
        target.hurt(owner.damageSources().mobAttack(owner),PharaohkaRules.SHIELD_BASH_DAMAGE);
        if (owner.level() instanceof ServerLevel world)
            world.sendParticles(ParticleTypes.BUBBLE,target.getX(),target.getY()+.8,target.getZ(),12,.55,.5,.55,.06);
        Vec3 away=target.position().subtract(owner.position()).multiply(1,0,1);
        if (away.lengthSqr()>.01) {
            Vec3 impulse=away.normalize();
            target.push(impulse.x*1.1,.24,impulse.z*1.1);
            target.hurtMarked=true;
        }
    }
}
