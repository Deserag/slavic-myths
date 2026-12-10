package org.slavicmyths.entity.boss.end.koschei;

/** CD is measured from cast start, all units ticks; one cast scheduler per boss. */
public enum KoscheiSkill {
    NONE(0,0,1,0,0,0,"idle"),
    HARVEST(1,26,34,17,44,0,"attack"),
    REAPER_SWEEP(1,30,44,23,100,0,"attack"),
    BLOOD_CRESCENT(1,18,44,20,100,0,"attack"),
    RAISE_SKELETONS(1,0,50,27,440,0,"special"),
    BLOOD_VOLLEY(1,10,57,20,160,20,"attack"),
    BLOOD_SPIKES(1,22,47,30,200,25,"special"),
    BLOOD_CIRCLE(1,8,60,30,260,35,"special"),
    GREAT_HARVEST(1,38,64,36,360,50,"attack"),
    RAISE_GIANTS(2,0,60,32,560,0,"special"),
    DARK_ORB(2,14,39,20,60,0,"special"),
    DARK_BARRAGE(2,8,62,20,140,0,"special"),
    POISON_BLIGHT(2,10,50,28,200,0,"special"),
    DARK_VEIL(2,0,45,24,280,0,"special"),
    NECROMANCER_BEAM(2,18,58,34,180,0,"attack"),
    DARK_GATES(2,9,65,30,240,0,"special"),
    COMMAND_GIANTS(2,0,44,26,360,0,"special"),
    CHAIN_AXE(3,20,58,24,160,0,"special"),
    AXE_COMBO(3,14,64,20,140,0,"attack"),
    BONE_CRUSH(3,34,46,26,140,0,"attack"),
    AXE_WHIRL(3,16,58,24,180,0,"attack"),
    SPACE_CUT(3,24,44,23,120,0,"attack"),
    EARTH_RIFT(3,28,55,33,200,0,"attack"),
    SPACE_DASH(3,22,42,20,100,0,"attack"),
    REALITY_RUPTURE(3,12,66,34,280,0,"special"),
    RAISE_WARRIORS(3,0,52,30,480,0,"special"),
    DEFILED_STRIKE(4,34,36,19,48,0,"attack"),
    ROYAL_GUARD(4,0,80,10,180,0,"special"),
    COUNTER(4,36,42,22,160,0,"attack"),
    SHIELD_BASH(4,18,42,22,120,0,"special"),
    CRIMSON_CUT(4,26,45,25,140,0,"attack"),
    DARK_CUT(4,18,48,25,160,0,"attack"),
    SPACE_SPLIT(4,32,52,30,200,0,"attack"),
    VERDICT(4,36,68,36,400,0,"attack"),
    RAISE_HOST(4,0,62,34,600,0,"special");
    public final int phase,damage,duration,impact,cooldown,cost;
    public final String clip;
    KoscheiSkill(int phase,int damage,int duration,int impact,int cooldown,int cost,String clip){
        this.phase=phase;this.damage=damage;this.duration=duration;this.impact=impact;this.cooldown=cooldown;this.cost=cost;this.clip=clip;
    }
    public boolean summon(){return this==RAISE_SKELETONS||this==RAISE_GIANTS||this==RAISE_WARRIORS||this==RAISE_HOST;}
    public boolean close(){return switch(this){
        case HARVEST,REAPER_SWEEP,GREAT_HARVEST,AXE_COMBO,BONE_CRUSH,AXE_WHIRL,DEFILED_STRIKE,COUNTER,SHIELD_BASH -> true;
        default -> false;
    };}
    public boolean allowed(int p,double d,float blood){return phase==p&&blood>=cost&&d<=(close()?6:this==CHAIN_AXE?16:32);}
    public static KoscheiSkill byId(int i){return i>=0&&i<values().length?values()[i]:NONE;}
}
