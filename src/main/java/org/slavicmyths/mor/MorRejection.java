package org.slavicmyths.mor;

import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
@EventBusSubscriber(modid="slavicmyths")
public final class MorRejection {
 private static final java.util.Set<PathfinderMob> installed=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){if(e.getLevel().isClientSide||!(e.getEntity() instanceof PathfinderMob mob)||mob instanceof LandSpiritEntity s&&s.morState()!=0||mob instanceof net.minecraft.world.entity.TamableAnimal t&&t.isTame())return;
  if(!installed.add(mob))return;
  if(mob instanceof IronGolem && mob.getType()==EntityType.IRON_GOLEM){
   mob.targetSelector.addGoal(2,new NearestAttackableTargetGoal<Mob>(mob,Mob.class,5,true,false,
       target->golemThreat(mob,target)){
    @Override public boolean canContinueToUse(){
     return golemThreat(mob,mob.getTarget())&&super.canContinueToUse();
    }
   });
   return;
  }
  // Combat-capable creatures reject every active Mor form, not just higher Likho/Ovinnik.
  if(mob instanceof Enemy||mob instanceof IronGolem||mob instanceof NeutralMob&&mob.getAttribute(Attributes.ATTACK_DAMAGE)!=null)mob.targetSelector.addGoal(2,new NearestAttackableTargetGoal<LandSpiritEntity>(mob,LandSpiritEntity.class,20,true,false,target->rejects(mob,target)){
   @Override public boolean canUse(){return ordinary(mob)&&super.canUse();}
   @Override public boolean canContinueToUse(){return ordinary(mob)&&mob.getTarget() instanceof LandSpiritEntity target&&rejects(mob,target)&&super.canContinueToUse();}
  });
  else if(mob instanceof Animal||mob instanceof Villager||mob instanceof NeutralMob||mob instanceof org.slavicmyths.entity.creatures.spirits.LeshyEntity||mob instanceof org.slavicmyths.entity.creatures.spirits.PoludnitsaEntity||mob instanceof org.slavicmyths.entity.creatures.spirits.KikimoraEntity)mob.goalSelector.addGoal(1,new AvoidEntityGoal<LandSpiritEntity>(mob,LandSpiritEntity.class,MorRejection::visibleMor,12,1.1,1.35,e2->true){@Override public boolean canUse(){return (!(mob instanceof LandSpiritEntity s)||s.morState()==0)&&super.canUse();}@Override public boolean canContinueToUse(){return (!(mob instanceof LandSpiritEntity s)||s.morState()==0)&&super.canContinueToUse();}});
 }
 public static boolean arenaThreat(LivingEntity target){
  if(target instanceof MorovoyRaven raven)return !raven.minion();
  return target instanceof MorovoyFireZmey zmey &&
      (zmey.state()==MorovoyFireZmey.PHASE_I||zmey.state()==MorovoyFireZmey.PHASE_II);
 }
 private static boolean golemThreat(Mob golem,LivingEntity target){
  return (visibleMor(target)||arenaThreat(target))&&CombatTargeting.isThreatToSettlement(golem,target);
 }
 private static boolean visibleMor(LivingEntity target){return target instanceof LandSpiritEntity spirit&&spirit.morState()==2&&!spirit.morConcealed();}
 private static boolean ordinary(Mob mob){return !(mob instanceof LandSpiritEntity spirit)||spirit.morState()==0;}
 private static boolean rejects(Mob mob,LivingEntity target){return ordinary(mob)&&target instanceof LandSpiritEntity spirit&&spirit.morState()==2&&CombatTargeting.isEnemy(mob,spirit,CombatTargeting.Context.ACQUIRE);}
 private MorRejection(){}
}
