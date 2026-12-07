package org.slavicmyths.entity.boss.hunt;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.hunt.CursedVolkolak.Move;

/** Native riding-based capture, release and held clock. Entity retains riding hooks and tracked ID. */
final class CursedVolkolakCapture {
 private final CursedVolkolak wolf;
 private int heldTicks;
 CursedVolkolakCapture(CursedVolkolak wolf){this.wolf=wolf;}
 void resetClock(){heldTicks=0;}
 boolean expired(){return ++heldTicks>=20;}
 void capture(LivingEntity t){if(!(t instanceof ServerPlayer p)||!wolf.valid(t)||wolf.distanceTo(t)>1.65||!wolf.hasLineOfSight(t)||!wolf.canStand()||p.isPassenger()||p.getPersistentData().getLong("VolkolakHeldUntil")>wolf.level().getGameTime())return;
  if(wolf.shield(t)){t.hurt(wolf.damageSources().mobAttack(wolf),16);wolf.begin(Move.STAGGER,null);return;}
  Vec3 anchor=wolf.heldFeet();if(!wolf.level().noCollision(p,p.getBoundingBox().move(anchor.subtract(p.position()))))return;wolf.stance(true);
  if(p.startRiding(wolf,true)){wolf.setHeldAndPosition(p);p.getPersistentData().putUUID("VolkolakHolder",wolf.getUUID());p.getPersistentData().putLong("VolkolakHeldUntil",wolf.level().getGameTime()+20);wolf.markConnected();heldTicks=0;p.displayClientMessage(Component.translatable("volkolak.slavicmyths.held"),true);}
 }
  void release(boolean push,int hitMask,Vec3 aim){for(var passenger:List.copyOf(wolf.getPassengers())){var d=passenger.getPersistentData();if(d.hasUUID("VolkolakHolder")&&d.getUUID("VolkolakHolder").equals(wolf.getUUID())){d.remove("VolkolakHolder");d.remove("VolkolakHeldUntil");}passenger.stopRiding();if(push&&(hitMask&1)!=0&&passenger instanceof LivingEntity living&&living.isAlive()&&wolf.level().noCollision(living,living.getBoundingBox().move(aim.scale(.35)))){living.knockback(.35,-aim.x,-aim.z);living.hurtMarked=true;}}wolf.clearHeld();heldTicks=0;}
}
