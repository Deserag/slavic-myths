package org.slavicmyths.entity.boss.winter.rules;

/** Existing native action protocol and ordered attack rotations. */
public final class OwlRules {
    private OwlRules() {}
    public static final int ORBIT=0,LOW=1,LAND=2,GROUND=3,TAKEOFF=4,TRAIL=5,ICICLES=6,DIVE=7,FEATHERS=8,GUST=9,RUNES=10,SCREAM=11,GRAB=12,BLIZZARD=13,SUMMON=14,TORNADO=15,MULTI_DIVE=16,AWAKEN=17;
    public static final float BOSS_HP=1100F, SPIRIT_HP=35F;
    private static final int[] FIRST={TRAIL,FEATHERS,DIVE,ICICLES,GUST,RUNES,SCREAM,GRAB},SECOND={BLIZZARD,TRAIL,SUMMON,ICICLES,TORNADO,DIVE,AWAKEN,FEATHERS,MULTI_DIVE,GUST,RUNES,SCREAM,GRAB};
    public static int attackAt(boolean phase,int index){int[] a=phase?SECOND:FIRST;return a[Math.floorMod(index,a.length)];}
    public static boolean phaseTwo(float hp,float max){return hp<=max*.5F;}
    public static int diveCycle(int action,int frame){return action==MULTI_DIVE?(frame-1)%42+1:frame;}
    public static int diveDuration(int action){return action==MULTI_DIVE?126:action==GRAB?78:48;}
}
