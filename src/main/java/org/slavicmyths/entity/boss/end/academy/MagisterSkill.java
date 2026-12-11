package org.slavicmyths.entity.boss.end.academy;
public enum MagisterSkill {
    NONE(1,1,1,0,0),BOLTS(1,16,42,80,40),BOOKS(1,24,80,400,30),TRAP(1,40,52,180,4),SCHOOL(1,20,40,400,40),
    TENDRILS(2,20,38,100,8),REFLECTIONS(2,30,90,600,26),CORRUPTION(2,30,330,500,5),RIFT(2,32,55,360,12),
    BEAM(3,24,84,280,40),HALO(3,20,68,240,35),REWRITE(3,30,110,700,7),LECTURE(3,100,160,1000,18);
    public final int phase,windup,duration,cooldown;public final double reach;
    MagisterSkill(int phase,int windup,int duration,int cooldown,double reach){this.phase=phase;this.windup=windup;this.duration=duration;this.cooldown=cooldown;this.reach=reach;}
    public static MagisterSkill byId(int i){return i>=0&&i<values().length?values()[i]:NONE;}
    public static int phase(float hp,float max){return hp>max*.65F?1:hp>max*.30F?2:3;}
}
