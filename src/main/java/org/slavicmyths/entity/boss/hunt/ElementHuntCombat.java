package org.slavicmyths.entity.boss.hunt;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.hunt.DashFacing;
import org.slavicmyths.hunt.ElementRules;
import org.slavicmyths.hunt.ElementRules.State;
import org.slavicmyths.entity.projectile.hunt.EmberClump;
import org.slavicmyths.registry.ModEntities;

/** Exclusive native elemental action scheduler and movement state. Entity retains sync, goal hooks and Mor lifecycle. */
final class ElementHuntCombat {
 private final ElementHuntMob mob;
 private final ElementHuntHazards hazards;
 private final EnumMap<State,Long> ready=new EnumMap<>(State.class);
 private final Set<UUID> dashHits=new HashSet<>();
 private int ticks,memory,blocked,strafeAt,waterUntil,alignWait;
 private Vec3 aim=Vec3.ZERO,destination,seen,dashAlign;
 private boolean hit,aligned;
 private double travelled;
 ElementHuntCombat(ElementHuntMob mob,ElementHuntHazards hazards){this.mob=mob;this.hazards=hazards;}
 void state(State state){mob.syncMove(state);ticks=0;mob.getNavigation().stop();}
 private boolean available(State s){return mob.level().getGameTime()>=ready.getOrDefault(s,0L);}
 void waterStun(){state(State.WATER_STUN);waterUntil=50;ready.put(State.ALIGN_DASH,mob.level().getGameTime()+130);mob.cue(SoundEvents.FIRE_EXTINGUISH);}
 void write(CompoundTag n){CompoundTag cds=new CompoundTag();for(Map.Entry<State,Long> e:ready.entrySet())cds.putLong(e.getKey().name(),e.getValue());n.put("ElementReady",cds);}
 void read(CompoundTag n){CompoundTag cds=n.getCompound("ElementReady");for(State s:State.values())ready.put(s,cds.getLong(s.name()));}
 private void begin(State s,LivingEntity t){state(s);ready.put(s,mob.level().getGameTime()+(s==State.MELEE_SNAP&&!mob.serpent()?20:ElementRules.cooldown(s,mob.wetRain())));aim=t.position().add(t.getDeltaMovement().scale(8)).subtract(mob.position()).normalize();destination=t.position();hit=false;dashHits.clear();travelled=0;alignWait=0;aligned=false;
  if(s==State.ALIGN_DIVE)destination=t.position();if(s==State.ALIGN_DASH){destination=t.position().add(t.getDeltaMovement().scale(8)).add(0,.6,0);aim=destination.subtract(mob.position()).normalize();dashAlign=mob.position().subtract(aim.scale(2.5)).add(0,.3,0);}if(s==State.BROKEN_PATH_CHARGE)aim=t.position().subtract(mob.position()).multiply(1,0,1).normalize();
  mob.cue(s==State.ALIGN_DIVE?SoundEvents.FIREWORK_ROCKET_LAUNCH:s==State.ALIGN_DASH?SoundEvents.FIRE_AMBIENT:s==State.DECOY_CAST?SoundEvents.BLAZE_SHOOT:s==State.MELEE_SNAP?SoundEvents.PHANTOM_BITE:s==State.VORTEX_CHARGE?SoundEvents.ELYTRA_FLYING:s==State.GUST_CHARGE?SoundEvents.PLAYER_ATTACK_SWEEP:SoundEvents.PHANTOM_FLAP);
 }
 private void recover(int duration){state(State.RECOVERY);waterUntil=duration;mob.setDeltaMovement(mob.getDeltaMovement().scale(.2));mob.cue(mob.serpent()?SoundEvents.FIRE_AMBIENT:SoundEvents.PHANTOM_FLAP);}
 private double ground(Vec3 p){BlockPos q=BlockPos.containing(p);return mob.level().hasChunkAt(q)?mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,q).getY():mob.getY();}
 private void fly(Vec3 point,double speed){Vec3 delta=point.subtract(mob.position());if(delta.lengthSqr()<.16){mob.setDeltaMovement(mob.getDeltaMovement().scale(.5));return;}Vec3 step=delta.normalize().scale(speed);BlockPos next=BlockPos.containing(mob.position().add(step));if(!mob.level().hasChunkAt(next)||!mob.level().noCollision(mob,mob.getBoundingBox().move(step))){blocked++;mob.setDeltaMovement(Vec3.ZERO);if(blocked%10==0){double turn=(blocked%20==0?1:-1);Vec3 side=new Vec3(-step.z*turn,.12,step.x*turn);if(mob.level().hasChunkAt(BlockPos.containing(mob.position().add(side)))&&mob.level().noCollision(mob,mob.getBoundingBox().move(side)))mob.setDeltaMovement(side);}return;}blocked=Math.max(0,blocked-1);mob.setDeltaMovement(step);mob.hasImpulse=true;}
 void tick(){if(mob.morState()!=0)return;ticks++;LivingEntity t=mob.getTarget();if(t==null&&mob.owner!=null&&mob.tickCount%20==0){Player ownerPlayer=mob.level().getPlayerByUUID(mob.owner);if(ownerPlayer!=null&&mob.valid(ownerPlayer)&&mob.distanceTo(ownerPlayer)<80){mob.setTarget(ownerPlayer);t=ownerPlayer;}}if(t!=null&&!mob.valid(t)){mob.setTarget(null);t=null;}if(t!=null&&mob.getSensing().hasLineOfSight(t)){memory=220;seen=t.position();}else if(t!=null&&!mob.serpent()&&--memory<=0){mob.setTarget(null);t=null;}
   Vec3 anchor=mob.home==null?mob.position():new Vec3(mob.home.getX()+.5,mob.home.getY(),mob.home.getZ()+.5);if(mob.home!=null&&(mob.position().distanceToSqr(anchor)>72*72||t!=null&&t.position().distanceToSqr(anchor)>80*80||blocked>80)){state(State.RETURN_TO_ANCHOR);blocked=0;}
   if(mob.move()==State.WATER_STUN){mob.getNavigation().stop();if(mob.serpent())fly(mob.position().add(0,.7,0),.08);if(!mob.isInWater()&&ticks>=waterUntil)recover(20);return;}
   if(mob.move()==State.RETURN_TO_ANCHOR){if(mob.serpent())fly(anchor,.24);else if(mob.tickCount%10==0)mob.getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);if(mob.position().distanceToSqr(anchor)<16)state(mob.serpent()?State.ORBIT:State.HUNT);return;}
   if(mob.move()==State.RECOVERY){if(mob.serpent())fly(mob.position().add(0,(ground(mob.position())+1.3-mob.getY())*.5,0),.34*.75);if(ticks>=waterUntil)state(mob.serpent()?State.ORBIT:State.HUNT);return;}
   if(t==null){if(mob.serpent())fly(anchor.add(0,mob.home==null?0:3,0),.2);else if(mob.tickCount%30==0&&mob.position().distanceToSqr(anchor)>16)mob.getNavigation().moveTo(anchor.x,anchor.y,anchor.z,.7);return;}
   mob.getLookControl().setLookAt(t,30,30);double d=mob.distanceTo(t);boolean sight=mob.getSensing().hasLineOfSight(t);State s=mob.move();
   if(s==State.ALIGN_DASH){if(!aligned){fly(dashAlign,.34);if(mob.position().distanceToSqr(dashAlign)<.5||ticks>=30){aligned=true;aim=destination.subtract(mob.position()).normalize();mob.resetMoveStart();ticks=0;}return;}mob.setDeltaMovement(Vec3.ZERO);aim=t.position().add(t.getDeltaMovement().scale(8)).add(0,.6,0).subtract(mob.position()).normalize();boolean facing=DashFacing.turn(mob,aim,18);if(ticks%4==0)mob.hazardParticles(ParticleTypes.FLAME,2);if(ticks>=16){if(!facing){if(++alignWait<=20)return;recover(10);return;}DashFacing.lock(mob,aim);state(State.FIRE_DASH);mob.cue(SoundEvents.FIREWORK_ROCKET_LAUNCH);}return;}
   if(s==State.FIRE_DASH){fly(mob.position().add(aim.scale(2)),.34*1.8);if(ticks%3==0&&hazards.traceCount()<14)hazards.addTrace(mob.position(),mob.level().getGameTime()+40);for(Player p:mob.players(2.2))if(!dashHits.contains(p.getUUID())&&mob.getBoundingBox().inflate(.4).intersects(p.getBoundingBox())){mob.fireHit(p,8,60,.7F);dashHits.add(p.getUUID());}if(ticks>=18||mob.horizontalCollision)recover(18);return;}
   if(s==State.ALIGN_DIVE){Vec3 high=destination.add(0,8,0);if(!aligned){fly(high,.45);if(mob.position().distanceToSqr(high)<2||ticks>=30){aligned=true;mob.resetMoveStart();ticks=0;}return;}mob.setDeltaMovement(Vec3.ZERO);if(ticks%4==0)mob.ring(destination,3,true,18);if(ticks>=24){aim=destination.subtract(mob.position()).normalize();if(!DashFacing.turn(mob,aim,25)){if(++alignWait<=20)return;recover(10);return;}DashFacing.lock(mob,aim);state(State.STAR_DIVE);mob.cue(SoundEvents.FIREWORK_ROCKET_LAUNCH);}return;}
   if(s==State.STAR_DIVE){fly(destination,.85);if(mob.position().distanceToSqr(destination)<2||mob.verticalCollision||mob.horizontalCollision||ticks>=24){if(mob.position().distanceToSqr(destination)<12&&mob.clearLine(mob.position().add(0,.3,0),destination.add(0,.4,0))){mob.ring(destination,3.25,true,22);mob.cue(SoundEvents.GENERIC_EXPLODE.value());for(Player p:mob.players(5))if(p.position().distanceToSqr(destination)<=3.25*3.25){mob.fireHit(p,10,40,.8F);p.setDeltaMovement(p.getDeltaMovement().add(0,.2,0));p.hurtMarked=true;}}recover(30);}return;}
   if(s==State.DECOY_CAST){mob.setDeltaMovement(mob.getDeltaMovement().scale(.6));if(ticks==18)hazards.projections();if(ticks>=24)recover(12);return;}
   if(s==State.MELEE_SNAP){mob.getNavigation().stop();if(ticks==(mob.serpent()?7:8)&&d<=(mob.serpent()?2.4:2.5)&&sight)t.hurt(mob.damageSources().mobAttack(mob),7);if(ticks>=12)recover(6);return;}
   if(s==State.VORTEX_CHARGE){mob.getNavigation().stop();if(ticks%4==0)mob.ring(mob.position(),2+ticks*.2,false,16);if(ticks>=20){state(State.VORTEX_ACTIVE);hazards.clearDeflected();mob.cue(SoundEvents.ELYTRA_FLYING);}return;}
   if(s==State.VORTEX_ACTIVE){mob.getNavigation().stop();if(mob.isInWater()){recover(24);return;}hazards.vortex(ticks);if(ticks>=60){hazards.clearDeflected();recover(24);}return;}
   if(s==State.GUST_CHARGE){mob.getNavigation().stop();if(ticks%4==0)mob.hazardParticles(ParticleTypes.CLOUD,3);if(ticks>=14){state(State.GUST_RELEASE);mob.cue(SoundEvents.PLAYER_ATTACK_SWEEP);for(Player p:mob.players(8)){Vec3 v=p.position().subtract(mob.position()).multiply(1,0,1).normalize();if(aim.multiply(1,0,1).normalize().dot(v)<.843)continue;boolean shield=p.isBlocking()&&p.getLookAngle().dot(mob.position().subtract(p.position()).normalize())>.4;p.hurt(mob.damageSources().mobAttack(mob),4);p.setDeltaMovement(p.getDeltaMovement().add(v.scale(shield?1.25*.55:1.25)).add(0,.15,0));p.hurtMarked=true;}for(int i=1;i<=8;i++)mob.ring(mob.position().add(aim.scale(i)),.35,false,3);}return;}
   if(s==State.GUST_RELEASE){if(ticks>=8)recover(12);return;}
   if(s==State.BROKEN_PATH_CHARGE){mob.getNavigation().stop();aim=t.position().subtract(mob.position()).multiply(1,0,1).normalize();boolean facing=DashFacing.turn(mob,aim,18);if(ticks>=10){if(!facing){if(++alignWait<=20)return;recover(10);return;}DashFacing.lock(mob,aim);state(State.BROKEN_PATH_DASH);mob.cue(SoundEvents.PHANTOM_FLAP);}return;}
   if(s==State.BROKEN_PATH_DASH){mob.getNavigation().stop();Vec3 step=aim.scale(.55);if(mob.level().hasChunkAt(BlockPos.containing(mob.position().add(step)))&&mob.level().noCollision(mob,mob.getBoundingBox().move(step))){mob.setDeltaMovement(new Vec3(step.x,mob.getDeltaMovement().y,step.z));mob.hasImpulse=true;travelled+=.55;}else travelled=7;
    if(!hit&&d<2.1&&sight){t.hurt(mob.damageSources().mobAttack(mob),6);t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60));t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40));t.knockback(.3F,-aim.z,aim.x);hit=true;}if(travelled>=7||ticks>=14)recover(16);return;}
   if(mob.isInWater()&&!mob.serpent()){if(mob.tickCount%10==0)mob.getNavigation().moveTo(mob.getX()+mob.getRandom().nextInt(7)-3,mob.getY()+1,mob.getZ()+mob.getRandom().nextInt(7)-3,1.2);return;}
   if(sight){if(d<=(mob.serpent()?2.4:2.5)&&available(State.MELEE_SNAP)){begin(State.MELEE_SNAP,t);return;}
    if(mob.serpent()){if(available(State.DECOY_CAST)&&hazards.copiesUntil()<=mob.level().getGameTime()&&mob.tickCount%3==0){begin(State.DECOY_CAST,t);return;}if(d>=7&&d<=16&&available(State.ALIGN_DASH)){begin(State.ALIGN_DASH,t);return;}if(d>4&&available(State.ALIGN_DIVE)){begin(State.ALIGN_DIVE,t);return;}}
    else {if(d>=4&&d<=10&&available(State.BROKEN_PATH_CHARGE)){begin(State.BROKEN_PATH_CHARGE,t);return;}if(d<=7&&available(State.VORTEX_CHARGE)){begin(State.VORTEX_CHARGE,t);return;}if(d<=8&&available(State.GUST_CHARGE)){begin(State.GUST_CHARGE,t);return;}}
   }
   if(mob.serpent()){if(!sight&&ticks>80&&available(State.GUST_CHARGE)){ready.put(State.GUST_CHARGE,mob.level().getGameTime()+100);EmberClump e=ModEntities.EMBER_CLUMP.get().create(mob.level());if(e!=null){e.setOwner(mob);e.setPos(mob.getX(),mob.getEyeY(),mob.getZ());Vec3 v=(seen==null?t.position():seen).add(0,1,0).subtract(e.position());e.shoot(v.x,v.y,v.z,.8F,1);mob.level().addFreshEntity(e);mob.cue(SoundEvents.BLAZE_SHOOT);}}
    double angle=mob.tickCount*.07+mob.getId();double y=Math.min(ground(t.position())+12,Math.max(ground(t.position())+3,t.getY()+4+Math.sin(angle*.7)*2));Vec3 point=sight?t.position().add(Math.cos(angle)*7,y-t.getY(),Math.sin(angle)*7):(seen==null?anchor:seen).add(Math.cos(angle)*6,4,Math.sin(angle)*6);fly(point,.34);if(mob.move()!=State.ORBIT)state(State.ORBIT);
   }else if(mob.tickCount%10==0){if(mob.tickCount>=strafeAt&&sight&&d<10){Vec3 toward=t.position().subtract(mob.position()).multiply(1,0,1).normalize();double side=mob.getRandom().nextBoolean()?5:-5;destination=t.position().add(-toward.z*side,0,toward.x*side);strafeAt=mob.tickCount+30+mob.getRandom().nextInt(31);state(State.STRAFE);}Vec3 point=mob.move()==State.STRAFE&&destination!=null?destination:seen==null?t.position():seen;boolean ok=mob.getNavigation().moveTo(point.x,point.y,point.z,1);if(!ok){blocked+=10;mob.getNavigation().moveTo(mob.getX()+mob.getRandom().nextInt(9)-4,mob.getY(),mob.getZ()+mob.getRandom().nextInt(9)-4,1);}else blocked=0;if(mob.move()==State.STRAFE&&ticks>=30)state(State.HUNT);}
  }
}
