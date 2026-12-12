package org.slavicmyths.entity.boss.end.academy;
public enum ArchalchemistSkill {
    IDLE(1),RETREAT(28),POISON(42),MOR(42),SLOW(42),BLAST(42),HEAL(45),STRENGTH(45),GLOVE(45),SUMMON(50),SLASH(34),THROW(46),RUSH(38),TAIL(36),BITE(28),CLAW(34),JUMP(44),GRAB(40),SMASH(44),FRENZY(54),UPPERCUT(32),CHASE(48),TRANSFORM(48),DEATH(80);
    public final int duration;
    ArchalchemistSkill(int ticks){duration=ticks;}
    public static ArchalchemistSkill byId(int i){return i>=0&&i<values().length?values()[i]:IDLE;}
    public static int phase(float hp,float max){return hp>max*.8F?1:hp>max*.5F?2:3;}
    public boolean flask(){return this==POISON||this==MOR||this==SLOW||this==BLAST||this==HEAL||this==STRENGTH;}
    public boolean moving(){return this==RUSH||this==JUMP||this==CHASE||this==RETREAT;}
}
