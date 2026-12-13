package org.slavicmyths.entity.boss.end.academy;

import net.minecraft.world.phys.Vec3;

/** Shared firing-pose geometry in the rig's units (16 units per block). */
public final class ArchalchemistMuzzle {
    public static final float UPPER_PITCH=-32F;
    private ArchalchemistMuzzle(){}
    public static float scale(int phase){return phase==2?1.14F:1F;}
    public static float length(int phase){return 17.25F*scale(phase);}
    public static Vec3 elbow(Vec3 origin,int phase,float yaw){
        double scale=scale(phase),angle=Math.toRadians(UPPER_PITCH);
        return origin.add(new Vec3(-11*scale/16,(40-10*Math.cos(angle))*scale/16,
            -10*Math.sin(angle)*scale/16).yRot((float)-Math.toRadians(yaw)));
    }
    public record Aim(Vec3 origin,Vec3 velocity){}
    public static Aim aim(Vec3 elbow,Vec3 target,int phase,int flight,double gravity,Vec3 fallback){
        Vec3 delta=target.subtract(elbow).add(0,gravity*flight*(flight-1)/2,0);
        double distance=delta.length();
        Vec3 direction=distance>1e-6?delta.scale(1/distance):fallback.normalize();
        if(direction.lengthSqr()<1e-6)direction=new Vec3(0,0,1);
        double reach=length(phase)/16D;
        return new Aim(elbow.add(direction.scale(reach)),direction.scale(Math.max(.01,(distance-reach)/flight)));
    }
}
