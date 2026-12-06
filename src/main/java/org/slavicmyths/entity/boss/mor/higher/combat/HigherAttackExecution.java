package org.slavicmyths.entity.boss.mor.higher.combat;

import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.higher.HigherMor;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;
import org.slavicmyths.entity.projectile.hunt.EmberClump;
import org.slavicmyths.mor.MorContent;
import org.slavicmyths.mor.MorZone;
import org.slavicmyths.registry.ModEntities;

/** Native higher-form release effects. Read heading live across native hurt callbacks. */
public final class HigherAttackExecution {
 private HigherAttackExecution(){}
 public static void release(LandSpiritEntity mob,LivingEntity target,int skill,int t,Supplier<Vec3> heading){
   if(HigherCombatRules.phaseCloudRelease(skill,t)){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.release phase_cloud");zone(mob,true);}
   if(HigherCombatRules.cloudRelease(skill,t)){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.release cloud");zone(mob,true);}
   if(HigherCombatRules.beamRelease(skill,t)){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.release beam");mob.playSound(SoundEvents.EVOKER_CAST_SPELL,.65F,.6F);beam(mob,heading);}
   if(HigherCombatRules.emberRelease(skill,t)&&HigherMor.enemy(mob,target)){EmberClump ember=new EmberClump(ModEntities.EMBER_CLUMP.get(),mob.level());ember.setOwner(mob);ember.setPos(mob.getEyePosition());Vec3 v=target.getBoundingBox().getCenter().subtract(ember.position());ember.shoot(v.x,v.y,v.z,.85F,0);mob.level().addFreshEntity(ember);mob.playSound(SoundEvents.BLAZE_SHOOT,.5F,.65F);}
   if(HigherCombatRules.sweepRelease(skill,t)){org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.release sweep");mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.7F,.65F);for(LivingEntity e:mob.level().getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(4),e->HigherMor.enemy(mob,e)))if(mob.distanceToSqr(e)<=16&&mob.getSensing().hasLineOfSight(e)&&heading.get().multiply(1,0,1).normalize().dot(e.position().subtract(mob.position()).multiply(1,0,1).normalize())>.25){boolean hit=e.hurt(mob.damageSources().mobAttack(mob),mob.mor.kind()==5?14:12);org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.sweep victim="+e.getUUID()+" accepted="+hit);}}
 }
 private static void beam(LandSpiritEntity mob,Supplier<Vec3> heading){ServerLevel w=(ServerLevel)mob.level();Vec3 eye=mob.getEyePosition();double length=18;for(double d=.5;d<=18;d+=.5){Vec3 p=eye.add(heading.get().scale(d));if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(p))){length=d-.5;break;}if(!w.getBlockState(net.minecraft.core.BlockPos.containing(p)).getCollisionShape(w,net.minecraft.core.BlockPos.containing(p)).isEmpty()){length=d;break;}w.sendParticles(MorContent.SPARK.get(),p.x,p.y,p.z,2,.06,.06,.06,0);}final double end=length;for(LivingEntity e:w.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(18),e->HigherMor.enemy(mob,e))){Vec3 delta=e.getBoundingBox().getCenter().subtract(eye);double along=delta.dot(heading.get());if(along>=0&&along<=end&&delta.subtract(heading.get().scale(along)).lengthSqr()<=.7&&mob.getSensing().hasLineOfSight(e)){boolean hit=e.hurt(mob.damageSources().mobAttack(mob),12);org.slavicmyths.hunt.LikhoCombatTrace.event(mob,"higher.beam victim="+e.getUUID()+" accepted="+hit);}}}
 public static void zone(LandSpiritEntity mob,boolean cloud){ServerLevel w=(ServerLevel)mob.level();if(w.getEntitiesOfClass(MorZone.class,mob.getBoundingBox().inflate(32),e->mob.getUUID().equals(e.owner())).size()>=HigherCombatRules.MAX_ZONES)return;MorZone z=new MorZone(MorContent.ZONE.get(),w);z.configure(mob,cloud);z.setPos(mob.position());w.addFreshEntity(z);if(cloud)mob.playSound(SoundEvents.FIRE_EXTINGUISH,.6F,.6F);}
}
