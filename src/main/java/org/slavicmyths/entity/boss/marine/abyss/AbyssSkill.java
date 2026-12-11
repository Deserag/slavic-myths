package org.slavicmyths.entity.boss.marine.abyss;

/** Timings in ticks; all damage is pre-armor. Skills unlock cumulatively. */
public enum AbyssSkill {
    NONE(0,0,0,0,0),
    SWEEP(1,18,8,18,10), TRIDENTS(1,24,28,12,8), FLOOR_WAVE(1,30,18,20,15), VORTEX(1,32,72,22,18),
    WHIP(2,20,24,10,7), GRAB(2,26,24,26,18), TENTACLES(2,32,80,10,8), SUMMON(2,36,1,0,0),
    MOR_VORTEX(3,34,120,8,9), GAZE(3,30,80,8,7), CONTAGION(3,36,100,6,6), EXECUTION(3,32,30,38,22),
    UPRISING(4,36,64,16,10), STORM(4,30,48,14,9), HEART(4,100,12,45,30);
    public final int phase,warn,active,damage,pressure;
    AbyssSkill(int phase,int warn,int active,int damage,int pressure){this.phase=phase;this.warn=warn;this.active=active;this.damage=damage;this.pressure=pressure;}
    public int duration(){return warn+active+24;}
    public static int phase(float hp,float max){float fraction=hp/max;return fraction>.70F?1:fraction>.40F?2:fraction>.15F?3:4;}
    public boolean melee(){return this==SWEEP||this==WHIP||this==GRAB||this==EXECUTION;}
    public boolean shots(){return this==TRIDENTS||this==STORM;}
}
