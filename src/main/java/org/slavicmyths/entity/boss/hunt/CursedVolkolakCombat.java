package org.slavicmyths.entity.boss.hunt;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.volkolak.BadBlood;
import org.slavicmyths.entity.boss.hunt.CursedVolkolak.Move;

/** Authoritative transient claw/bite hit mask, pounce path, locked aim and active action timeline. */
final class CursedVolkolakCombat {
 private final CursedVolkolak wolf;
 private Vec3 aim=Vec3.ZERO,flank=Vec3.ZERO,launchOrigin=Vec3.ZERO;
 private double launchRange;
 private int hitMask;
 private boolean connected;
 CursedVolkolakCombat(CursedVolkolak wolf){this.wolf=wolf;}
 void resetHit(){connected=false;hitMask=0;}
 int hitMask(){return hitMask;}
 Vec3 aim(){return aim;}
 void setAim(Vec3 direction){aim=direction;}
 void aimAt(LivingEntity target){if(target!=null)aim=target.position().subtract(wolf.position()).multiply(1,0,1).normalize();}
 void planFlank(){flank=wolf.position().add(new Vec3(-aim.z,0,aim.x).scale(wolf.getRandom().nextBoolean()?3.5:-3.5));}
 void markConnected(){connected=true;}
 private boolean strike(LivingEntity target,float damage,double reach,double degrees,boolean bleed){if(!wolf.valid(target)||wolf.distanceTo(target)>reach||!wolf.hasLineOfSight(target))return false;Vec3 d=target.position().subtract(wolf.position()).multiply(1,0,1).normalize();if(aim.dot(d)<Math.cos(Math.toRadians(degrees*.5)))return false;float before=target.getHealth()+target.getAbsorptionAmount();boolean result=target.hurt(wolf.damageSources().mobAttack(wolf),Math.max(0,damage+(float)wolf.getAttributeValue(Attributes.ATTACK_DAMAGE)-15+(wolf.phase()==3?2:0)));boolean actual=result&&target.getHealth()+target.getAbsorptionAmount()<before;if(actual&&bleed&&target instanceof ServerPlayer p)org.slavicmyths.wolf.WolfBleeding.apply(wolf,p);return actual;}
 private boolean dashRoom(){return !wolf.horizontalCollision&&wolf.level().noCollision(wolf,wolf.getBoundingBox().move(aim.scale(.45)));}
 private void launch(double horizontal,double vertical){if(dashRoom()){wolf.setDeltaMovement(aim.scale(horizontal).add(0,vertical,0));wolf.hasImpulse=true;}}
 void act(){int tick=(int)wolf.animationTicks(0);Move m=wolf.move();LivingEntity t=wolf.locked();if(m!=Move.RISE&&m!=Move.DROP&&m!=Move.ROAR&&m!=Move.STAGGER&&m!=Move.SNIFF&&m!=Move.LISTEN&&m!=Move.SNARL&&m!=Move.HOWL_SHORT&&!wolf.valid(t)){wolf.finish();wolf.setRecovery(15);return;}
  if(m!=Move.FLANK||tick<7)wolf.getNavigation().stop();if(t!=null&&tick<8){wolf.turn(t);aim=t.position().subtract(wolf.position()).multiply(1,0,1).normalize();}
  if(m==Move.SNARL&&tick==3)wolf.cue("snarl",.5F);else if(m==Move.HOWL_SHORT&&tick==12)wolf.cue("howl_short",.55F);else if(m==Move.RISE){if(tick==8){wolf.stance(true);wolf.cue("stance_shift",.6F);}}else if(m==Move.DROP){if(tick==6){wolf.stance(false);wolf.cue("land",.35F);}}else if(m==Move.ROAR){if(tick==12)wolf.cue("phase_roar",.8F);}
  else if(m==Move.CLAW_L||m==Move.CLAW_R){if(tick==3)wolf.cue("snarl",.55F);int hit=m==Move.CLAW_L?10:12;if(tick==hit-3)wolf.cue("claw_windup",.65F);if(tick>=hit&&(hitMask&1)==0){hitMask|=1;wolf.cue("claw_swing",.7F);strike(t,15,3.1,90,true);}}
  else if(m==Move.DOUBLE||m==Move.TRIPLE){if(tick==7||tick==17||m==Move.TRIPLE&&tick==27)wolf.cue("claw_windup",.65F);for(int hit=0;hit<(m==Move.TRIPLE?3:2);hit++)if(tick>=10+hit*10&&(hitMask&(1<<hit))==0){hitMask|=1<<hit;wolf.cue("claw_swing",.7F);strike(t,hit==2?18:13,3.1,hit==2?100:90,true);}}
  else if(m==Move.BITE&&tick>=13&&(hitMask&1)==0){hitMask|=1;wolf.cue("bite",.7F);strike(t,17,3.05,80,true);}
  else if(m==Move.POUNCE){
   if(tick==14){launchOrigin=wolf.position();launchRange=Math.max(.5,wolf.position().subtract(t.position()).multiply(1,0,1).length()-1);wolf.cue("pounce_grunt",.7F);launch(.72,.39);}
   if(tick>14&&tick<=32){if(wolf.position().subtract(launchOrigin).multiply(1,0,1).lengthSqr()>=launchRange*launchRange||wolf.horizontalCollision)wolf.setDeltaMovement(0,wolf.getDeltaMovement().y,0);if(tick>=16&&!connected)connected=strike(t,20,2.8,90,true);}
   if(tick>=28&&tick<=32&&wolf.onGround()&&!wolf.getPersistentData().getBoolean("VolkolakLandCue")){wolf.cue("land",.65F);wolf.getPersistentData().putBoolean("VolkolakLandCue",true);}
  }
  else if(m==Move.FLANK){if(tick==7)wolf.getNavigation().moveTo(flank.x,flank.y,flank.z,1.3);if(tick>7&&tick<23){wolf.turn(t);if(tick%5==0)wolf.getNavigation().moveTo(flank.x,flank.y,flank.z,1.3);}if(tick==24){aim=t.position().subtract(wolf.position()).multiply(1,0,1).normalize();wolf.cue("bite",.7F);strike(t,16,2.4,55,true);}}
  else if(m==Move.GRAB){if(tick==14)launch(.6,.12);if(tick>=22&&tick<=25&&!connected)wolf.capture(t);if(tick==28&&(hitMask&1)==0&&wolf.heldEntity()==t.getId()&&t.getVehicle()==wolf){hitMask|=1;wolf.cue("grab_bite",.85F);if(strike(t,24,2.4,100,true)){BadBlood.apply(t,wolf);wolf.cue("bad_blood_apply",.45F);}}if(tick==45)wolf.release(true);if(tick==49)wolf.cue("grab_release",.6F);if(tick==26&&!connected){wolf.finish();wolf.setRecovery(18);return;}}
  if(tick>=m.length){wolf.finish();wolf.getPersistentData().remove("VolkolakLandCue");if(m==Move.POUNCE&&!connected)wolf.setRecovery(20);}
 }
}
