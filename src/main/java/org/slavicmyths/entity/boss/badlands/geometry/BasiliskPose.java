package org.slavicmyths.entity.boss.badlands.geometry;

import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.*;

/** Pose parameters in approved Python coordinates (X lateral, Y aft, Z up).
 * Renderer and hitboxes must sample this same pose, including fractional tick ages. */
public record BasiliskPose(double neck,double yaw,double jaw,double wing,double tail,
        double pitch,double roll,double lift,double travel,double leftStride,double rightStride,
        double leftLift,double rightLift,double glow,double stone,double spin,double collapse,double tailRelax) {
    private static double clip(double x){return Math.max(0,Math.min(1,x));}
    public static double smooth(double x){x=clip(x);return x*x*(3-2*x);}
    private static double env(double t,double a,double b,double c,double d){
        return smooth((t-a)/(b-a))*(1-smooth((t-c)/(d-c)));
    }
    public static BasiliskPose rest(double age,boolean walking,int phase){
        double w=Math.sin(age*Math.PI/24), a=age*Math.PI/20;
        return new BasiliskPose(2*w,0,0,3*w,5*w,0,0,walking?1.6*Math.cos(2*a):.8*w,0,
            walking?10*Math.cos(a):0,walking?-10*Math.cos(a):0,
            walking?8*Math.pow(Math.max(0,Math.sin(a)),2):0,
            walking?8*Math.pow(Math.max(0,-Math.sin(a)),2):0,0,phase==2?1:0,0,0,0);
    }
    public static BasiliskPose attack(Attack attack,double age,int phase){
        double t=clip(age/attack.duration), a,b,c;
        double n=0,y=0,j=0,w=0,tail=0,p=0,r=0,z=0,m=0,ls=0,rs=0,ll=0,rl=0,g=0,spin=0;
        switch(attack){
            case BEAK->{a=env(t,.02,.28,.32,.49);b=env(t,.32,.49,.56,.90);n=-19*a+30*b;j=28*b;p=6*b;m=-8*b;}
            case CLAWS->{a=env(t,.07,.24,.31,.46);b=env(t,.40,.57,.64,.79);ls=-25*a;ll=17*a;rs=-25*b;rl=17*b;w=20*env(t,.02,.15,.75,.98);r=7*(a-b);n=-9*env(t,.05,.22,.75,.94);}
            case TAIL->{a=env(t,.02,.26,.30,.48);b=env(t,.30,.52,.62,.97);tail=55*a-95*b;y=-15*a+20*b;r=7*b;}
            case SPIT->{a=env(t,.10,.34,.54,.88);n=-15*a;j=32*a;g=a;}
            case GAZE->{a=env(t,.03,.34,.79,.98);n=-8*a;y=12*a*Math.sin(2*Math.PI*t);g=a;}
            case JUMP->{a=env(t,.02,.23,.26,.40);b=env(t,.25,.50,.55,.80);c=env(t,.70,.80,.83,.98);z=-7*a+43*b-5*c;w=70*b+15*a;p=-12*b+14*c;ls=9*b;rs=-8*b;ll=12*b;rl=15*b;}
            case WINGS->{a=env(t,.03,.20,.78,.98);w=a*(45+27*Math.sin(6*Math.PI*t));n=-10*a;z=3*a;}
            case BREATH->{a=env(t,.03,.22,.87,.99);n=6*a;y=24*a*Math.sin(2*Math.PI*(t-.25));j=35*a;g=a;}
            case SCREAM->{a=env(t,.06,.37,.70,.98);n=-24*a;j=40*a;w=52*a;g=a;}
            case SPIKES->{a=env(t,.02,.36,.48,.85);n=24*a;p=9*a;g=a;w=20*a;}
            case STATUES->{a=env(t,.08,.28,.77,.99);n=-16*a;w=45*a;g=a;}
            case ULTIMATE->{a=env(t,.01,1.0/6,2.0/3,.80);g=a;w=28*a;n=-9*a;spin=360*smooth((age-40)/120);}
        }
        return new BasiliskPose(n,y,j,w,tail,p,r,z,m,ls,rs,ll,rl,g,phase==2?1:0,spin,0,0);
    }
    public static BasiliskPose transition(double age){
        double t=clip(age/68),a=env(t,.03,.25,.75,.99);
        return new BasiliskPose(-24*a,0,40*a,72*a,0,0,0,5*a,0,0,0,0,0,a,smooth((t-.25)/.45),0,0,0);
    }
    public static BasiliskPose hurt(double age,int phase){
        double a=env(clip(age/24),0,.13,.24,.92);
        return new BasiliskPose(-12*a,0,0,0,0,0,12*a,-2*a,0,0,0,0,0,0,phase==2?1:0,0,0,0);
    }
    /** Approved V2: tuck both hocks, lower torso onto belly; no sideways roll. */
    public static BasiliskPose death(double age,int phase){
        double t=clip(age/DEATH_TICKS),a=smooth((t-.10)/.52),fall=smooth((t-.27)/.43),settle=smooth((t-.66)/.26);
        return new BasiliskPose(42*a-7*settle,0,12*a*(1-settle),30*env(t,.08,.27,.53,.80),
            -8*a+3*Math.sin(10*Math.PI*t)*a*(1-settle),3*a-3*settle,0,
            -24*fall+.7*Math.sin(10*Math.PI*t)*fall*(1-settle),0,0,0,0,0,0,phase==2?1:0,0,fall,fall);
    }
    private static double mix(double a,double b,double t){return a+(b-a)*t;}
    public static BasiliskPose blend(BasiliskPose a,BasiliskPose b,double t){
        if(t<=0)return a;if(t>=1)return b;t=smooth(t);
        return new BasiliskPose(mix(a.neck,b.neck,t),mix(a.yaw,b.yaw,t),mix(a.jaw,b.jaw,t),mix(a.wing,b.wing,t),
            mix(a.tail,b.tail,t),mix(a.pitch,b.pitch,t),mix(a.roll,b.roll,t),mix(a.lift,b.lift,t),mix(a.travel,b.travel,t),
            mix(a.leftStride,b.leftStride,t),mix(a.rightStride,b.rightStride,t),mix(a.leftLift,b.leftLift,t),
            mix(a.rightLift,b.rightLift,t),mix(a.glow,b.glow,t),mix(a.stone,b.stone,t),mix(a.spin,b.spin,t),
            mix(a.collapse,b.collapse,t),mix(a.tailRelax,b.tailRelax,t));
    }
}
