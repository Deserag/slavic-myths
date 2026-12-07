package org.slavicmyths.entity.boss.marine.combat;

import java.util.Set;
import java.util.UUID;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.rules.DeepSeaSerpentRules;
import org.slavicmyths.entity.boss.marine.rules.TsarPikeRules;

/** Species-specific area execution; native entities retain hit sets, clocks and targeting policies. */
public final class MarineAreaAttacks {
    private MarineAreaAttacks() {}

    @FunctionalInterface
    public interface StormCenter {
        Vec3 apply(Vec3 origin,int age,int index);
    }

    public static void serpentVortex(Monster owner,int phaseTicks,Supplier<Vec3> center,Predicate<LivingEntity> prey,Set<UUID> vortexHit,IntConsumer bubbles) {
        int elapsed=48-phaseTicks;
        if(elapsed==1)bubbles.accept(15);
        if(elapsed==20)bubbles.accept(30);
        // A rotating ring of bubble trails distinguishes the vortex from a plain splash.
        if(elapsed%3==0 && owner.level() instanceof ServerLevel server){
            for(int i=0;i<10;i++){
                double angle=elapsed*.27+i*Math.PI*2/10.0;
                double radius=3.0+Math.min(6.0,elapsed*.16);
                Vec3 point=center.get().add(Math.cos(angle)*radius,.3*Math.sin(angle*2),
                    Math.sin(angle)*radius);
                server.sendParticles(ParticleTypes.BUBBLE,point.x,point.y,point.z,
                    2,.12,.12,.12,.025);
            }
        }
        if(elapsed>=20 && elapsed<34){
            for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
                owner.getBoundingBox().inflate(12),prey)){
                Vec3 to=center.get().subtract(e.getEyePosition());
                if(to.lengthSqr()>144 || !owner.hasLineOfSight(e))continue;
                if(e.isInWaterOrBubble() && to.lengthSqr()>.3){
                    Vec3 drift=to.normalize().scale(.055);
                    e.push(drift.x,Math.max(-.05,Math.min(.05,drift.y)),drift.z);
                    e.hurtMarked=true;
                }
            }
        }
        if(elapsed>=34 && elapsed<39){
            for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
                owner.getBoundingBox().inflate(10),prey)){
                Vec3 away=e.position().subtract(owner.position());
                if(away.lengthSqr()>121 || !owner.hasLineOfSight(e)
                    || !vortexHit.add(e.getUUID()))continue;
                e.hurt(owner.damageSources().mobAttack(owner),DeepSeaSerpentRules.VORTEX_DAMAGE);
                if(away.lengthSqr()>.1){
                    Vec3 push=away.normalize().scale(1.0);
                    e.push(push.x,.32,push.z);e.hurtMarked=true;
                }
            }
            if(elapsed==34)bubbles.accept(45);
        }
    }

    public static void oceanArc(Monster owner,double distance,double width,float damage,boolean rear,Supplier<Vec3> forward,Supplier<Vec3> headPosition,Predicate<LivingEntity> attackable,Set<UUID> hit) {
        Vec3 center=rear?owner.position().subtract(forward.get().scale(5)):headPosition.get();
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
            new AABB(center,center).inflate(distance,3,distance),attackable)){
            if(!hit.add(e.getUUID()))continue;
            Vec3 offset=e.position().subtract(center);
            if(offset.lengthSqr()>distance*distance+9 || Math.abs(offset.y)>4){
                hit.remove(e.getUUID());continue;
            }
            Vec3 d=offset.multiply(1,0,1);
            if(d.lengthSqr()>.1 && forward.get().dot(d.normalize())*(rear?-1:1)<width){
                hit.remove(e.getUUID());continue;
            }
            e.hurt(owner.damageSources().mobAttack(owner),damage);
            Vec3 impulse=d.lengthSqr()>.1?d.normalize().scale(rear?1.7:.9):forward.get();
            e.push(impulse.x,.35,impulse.z);
        }
    }

    public static void oceanStorm(Monster owner,Predicate<LivingEntity> attackable,StormCenter stormCenter) {
        if(!(owner.level() instanceof ServerLevel server))return;
        Vec3[] centers=new Vec3[5];
        for(int i=0;i<centers.length;i++){
            Vec3 center=stormCenter.apply(owner.position(),owner.tickCount,i);
            centers[i]=center;
            server.sendParticles(ParticleTypes.SPLASH,center.x,center.y+2,center.z,
                30,2.4,3,2.4,.18);
            server.sendParticles(ParticleTypes.CLOUD,center.x,center.y+4,center.z,
                18,1.4,2,1.4,.06);
        }
        // Only the five visible funnels can damage or pull a victim.
        // Previously every entity in a 15-block sphere was hit, including
        // players standing safely between the telegraphed storm funnels.
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(15,8,15),attackable)){
            for(Vec3 center:centers){
                Vec3 from=e.position().subtract(center);
                Vec3 horizontal=from.multiply(1,0,1);
                double radius=horizontal.length();
                if(radius>4.5 || Math.abs(from.y)>5)continue;
                double strength=.12+.16*(1-radius/4.5);
                Vec3 inward=radius>.01?horizontal.scale(-strength/radius):Vec3.ZERO;
                Vec3 orbit=radius>.01?new Vec3(-horizontal.z,0,horizontal.x)
                    .scale(.16/radius):Vec3.ZERO;
                e.setDeltaMovement(e.getDeltaMovement().add(
                    inward.x+orbit.x,.10,inward.z+orbit.z));
                e.hurtMarked=true;
                if(owner.tickCount%20==0)e.hurt(owner.damageSources().mobAttack(owner),8);
                break;
            }
        }
    }

    public static void pikeSweep(Monster owner,IntSupplier phaseTicks,Supplier<Vec3> forward,Predicate<LivingEntity> prey,Set<UUID> swept,IntConsumer splash) {
        if(phaseTicks.getAsInt()>11)return;
        Vec3 behind=owner.position().subtract(forward.get().scale(2.6));
        AABB area=new AABB(behind,behind).inflate(3.3,1.6,3.3);
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,area,prey)){
            if(swept.contains(e.getUUID()) || !owner.hasLineOfSight(e))continue;
            if(e.position().subtract(owner.position()).dot(forward.get())>1.0)continue;
            swept.add(e.getUUID());
            e.hurt(owner.damageSources().mobAttack(owner),TsarPikeRules.TAIL_DAMAGE);
            Vec3 away=e.position().subtract(owner.position()).multiply(1,0,1);
            if(away.lengthSqr()>.01){
                Vec3 push=away.normalize().scale(1.25);
                e.push(push.x,.25,push.z);e.hurtMarked=true;
            }
        }
        if(phaseTicks.getAsInt()==11)splash.accept(24);
    }

    @FunctionalInterface
    public interface WaveBand {
        boolean test(double radius,double vertical);
    }

    public static void stratimHitArea(Monster owner,double radius,float damage,double push,int limit,Predicate<LivingEntity> prey,Set<UUID> damaged) {
        if(!(owner.level() instanceof ServerLevel))return;
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(radius),prey)){
            if(damaged.size()>=limit)break;
            if(owner.distanceToSqr(e)>radius*radius || !owner.hasLineOfSight(e)||!damaged.add(e.getUUID()))continue;
            if(e.hurt(owner.damageSources().mobAttack(owner),damage)){
                Vec3 v=e.position().subtract(owner.position());
                if(v.lengthSqr()>.01){v=v.normalize().scale(push);e.push(v.x,Math.max(.12,v.y*.4),v.z);e.hurtMarked=true;}
            }
        }
    }

    public static void stratimStormParticles(Monster owner,IntSupplier actionTicks) {
        if(owner.level() instanceof ServerLevel s){
            for(int i=0;i<9;i++){
                double a=owner.tickCount*.19+i*Math.PI*2/9;
                double r=3+actionTicks.getAsInt()*.12;
                s.sendParticles(ParticleTypes.CLOUD,owner.getX()+Math.cos(a)*r,
                    owner.getY()+Math.sin(a*2)*1.2,owner.getZ()+Math.sin(a)*r,2,.3,.2,.3,.04);
            }
        }
    }

    public static void zhelvaImpact(Monster owner,Vec3 center,double horizontal,double height,float damage,double directionalDot,int direction,Supplier<Vec3> forward,Supplier<Vec3> side,Predicate<LivingEntity> valid,Set<UUID> damagedThisAction) {
        Vec3 facing = forward.get();
        for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class,
            new AABB(center, center).inflate(horizontal, height, horizontal), valid)) {
            Vec3 delta = victim.position().add(0, victim.getBbHeight() * .45, 0).subtract(center);
            Vec3 flat = delta.multiply(1, 0, 1);
            if (Math.abs(delta.y) > height || flat.lengthSqr() > horizontal * horizontal) continue;
            if (flat.lengthSqr() > .1) {
                double facingValue = direction == 1 ? facing.dot(flat.normalize())
                    : direction == -1 ? -facing.dot(flat.normalize())
                    : side.get().dot(flat.normalize());
                if (direction == 2) facingValue = -facingValue;
                if (facingValue < directionalDot) continue;
            }
            if (!damagedThisAction.add(victim.getUUID())) continue;
            if (victim.hurt(owner.damageSources().mobAttack(owner), damage)) {
                Vec3 knockback = flat.lengthSqr() < .01 ? facing : flat.normalize();
                victim.push(knockback.x * .75, .24, knockback.z * .75);
            }
        }
    }

    public static void zhelvaWaveImpact(Monster owner,Predicate<LivingEntity> valid,Set<UUID> damagedThisAction,WaveBand insideWaveBand) {
        Vec3 center = owner.position().add(0, 1, 0);
        for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class,
            new AABB(center, center).inflate(9.4, 3.1, 9.4), valid)) {
            Vec3 delta = victim.position().add(0, victim.getBbHeight() * .45, 0).subtract(center);
            if (!insideWaveBand.test(delta.horizontalDistance(), delta.y)) continue;
            if (!damagedThisAction.add(victim.getUUID())) continue;
            if (victim.hurt(owner.damageSources().mobAttack(owner), 11F)) {
                Vec3 outward = delta.multiply(1, 0, 1).normalize();
                victim.push(outward.x * 1.0, .3, outward.z * 1.0);
            }
        }
    }
}
