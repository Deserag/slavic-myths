package org.slavicmyths.entity.boss.sisters.combat;

import java.util.function.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.ViyBoss;
import org.slavicmyths.entity.boss.sisters.encounter.ViyServantEncounter;
import static org.slavicmyths.entity.boss.sisters.ViyBoss.*;

/** Native attack effects and geometry; clock and synchronized transitions remain root-owned. */
public final class ViyAttackExecution {
    private ViyAttackExecution(){}
    public static boolean facing(ViyBoss boss,LivingEntity p,double reach){
        Vec3 d=p.position().subtract(boss.position()).multiply(1,0,1);
        Vec3 f=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        return d.lengthSqr()<=reach*reach&&d.lengthSqr()>.001&&d.normalize().dot(f)>.1;
    }
    public static void sweep(ViyBoss boss,ServerLevel world,float amount,double radius,Predicate<LivingEntity> valid){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(radius,2.8,radius),valid::test))
            if(Math.abs(p.getY()-boss.getY())<3&&facing(boss,p,radius)&&boss.getSensing().hasLineOfSight(p))p.hurt(boss.damageSources().mobAttack(boss),amount);
    }
    public static void area(ViyBoss boss,ServerLevel world,Vec3 center,float radius,float amount,Predicate<LivingEntity> valid){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(21,5,21),valid::test))
            if(boss.getSensing().hasLineOfSight(p)&&Math.abs(p.getY()-center.y)<3&&p.position().multiply(1,0,1).distanceToSqr(center.multiply(1,0,1))<=radius*radius)
                p.hurt(boss.damageSources().mobAttack(boss),amount);
    }
    public static void warning(ServerLevel world,Vec3 center,double radius){
        for(int j=0;j<24;j++){
            double a=j*Math.PI/12;
            world.sendParticles(ParticleTypes.ASH,center.x+Math.cos(a)*radius,center.y+.15,center.z+Math.sin(a)*radius,1,.1,.01,.1,.01);
        }
    }
    public static void execute(ViyBoss boss,ServerLevel world,LivingEntity target,int frame,int move,Supplier<Vec3> lockedTarget,Predicate<LivingEntity> valid,ViyHold hold,Consumer<ServerPlayer> curse,Runnable openEyes){
        if(frame%8==0)world.sendParticles(ParticleTypes.ASH,boss.getX(),boss.getY()+1.4,boss.getZ(),5,1.0,.7,1.0,.02);
        switch(move){
            case FIST->{if(frame==22)sweep(boss,world,30,5,valid);}
            case STOMP->{if(frame==21)warning(world,boss.position(),7);if(frame==37)area(boss,world,boss.position(),7,24,valid);}
            case RIFT->{
                if(frame==15||frame==25)warning(world,lockedTarget.get().add(0,0,0),3.0);
                if(frame==36||frame==45)area(boss,world,lockedTarget.get(),3.0F,26,valid);
            }
            case IRON_HAND->{
                if(frame==24)hold.reachAndHold(boss,world,valid,(p,r)->facing(boss,p,r));
                if(frame>=25&&frame<=76&&hold.holding())hold.maintainHold(boss,world,frame,valid,curse);
            }
            case OPEN_EYES->{if(frame==20)openEyes.run();}
            case SUMMON->{if(frame==33)ViyServantEncounter.summon(boss,world,target);}
            case FINGER->{if(frame==27)ViyServantEncounter.finger(boss,world,target,valid);}
            case EYE_WAVE->{
                if(frame==18)world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,ViyGaze.faceCenter(boss).x,ViyGaze.faceCenter(boss).y,ViyGaze.faceCenter(boss).z,20,.7,.6,.7,.05);
                if(frame==43){
                    sweep(boss,world,25,20,valid);
                    for(ServerPlayer p:world.getEntitiesOfClass(ServerPlayer.class,boss.getBoundingBox().inflate(24),valid::test))
                        if(facing(boss,p,20)&&ViyGaze.seesEye(boss,world,p,valid))curse.accept(p);
                }
            }
            case VERDICT->{
                if(frame==25||frame==40||frame==55){
                    int wave=(frame-25)/15;
                    for(int i=0;i<6;i++){
                        double a=i*Math.PI/3+wave*.38;
                        Vec3 center=lockedTarget.get().add(Math.cos(a)*(3+wave*2),0,Math.sin(a)*(3+wave*2));
                        warning(world,center,2.7);
                    }
                }
                if(frame==54||frame==69||frame==84){
                    int wave=(frame-54)/15;
                    for(int i=0;i<6;i++){
                        double a=i*Math.PI/3+wave*.38;
                        Vec3 center=lockedTarget.get().add(Math.cos(a)*(3+wave*2),0,Math.sin(a)*(3+wave*2));
                        area(boss,world,center,2.7F,29,valid);
                    }
                }
                if(frame==86||frame==96)warning(world,lockedTarget.get(),5);if(frame==106)area(boss,world,lockedTarget.get(),5,32,valid);
            }
            default->{}
        }
    }
}
