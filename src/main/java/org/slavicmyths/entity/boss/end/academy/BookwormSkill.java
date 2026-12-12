package org.slavicmyths.entity.boss.end.academy;
public enum BookwormSkill {
    IDLE(1,100,0),MOVE(1,100,0),TURRETS(1,120,400),SWARM(1,100,220),PAGES(1,100,240),SHELVES(2,100,320),CAGE(2,120,360),
    BURROW(1,140,200),GRAB(2,140,360),WALL(1,140,260),CEILING(2,140,320),SWEEP(2,120,280),TRAIL(2,120,360),CORE(3,100,300),FUSION(1,300,0),DEATH(1,100,0);
    public final int phase,duration,cooldown;
    BookwormSkill(int phase,int duration,int cooldown){this.phase=phase;this.duration=duration;this.cooldown=cooldown;}
    public boolean travel(){return this==BURROW||this==GRAB||this==WALL||this==CEILING||this==FUSION;}
    public boolean attack(){return this!=IDLE&&this!=MOVE&&this!=DEATH;}
    public static BookwormSkill byId(int i){return i>=0&&i<values().length?values()[i]:IDLE;}
    public static int phase(float hp,float max){return hp>max*.65F?1:hp>max*.30F?2:3;}
}
