package org.slavicmyths.entity.boss.mor.higher.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.mor.MorController;
import org.slavicmyths.mor.MorRetaliation;

/** Higher-form target admission and refresh; retaliation and native target guards retain precedence. */
public final class HigherTargeting {
 private HigherTargeting(){}
 public static boolean higher(LivingEntity e){return e instanceof LandSpiritEntity s&&s.mor.kind()>=5&&s.morState()==2;}
 public static boolean enemy(LandSpiritEntity self,LivingEntity e){return e!=null&&org.slavicmyths.combat.CombatTargeting.canAttack(self,e,org.slavicmyths.combat.CombatTargeting.Context.AREA)&&e.isAlive()&&!self.isAlliedTo(e)&&(MorController.valid(e)||MorController.naturalOpponent(self,e)||MorRetaliation.valid(self,e)||(e instanceof net.minecraft.world.entity.monster.Enemy||org.slavicmyths.bogatyr.HeroThreats.availableHero(e))&&!higher(e)&&!(e instanceof LandSpiritEntity s&&s.morState()!=0));}
 public static void refresh(LandSpiritEntity mob){
  if(mob.tickCount%10==0&&(mob.mor.kind()!=5||mob.morSkill()==0)){Player player=mob.level().getNearestPlayer(mob.getX(),mob.getY(),mob.getZ(),24,e->e instanceof Player p&&MorController.valid(p)&&!mob.isAlliedTo(p));LivingEntity aggressor=mob.getLastHurtByMob();if(MorRetaliation.valid(mob,aggressor)&&enemy(mob,aggressor)&&mob.distanceToSqr(aggressor)<=24*24)mob.setTarget(aggressor);else if(player!=null)mob.setTarget(player);else if(!enemy(mob,mob.getTarget())){LivingEntity attacker=mob.getLastHurtByMob();mob.setTarget(enemy(mob,attacker)&&mob.distanceToSqr(attacker)<=256?attacker:mob.level().getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(16),e->MorController.naturalOpponent(mob,e)&&mob.distanceToSqr(e)<=256&&mob.hasLineOfSight(e)).stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(null));}}
 }
}
