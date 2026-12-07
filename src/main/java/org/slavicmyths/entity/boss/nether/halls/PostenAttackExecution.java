package org.slavicmyths.entity.boss.nether.halls;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.losthalls.HallsBolt;

/** Native mask combat, transit, poison and transient cast clock. */
final class PostenAttackExecution {
 private final PostenMob owner;
 private int cooldown=50,castAge,sequence;
 private Vec3 transit,castAim=Vec3.ZERO,poisonCenter=Vec3.ZERO;
 private long poisonUntil;
 PostenAttackExecution(PostenMob owner){this.owner=owner;}
 void tickPassive(ServerLevel s){
  if(poisonUntil>s.getGameTime()&&owner.tickCount%5==0){for(var e:s.getEntitiesOfClass(LivingEntity.class,new AABB(poisonCenter,poisonCenter).inflate(3,1.5,3),e->owner.canAttack(e)&&!owner.isAlliedTo(e)&&owner.hasLineOfSight(e)))e.addEffect(new MobEffectInstance(MobEffects.POISON,40),owner);s.sendParticles(net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR,poisonCenter.x,poisonCenter.y+.2,poisonCenter.z,5,2,.1,2,0);}
  if(cooldown>0)cooldown--;
 }
 void tick(ServerLevel s,LivingEntity target,BlockPos home){
  if(owner.cast()!=0){owner.getNavigation().stop();castAge++;int release=owner.mask()==0?24:owner.mask()==1?20:28;
   if(owner.cast()==5){if(castAge==16&&transit!=null&&safe(s,transit)){owner.setPos(transit);transit=null;}if(castAge>=32){owner.clearCast();cooldown=40;}return;}
   if(castAge==release&&owner.hasLineOfSight(target)&&owner.distanceToSqr(target)<24*24)attack(s,target);
   if(castAge>=release+20){owner.clearCast();cooldown=owner.controller()?32:40;}return;
  }
  if(cooldown==0&&owner.hasLineOfSight(target)&&owner.distanceToSqr(target)<24*24){
   if(owner.controller()&&++sequence%4==0){transit=findWall(s,home);if(transit!=null){begin(5);return;}}
   if(owner.controller())owner.rotateMask();begin(owner.mask()+1);
  }else if(owner.tickCount%10==0&&(owner.distanceToSqr(target)>18*18||!owner.hasLineOfSight(target)))owner.getNavigation().moveTo(target,.8);
 }
 void begin(int action){if(!owner.level().isClientSide&&action>=1&&action<=4)owner.playSound(switch(action){case 1->net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE;case 2->net.minecraft.sounds.SoundEvents.FIRECHARGE_USE;case 3->net.minecraft.sounds.SoundEvents.SCULK_BLOCK_SPREAD;default->net.minecraft.sounds.SoundEvents.DEEPSLATE_BREAK;},.65F,action==1?.65F:action==4?.55F:1F);if(owner.getTarget()!=null)castAim=owner.getTarget().position();owner.startCast(action);castAge=0;}
 private void attack(ServerLevel s,LivingEntity t){
  if(owner.mask()==2){poisonCenter=castAim;poisonUntil=s.getGameTime()+40;return;}
  if(owner.mask()==1){for(int i=-1;i<=1;i++){var b=HallsBolt.TYPE.get().create(s);if(b==null)continue;b.setOwner(owner);b.mode(6);b.setPos(owner.getX(),owner.getY()+2.5,owner.getZ());var d=t.getEyePosition().subtract(b.position()).normalize();b.setDeltaMovement(d.x*.45+i*.05,d.y*.45,d.z*.45-i*.05);s.addFreshEntity(b);}return;}
  for(var e:s.getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(owner.mask()==2?5:10,3,owner.mask()==2?5:10),e->e!=owner&&owner.canAttack(e)&&!owner.isAlliedTo(e)&&owner.hasLineOfSight(e))){
   if(owner.mask()==0&&e.distanceToSqr(owner)<=64){e.hurt(owner.damageSources().indirectMagic(owner,owner),5);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,0),owner);}
   if(owner.mask()==2&&e.distanceToSqr(t)<9)e.addEffect(new MobEffectInstance(MobEffects.POISON,60,0),owner);
   if(owner.mask()==3&&e.position().subtract(owner.position()).normalize().dot(owner.getLookAngle())>.8&&e.hurt(owner.damageSources().indirectMagic(owner,owner),7.8F))e.addEffect(new MobEffectInstance(MobEffects.WITHER,40,0),owner);
  }
  s.sendParticles(owner.mask()==2?net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR:net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,t.getX(),t.getY()+1,t.getZ(),12,1,.4,1,.01);
 }
 boolean safe(ServerLevel s,Vec3 at){BlockPos feet=BlockPos.containing(at);AABB box=owner.getBoundingBox().move(at.subtract(owner.position()));for(BlockPos p:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)))if(!s.hasChunkAt(p)||!s.getWorldBorder().isWithinBounds(p)||!s.getFluidState(p).isEmpty())return false;return s.getBlockState(feet.below()).isFaceSturdy(s,feet.below(),Direction.UP)&&s.noCollision(owner,box);}
 private Vec3 findWall(ServerLevel s,BlockPos home){for(Direction d:Direction.Plane.HORIZONTAL)for(int distance=20;distance<=31;distance++){BlockPos p=home.relative(d,distance);if(!s.hasChunkAt(p)||!s.hasChunkAt(p.relative(d,2)))continue;Vec3 v=Vec3.atBottomCenterOf(p);if(!s.getBlockState(p.relative(d,2).above()).isAir()&&safe(s,v)&&owner.distanceToSqr(v)>36)return v;}return null;}
}
