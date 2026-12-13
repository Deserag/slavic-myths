package org.slavicmyths.entity.boss.end.academy;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Shared deterministic body/skirt pose; no client-only classes. */
public final class DreamEaterVisualPose {
    private DreamEaterVisualPose(){}
    public static float drift(double dx,double dz){return Mth.clamp((float)Math.hypot(dx,dz)*5F,0,1);}
    public static float hover(float ticks){return Mth.sin(ticks*.0625F)*.0875F;}
    public static float bodyPitch(float ticks,float drift,int hurt){
        return Mth.sin(ticks/20F*1.1F)*1.5F+drift*4+(hurt>0?Mth.sin(Mth.PI*hurt/10F)*5:0);
    }
    public static float bodyRoll(float ticks){return Mth.sin(ticks/20F*.9F)*1.4F;}
    public static float clothPitch(float ticks,int index,float drift,float amp){
        return Mth.sin(ticks/20F*1.1F+index*.35F)*.9F*amp+drift*3.4F;
    }
    public static float clothRoll(float ticks,int index,float amp){
        return Mth.cos(ticks/20F*.9F+index*.45F)*1.3F*amp;
    }
    private static Vec3 rotate(Vec3 point,Vec3 pivot,float pitch,float roll){
        Vec3 d=point.subtract(pivot);
        double a=Math.toRadians(pitch),b=Math.toRadians(roll);
        double y=d.y*Math.cos(a)-d.z*Math.sin(a),z=d.y*Math.sin(a)+d.z*Math.cos(a);
        return pivot.add(d.x*Math.cos(b)-y*Math.sin(b),d.x*Math.sin(b)+y*Math.cos(b),z);
    }
    /** Central points of skirt9 and skirt27 in the approved neutral rig. */
    public static Vec3 skirtEdge(boolean positive,float ticks,float drift,int hurt,int phase,int overload,float yaw){
        float sign=positive?1:-1;int index=positive?9:27;
        float amp=1+(phase-1)*.28F+(overload>0?.5F:0);
        Vec3 center=new Vec3(sign*22.08,35.44,0);
        center=rotate(center,new Vec3(sign*5.8,62,0),clothPitch(ticks,index,drift,amp),clothRoll(ticks,index,amp));
        center=rotate(center,new Vec3(0,66,0),bodyPitch(ticks,drift,hurt),bodyRoll(ticks));
        return center.scale(1D/16).yRot(-yaw*Mth.DEG_TO_RAD).add(0,hover(ticks)-.89F/2,0);
    }
    public static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float envelope(float age,int peak,int hold,int end){
        return smooth(Math.min(age/peak,(end-age)/Math.max(1F,end-hold)));
    }
    /** Hold sustained gestures through actual combat effect windows. */
    public static float cast(DreamEaterSkill skill,float age){
        return switch(skill){
            case BOOK -> envelope(age,24,27,45);
            case DARKNESS -> envelope(age,24,31,53);
            case SONG -> envelope(age,20,77,skill.duration);
            case FEAR -> envelope(age,20,69,skill.duration);
            case MIRROR -> envelope(age,22,28,49);
            case SHOTS -> envelope(age,22,26,47);
            case THREADS -> envelope(age,15,59,skill.duration);
            case NIGHTMARE -> envelope(age,25,48,75);
            case RESONANCE -> envelope(age,25,114,skill.duration);
            default -> 0;
        };
    }
}
