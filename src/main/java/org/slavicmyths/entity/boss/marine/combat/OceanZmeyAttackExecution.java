package org.slavicmyths.entity.boss.marine.combat;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.marine.rules.OceanZmeyRules.*;

/** Ordered native attack timeline; entity retains phase and capture state. */
public final class OceanZmeyAttackExecution {
    private OceanZmeyAttackExecution() {}

    @FunctionalInterface
    public interface Arc { void hit(double distance,double width,float damage,boolean rear); }

    public static void tick(Monster owner,int state,int ticks,MarineMeleeExecution.Jaw jaw,Arc arc,
            Runnable grab,BooleanSupplier hasCaptive,Supplier<LivingEntity> victim,Supplier<Vec3> head,
            IntSupplier decrementHold,Runnable release,Runnable storm) {
        jaw.set((state==BITE||state==GRAB)
            ?Mth.sin(Mth.PI*Mth.clamp(ticks/(state==BITE?26F:40F),0,1)):0F);
        if(state==BITE&&ticks==17)arc.hit(6.2,-.1F,30F,false);
        if(state==TAIL&&ticks==24)arc.hit(9,-.45F,38F,true);
        if(state==GRAB&&ticks==19)grab.run();
        if(state==GRAB&&hasCaptive.getAsBoolean()){
            LivingEntity captive=victim.get();
            if(captive==null)release.run();
            else{
                MarineCaptureExecution.pinOcean(captive,head.get());
                if(decrementHold.getAsInt()<=0){captive.hurt(owner.damageSources().mobAttack(owner),18);release.run();}
            }
        }
        if(state==STORM&&ticks>=18&&ticks<=90&&ticks%5==0)storm.run();
    }
}
