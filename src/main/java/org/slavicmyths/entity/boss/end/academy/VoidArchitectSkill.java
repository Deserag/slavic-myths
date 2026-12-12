package org.slavicmyths.entity.boss.end.academy;
public enum VoidArchitectSkill {
    IDLE(-1,1,0,0),SWITCH(-1,40,0,0),
    DAGGER_COMBO(0,40,100,4),BACKSTAB(0,36,180,22),DAGGER_THROW(0,40,140,32),
    SWORD_SWEEP(1,40,120,5),SWORD_WAVE(1,42,160,30),PARRY(1,46,240,5),
    HAMMER_LIFT(2,44,160,6),HAMMER_CRUSH(2,50,200,5),HAMMER_WAVE(2,52,160,22),
    AXE_SPIN(3,44,120,6),AXE_BREAK(3,44,180,5),AXE_THROW(3,48,160,32),
    SPEAR_RUSH(4,40,120,14),SPEAR_THRUST(4,48,140,7),SPEAR_THROW(4,48,180,40),
    STAFF_BEAM(5,64,160,36),STAFF_RIFT(5,52,200,32),STAFF_TRAP(5,60,240,30),
    TENTACLES(-1,54,240,18),HOMING(-1,48,200,40),WINGS(-1,46,300,40),
    ARSENAL(-2,106,0,48),MOR_STORM(-2,108,0,40),COLLAPSE(-2,100,0,40),DEATH(-1,80,0,0);
    public final int stance,duration,cooldown;public final double range;
    VoidArchitectSkill(int s,int d,int c,double r){stance=s;duration=d;cooldown=c;range=r;}
    public boolean major(){return stance==-2;}
    public boolean attack(){return this!=IDLE&&this!=SWITCH&&this!=DEATH;}
    public static VoidArchitectSkill byId(int i){return i>=0&&i<values().length?values()[i]:IDLE;}
    public static int nextStance(int current,int roll){return (current+1+Math.floorMod(roll,5))%6;}
}
