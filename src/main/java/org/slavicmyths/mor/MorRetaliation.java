package org.slavicmyths.mor;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.combat.CombatTargeting;
/** Recent real attackers can provoke a response; passive bystanders are not new prey. */
public final class MorRetaliation {
 public static boolean valid(LandSpiritEntity self,LivingEntity target){
  return target!=null&&target==self.getLastHurtByMob()&&target.isAlive()
   &&self.tickCount-self.getLastHurtByMobTimestamp()<=200
   &&target!=self&&!self.isAlliedTo(target)
   &&!(target instanceof LandSpiritEntity spirit&&spirit.morState()!=0)
   &&CombatTargeting.canAttack(self,target,CombatTargeting.Context.AREA);
 }
 public static boolean recentGolem(LivingEntity boss,LivingEntity target){
  return target!=null&&target.getType()==net.minecraft.world.entity.EntityType.IRON_GOLEM
      &&target==boss.getLastHurtByMob()&&boss.tickCount-boss.getLastHurtByMobTimestamp()<=200
      &&boss.distanceToSqr(target)<=32*32&&CombatTargeting.canAttack(boss,target,CombatTargeting.Context.ACQUIRE);
 }
 private MorRetaliation(){}
}