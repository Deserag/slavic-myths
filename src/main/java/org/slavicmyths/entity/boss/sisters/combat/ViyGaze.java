package org.slavicmyths.entity.boss.sisters.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.sisters.ViyBoss;
import org.slavicmyths.registry.ModEffects;
import static org.slavicmyths.entity.boss.sisters.ViyBoss.*;

/** Per-boss gaze history and authored eye geometry/curse application. */
public final class ViyGaze {
    private final Map<UUID,GazeMeter> meters=new HashMap<>();
    private static final class GazeMeter {
        int on,off;
        long lastContact;
        final ArrayDeque<Long> glances=new ArrayDeque<>();
    }
    public static Vec3 faceCenter(ViyBoss boss){
        Vec3 forward=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        return boss.position().add(0,3.14,0).add(forward.scale(1.05));
    }
    public static boolean seesEye(ViyBoss boss,ServerLevel world,ServerPlayer p,Predicate<LivingEntity> valid){
        if(!boss.eyesOpen()||!valid.test(p))return false;
        Vec3 start=p.getEyePosition(),end=faceCenter(boss),delta=end.subtract(start);
        double distance=delta.length();
        if(distance<1.5||distance>24)return false;
        if(p.getViewVector(1.0F).normalize().dot(delta.scale(1.0/distance))<1.0-0.30/distance)return false;
        return world.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
    public static void curse(ViyBoss boss,ServerPlayer p){
        var previous=p.getEffect(ModEffects.VIY_GAZE);
        int oldStage=previous==null?0:previous.getAmplifier()+1,stage=Math.min(5,oldStage+1);
        p.addEffect(new MobEffectInstance(ModEffects.VIY_GAZE,GAZE_MEMORY,stage-1,false,true,true));
        if(stage==1)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,240,1));
        if(stage==2){
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,240,2));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,240,1));
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,240,1));
        }
        if(stage==3){
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,240,3));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,240,2));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,160,0));
            p.addEffect(new MobEffectInstance(MobEffects.WITHER,200,0));
        }
        if(stage==4){
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,240,4));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,240,3));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,240,0));
            p.addEffect(new MobEffectInstance(MobEffects.WITHER,200,1));
        }
        if(stage==5&&oldStage<5){
            p.addEffect(new MobEffectInstance(MobEffects.WITHER,200,1));
            p.getPersistentData().putLong("SlavicViyPetrifiedUntil",p.level().getGameTime()+60);
            p.hurt(boss.damageSources().magic(),16F);
        }
        boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE,.9F,.9F+stage*.12F);
    }
    public void processLooks(ViyBoss boss,ServerLevel world,Predicate<LivingEntity> valid,Predicate<UUID> held,Consumer<ServerPlayer> curse){
        long now=world.getGameTime();
        for(ServerPlayer p:world.getEntitiesOfClass(ServerPlayer.class,boss.getBoundingBox().inflate(25,7,25),valid::test)){
            GazeMeter meter=meters.computeIfAbsent(p.getUUID(),id->new GazeMeter());
            while(!meter.glances.isEmpty()&&now-meter.glances.peekFirst()>GAZE_MEMORY)meter.glances.removeFirst();
            if(held.test(p.getUUID()))continue;
            boolean looking=seesEye(boss,world,p,valid);
            if(looking){
                meter.lastContact=now;meter.off=0;meter.on++;
                if(meter.on>=LOOK_TICKS){curse.accept(p);meter.on=0;meter.glances.clear();}
            }else{
                meter.off++;
                if(meter.off==3){
                    if(meter.on>=GLANCE_MIN_TICKS&&meter.on<LOOK_TICKS)meter.glances.addLast(now);
                    meter.on=0;
                    if(meter.glances.size()>=GLANCE_COUNT){curse.accept(p);meter.glances.clear();}
                }
            }
        }
        if(now%100==0)meters.entrySet().removeIf(e->now-e.getValue().lastContact>GAZE_MEMORY);
    }
}
