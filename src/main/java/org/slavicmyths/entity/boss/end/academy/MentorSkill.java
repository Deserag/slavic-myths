package org.slavicmyths.entity.boss.end.academy;
public enum MentorSkill {
    NONE("idle",1,1,0,0),
    SLAM("slam",1,42,120,7),
    THRUST("thrust",1,50,100,9),
    PARRY("parry",1,66,280,8),
    LESSON("lesson",1,100,320,9),
    FISSURE("fissure",2,56,200,18),
    THROW("throw",2,72,240,48),
    CHAINS("chains",2,70,360,12),
    STUDENTS("students",2,64,800,24),
    WHIRL("whirl",2,80,320,7),
    TITAN("titan",3,66,300,18),
    EXECUTION("execution",3,60,400,9),
    ARSENAL("arsenal",3,88,360,48),
    RAGE("rage",3,80,700,10),
    FINAL("final",3,180,1100,24),
    MORGRAB("morgrab",2,60,300,12),
    ROOTS("roots",2,62,360,18),
    CORE("core",2,76,600,18),
    BREATH("breath",3,112,400,18),
    LIVING("living",3,100,700,15),
    AWAKENING("awakening",1,92,0,9),
    EPICENTER("epicenter",2,92,0,24),
    ABSOLUTE("absolute",3,344,0,24),
    MOR_EXECUTION("morExecution",2,102,600,14);
    public final String animation;public final int phase,duration,cooldown;public final double reach;
    MentorSkill(String animation,int phase,int duration,int cooldown,double reach){this.animation=animation;this.phase=phase;this.duration=duration;this.cooldown=cooldown;this.reach=reach;}
    public boolean charged(){return this==AWAKENING||this==EPICENTER||this==ABSOLUTE;}
    public static MentorSkill byId(int i){return i>=0&&i<values().length?values()[i]:NONE;}
    public static int phase(float hp,float max){return hp>max*.70F?1:hp>max*.30F?2:3;}
    public static MentorSkill special(int phase){return phase==1?AWAKENING:phase==2?EPICENTER:ABSOLUTE;}
}
