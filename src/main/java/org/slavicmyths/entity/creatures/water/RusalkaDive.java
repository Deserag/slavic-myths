package org.slavicmyths.entity.creatures.water;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.ai.AttackTimeline;
import org.slavicmyths.water.RusalkaActions;

/** Authoritative dive countdown, bounded movement path and persisted cooldown. */
final class RusalkaDive {
 private final RusalkaEntity spirit;
 private final AttackTimeline attack;
 private int diveTicks;
 private double diveRemaining;
 private long nextDive;
 private Vec3 diveDirection=Vec3.ZERO;
 RusalkaDive(RusalkaEntity spirit,AttackTimeline attack){this.spirit=spirit;this.attack=attack;}
 boolean active(){return diveTicks>0;}
 void clearTicks(){diveTicks=0;}
 void resetMotion(){diveTicks=0;diveDirection=Vec3.ZERO;}
 long nextDive(){return nextDive;}
 void restoreDeadline(long value){nextDive=value;}
 boolean tick(){
  if(diveTicks>0){
   spirit.getNavigation().stop();int elapsed=RusalkaActions.DIVE_WARN+RusalkaActions.DIVE_MOVE-diveTicks;
   if(!spirit.diveTargetAllowed(spirit.getTarget(),20)||!spirit.isInWater()){endDive();return true;}
   if(elapsed>=RusalkaActions.DIVE_WARN){
    Vec3 step=diveDirection.scale(Math.min(.38,diveRemaining));
    if(diveRemaining<=.001||!waterSpace(spirit.getBoundingBox().move(step))||spirit.distanceToSqr(spirit.getTarget())<6.25){endDive();return true;}
    // Actual physical displacement is performed and bounded in travel(), never teleportation.
   }
   if(spirit.tickCount%2==0&&spirit.level() instanceof ServerLevel server)server.sendParticles(ParticleTypes.BUBBLE,spirit.getX(),spirit.getY()+.4,spirit.getZ(),3,.2,.15,.2,.01);
   if(--diveTicks==0)endDive();return true;
  }
  return false;
 }
 void endDive(){diveTicks=0;diveDirection=Vec3.ZERO;spirit.setDeltaMovement(Vec3.ZERO);spirit.action(RusalkaActions.RECOVERY);}
 boolean beginDive(){
  Vec3 direction=spirit.getTarget().position().subtract(spirit.position()).multiply(1,0,1);if(direction.lengthSqr()<.01)return false;direction=direction.normalize();
  Vec3 delta=direction;double length=Math.min(3.8,Math.sqrt(spirit.distanceToSqr(spirit.getTarget()))-2.5);
  if(!waterSpace(spirit.getBoundingBox())||!RusalkaActions.safeDivePath(length,d->waterSpace(spirit.getBoundingBox().move(delta.scale(d)))))return false;
  spirit.setDeltaMovement(Vec3.ZERO);diveDirection=direction;diveRemaining=length;diveTicks=RusalkaActions.DIVE_WARN+RusalkaActions.DIVE_MOVE;nextDive=spirit.level().getGameTime()+RusalkaActions.DIVE_COOLDOWN;
  attack.cancel();spirit.action(RusalkaActions.DIVE);spirit.getNavigation().stop();return true;
 }
 boolean travel(){
  if(spirit.diveEffectiveAi()&&diveTicks>0){
   int elapsed=RusalkaActions.DIVE_WARN+RusalkaActions.DIVE_MOVE-diveTicks;
   spirit.setDeltaMovement(Vec3.ZERO);
   if(elapsed<RusalkaActions.DIVE_WARN)return true;
   Vec3 step=diveDirection.scale(Math.min(.38,diveRemaining));
   if(spirit.getTarget()==null||!spirit.diveTargetAllowed(spirit.getTarget(),20)||diveRemaining<=.001||spirit.distanceToSqr(spirit.getTarget())<6.25||!waterSpace(spirit.getBoundingBox().move(step))){endDive();return true;}
   Vec3 before=spirit.position();spirit.move(MoverType.SELF,step);diveRemaining=Math.max(0,diveRemaining-spirit.position().distanceTo(before));spirit.hurtMarked=true;return true;
  }
  return false;
 }
 /** Only loaded, sufficiently deep contiguous water. Never teleports or forces chunks. */
 private boolean waterSpace(AABB body){
  AABB volume=new AABB(body.minX,body.minY-.3,body.minZ,body.maxX,body.maxY+.2,body.maxZ);
  if(!spirit.level().getWorldBorder().isWithinBounds(volume))return false;
  for(BlockPos p:BlockPos.betweenClosed(BlockPos.containing(volume.minX,volume.minY,volume.minZ),BlockPos.containing(volume.maxX,volume.maxY,volume.maxZ))){
   if(!spirit.level().hasChunkAt(p)||!spirit.level().getFluidState(p).is(FluidTags.WATER))return false;
  }
  return spirit.level().noCollision(spirit,body);
 }
}
