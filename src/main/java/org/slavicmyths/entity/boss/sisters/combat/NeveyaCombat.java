package org.slavicmyths.entity.boss.sisters.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.*;
import org.slavicmyths.sisters.SistersContent;
import org.slavicmyths.registry.ModEffects;
import static org.slavicmyths.entity.boss.sisters.NeveyaBoss.*;

/** Per-action victim caps, native attack effects and flight approach. */
public final class NeveyaCombat {
    private final Map<UUID,Integer> victims=new HashMap<>();
    public void clear(){victims.clear();}
    public static int duration(int act){return switch(act){
        case COMBO->49;case SWEEP->44;case MARK->37;case HARVEST->50;
        case BOLT->36;case CIRCLES->65;case DASH->55;case DIVE->65;case VERDICT->113;
        default->0;};}
    public float hit(NeveyaBoss boss,LivingEntity p,float amount,int maxHits,Predicate<LivingEntity> targetable){
        if(!targetable.test(p)||!boss.getSensing().hasLineOfSight(p))return 0;
        if(victims.getOrDefault(p.getUUID(),0)>=maxHits)return 0;
        float before=p.getHealth();
        if(!p.hurt(boss.damageSources().mobAttack(boss),amount))return 0;
        victims.merge(p.getUUID(),1,Integer::sum);
        return Math.max(0,before-p.getHealth());
    }
    public static boolean withinArc(NeveyaBoss boss,LivingEntity p,double radius){
        Vec3 dir=p.position().subtract(boss.position()).multiply(1,0,1);
        Vec3 forward=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        return dir.lengthSqr()>0.01&&dir.lengthSqr()<=radius*radius&&dir.normalize().dot(forward)>.08;
    }
    public void arc(NeveyaBoss boss,ServerLevel world,float amount,double radius,int maxHits,boolean wither,boolean heal,Predicate<LivingEntity> targetable){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(radius,3,radius),targetable::test)){
            if(!withinArc(boss,p,radius))continue;
            float real=hit(boss,p,amount,maxHits,targetable);
            if(real>0&&wither)p.addEffect(new MobEffectInstance(MobEffects.WITHER,160,1));
            if(real>0&&heal)boss.setHealth(Math.min(boss.getMaxHealth(),boss.getHealth()+real*.20F));
        }
    }
    public void circle(NeveyaBoss boss,ServerLevel world,Vec3 center,double radius,float damage,int maxHits,Predicate<LivingEntity> targetable){
        for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(22,7,22),targetable::test)){
            if(p.position().multiply(1,0,1).distanceToSqr(center.multiply(1,0,1))<=radius*radius&&Math.abs(p.getY()-center.y)<3.5)
                hit(boss,p,damage,maxHits,targetable);
        }
    }
    public static Vec3 minorCircle(Vec3 markedCenter,int wave,int index){
        double a=(Math.PI*2*index/9.0)+(wave*.55);
        double r=3.0+(index%3)*4.35;
        return markedCenter.add(Math.cos(a)*r,0,Math.sin(a)*r);
    }
    public static void telegraph(ServerLevel world,Vec3 center,double radius){
        for(int i=0;i<20;i++){
            double a=i*Math.PI/10.0;
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,center.x+radius*Math.cos(a),center.y+.16,center.z+radius*Math.sin(a),1,.04,.02,.04,.002);
        }
    }
    public static void floatToward(NeveyaBoss boss,LivingEntity target,int frame,boolean dive){
        if(frame<16){boss.setDeltaMovement(0,.17,0);return;}
        if(frame<32){
            Vec3 aim=target.position().add(0,dive?5.5:1.4,0).subtract(boss.position());
            if(aim.lengthSqr()>.05){
                Vec3 motion=aim.normalize().scale(dive?.42:.53);
                if(boss.level().noCollision(boss,boss.getBoundingBox().move(motion)))boss.setDeltaMovement(motion);
                else boss.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        if(dive&&frame<43)boss.setDeltaMovement(0,-.52,0);
        else boss.setDeltaMovement(Vec3.ZERO);
    }
    public void execute(NeveyaBoss boss,ServerLevel world,LivingEntity target,int f,int act,Predicate<LivingEntity> targetable,Supplier<Vec3> markedCenter){
        if((act==DASH||act==DIVE)&&target!=null)floatToward(boss,target,f,act==DIVE);
        if(f%6==0&&f<duration(act)-8){
            world.sendParticles(ParticleTypes.SOUL,boss.getX(),boss.getY()+2.4,boss.getZ(),5,.35,.35,.35,.025);
        }
        switch(act){
            case COMBO->{if(f==16||f==29||f==40)arc(boss,world,f==40?23F:15F,4.5,3,false,false,targetable);}
            case SWEEP->{if(f==29)arc(boss,world,18.2F,5.8,1,false,false,targetable);}
            case MARK->{if(f==19)telegraph(world,markedCenter.get(),5.0);if(f==29){
                for(LivingEntity p:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(17,5,17),targetable::test))
                    if(p.distanceToSqr(markedCenter.get())<25&&boss.getSensing().hasLineOfSight(p))
                        p.addEffect(new MobEffectInstance(ModEffects.DEATH_MARK,600,0,false,true,true));
            }}
            case HARVEST->{if(f==30)arc(boss,world,26F,5.1,1,true,true,targetable);}
            case BOLT->{if(f==20&&target!=null&&boss.getSensing().hasLineOfSight(target)){
                NeveyaBolt bolt=new NeveyaBolt(SistersContent.NEVEYA_BOLT.get(),world);
                Vec3 origin=boss.position().add(boss.getLookAngle().scale(1.8)).add(0,2.8,0);
                bolt.setPos(origin.x,origin.y,origin.z);bolt.configure(boss,20.8F);
                Vec3 direction=target.getEyePosition().subtract(origin).normalize();
                bolt.shoot(direction.x,direction.y,direction.z,1.35F,0);
                world.addFreshEntity(bolt);
            }}
            case CIRCLES->{if(f==15||f==25||f==35)telegraph(world,markedCenter.get().add(f==25?3:f==35?-3:0,0,f==25?2:f==35?-2:0),2.9);
                if(f==29||f==39||f==49)circle(boss,world,markedCenter.get().add(f==39?3:f==49?-3:0,0,f==39?2:f==49?-2:0),2.9,18.2F,2,targetable);}
            case DASH->{if(f==32||f==36)arc(boss,world,29.9F,4.8,1,false,false,targetable);}
            case DIVE->{if(f==43)circle(boss,world,boss.position(),5.0,30F,1,targetable);}
            case VERDICT->{
                if(f==20)telegraph(world,markedCenter.get(),16.0);
                if(f==26||f==42||f==58){
                    int wave=(f-26)/16;
                    for(int i=0;i<9;i++)telegraph(world,minorCircle(markedCenter.get(),wave,i),2.25);
                }
                if(f==50||f==66||f==82){
                    int wave=(f-50)/16;
                    for(int i=0;i<9;i++)circle(boss,world,minorCircle(markedCenter.get(),wave,i),2.2,18.2F,2,targetable);
                }
                if(f==74||f==86)telegraph(world,markedCenter.get(),4.4);if(f==95)circle(boss,world,markedCenter.get(),4.4,32F,3,targetable);
            }
            default->{}
        }
    }
}
