package org.slavicmyths.entity.boss.end.koschei;

/** Shared pure rules; phase 5 is the terminal immortality state, not a combat phase. */
public final class KoscheiRules {
    public static final float HP=4400, IMMORTAL_HP=1, HEAL_BUDGET=240;
    public static final int PHASE_CHANGE=32, BLOOD_MAX=100;
    private static final double[] ARMOR={14,8,16,18}, TOUGHNESS={4,2,6,8}, SPEED={.32,.28,.40,.35}, DAMAGE={26,18,30,34}, KNOCKBACK={.9,.9,1,1};
    private static int index(int phase){return Math.clamp(phase,1,4)-1;}
    public static float floor(int phase,float maximum){return phase>=4?IMMORTAL_HP:maximum*(4-phase)/4F;}
    public static float ceiling(int phase,float maximum){return maximum*(5-Math.clamp(phase,1,4))/4F;}
    public static int next(int phase,float hp,float max){return phase<5&&hp<=floor(phase,max)?phase+1:phase;}
    public static double armor(int p){return ARMOR[index(p)];}
    public static double toughness(int p){return TOUGHNESS[index(p)];}
    public static double speed(int p){return SPEED[index(p)];}
    public static double damage(int p){return DAMAGE[index(p)];}
    public static double knockback(int p){return KNOCKBACK[index(p)];}
    public static float blood(float current,float actual){return Math.clamp(current+Math.max(0,actual)*2,0,BLOOD_MAX);}
    public static float healing(float actual,float remaining,float perCast){return Math.max(0,Math.min(Math.min(actual*.30F,12),Math.min(remaining,perCast)));}
    public static boolean needleAllowed(int phase,boolean direct,boolean needle){return phase==5&&direct&&needle;}
    private KoscheiRules(){}
}
