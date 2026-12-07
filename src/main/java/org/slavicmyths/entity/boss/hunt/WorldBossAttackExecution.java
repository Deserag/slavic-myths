package org.slavicmyths.entity.boss.hunt;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.hunt.*;
import org.slavicmyths.entity.projectile.hunt.BossStone;
import org.slavicmyths.registry.ModEntities;

/** Native legacy world boss impact and Likho gaze policy; native scheduler retains heading and hit journals. */
final class WorldBossAttackExecution {
 private final WorldBoss boss;
 WorldBossAttackExecution(WorldBoss boss){this.boss=boss;}
 boolean strike(LivingEntity p,float damage,double radius,double cone,float kb){
  String rejected=boss.kind()==BossKind.LIKHO&&!LikhoTargets.allowed(boss,p)?"protected_or_not_enemy":!p.isAlive()?"dead":p instanceof Player&&(((Player)p).isCreative()||p.isSpectator())?"protected_player":boss.distanceTo(p)>radius?"range":!boss.getSensing().hasLineOfSight(p)?"LOS":boss.attackHeading().dot(p.position().subtract(boss.position()).multiply(1,0,1).normalize())<cone?"cone":null;
  if(rejected!=null){LikhoCombatTrace.event(boss,"strike.reject reason="+rejected+" victim="+p.getUUID());return false;}
  boolean shield=p.isBlocking()&&p.getLookAngle().dot(boss.position().subtract(p.position()).normalize())>.35;
  boolean hit=p.hurt(boss.damageSources().mobAttack(boss),damage);LikhoCombatTrace.event(boss,"damage victim="+p.getUUID()+" amount="+damage+" accepted="+hit);
  Vec3 d=p.position().subtract(boss.position()).multiply(1,0,1).normalize();if(kb>0)p.knockback(shield?kb*.35F:kb,-d.x,-d.z);return hit;
 }

 void area(float damage,double r,double cone,float kb){for(LivingEntity p:boss.victims(r))strike(p,damage,r,cone,kb);}
 void fate(LivingEntity p){p.addEffect(new MobEffectInstance(BossEffects.ILL_FATE,160));}
 void gaze(Player p){
  CompoundTag tags=p.getPersistentData();
  long now=boss.level().getGameTime();
  if(!LikhoGazeRules.visualReady(now,tags.getLong(LikhoGazeRules.VISUAL_READY_TAG)))return;
  tags.putLong(LikhoGazeRules.VISUAL_READY_TAG,now+LikhoGazeRules.VISUAL_COOLDOWN_TICKS);
  fate(p);
  p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,LikhoGazeRules.WEAKNESS_TICKS,0));
  p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,LikhoGazeRules.BLINDNESS_TICKS,0));
  p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,LikhoGazeRules.NAUSEA_TICKS,0));
  LikhoCombatTrace.event(boss,"passive.gaze target="+p.getUUID());
 }
 void release(LivingEntity t){LikhoCombatTrace.event(boss,"release focus="+(t==null?"none":t.getUUID()));switch(boss.move()){
  case SWEEP:area(10,4,Math.cos(Math.toRadians(55)),.55F);break;
  case PUNCH:strike(t,12,2.8,.5,.8F);break;
  case GRAB:if(strike(t,4,3.5,Math.cos(Math.toRadians(30)),0)){boss.startHold(t);}break;
  case GAZE:for(Player p:boss.players(10))if(LikhoTargets.allowed(boss,p)&&LikhoGazeRules.eligible(boss.distanceTo(p),boss.getSensing().hasLineOfSight(p))&&boss.attackHeading().dot(p.position().subtract(boss.position()).multiply(1,0,1).normalize())>=Math.cos(Math.toRadians(25))){p.hurt(boss.damageSources().mobAttack(boss),2);gaze(p);}break;
  case GROUND:for(Vec3 z:boss.attackZones())if(boss.clearLine(boss.getEyePosition(1),z.add(0,.3,0)))for(LivingEntity p:boss.victims(14))if(p.position().distanceToSqr(z)<=1.75*1.75&&boss.clearLine(z.add(0,.3,0),p.position().add(0,.3,0))&&boss.attackHits().add(p.getUUID())){boolean hit=p.hurt(boss.damageSources().mobAttack(boss),6);LikhoCombatTrace.event(boss,"ground victim="+p.getUUID()+" accepted="+hit);Vec3 d=p.position().subtract(z).normalize();p.knockback(.6F,-d.x,-d.z);p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50));}break;
  case LEAP:boss.setDeltaMovement(boss.attackHeading().scale(Math.min(.95,boss.distanceTo(t)/14)).add(0,.55,0));boss.hasImpulse=true;break;
  case SLAM:area(11,4.5,Math.cos(Math.toRadians(50)),1);dust();break;
  case STONE:BossStone stone=new BossStone(ModEntities.TUGARIN_STONE.get(),boss.level());stone.setOwner(boss);stone.setPos(boss.getX(),boss.getEyeY()-.2,boss.getZ());Vec3 d=t.getEyePosition(1).subtract(stone.position());stone.shoot(d.x,d.y+d.length()*.10,d.z,1.1F,.5F);boss.level().addFreshEntity(stone);break;
  default:break;
 }}
 void dust(){((ServerLevel)boss.level()).sendParticles(ParticleTypes.CLOUD,boss.getX(),boss.getY()+.15,boss.getZ(),18,1,.1,1,.035);boss.playSound(SoundEvents.IRON_GOLEM_STEP,.8F,.5F);}
}
