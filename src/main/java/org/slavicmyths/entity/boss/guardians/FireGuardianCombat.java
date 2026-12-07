package org.slavicmyths.entity.boss.guardians;

import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;

import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.core.particles.ParticleTypes;
/** Per-instance fire attack executor; native entity owns its public and damage hooks. */
final class FireGuardianCombat {
 private final FireGuardian host;
 FireGuardianCombat(FireGuardian host){this.host=host;}
 private long pulseReady,slamReady,lockReady;
 private boolean finalLock;private float slamYaw;
 void tick(){long now=host.level().getGameTime();int s=host.state(),a=host.age();
  if(s==GuardianCombatRules.COMBAT){if(host.getTarget()==null)return;switch(org.slavicmyths.entity.boss.guardians.ai.GuardianAttackSelection.fire(()->host.getHealth()<=host.getMaxHealth()*.75&&now>=lockReady,()->now>=pulseReady&&host.distanceToSqr(host.getTarget())<=100,()->now>=slamReady&&host.distanceToSqr(host.getTarget())<=36)){
   case LOCKDOWN->{finalLock=host.lastEmbers();host.pattern(host.getRandom().nextInt(3));host.state(GuardianCombatRules.LOCKDOWN);host.sound("fire_lockdown_warning");}
   case PULSE->{host.state(GuardianCombatRules.PULSE);host.sound("fire_pulse_charge");}
   case SLAM->{slamYaw=host.getYRot();host.state(GuardianCombatRules.SLAM);host.sound("fire_guardian_swing");}
   case MELEE->host.melee();
  }return;}
  if(s==GuardianCombatRules.MELEE){host.meleeTick();return;}
  if(s==GuardianCombatRules.PULSE){if(a<GuardianCombatRules.PULSE_WINDUP&&a%4==0){host.ring(host.position(),3,ParticleTypes.SMOKE);host.ring(host.position(),6,ParticleTypes.FLAME);host.ring(host.position(),10,ParticleTypes.SMOKE);}if(a==GuardianCombatRules.PULSE_WINDUP){host.sound("fire_pulse_burst");for(var t:host.targets())host.hit(t,GuardianCombatRules.pulse(host.distanceTo(t)));host.ring(host.position(),6,ParticleTypes.FLAME);}if(a>=GuardianCombatRules.PULSE_WINDUP+18){pulseReady=now+(host.lastEmbers()?224:GuardianCombatRules.PULSE_COOLDOWN);host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.SLAM){if(a%4==0)cracks(a>=GuardianCombatRules.SLAM_WINDUP);if(a==GuardianCombatRules.SLAM_WINDUP){host.sound("fire_guardian_ground_impact");for(var t:host.targets())if(inCrack(t.position())&&t.getY()<host.getY()+.65&&host.hit(t,GuardianCombatRules.SLAM_DAMAGE))t.knockback(.25,host.getX()-t.getX(),host.getZ()-t.getZ());}if(a>=GuardianCombatRules.SLAM_WINDUP+18){slamReady=now+GuardianCombatRules.SLAM_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.LOCKDOWN){int warning=GuardianCombatRules.lockWarning(finalLock),length=warning+GuardianCombatRules.LOCK_ACTIVE,wave=Math.min(2,(a-1)/length),local=(a-1)%length;boolean active=local>=warning;if(local==0&&wave>0)host.sound("fire_lockdown_warning");if(local==warning)host.sound("fire_lockdown_ignite");
   if(a%4==0){var b=host.arena();for(double x=b.minX+.5;x<b.maxX;x+=2)for(double z=b.minZ+.5;z<b.maxZ;z+=2)if(host.dangerous(new Vec3(x,b.minY,z),wave))host.particle(active?ParticleTypes.FLAME:ParticleTypes.SMOKE,new Vec3(x,b.minY+(active?.6:.1),z),1);else if(a%8==0)host.particle(ParticleTypes.HAPPY_VILLAGER,new Vec3(x,b.minY+.08,z),1);host.ring(host.position().add(0,1,0),1.4,ParticleTypes.FLAME);}
   if(active&&local%15==warning%15)for(var t:host.targets())if(host.dangerous(t.position(),wave))host.hit(t,GuardianCombatRules.ZONE_DAMAGE,GuardianContent.fireDamage(host));
   if(a>=length*GuardianCombatRules.LOCK_WAVES){lockReady=now+GuardianCombatRules.LOCK_COOLDOWN;host.sound("fire_shield_break");host.state(GuardianCombatRules.EXHAUSTED);}return;}
  if(s==GuardianCombatRules.EXHAUSTED&&a>=GuardianCombatRules.EXHAUST)host.state(GuardianCombatRules.COMBAT);
 }
 private boolean inCrack(Vec3 p){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.inCrack(host.position(),slamYaw,p);}
 private void cracks(boolean active){for(int i=-1;i<=1;i++){double angle=Math.toRadians(slamYaw+i*25);for(int j=1;j<=6;j++){var p=host.position().add(-Math.sin(angle)*j,.12,Math.cos(angle)*j);if(host.arena().contains(p))host.particle(active?ParticleTypes.FLAME:ParticleTypes.SMOKE,p,1);}}}
}
