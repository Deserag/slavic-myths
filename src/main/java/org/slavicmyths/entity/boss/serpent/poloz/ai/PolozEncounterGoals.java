package org.slavicmyths.entity.boss.serpent.poloz.ai;

import java.util.EnumSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.poloz.PolozEvent;

/** Encounter-specific native goals. Event registration and one-time installation remain in PolozEvents. */
public final class PolozEncounterGoals {
 private PolozEncounterGoals(){}
 public static void install(PathfinderMob mob){
  boolean fighter=mob instanceof Enemy||mob instanceof net.minecraft.world.entity.animal.IronGolem||org.slavicmyths.kalin.KalinParty.owner(mob)!=null||mob instanceof TamableAnimal pet&&pet.isTame()&&mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)!=null;
  if(fighter){mob.targetSelector.addGoal(0,new PolozTarget(mob));if(org.slavicmyths.kalin.KalinParty.owner(mob)==null&&!(mob instanceof net.minecraft.world.entity.monster.RangedAttackMob))mob.goalSelector.addGoal(0,new BodyMelee(mob));}
  else if(mob instanceof Animal||mob instanceof AbstractVillager)mob.goalSelector.addGoal(0,new BodyFlee(mob));
 }
 private static final class BodyMelee extends Goal {
  private final PathfinderMob actor;private int swingAt;
  BodyMelee(PathfinderMob m){actor=m;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
  @Override public boolean canUse(){return actor.getTarget() instanceof GreatPoloz p&&p.isAlive()&&(!(actor instanceof LandSpiritEntity s)||s.morState()==0);}
  @Override public boolean canContinueToUse(){return canUse();}
  @Override public void tick(){
   // Another goal can clear or replace the target after selector validation (e.g. CombatGoal.stop).
   if(!(actor.getTarget() instanceof GreatPoloz boss)||!boss.isAlive())return;
   Entity nearest=boss;double best=boss.getBoundingBox().distanceToSqr(actor.getEyePosition());for(var part:boss.parts)if(!part.scar){double d=part.getBoundingBox().distanceToSqr(actor.getEyePosition());if(d<best){best=d;nearest=part;}}actor.getLookControl().setLookAt(nearest.getX(),nearest.getY()+1,nearest.getZ());if(best<9&&actor.tickCount>=swingAt){actor.swing(net.minecraft.world.InteractionHand.MAIN_HAND);actor.doHurtTarget(boss);swingAt=actor.tickCount+20;}else if(actor.tickCount%20==0){Vec3 at=nearest.position();Vec3 away=actor.position().subtract(at).multiply(1,0,1).normalize().scale(nearest.getBbWidth()/2+.8);at=at.add(away);actor.getNavigation().moveTo(at.x,at.y,at.z,1);}}
 }
 private static final class BodyFlee extends Goal {
  private final PathfinderMob actor;private GreatPoloz boss;private int next;
  BodyFlee(PathfinderMob m){actor=m;setFlags(EnumSet.of(Flag.MOVE));}
  @Override public boolean canUse(){if(actor.tickCount<next||!(actor.level() instanceof ServerLevel w))return false;next=actor.tickCount+20;boss=PolozEvent.get(w).loaded(w);return boss!=null&&boss.isAlive()&&boss.nearestDistance(actor.position())<28*28;}
  @Override public boolean canContinueToUse(){return boss!=null&&boss.isAlive()&&boss.nearestDistance(actor.position())<28*28;}
  @Override public void start(){run();}
  @Override public void tick(){if(actor.tickCount%20==0)run();}
  private void run(){Entity nearest=boss;double best=actor.distanceToSqr(boss);for(var part:boss.parts)if(actor.distanceToSqr(part)<best){best=actor.distanceToSqr(part);nearest=part;}Vec3 away=actor.position().subtract(nearest.position()).multiply(1,0,1).normalize().scale(16);var at=actor.position().add(away);actor.getNavigation().moveTo(at.x,at.y,at.z,1.4);}
 }
 private static final class PolozTarget extends Goal {
  private final PathfinderMob actor;private GreatPoloz boss;private LivingEntity old;private int next;
  PolozTarget(PathfinderMob m){actor=m;setFlags(EnumSet.of(Flag.TARGET));}
  @Override public boolean canUse(){if(actor.tickCount<next)return false;next=actor.tickCount+20;if(!(actor.level() instanceof ServerLevel w)||actor instanceof LandSpiritEntity s&&s.morState()!=0||actor.getPersistentData().hasUUID("summonedByPolozUUID"))return false;boss=PolozEvent.get(w).loaded(w);return boss!=null&&boss.isAlive()&&boss.nearestDistance(actor.position())<48*48;}
  @Override public boolean canContinueToUse(){return boss!=null&&boss.isAlive()&&boss.nearestDistance(actor.position())<48*48&&(!(actor instanceof LandSpiritEntity s)||s.morState()==0);}
  @Override public void start(){old=actor.getTarget();actor.setTarget(boss);}
  @Override public void tick(){actor.setTarget(boss);}
  @Override public void stop(){if(actor.getTarget()==boss)actor.setTarget(old!=null&&old.isAlive()?old:null);boss=null;}
 }
}
