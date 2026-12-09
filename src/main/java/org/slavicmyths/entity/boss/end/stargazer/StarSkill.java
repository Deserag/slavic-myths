package org.slavicmyths.entity.boss.end.stargazer;

/** Stable network IDs. Durations/cooldowns are server ticks, not renderer frame counts. */
public enum StarSkill {
    NONE(1,0,1,0,0,false),
    SLASH(1,8,18,38,22,true),
    COMBO(1,8,40,140,12,true),
    SKY_CUT(1,24,44,240,36,true),
    RING_CUT(1,18,43,200,26,true),
    DASH(1,14,30,160,24,true),
    METEORS(1,20,60,120,12,false),
    GREAT_METEOR(2,64,100,700,65,false),
    GRAVITY(2,24,84,360,0,false),
    SHIFT(2,24,72,440,0,false),
    BLACK_HOLE(2,24,120,500,40,false),
    CONSTELLATION(2,36,64,400,22,false),
    ECLIPSE(3,24,120,800,24,false),
    EXECUTION(3,26,90,420,32,true),
    PORTAL_CUT(3,30,64,420,24,true),
    ORBITS(3,24,108,540,20,false),
    APOCALYPSE(3,72,126,1000,65,false);
    public final int phase,windup,duration,cooldown,damage;
    public final boolean sword;
    StarSkill(int phase,int windup,int duration,int cooldown,int damage,boolean sword){
        this.phase=phase;this.windup=windup;this.duration=duration;this.cooldown=cooldown;this.damage=damage;this.sword=sword;
    }
    public String animationName(){return this==NONE?"idle":name().toLowerCase(java.util.Locale.ROOT);}
    public static StarSkill byId(int id){return id>=0&&id<values().length?values()[id]:NONE;}
    public static int phase(float hp,float max){return hp>max*.65F?1:hp>max*.30F?2:3;}
    public boolean allowed(int p,double distance){
        if(this==NONE||p<phase)return false;
        return switch(this){
            case SLASH,COMBO -> distance<=8;
            case RING_CUT -> distance<=13;
            case DASH -> distance>=6&&distance<=22;
            default -> true;
        };
    }
    public boolean heavy(){return switch(this){case GREAT_METEOR,GRAVITY,SHIFT,BLACK_HOLE,ECLIPSE,EXECUTION,ORBITS,APOCALYPSE->true;default->false;};}
}
