package org.slavicmyths.entity.boss.underground.combat;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.underground.Podzemnik;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import static org.slavicmyths.entity.boss.underground.combat.UndergroundAttackHooks.*;

/** Original miner melee, mining slow and lunge execution. */
public final class PodzemnikCombat {
 private PodzemnikCombat(){}
 public static void execute(Podzemnik mob,Action action,IntSupplier elapsed,IntSupplier duration,Predicate<LivingEntity> valid,Predicate<BlockPos> safe,Melee melee,BiConsumer<Vec3,Integer> dust,Finish finish){switch(action){case MELEE->{if(elapsed.getAsInt()==6)melee.apply(mob.variant()==1?6.5F:5,2.4);if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.MELEE,1,1);}case MINER_HEAVY->{if(elapsed.getAsInt()==20){var t=mob.getTarget();melee.apply(10,2.6);if(valid.test(t)&&mob.distanceTo(t)<2.6&&mob.hasLineOfSight(t))t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,50,0));dust.accept(mob.position(),5);}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.MINER_HEAVY,160,12);}case LUNGE->{if(elapsed.getAsInt()==7&&valid.test(mob.getTarget())){var v=mob.getTarget().position().subtract(mob.position()).normalize();if(safe.test(net.minecraft.core.BlockPos.containing(mob.position().add(v.scale(1.5)))))mob.setDeltaMovement(v.scale(.35));}if(elapsed.getAsInt()==12)melee.apply(5,2.4);if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.LUNGE,200,8);}default->{}}}
}
