package org.slavicmyths.entity.boss.end.academy;
public enum PrimordialMorSkill {
    IDLE(1,0,0,0),PAW(48,80,40,20),CRUSH(64,240,80,28),TAIL(56,140,60,16),BITES(68,160,50,9),GRAB(70,300,70,22),BREATH(64,200,50,14),GROWTH(60,240,50,12),SHED(70,400,60,10),RUSH(66,200,70,20),SPIRITS(54,700,50,0),ZOMBIES(54,700,50,0),INFECTION(110,0,100,16),SPLIT(150,0,100,10),DEATH(100,0,0,0);
    public final int duration,cooldown,recovery,damage;
    PrimordialMorSkill(int d,int c,int r,int a){duration=d;cooldown=c;recovery=r;damage=a;}
    public boolean major(){return this==INFECTION||this==SPLIT;}
    public static PrimordialMorSkill byId(int i){return i>=0&&i<values().length?values()[i]:IDLE;}
    public static int nextThreshold(int charge,boolean half){return !half&&charge>=50?50:half&&charge>=100?100:0;}
}
