package org.slavicmyths.marine.cursedship.boss;

/** Timings are server ticks, including recovery. */
public enum HelmsmanSkill {
    NONE(1,0), COMBO(48,35), SWEEP(32,180), CHAIN(30,280), DASH(24,240),
    BREAK_GUARD(40,360), ORDER(30,600), COUNTER(40,320), PARRY(36,180),
    HARPOON(30,60), HOOK(32,240), VOLLEY(36,200), SOULS(40,320), VORTEX(130,400),
    RAIN(65,360), SHIFT(26,200), WARD(30,600), TRAP(50,280), BOARDING(60,320),
    DEAD_SEA(100,400), CREW(40,600), OATH(32,600), SKY(48,280),
    VENGEANCE(80,240), LAMENT(80,240), ENRAGE(30,0);
    public final int duration,cooldown;
    HelmsmanSkill(int duration,int cooldown){this.duration=duration;this.cooldown=cooldown;}
    public static HelmsmanSkill byId(int i){return i>=0&&i<values().length?values()[i]:NONE;}
}
