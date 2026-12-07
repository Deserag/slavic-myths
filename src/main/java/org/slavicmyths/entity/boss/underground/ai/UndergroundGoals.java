package org.slavicmyths.entity.boss.underground.ai;

import java.util.EnumSet;
import java.util.function.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.industry.ChudPerson;
import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;

/** Original goal priorities, neutral admission and pursuit behavior. */
public final class UndergroundGoals {
 private UndergroundGoals(){}
 public static void install(EncounterMob mob,GoalSelector goalSelector,GoalSelector targetSelector,BooleanSupplier neutral,Predicate<LivingEntity> valid){goalSelector.addGoal(0,new FloatGoal(mob));goalSelector.addGoal(1,new Pursue(mob,valid));goalSelector.addGoal(3,new MoveTowardsRestrictionGoal(mob,.85));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(mob,.6));goalSelector.addGoal(6,new LookAtPlayerGoal(mob,Player.class,8));goalSelector.addGoal(7,new RandomLookAroundGoal(mob));targetSelector.addGoal(1,new HurtByTargetGoal(mob));if(!neutral.getAsBoolean()){targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(mob,Player.class,true));targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(mob,ChudPerson.class,true));}}
 private static final class Pursue extends Goal {
  private final EncounterMob mob;
  private final Predicate<LivingEntity> valid;
  Pursue(EncounterMob mob,Predicate<LivingEntity> valid){this.mob=mob;this.valid=valid;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
  public boolean canUse(){return mob.action()!=Action.IDLE||mob.getTarget()!=null;}
  public void tick(){if(mob.action()!=Action.IDLE){mob.getNavigation().stop();return;}if(valid.test(mob.getTarget())){mob.getLookControl().setLookAt(mob.getTarget(),25,25);mob.getNavigation().moveTo(mob.getTarget(),1);}}
 }
}
