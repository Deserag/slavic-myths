package org.slavicmyths.entity.boss.end.lighthouse;

/** Stable network IDs: append new skills, never reorder. Durations are in server ticks. */
public enum GuardianSkill {
    NONE(1,0,1,0,false),
    STAFF_STRIKE(1,18,38,18,false), STAFF_SWEEP(1,24,46,22,false),
    LIGHT_RAY(1,24,44,26,false), LIGHT_ORB(1,24,70,22,false),
    LIGHT_WAVE(1,22,58,18,false), LIGHT_PILLARS(2,34,72,30,false),
    DARK_RAY(1,24,96,8,false), DARK_ORB(1,25,100,28,false),
    DARK_VEIL(1,30,112,0,false), DARK_CHAINS(2,26,52,16,false),
    HALO_BLADES(1,22,116,14,true), HALO_GUARD(1,20,140,12,true),
    HALO_ECLIPSE(2,30,102,20,true), HALO_GRID(2,30,132,18,true),
    HALO_ULTIMATE(3,46,112,40,true),
    BEACON_DARK(2,36,140,0,false), BEACON_LIGHT(2,36,140,26,false),
    BEACON_POLARITY(3,40,164,22,false);
    public final int phase,windup,duration,damage;
    public final boolean halo;
    GuardianSkill(int phase,int windup,int duration,int damage,boolean halo){
        this.phase=phase;this.windup=windup;this.duration=duration;this.damage=damage;this.halo=halo;
    }
    public boolean allowed(int p){return this!=NONE&&p>=phase;}
    public boolean dark(){return switch(this){case DARK_RAY,DARK_ORB,DARK_VEIL,DARK_CHAINS,BEACON_DARK,HALO_ULTIMATE->true;default->false;};}
    public boolean controlHeavy(){return switch(this){case DARK_VEIL,DARK_CHAINS,DARK_ORB,HALO_ULTIMATE,BEACON_DARK,BEACON_POLARITY->true;default->false;};}
    public boolean beacon(){return this==BEACON_DARK||this==BEACON_LIGHT||this==BEACON_POLARITY;}
    public static GuardianSkill byId(int id){return id>=0&&id<values().length?values()[id]:NONE;}
    public static int phase(float hp,float max){return hp>max*.65F?1:hp>max*.30F?2:3;}
}
