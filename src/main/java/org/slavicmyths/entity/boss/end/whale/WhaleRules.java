package org.slavicmyths.entity.boss.end.whale;

/** Distances in blocks measured from the nearest point of the articulated body, not the entity origin. */
public final class WhaleRules {
    public static final float HP=3000;
    public static final double LENGTH=126;
    public static int phase(float health,float max){return health>max*.7?1:health>max*.3?2:3;}
    public static int stun(double d){return d<=10?4:d<=30?3:d<=60?2:d<=100?1:0;}
    public static int bleeding(int level){return Math.max(0,level-2);}
    public static double distanceToBox(double x,double y,double z,double hx,double lo,double hi,double back,double front){
        return Math.sqrt(Math.pow(Math.max(0,Math.abs(x)-hx),2)+Math.pow(Math.max(0,Math.max(lo-y,y-hi)),2)+Math.pow(Math.max(0,Math.max(back-z,z-front)),2));
    }
    public enum Skill {
        NONE(0), SONG(100), LEFT_FIN(60), RIGHT_FIN(60), TAIL(65), BREATH(60), NET(120), ROLL(100), BREACH(110), RESONANCE(140), TELEPORT(80);
        public final int duration; Skill(int duration){this.duration=duration;}
        public static Skill byId(int i){return values()[Math.clamp(i,0,values().length-1)];}
    }
    private WhaleRules(){}
}
