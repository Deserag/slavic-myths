package org.slavicmyths.entity.boss.underground.combat;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.industry.ChudPerson;
import org.slavicmyths.entity.boss.underground.EncounterMob;

/** Shared encounter damage queries and visual geometry, without changing native action clocks. */
public final class UndergroundCombat {
 private UndergroundCombat(){}
 public static void melee(EncounterMob mob,Predicate<LivingEntity> valid,float damage,double reach){var t=mob.getTarget();if(valid.test(t)&&mob.distanceToSqr(t)<=reach*reach&&mob.hasLineOfSight(t)&&Math.abs(t.getY()-mob.getY())<1.8)t.hurt(mob.damageSources().mobAttack(mob),damage);}
 public static List<LivingEntity> victims(EncounterMob mob,Predicate<LivingEntity> valid,Vec3 center,double radius){return mob.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius,1.4,radius),t->valid.test(t)&&(t instanceof Player||t instanceof ChudPerson)&&t.distanceToSqr(center)<=radius*radius&&Math.abs(t.getY()-center.y)<1.4&&mob.hasLineOfSight(t)&&!mob.isAlliedTo(t));}
 public static void ring(EncounterMob mob,double radius,int count){if(mob.level() instanceof ServerLevel w)for(int i=0;i<count;i++){double a=i*Math.PI*2/count;w.sendParticles(ParticleTypes.POOF,mob.getX()+Math.cos(a)*radius,mob.getY()+.12,mob.getZ()+Math.sin(a)*radius,1,0,0,0,.01);}}
 public static void dust(EncounterMob mob,Vec3 p,int n){if(mob.level() instanceof ServerLevel w)w.sendParticles(ParticleTypes.POOF,p.x,p.y+.12,p.z,n,.5,.05,.5,.02);}
}
