package org.slavicmyths.entity.boss.marine.geometry;

import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.marine.rules.DeepSeaSerpentRules;
import org.slavicmyths.entity.boss.marine.rules.OceanZmeyRules;
import org.slavicmyths.entity.boss.marine.rules.StratimBirdRules;

/** Geometry only; each native entity retains its original PartEntity instances and IDs. */
public final class MarineMultipartGeometry {
    private MarineMultipartGeometry() {}

    public static double sectionRadius(double t){
        return (2.8+(18.5+6.0*Math.sin(Math.PI*t))*
            Math.pow(Math.max(0,1-t),.67))/16.0;
    }

    public static void deepSea(Vec3 direction,Vec3 cursor,Vec3 center,int ageTicks,int deathTime,int segmentCount,double sectionLength,IntSupplier action,IntSupplier actionTicks,ObjIntConsumer<Vec3> place){
        Vec3 back=direction.scale(-1);
        Vec3 right=new Vec3(back.z,0,-back.x);
        place.accept(center.add(direction.scale(3.2)),0);
        double age=ageTicks*.085;
        double yaw=0;
        for(int i=0;i<segmentCount;i++){
            double wave=age*(action.getAsInt()==DeepSeaSerpentRules.FAST?1.8:1)-i*.34;
            double arc=.075*Math.sin(wave)*(.3+i*1.0/(segmentCount-1));
            if(action.getAsInt()==DeepSeaSerpentRules.GRAB||action.getAsInt()==DeepSeaSerpentRules.HOLD){
                double progress=action.getAsInt()==DeepSeaSerpentRules.HOLD?1:Math.min(1,actionTicks.getAsInt()/26.0);
                if(i>2)arc+=.42*progress;
            }
            if(action.getAsInt()==DeepSeaSerpentRules.VORTEX && i>1)
                arc+=.35*Math.min(1,actionTicks.getAsInt()/22.0);
            if(deathTime>0)
                arc=.12*Math.sin(i*.43)*Math.min(1,deathTime/20.0);
            yaw+=arc;
            Vec3 tangent=back.scale(Math.cos(yaw)).add(right.scale(Math.sin(yaw)));
            place.accept(cursor.add(tangent.scale(sectionLength*.5)),i+1);
            cursor=cursor.add(tangent.scale(sectionLength));
        }
        Vec3 tangent=back.scale(Math.cos(yaw)).add(right.scale(Math.sin(yaw)));
        place.accept(cursor.add(tangent.scale(.8)),segmentCount+1);
    }

    public static float oceanRadius(float fraction) {
        float t=Mth.clamp(fraction,0F,1F);
        if(t<.12F)return Mth.lerp(t/.12F,1.5F,2.06F);
        if(t<.33F)return Mth.lerp((t-.12F)/.21F,2.06F,1.88F);
        if(t<.61F)return Mth.lerp((t-.33F)/.28F,1.88F,.98F);
        return Mth.lerp((t-.61F)/.39F,.98F,.09F);
    }

    public static void oceanZmey(Vec3 forward,Vec3 cursor,int ageTicks,int partCount,int segmentCount,float bodyLength,IntSupplier action,IntSupplier actionTicks,ObjIntConsumer<Vec3> place){
        Vec3 backwards=forward.scale(-1);
        Vec3 side=new Vec3(-backwards.z,0,backwards.x);
        double yaw=0,age=ageTicks*.085;
        for(int i=0;i<partCount;i++){
            double t=i/(double)segmentCount;
            double boost=action.getAsInt()==OceanZmeyRules.FLIGHT?2.1:action.getAsInt()==OceanZmeyRules.TAIL?2.7:1;
            double arc=.075*Math.sin(age*boost-i*.34)*(.3+i/(double)(segmentCount-1));
            if(action.getAsInt()==OceanZmeyRules.TAIL)arc+=.22*Math.sin(Math.PI*Mth.clamp(actionTicks.getAsInt()/42F,0,1))*i/(double)segmentCount;
            if(action.getAsInt()==OceanZmeyRules.GRAB && i>2)arc+=.11*Mth.clamp(actionTicks.getAsInt()/26F,0,1);
            if(action.getAsInt()==OceanZmeyRules.STORM && i>1)arc+=.14*Mth.clamp(actionTicks.getAsInt()/22F,0,1);
            yaw+=arc;
            Vec3 tangent=backwards.scale(Math.cos(yaw)).add(side.scale(Math.sin(yaw)));
            Vec3 at=cursor.add(tangent.scale(bodyLength/segmentCount*.5));
            place.accept(at,i);
            cursor=cursor.add(tangent.scale(bodyLength/segmentCount));
        }
    }

    public static void stratim(float yaw,Vec3 position,int ageTicks,IntSupplier action,ObjIntConsumer<Vec3> place){
        Vec3 facing=Vec3.directionFromRotation(0,yaw).multiply(1,0,1).normalize();
        if(facing.lengthSqr()<.1)facing=new Vec3(0,0,-1);
        Vec3 right=new Vec3(-facing.z,0,facing.x);
        Vec3 origin=position.add(0,2.7,0);
        place.accept(origin.add(facing.scale(4.1)).add(0,1.1,0),0);
        for(int sign:new int[]{-1,1})
            for(int j=0;j<3;j++){
                double distance=3.4+j*4.8;
                double flap=(action.getAsInt()==StratimBirdRules.STORM?1.5:.45)*Math.sin(ageTicks*.13+sign*.2);
                Vec3 center=origin.add(right.scale(sign*distance))
                    .add(facing.scale(j==2?-.5:0)).add(0,flap,0);
                place.accept(center,sign<0?1+j:4+j);
            }
        place.accept(origin.subtract(facing.scale(4.8)).add(0,-.4,0),7);
    }

    public static void zhelva(Vec3 f,Vec3 s,Vec3 center,int ageTicks,ObjIntConsumer<Vec3> place){
        place.accept(center.add(f.scale(3.0)).add(0, 1.48, 0),0);
        for (int i = 0; i < 4; i++) {
            int sign = i % 2 == 0 ? -1 : 1;
            double longitudinal = i < 2 ? 1.35 : -1.40;
            double stroke = Math.sin(ageTicks * .11 + i * 1.7) * .16;
            place.accept(center.add(f.scale(longitudinal))
                .add(s.scale(sign * (2.36 + stroke))).add(0, .88, 0),i+1);
        }
        place.accept(center.subtract(f.scale(3.15)).add(0, .67, 0),5);
    }
}
