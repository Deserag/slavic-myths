package org.slavicmyths.entity.boss.mor.morovoy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Bounded Zmey orbit and dive motion, retaining native tracked/gravity writes. */
final class ZmeyFlight {
 private ZmeyFlight(){}
 static void move(MorovoyFireZmey boss,LivingEntity target,boolean dive) {
  if(!(boss.level() instanceof ServerLevel world))return;
  boss.ensureFlightAnchor();
  boss.beginFlight();
  int orbitTicks=boss.advanceOrbit();
  double angle=orbitTicks*.022+(boss.getId()%9),radius=dive&&target!=null?3.5:13;
  Vec3 focus=dive&&target!=null?target.position().add(0,2,0):boss.anchor().add(Math.cos(angle)*radius,boss.state()==MorovoyFireZmey.PHASE_II?12:9,Math.sin(angle)*radius);
  Vec3 offset=focus.subtract(boss.position());
  Vec3 desired=offset.lengthSqr()>1?offset.normalize().scale(dive?.47:.26):Vec3.ZERO;
  Vec3 velocity=boss.getDeltaMovement().scale(.84).add(desired.scale(.16));
  if(velocity.lengthSqr()>.25)velocity=velocity.normalize().scale(.5);
  Vec3 next=boss.position().add(velocity);
  if(next.distanceToSqr(boss.anchor())>70*70||!world.hasChunkAt(BlockPos.containing(next)))velocity=Vec3.ZERO;
  if(!world.noCollision(boss,boss.getBoundingBox().expandTowards(velocity))){
   Vec3 lift=new Vec3(0,.24,0);
   velocity=world.noCollision(boss,boss.getBoundingBox().expandTowards(lift))?lift:Vec3.ZERO;
  }
  float desiredYaw=(float)Math.toDegrees(Math.atan2(velocity.z,velocity.x))-90;
  if(velocity.horizontalDistanceSqr()>.0001)boss.setYRot(Mth.rotLerp(.12f,boss.getYRot(),desiredYaw));
  boss.applyFlightMotion(velocity);
 }

}
