package org.slavicmyths.entity.boss.end.sirin;

import java.util.Arrays;
import java.util.List;

/** Stable skill IDs are ordinal within this prototype; only phase and arena survive reload. */
public enum SirinSkill {
    NONE(0,0,0,0,Kind.WIND),
    WIND_WAVE(1,24,16,13,Kind.WIND), TORNADO(1,36,22,12,Kind.WIND),
    WIND_BLADES(1,30,18,14,Kind.WIND), WIND_PULL(2,42,28,12,Kind.WIND),
    VOID_SPHERE(2,38,24,16,Kind.VOID), VOID_RIFT(2,44,28,15,Kind.VOID),
    VOID_BEAM(2,40,26,19,Kind.VOID), ECLIPSE(3,60,35,20,Kind.VOID),
    WING_SLAP(1,24,15,15,Kind.WING), DOUBLE_FLAP(1,36,16,13,Kind.WING),
    WING_SPIN(2,36,22,16,Kind.WING), FEATHER_VOLLEY(1,32,20,12,Kind.WING),
    DIVE(1,36,23,19,Kind.WING), SIX_WING_STORM(3,58,22,17,Kind.WING),
    TRIDENT_THRUST(1,26,16,20,Kind.TRIDENT), TRIDENT_THROW(1,40,24,18,Kind.TRIDENT),
    TRIDENT_SPIN(1,34,22,16,Kind.TRIDENT), VOID_STORM(1,44,28,16,Kind.TRIDENT),
    TRIDENT_DIVE(1,38,25,22,Kind.TRIDENT),
    DOUBLE_THRUST(2,34,16,17,Kind.SPEAR), CROSS_SLASH(2,30,19,20,Kind.SPEAR),
    SPEAR_DANCE(2,50,18,14,Kind.SPEAR), SPEAR_DIVE(2,38,24,23,Kind.SPEAR),
    WIND_SPEAR(2,36,22,18,Kind.SPEAR), VOID_SPEAR(2,40,24,20,Kind.SPEAR),
    COLLISION(3,54,32,24,Kind.SPEAR), SONG(1,90,35,14,Kind.SONG);
    public enum Kind { WIND, VOID, WING, TRIDENT, SPEAR, SONG }
    public final int minimum,duration,impact,damage;
    public final Kind kind;
    SirinSkill(int min,int duration,int impact,int damage,Kind kind){this.minimum=min;this.duration=duration;this.impact=impact;this.damage=damage;this.kind=kind;}
    public static SirinSkill byId(int id){return id>=0&&id<values().length?values()[id]:NONE;}
    public static int phase(float hp,float max){return (double)hp*100<=max*30.0?3:(double)hp*100<=max*65.0?2:1;}
    public static List<SirinSkill> pool(int phase){return Arrays.stream(values()).filter(s->s!=NONE&&phase>=s.minimum&&(s.kind!=Kind.TRIDENT||phase==1)).toList();}
    public boolean hits(int tick){
        if(tick==impact)return true;
        return switch(this){
            case DOUBLE_FLAP,DOUBLE_THRUST->tick==impact+12;
            case SPEAR_DANCE,SIX_WING_STORM->tick==impact+12||tick==impact+24;
            case SONG->tick==impact+12||tick==impact+24||tick==impact+36||tick==impact+48;
            case TORNADO,VOID_RIFT->tick==impact+8;
            default->false;
        };
    }
    public boolean dive(){return this==DIVE||this==TRIDENT_DIVE||this==SPEAR_DIVE;}
}
