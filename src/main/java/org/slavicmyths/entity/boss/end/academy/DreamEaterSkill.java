package org.slavicmyths.entity.boss.end.academy;
public enum DreamEaterSkill {
    IDLE(1,1,0),BOOK(1,64,100),SONG(1,100,150),FEAR(1,76,150),DARKNESS(1,60,130),MIRROR(2,70,220),SHOTS(2,70,200),THREADS(2,80,150),NIGHTMARE(3,100,200),RESONANCE(3,120,280),DEATH(1,100,0);
    public final int phase,duration,cooldown;
    DreamEaterSkill(int p,int d,int c){phase=p;duration=d;cooldown=c;}
    public boolean attack(){return this!=IDLE&&this!=DEATH;}
    public static DreamEaterSkill byId(int i){return i>=0&&i<values().length?values()[i]:IDLE;}
    public static int phase(float hp,float max){return hp>max*.7F?1:hp>max*.35F?2:3;}
}
