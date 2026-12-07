package org.slavicmyths.entity.boss.sisters.combat;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.sisters.GluheyaBoss;
import org.slavicmyths.entity.boss.sisters.effect.GluheyaBladeHunt;

/** Bell wave, ring, storm and safe reposition execution. */
public final class GluheyaBellCombat {
    private GluheyaBellCombat(){}
    public static void debuff(LivingEntity p,int ticks,boolean dark){
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,ticks,0));
        if(dark)p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,ticks,0));
    }
    public static void nausea(LivingEntity p){
        var previous=p.getEffect(MobEffects.CONFUSION);
        int level=previous==null?0:1;
        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,level==0?160:200,level));
    }
    public static void wave(GluheyaBoss boss,ServerLevel world,LivingEntity p,float amount,double width,double reach,boolean strong,Supplier<Vec3> lockedAim,Predicate<LivingEntity> valid,GluheyaBladeHunt.Damage damage){
        Vec3 origin=boss.position().add(0,1.8,0);
        Vec3 forward=lockedAim.get().add(0,1.0,0).subtract(origin);
        if(forward.lengthSqr()<.001)return;
        forward=forward.normalize();
        for(int j=0;j<=25;j++){
            double d=reach*j/25D;
            Vec3 pos=origin.add(forward.scale(d));
            world.sendParticles(ParticleTypes.SONIC_BOOM,pos.x,pos.y,pos.z,1,0,0,0,0);
        }
        if(p==null||!valid.test(p))return;
        Vec3 delta=p.position().add(0,.9,0).subtract(origin);
        double projected=delta.dot(forward);
        if(projected<0||projected>reach||delta.subtract(forward.scale(projected)).length()>width)return;
        if(damage.apply(p,amount)){
            if(strong){
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0));
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,120,0));
                debuff(p,100,false);
            }else nausea(p);
        }
    }
    public static void ring(ServerLevel world,Vec3 center,double radius,float amount,Predicate<LivingEntity> valid,GluheyaBladeHunt.Damage damage){
        for(int i=0;i<32;i++){
            double angle=i*Math.PI/16D;
            world.sendParticles(ParticleTypes.SONIC_BOOM,center.x+radius*Math.cos(angle),
                center.y+1,center.z+radius*Math.sin(angle),1,0,0,0,0);
        }
        for(Player p:world.getEntitiesOfClass(Player.class,new AABB(center,center).inflate(radius+2,4,radius+2))){
            if(!valid.test(p)||p.position().distanceToSqr(center)>radius*radius)continue;
            if(damage.apply(p,amount)){debuff(p,100,true);p.push(p.getX()-center.x,.3,p.getZ()-center.z);}
        }
    }
    public static Vec3 bellLocation(Vec3 stormCenter,int i){
        int count=i<10?10:18;int local=i<10?i:i-10;
        double r=i<10?16:30,angle=2*Math.PI*local/count+(i<10?0:.14);
        return stormCenter.add(Math.cos(angle)*r,0,Math.sin(angle)*r);
    }
    public static void storm(GluheyaBoss boss,ServerLevel world,int frame,Supplier<Vec3> stormCenter,Predicate<LivingEntity> valid,GluheyaBladeHunt.Damage damage){
        if(frame==1)boss.playSound(SoundEvents.BELL_BLOCK,1.2F,.65F);
        for(int i=0;i<28;i++){
            Vec3 center=bellLocation(stormCenter.get(),i);
            if(!world.hasChunkAt(BlockPos.containing(center)))continue;
            int wave=i%4;
            if(frame<50||((frame-50)/15)%4!=wave){
                if(frame%10==0)world.sendParticles(ParticleTypes.END_ROD,center.x,center.y+1.8,center.z,2,.2,.3,.2,.01);
                continue;
            }
            if(frame%15!=0)continue;
            world.sendParticles(ParticleTypes.SONIC_BOOM,center.x,center.y+1.5,center.z,1,0,0,0,0);
            for(Player p:world.getEntitiesOfClass(Player.class,new AABB(center,center).inflate(3,3,3))){
                if(!valid.test(p)||p.position().distanceToSqr(center)>9)continue;
                if(damage.apply(p,6)){p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,100,0));nausea(p);}
            }
        }
    }
    public static boolean teleportNear(GluheyaBoss boss,ServerLevel world,LivingEntity p,boolean back,RandomSource random,Predicate<LivingEntity> valid){
        if(!valid.test(p))return false;
        double angle=back?Math.toRadians(p.getYRot()):random.nextDouble()*Math.PI*2;
        for(int k=0;k<8;k++){
            double a=angle+k*Math.PI/4,dist=back?2.9:6.0+random.nextDouble()*6.0;
            double x=p.getX()+Math.sin(a)*dist,z=p.getZ()-Math.cos(a)*dist,y=p.getY();
            for(int dy:new int[]{0,1,-1,2,-2,3,-3}){
                double landingY=Math.floor(y)+dy;
                BlockPos feet=BlockPos.containing(x,landingY,z);
                if(!world.hasChunkAt(feet)||!world.getWorldBorder().isWithinBounds(feet))continue;
                if(world.getBlockState(feet.below()).getCollisionShape(world,feet.below()).isEmpty())continue;
                if(!world.noCollision(boss,boss.getBoundingBox().move(x-boss.getX(),landingY-boss.getY(),z-boss.getZ())))continue;
                boss.getNavigation().stop();
                boss.teleportTo(x,landingY,z);
                boss.setDeltaMovement(Vec3.ZERO);
                world.sendParticles(ParticleTypes.PORTAL,x,landingY+1.5,z,20,.5,1,.5,.05);
                return true;
            }
        }
        return false;
    }
}
