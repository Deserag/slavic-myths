package org.slavicmyths.entity.boss.marine.combat;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.rules.DeepSeaSerpentRules;
import org.slavicmyths.entity.boss.marine.rules.TsarPikeRules;

/** Native melee execution; the entity owns synchronized jaws and action/capture state. */
public final class MarineMeleeExecution {
    private MarineMeleeExecution() {}

    @FunctionalInterface
    public interface Jaw { void set(float value); }

    @FunctionalInterface
    public interface Steering { void move(Vec3 direction,double speed); }

    @FunctionalInterface
    public interface Rush { void move(LivingEntity target,double speed); }

    public static void serpentBite(Monster owner,LivingEntity target,int ticks,Jaw jaw,Steering steer,
            BooleanSupplier alreadyHit,Predicate<LivingEntity> contact,Runnable markHit,
            java.util.function.IntConsumer bubbles) {
        float p=1F-ticks/16F;
        jaw.set(p<.48F?p/.48F:Math.max(0,(1-p)/.52F));
        if(ticks<11 && ticks>5 && target!=null){
            steer.move(target.position().subtract(owner.position()),.35);
            if(!alreadyHit.getAsBoolean() && contact.test(target)){
                markHit.run();
                target.hurt(owner.damageSources().mobAttack(owner),DeepSeaSerpentRules.BITE_DAMAGE);
                bubbles.accept(11);owner.playSound(SoundEvents.COD_HURT,1.4F,.54F);
            }
        }
    }

    public static void serpentGrab(Monster owner,LivingEntity target,int ticks,Jaw jaw,
            Predicate<LivingEntity> prey,Steering steer,BooleanSupplier alreadyHit,
            Consumer<LivingEntity> capture) {
        float p=1F-ticks/26F;
        jaw.set(Math.min(.6F,p*1.5F));
        if(target==null || !prey.test(target))return;
        if(ticks>16)return;
        steer.move(target.position().subtract(owner.position()),.24);
        if(!alreadyHit.getAsBoolean() && target.isInWaterOrBubble() && owner.distanceToSqr(target)<4.2*4.2 && owner.hasLineOfSight(target)){
            capture.accept(target);
        }
    }

    public static void pikeBite(Monster owner,LivingEntity target,int ticks,float jawOpen,Jaw jaw,
            Predicate<LivingEntity> prey,Rush rush,BooleanSupplier alreadyHit,
            Predicate<LivingEntity> contact,Runnable markHit,java.util.function.IntConsumer splash) {
        jaw.set(Math.min(1F,jawOpen+.24F));
        if(ticks>=5 && ticks<=9 && target!=null && prey.test(target)){
            rush.move(target,.35);
            if(!alreadyHit.getAsBoolean() && contact.test(target)){
                markHit.run();
                target.hurt(owner.damageSources().mobAttack(owner),TsarPikeRules.BITE_DAMAGE);
                splash.accept(12);
                owner.playSound(SoundEvents.COD_HURT,1.3F,.57F);
            }
        }
    }

    public static void pikeGrab(Monster owner,LivingEntity target,int ticks,float jawOpen,Jaw jaw,
            Predicate<LivingEntity> prey,Rush rush,BooleanSupplier alreadyHit,
            Predicate<LivingEntity> contact,Consumer<LivingEntity> capture) {
        jaw.set(Math.min(1F,jawOpen+.18F));
        if(ticks>17){owner.setDeltaMovement(owner.getDeltaMovement().scale(.75));return;}
        if(target==null || !prey.test(target))return;
        rush.move(target,.46);
        if(!alreadyHit.getAsBoolean() && contact.test(target)){
            capture.accept(target);
        }
    }

    public static void pikeLeap(Monster owner,LivingEntity target,java.util.function.IntSupplier ticks,
            Supplier<Vec3> forward,BooleanSupplier inWater,BooleanSupplier alreadyHit,
            Predicate<LivingEntity> contact,Runnable markHit,Runnable returnToWater) {
        if(ticks.getAsInt()==23){
            Vec3 dir=target!=null?target.position().subtract(owner.position()).multiply(1,0,1):forward.get();
            if(dir.lengthSqr()<.01)dir=forward.get();
            Vec3 leap=dir.normalize().scale(.45).add(0,.7,0);
            owner.setNoGravity(false);
            owner.setDeltaMovement(org.slavicmyths.combat.LargeMobClearance.steer(owner,leap));owner.hasImpulse=true;
            owner.playSound(SoundEvents.GENERIC_SPLASH,1.2F,.7F);
        }
        if(ticks.getAsInt()<=12 && !inWater.getAsBoolean()){
            owner.setNoGravity(false);
            owner.setDeltaMovement(owner.getDeltaMovement().add(0,-.075,0));
        }
        if(target!=null && !alreadyHit.getAsBoolean() && contact.test(target)){
            markHit.run();target.hurt(owner.damageSources().mobAttack(owner),TsarPikeRules.BITE_DAMAGE);
        }
        if(ticks.getAsInt()==1)returnToWater.run();
    }
}
