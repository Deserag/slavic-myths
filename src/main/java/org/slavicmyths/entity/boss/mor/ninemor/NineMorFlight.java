package org.slavicmyths.entity.boss.mor.ninemor;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Per-boss takeoff, hover, landing and collision-safe motion. */
final class NineMorFlight {
    private final NineMorSerpent boss;
    private double takeoffY;
    private int nextFlight = 450;
    NineMorFlight(NineMorSerpent boss) { this.boss = boss; }
    int nextFlight() { return nextFlight; }
    void nextFlight(int value) { nextFlight = value; }

    void tick(LivingEntity target) {
        int phase=boss.flightPhase(),age=boss.flightAge()+1;
        if(phase==0){
            boss.setNoGravity(false);
            if(target!=null&&boss.onGround()&&--nextFlight<=0){takeoffY=boss.getY();boss.flight(1);boss.getNavigation().stop();boss.sound("wings_unfold",1.3F);}
            return;
        }
        boss.setFlightAge(age);boss.getNavigation().stop();
        if(target==null&&phase<3){boss.flight(3);phase=3;}
        if(phase==1){
            boss.setNoGravity(true);
            Vec3 motion=new Vec3(0,boss.getY()<takeoffY+2.2?.12:0,0);
            boss.setDeltaMovement(safeFlightMotion(motion));
            if(age>=18||boss.getDeltaMovement().lengthSqr()<.00001){boss.flight(2);boss.sound("wings_flap",1);}
        }else if(phase==2){
            boss.setNoGravity(true);
            Vec3 offset=target!=null?target.position().subtract(boss.position()):Vec3.ZERO;
            var motion=new Vec3(Mth.clamp(offset.x*.008,-.08,.08),Mth.clamp((takeoffY+1.8-boss.getY())*.05,-.06,.04),Mth.clamp(offset.z*.008,-.08,.08));
            boss.setDeltaMovement(safeFlightMotion(motion));
            if(age%20==0)boss.sound("wings_flap",.8F);
            if(age>=40){boss.flight(3);boss.setNoGravity(false);}
        }else{
            boss.setNoGravity(false);
            boss.setDeltaMovement(boss.getDeltaMovement().multiply(.5,1,.5));
            if(boss.onGround()){
                boss.flight(0);nextFlight=420+boss.getRandom().nextInt(180);
                boss.setDeltaMovement(Vec3.ZERO);boss.sound("land",1.2F);
            }
        }
    }
    private Vec3 safeFlightMotion(Vec3 motion){
        var box=boss.getBoundingBox().expandTowards(motion);
        if(!boss.level().hasChunksAt(net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),net.minecraft.core.BlockPos.containing(box.maxX,box.maxY,box.maxZ))
            ||!boss.level().getWorldBorder().isWithinBounds(box)||!boss.level().noCollision(boss,box))return Vec3.ZERO;
        return motion;
    }
}
