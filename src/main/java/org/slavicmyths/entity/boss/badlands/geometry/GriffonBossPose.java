package org.slavicmyths.entity.boss.badlands.geometry;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.*;
/** Procedural pose sampled by both renderer and multipart collision. Angles in degrees,
 * in approved Python coordinate system: X lateral, Y aft, Z height. */
public record GriffonBossPose(double fold,double flap,double pitch,double neck,double jaw,double legs,double damage,double bank,double stride) {
    private static double clip(double x){return Math.max(0,Math.min(1,x));}
    private static double smooth(double x){x=clip(x);return x*x*(3-2*x);}
    private static double pulse(double t,double a,double b){return Math.sin(Math.PI*clip((t-a)/(b-a)));}
    public static GriffonBossPose sample(int action,int phase,double age,boolean air,double walk){
        double t=clip(age/duration(action)), d=phase==2?1:0, f=air?0:.92, flap=air?28*Math.sin(age*.55):0;
        double p=air?-9:0,n=0,j=0,l=air?55:0,b=0,s=0,a;
        switch(action){
            case FLIGHT->{a=smooth(t/.20);f=.92*(1-a);flap=32*Math.sin(age*.55)*a*(t>.45?.16:1);l=55*a;}
            case LAND->{a=smooth(t/.65);f=.92*a;flap=24*Math.sin(age*.5)*(1-a);l=55*(1-a);}
            case DIVE->{if(t<.40){f=0;flap=24*Math.sin(age*.7);p=14;l=55;}else if(t<.76){f=.25;flap=12;p=35;l=12;j=15;}else{a=smooth((t-.76)/.24);f=.2+.6*a;flap=20*Math.sin(a*Math.PI);p=-8*(1-a);l=0;}}
            case WING->{a=pulse(t,.12,.8);f=.92*(1-a);flap=-28*a;p=-6*a;n=-8*a;}
            case PECK->{a=pulse(t,.15,.76);n=48*a;p=12*a;j=30*a;f=.94;}
            case GRAB->{a=smooth((t-.70)/.3);f=0;flap=24*Math.sin(age*.6);l=-30*pulse(t,.25,.8)+40*a;p=6;}
            case DUST->{a=pulse(t,.1,.91);f=.88*(1-a);flap=30*Math.sin(age*.76)*a;p=-7*a;j=12*a;}
            case CALL->{a=pulse(t,.1,.55);f=.92-.55*a;j=42*a;n=-20*a;p=-6*a;}
            case CHARGE->{a=pulse(t,.18,.81);f=.53;flap=12*Math.sin(age*.9);p=15*a;n=22*a;j=17*a;s=25*Math.sin(age*1.25)*pulse(t,.12,.9);}
            case TRANSITION->{a=smooth((t-.2)/.55);f=.90*smooth((t-.65)/.35);flap=24*Math.sin(age*.58)*(1-a);b=13*pulse(t,.12,.72);l=55*(1-a);d=smooth((t-.14)/.23);p=15*pulse(t,.25,.7);}
            case DEATH->{a=smooth(t);f=.6;flap=0;p=32*a;b=70*a;l=0;}
            default->{if(!air)s=walk;}
        }
        return new GriffonBossPose(f,flap,p,n,j,l,d,b,s);
    }
    public double wingY(int sign){return sign*(flap+fold*72+damage*(sign==1?18:4));}
    public double wingZ(int sign){return sign*fold*35;}
    public double tipY(int sign){return sign*(-flap*.48+fold*20);}
    public double tipZ(int sign){return sign*fold*28;}
}
