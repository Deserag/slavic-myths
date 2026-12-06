package org.slavicmyths.entity.boss.sisters.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.LomeyaBoss;
import org.slavicmyths.sisters.FractureHooks;
import static org.slavicmyths.entity.boss.sisters.LomeyaBoss.*;

/** Owns per-action fracture deduplication and all native heavy attack effects. */
public final class LomeyaCombat {
    private final Set<UUID> fracturedThisAction=new HashSet<>();
    public void clear(){fracturedThisAction.clear();}
    public static int duration(int action){
        return switch(action) {case COMBO -> 46;case GRAB -> 38;case SLAM -> 46;case GIANT_WINDUP -> 40;case GIANT_STRIKE -> 58;default -> 0;};
    }
    public void damage(LomeyaBoss boss,LivingEntity p,float amount,boolean fracture,Predicate<LivingEntity> canHit){
        if (!canHit.test(p) || !boss.getSensing().hasLineOfSight(p) || !p.hurt(boss.damageSources().mobAttack(boss),amount)) return;
        if (fracture && p instanceof Player player && fracturedThisAction.add(p.getUUID())) FractureHooks.apply(player);
    }
    public static boolean forward(LomeyaBoss boss,LivingEntity p,double reach){
        Vec3 delta=p.position().subtract(boss.position()).multiply(1,0,1);
        Vec3 facing=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        return delta.lengthSqr()<=reach*reach && delta.lengthSqr()>.0001 && delta.normalize().dot(facing)>.22;
    }
    public void sweep(LomeyaBoss boss,ServerLevel world,float amount,double radius,Predicate<LivingEntity> canHit){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(radius,2.5,radius),canHit::test))
            if (forward(boss,p,radius)) damage(boss,p,amount,true,canHit);
    }
    public void area(LomeyaBoss boss,ServerLevel world,float amount,double radius,Predicate<LivingEntity> canHit,Supplier<Vec3> lockedPosition){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(radius+3,3,radius+3),canHit::test))
            if (Math.abs(p.getY()-lockedPosition.get().y)<2.5&&p.position().multiply(1,0,1).distanceToSqr(lockedPosition.get().multiply(1,0,1))<=radius*radius)
                damage(boss,p,amount,true,canHit);
    }
    public void execute(LomeyaBoss boss,ServerLevel world,LivingEntity target,int frame,int action,Predicate<LivingEntity> canHit,Supplier<Vec3> lockedPosition){
        if (frame%5==0 && frame<duration(action)-8) {
            world.sendParticles(ParticleTypes.CRIT,boss.getX(),boss.getY()+2.6,boss.getZ(),4,.45,.25,.45,.02);
            if (action==SLAM || action==GIANT_STRIKE)
                for(int i=0;i<20;i++){double a=i*Math.PI/10,r=action==GIANT_STRIKE?5:3.5;world.sendParticles(ParticleTypes.CLOUD,lockedPosition.get().x+Math.cos(a)*r,lockedPosition.get().y+.15,lockedPosition.get().z+Math.sin(a)*r,1,0,.02,0,0);}
        }
        switch(action) {
            case COMBO -> {
                // Four timed hits, but only one Fracture increase per combo.
                if(frame==12 || frame==21 || frame==29 || frame==37) sweep(boss,world,13F,3.8,canHit);
            }
            case GRAB -> {
                if(frame==22 && canHit.test(target) && Math.abs(target.getY()-boss.getY())<2.5 && boss.getSensing().hasLineOfSight(target) && forward(boss,target,3.6)) {
                    Vec3 pull=boss.position().subtract(target.position()).multiply(1,0,1).normalize().scale(.65);
                    if(!target.isBlocking()&&org.slavicmyths.combat.CombatTargeting.canControl(boss,target))target.push(pull.x,.18,pull.z);
                    damage(boss,target,18.2F,true,canHit);
                }
            }
            case SLAM -> { if(frame==27) area(boss,world,18.2F,3.5,canHit,lockedPosition); }
            case GIANT_STRIKE -> { if(frame==36) { area(boss,world,30F,5,canHit,lockedPosition); world.sendParticles(ParticleTypes.POOF,lockedPosition.get().x,lockedPosition.get().y+.2,lockedPosition.get().z,30,2,.2,2,.15); } }
            default -> {}
        }
    }
}
