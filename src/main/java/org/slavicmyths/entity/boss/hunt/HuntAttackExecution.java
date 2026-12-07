package org.slavicmyths.entity.boss.hunt;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.projectile.hunt.EmberClump;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.hunt.HuntRules.Move;

/** Native Ovinnik and old Volkolak selection, strike admission and action impacts. */
final class HuntAttackExecution {
 private final HuntMob mob;
 HuntAttackExecution(HuntMob mob){this.mob=mob;}
 boolean strike(LivingEntity target,float damage,double reach,double cone,float knockback){if(!target.isAlive()||mob.distanceTo(target)>reach||!mob.getSensing().hasLineOfSight(target)||mob.attackAim().dot(target.position().subtract(mob.position()).multiply(1,0,1).normalize())<cone)return false;
  // Six-tick combo spacing needs its own follow-up hits to pass vanilla's ten-tick damage window.
  if(mob.action()==Move.COMBO&&mob.actionTick()>Move.COMBO.windup&&target.getLastHurtByMob()==mob)target.invulnerableTime=Math.min(target.invulnerableTime,10);
  boolean hit=target.hurt(mob.damageSources().mobAttack(mob),damage);if(knockback>0){Vec3 d=target.position().subtract(mob.position()).normalize();target.knockback(knockback,-d.x,-d.z);}return hit;}
 Move choose(LivingEntity t,boolean sight){double d=mob.distanceTo(t);if(!sight)return Move.IDLE;
  if(mob.oven()){if(d<=2.7&&mob.basicWait()==0)return Move.MELEE;if(d>=2&&d<=5&&mob.ready(Move.SLAM))return Move.SLAM;if(d<=6&&mob.ready(Move.ASH))return Move.ASH;if(!mob.isInWater()&&d>=7&&d<=14&&mob.ready(Move.TRAIL))return Move.TRAIL;if((d>10||mob.unreachable()>60)&&mob.ready(Move.EMBER))return Move.EMBER;}
  else{if(d<3&&mob.ready(Move.COMBO))return Move.COMBO;if(d>=5&&d<=10&&mob.ready(Move.POUNCE))return Move.POUNCE;if(d<12&&mob.ready(Move.HOWL))return Move.HOWL;Vec3 toMe=mob.position().subtract(t.position()).normalize();if(d>=3&&d<=7&&mob.ready(Move.DODGE)&&t.getLookAngle().dot(toMe)>.8&&mob.getRandom().nextInt(12)==0)return Move.DODGE;if(d<=2.4&&mob.basicWait()==0)return Move.CLAW;}return Move.IDLE;
 }
 void release(LivingEntity target){Move m=mob.action();switch(m){
  case MELEE:case CLAW:strike(target,mob.oven()?10:9,mob.oven()?2.7:2.4,-.1,0);mob.setBasicWait((mob.oven()?(mob.rage()?18:22):(mob.rage()?16:18))-m.windup-1);break;
  case SLAM:mob.huntParticles(ParticleTypes.SMOKE,18);mob.huntCue(SoundEvents.GENERIC_EXPLODE.value());for(Player p:mob.level().getEntitiesOfClass(Player.class,mob.getBoundingBox().inflate(4)))if(mob.distanceTo(p)<=4&&mob.getSensing().hasLineOfSight(p)){boolean shield=p.isBlocking()&&p.getLookAngle().dot(mob.position().subtract(p.position()).normalize())>.4;if(!shield)p.hurt(mob.damageSources().mobAttack(mob),8);else p.hurt(org.slavicmyths.combat.MythDamageSources.slam(mob),3);Vec3 d=p.position().subtract(mob.position()).normalize();p.knockback(shield?.35F:.7F,-d.x,-d.z);}break;
  case ASH:mob.huntParticles(ParticleTypes.SMOKE,18);for(Player p:mob.level().getEntitiesOfClass(Player.class,mob.getBoundingBox().inflate(6)))if(mob.distanceTo(p)<=6&&mob.getSensing().hasLineOfSight(p)&&mob.attackAim().dot(p.position().subtract(mob.position()).multiply(1,0,1).normalize())>=.819){p.hurt(org.slavicmyths.combat.MythDamageSources.unattributed("ovinnik_ash",mob),4);p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80));}break;
  case EMBER:EmberClump e=new EmberClump(ModEntities.EMBER_CLUMP.get(),mob.level());e.setOwner(mob);e.setPos(mob.getX(),mob.getEyeY()-.2,mob.getZ());Vec3 delta=target.position().add(0,1,0).subtract(e.position());e.shoot(delta.x,delta.y,delta.z,.9F,1);mob.level().addFreshEntity(e);break;
  case POUNCE:mob.setDeltaMovement(mob.attackAim().scale(.85).add(0,.42,0));mob.hasImpulse=true;break;
  case COMBO:strike(target,4,2.7,-.1,0);break;
  case HOWL:for(Player p:mob.level().getEntitiesOfClass(Player.class,mob.getBoundingBox().inflate(12)))if(mob.distanceTo(p)<=12&&mob.getSensing().hasLineOfSight(p)&&!p.isCreative()&&!p.isSpectator()){p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80));mob.markPrey(p.getUUID(),mob.level().getGameTime()+120);}break;
  default:break;
 }}
}
