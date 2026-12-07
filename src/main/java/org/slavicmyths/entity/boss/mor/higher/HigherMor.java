package org.slavicmyths.entity.boss.mor.higher;

import org.slavicmyths.mor.MorContent;
import org.slavicmyths.mor.MorController;
import org.slavicmyths.mor.MorRetaliation;
import org.slavicmyths.mor.MorZone;


import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.entity.projectile.hunt.EmberClump;
import org.slavicmyths.registry.ModEntities;

/** Local, bounded arena scheduler. Ground is an expiring entity overlay, never a block edit. */
public final class HigherMor {
 private final LandSpiritEntity mob;
 private int clock,wait,beamWait,cloudWait,groundWait;
 private boolean phase;
 private final MorPresence presence;
 private Vec3 heading=Vec3.ZERO;
 public HigherMor(LandSpiritEntity mob){this.mob=mob;this.presence=new MorPresence(mob);}
 public boolean phase(){return phase;}
 public static boolean higher(LivingEntity e){return org.slavicmyths.entity.boss.mor.higher.ai.HigherTargeting.higher(e);}
 public static boolean enemy(LandSpiritEntity self,LivingEntity e){return org.slavicmyths.entity.boss.mor.higher.ai.HigherTargeting.enemy(self,e);}
 public void tick(){
  if(mob.morState()!=2){presence.clear();return;}
  presence.tick();
  if(mob.tickCount%240==0)mob.playSound(mob.mor.kind()==5?SoundEvents.WITCH_AMBIENT:SoundEvents.RAVAGER_AMBIENT,.4F,.55F);
  if(!phase&&HigherRules.phase2(mob.getHealth(),mob.getMaxHealth())&&(mob.mor.kind()!=5||mob.morSkill()==0)){phase=true;org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.phase");mob.morSync(2,0,org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.PHASE_CLOUD);clock=0;cloudWait=0;mob.playSound(mob.mor.kind()==5?SoundEvents.WITCH_CELEBRATE:SoundEvents.RAVAGER_ROAR,.7F,.55F);}
  if(groundWait>0)groundWait--;else {groundWait=HigherRules.groundPeriod(mob.mor.kind(),phase);org.slavicmyths.entity.boss.mor.higher.combat.HigherAttackExecution.zone(mob,false);}
  wait=Math.max(0,wait-1);beamWait=Math.max(0,beamWait-1);cloudWait=Math.max(0,cloudWait-1);
  org.slavicmyths.entity.boss.mor.higher.ai.HigherTargeting.refresh(mob);
  LivingEntity target=mob.getTarget();int skill=mob.morSkill();
  if(skill!=0){mob.getNavigation().stop();mob.setDeltaMovement(new Vec3(0,mob.getDeltaMovement().y,0));int t=++clock;
   org.slavicmyths.entity.boss.mor.higher.combat.HigherAttackExecution.release(mob,target,skill,t,()->heading);
   if(t>=org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.duration(skill)){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.recover skill="+skill);mob.morSync(2,0,0);clock=0;wait=phase?22:32;}return;
  }
  if(!enemy(mob,target))return;
  mob.getLookControl().setLookAt(target,25,25);
  if(wait==0&&mob.getSensing().hasLineOfSight(target)){
   double d=mob.distanceTo(target);
   int next=org.slavicmyths.entity.boss.mor.higher.ai.HigherAttackSelection.choose(
           ()->mob.mor.kind()==5&&d<=4&&mob.level().getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(4),e->enemy(mob,e)&&mob.distanceToSqr(e)<=16&&mob.getSensing().hasLineOfSight(e)).size()>=2,
           ()->cloudWait==0&&(phase||mob.mor.kind()==6),
           ()->d<=4,
           ()->d<=18&&beamWait==0,
           ()->mob.mor.kind());
   if(next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.CLOUD)cloudWait=240;
   if(next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.BEAM||next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.EMBER)beamWait=phase?130:190;
   if(next!=0){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.begin skill="+next);org.slavicmyths.hunt.LikhoDpsProbe.begin(mob,"MOR_"+next);heading=target.getBoundingBox().getCenter().subtract(mob.getEyePosition()).normalize();mob.morSync(2,0,next);clock=0;mob.getNavigation().stop();mob.playSound(next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.BEAM?SoundEvents.EVOKER_PREPARE_ATTACK:next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.EMBER?SoundEvents.FIRE_AMBIENT:next==org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.CLOUD?SoundEvents.FIRE_EXTINGUISH:SoundEvents.PLAYER_ATTACK_STRONG,.55F,.6F);return;}
  }
  if(mob.tickCount%10==0)mob.getNavigation().moveTo(target,phase?1.25:mob.mor.kind()==5?.8:1);
 }
 public void save(CompoundTag n){new HigherSnapshot(phase,clock,wait,beamWait,cloudWait,groundWait,mob.morSkill(),heading).write(n);}
 public void load(CompoundTag n){var s=HigherSnapshot.read(n);phase=s.phase();clock=s.clock();wait=s.waitTicks();beamWait=s.beam();cloudWait=s.cloud();groundWait=s.ground();heading=s.heading();mob.morSync(mob.morState(),mob.morRemaining(),s.skill());mob.morSetSkillElapsed(clock);}
}
