package org.slavicmyths.entity.boss.sisters.combat;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.sisters.*;
import org.slavicmyths.entity.boss.sisters.encounter.SisterSummons;
import org.slavicmyths.sisters.SistersContent;
import static org.slavicmyths.entity.boss.sisters.SisterBoss.*;

/** Ten native paired attack branches and authored lantern/sight geometry. */
public final class SisterPairCombat {
    private SisterPairCombat(){}
    public static Vec3 lanternOrigin(SisterBoss boss){
        Vec3 right=Vec3.directionFromRotation(0,boss.getYRot()+90).multiply(1,0,1).normalize();
        Vec3 front=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        return boss.position().add(right.scale(.75)).add(front.scale(.35)).add(0,1.35,0);
    }
    public static boolean clearSight(SisterBoss boss,LivingEntity target){return boss.getSensing().hasLineOfSight(target) && boss.level().clip(new ClipContext(boss.getEyePosition(),target.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getType()==HitResult.Type.MISS;}
    public static void spectralEvasion(SisterBoss boss,ServerLevel world,LivingEntity target,SisterBoss ally){
        if(ally==null)return;
        Vec3 axis=boss.position().subtract(target.position()).multiply(1,0,1).normalize();
        Vec3 candidate=ally.position().add(axis.scale(5)).add(0,1.5,0);
        if(!world.hasChunkAt(BlockPos.containing(candidate)))return;
        if(!world.noCollision(boss,boss.getBoundingBox().move(candidate.subtract(boss.position()))))return;
        if(world.clip(new ClipContext(boss.position().add(0,1,0),candidate.add(0,1,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getType()!=HitResult.Type.MISS)return;
        world.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,boss.getX(),boss.getY()+1,boss.getZ(),36,.6,1,.6,.09);
        boss.teleportTo(candidate.x,candidate.y,candidate.z);
        world.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,boss.getX(),boss.getY()+1,boss.getZ(),36,.6,1,.6,.09);
    }
    public static void evadeMovement(SisterBoss boss,ServerLevel world,LivingEntity target,SisterBoss ally){
        if(ally==null)return;
        Vec3 direction=boss.position().subtract(target.position()).multiply(1,0,1).normalize();
        Vec3 offset=boss.position().add(direction.scale(.18));
        if(world.hasChunkAt(BlockPos.containing(offset)) && world.noCollision(boss,boss.getBoundingBox().move(offset.subtract(boss.position())))) boss.setDeltaMovement(direction.scale(.18).add(0,.02,0));
    }
    public static void resolve(SisterBoss boss,ServerLevel world,LivingEntity target,SisterBoss ally,Predicate<LivingEntity> valid,Supplier<Vec3> lockedTarget) {
        float power=boss.enraged()?1.22F:1F;
        switch (boss.action()) {
            case HEAVY -> {
                Vec3 front=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
                for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(5.0,2.5,5.0),valid::test)) {
                    Vec3 delta=p.position().subtract(boss.position()).multiply(1,0,1);
                    if(delta.lengthSqr()>24 || delta.lengthSqr()<.1 || front.dot(delta.normalize())<-.1 || !clearSight(boss,p)) continue;
                    if(p.hurt(boss.damageSources().mobAttack(boss),19*power)) p.push(delta.normalize().x*.65,.25,delta.normalize().z*.65);
                }
            }
            case SLAM -> {
                world.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,boss.getX(),boss.getY()+.2,boss.getZ(),38,3,.25,3,.14);
                for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(5,1.5,5),valid::test)) {
                    if(Math.abs(p.getY()-boss.getY())>2.1 || !clearSight(boss,p))continue;
                    if(p.hurt(boss.damageSources().mobAttack(boss),12*power)) p.push((p.getX()-boss.getX())*.14,.32,(p.getZ()-boss.getZ())*.14);
                }
            }
            case WALL -> SisterSummons.createWall(boss,world,target);
            case PULL -> {
                if(boss.distanceToSqr(target)>100 || !clearSight(boss,target) || target.isBlocking())break;
                Vec3 towards=boss.position().subtract(target.position()).multiply(1,0,1).normalize().scale(.85);
                target.setDeltaMovement(target.getDeltaMovement().add(towards.x,.14,towards.z));
                target.hurtMarked=true;
            }
            case SPIKES -> {
                world.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,lockedTarget.get().x,lockedTarget.get().y+.2,lockedTarget.get().z,25,1,.65,1,.05);
                for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,new AABB(lockedTarget.get(),lockedTarget.get()).inflate(1.5,2,1.5),valid::test)) if(clearSight(boss,p))p.hurt(boss.damageSources().mobAttack(boss),8*power);
            }
            case FEVER -> {
                SisterBolt bolt=SistersContent.BOLT.get().create(world);
                if (bolt==null)break;
                Vec3 start=lanternOrigin(boss);
                Vec3 end=target.getEyePosition().subtract(start).normalize();
                bolt.setPos(start.x,start.y,start.z);
                bolt.configure(boss,7*power);
                bolt.shoot(end.x,end.y,end.z,1.1F,.5F);
                world.addFreshEntity(bolt);
            }
            case FLASH -> {
                world.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,boss.getX(),boss.getY()+2.0,boss.getZ(),48,2.2,1.5,2.2,.1);
                for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(4,2,4),valid::test)) {
                    if(!clearSight(boss,p))continue;
                    if(p.hurt(boss.damageSources().mobAttack(boss),6*power))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,38,0));
                }
            }
            case SPIRITS -> SisterSummons.summonSpirits(boss,world,target);
            case ZONE -> {
                SistersZone zone=SistersContent.ZONE.get().create(world);
                if(zone!=null){zone.setPos(lockedTarget.get().x,lockedTarget.get().y+.05,lockedTarget.get().z);zone.bind(boss);world.addFreshEntity(zone);}
            }
            case EVADE -> spectralEvasion(boss,world,target,ally);
            default -> { }
        }
    }
}
