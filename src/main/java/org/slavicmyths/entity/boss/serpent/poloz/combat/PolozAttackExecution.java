package org.slavicmyths.entity.boss.serpent.poloz.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules;
import org.slavicmyths.poloz.PolozContent;

/** Attack effects only; the boss owns the synchronized action clock and completion. */
public final class PolozAttackExecution {
 private PolozAttackExecution(){}
 @FunctionalInterface public interface Particles {void emit(ServerLevel w,ParticleOptions particle,Vec3 at,int count,double spread);}
 @FunctionalInterface public interface RingParticles {void emit(ServerLevel w,Vec3 at,ParticleOptions particle,double radius);}
 public static void strike(GreatPoloz boss,Set<UUID> attackHits,AABB box,float damage,double push,boolean up){for(var e:boss.level().getEntitiesOfClass(LivingEntity.class,box,l->boss.validVictim(l)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,l,org.slavicmyths.combat.CombatTargeting.Context.AREA)))if(attackHits.add(e.getUUID())){if(e.hurt(boss.damageSources().mobAttack(boss),damage)){Vec3 dir=e.position().subtract(boss.position()).multiply(1,0,1).normalize().scale(push*.2);e.push(dir.x,up?.9:.2,dir.z);}}}
 public static void tailSweep(GreatPoloz boss,Set<UUID> attackHits,ServerLevel w){Vec3 center=boss.parts[23].position(),forward=boss.parts[22].position().subtract(center).multiply(1,0,1).normalize();for(var victim:w.getEntitiesOfClass(LivingEntity.class,boss.parts[23].getBoundingBox().inflate(9,2,9),v->boss.validVictim(v)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,v,org.slavicmyths.combat.CombatTargeting.Context.AREA))){Vec3 relative=victim.position().subtract(center).multiply(1,0,1);if(relative.lengthSqr()<=81&&(relative.lengthSqr()<.01||relative.normalize().dot(forward)>=Math.cos(Math.toRadians(70)))&&attackHits.add(victim.getUUID())){victim.hurt(boss.damageSources().mobAttack(boss),PolozRules.damage(4));Vec3 push=relative.normalize().scale(.8);victim.push(push.x,.2,push.z);}}Vec3 wave=boss.parts[19].position();for(var victim:w.getEntitiesOfClass(LivingEntity.class,boss.parts[19].getBoundingBox().inflate(6,1,6),v->boss.validVictim(v)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,v,org.slavicmyths.combat.CombatTargeting.Context.AREA)))if(victim.position().multiply(1,0,1).distanceToSqr(wave.multiply(1,0,1))<=36&&attackHits.add(victim.getUUID()))victim.hurt(boss.damageSources().mobAttack(boss),PolozRules.damage(4)/2);}
 public static boolean rainDamage(GreatPoloz boss,LivingEntity target,float amount,UUID volley){if(!boss.validVictim(target)||volley==null)return false;var n=target.getPersistentData();long now=boss.level().getGameTime();if(!n.hasUUID("PolozRainOwner")||!volley.equals(n.getUUID("PolozRainOwner"))||now>n.getLong("PolozRainUntil")){n.putUUID("PolozRainOwner",volley);n.putLong("PolozRainUntil",now+100);n.putFloat("PolozRainDamage",0);}float allowed=Math.max(0,Math.min(amount,PolozRules.damage(3)-n.getFloat("PolozRainDamage")));if(allowed<=0)return false;n.putFloat("PolozRainDamage",n.getFloat("PolozRainDamage")+allowed);return target.hurt(boss.damageSources().mobAttack(boss),allowed);}
 public static void execute(GreatPoloz boss,ServerLevel w,int skill,IntSupplier age,Supplier<Vec3> aim,Supplier<Vec3> mark,Set<UUID> attackHits,RandomSource random,Particles fx,RingParticles ringFx,Runnable summon){
  if(skill==1&&age.getAsInt()>=30&&age.getAsInt()<60){if(age.getAsInt()%6==0)fx.emit(w,net.minecraft.core.particles.ParticleTypes.CRIT,boss.position().add(0,1,0),8,1.5);strike(boss,attackHits,boss.getBoundingBox().inflate(1),PolozRules.damage(1),2.5,false);}
  if(skill==2&&age.getAsInt()>=76&&age.getAsInt()<100&&age.getAsInt()%4==0){for(int i=0;i<20;i++){double a=i*Math.PI/10;w.sendParticles(org.slavicmyths.mor.MorContent.SPARK.get(),boss.getX()+Math.cos(a)*4,w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(int)boss.getX(),(int)boss.getZ())+.1,boss.getZ()+Math.sin(a)*4,1,0,0,0,0);}}if(skill==2&&age.getAsInt()==100){boss.setPos(boss.getX(),w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(int)boss.getX(),(int)boss.getZ()),boss.getZ());boss.playSound(PolozContent.sound("poloz_emerge"),3,1);fx.emit(w,net.minecraft.core.particles.ParticleTypes.CLOUD,boss.position().add(0,.7,0),20,3);fx.emit(w,net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,boss.position().add(0,1,0),12,2);strike(boss,attackHits,boss.getBoundingBox().inflate(4),PolozRules.damage(2),2.5,true);}
  if(skill==3&&age.getAsInt()>=40&&age.getAsInt()<80&&(age.getAsInt()-40)%5==0){var glob=PolozContent.GLOB.get().create(w);if(glob!=null){glob.configure(boss,aim.get().yRot((random.nextFloat()-.5f)*.96f).scale(.6+random.nextFloat()*.3).add(0,.45,0));if(w.addFreshEntity(glob))fx.emit(w,net.minecraft.core.particles.ParticleTypes.SOUL,glob.position(),5,.65);}}
  if(skill==4&&age.getAsInt()==24){tailSweep(boss,attackHits,w);fx.emit(w,net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,boss.parts[23].position().add(0,.7,0),12,2.5);fx.emit(w,net.minecraft.core.particles.ParticleTypes.CLOUD,boss.parts[19].position().add(0,.3,0),8,2);}
  if(skill==5&&age.getAsInt()>=80&&age.getAsInt()<140&&age.getAsInt()%20==0){ringFx.emit(w,mark.get(),net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH,7);attackHits.clear();for(var victim:w.getEntitiesOfClass(LivingEntity.class,new AABB(mark.get().add(-7,-1,-7),mark.get().add(7,4,7)),v->boss.validVictim(v)&&org.slavicmyths.combat.CombatTargeting.canAttack(boss,v,org.slavicmyths.combat.CombatTargeting.Context.AREA)&&v.position().multiply(1,0,1).distanceToSqr(mark.get().multiply(1,0,1))<=49))if(!(victim instanceof Player p)||!p.isCreative()&&!p.isSpectator()){victim.hurt(boss.damageSources().mobAttack(boss),PolozRules.damage(5)/3);Vec3 push=mark.get().subtract(victim.position()).multiply(1,0,1).normalize().scale(.15);victim.push(push.x,.1,push.z);}}
  if(skill==6&&age.getAsInt()==24)summon.run();
 }
}
