package org.slavicmyths.desert;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class LamyaRules {
    private LamyaRules() {}

    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.LamyaRules.IDLE;
    public static final int WALK = org.slavicmyths.entity.boss.desert.rules.LamyaRules.WALK;
    public static final int RUN = org.slavicmyths.entity.boss.desert.rules.LamyaRules.RUN;
    public static final int FIRE = org.slavicmyths.entity.boss.desert.rules.LamyaRules.FIRE;
    public static final int SOLAR = org.slavicmyths.entity.boss.desert.rules.LamyaRules.SOLAR;
    public static final int WIND = org.slavicmyths.entity.boss.desert.rules.LamyaRules.WIND;
    public static final int CLAW = org.slavicmyths.entity.boss.desert.rules.LamyaRules.CLAW;
    public static final int SWEEP = org.slavicmyths.entity.boss.desert.rules.LamyaRules.SWEEP;
    public static final int STING = org.slavicmyths.entity.boss.desert.rules.LamyaRules.STING;
    public static final int DROUGHT = org.slavicmyths.entity.boss.desert.rules.LamyaRules.DROUGHT;
    public static final int FIRE_WIND = org.slavicmyths.entity.boss.desert.rules.LamyaRules.FIRE_WIND;
    public static final int SUN_WIND = org.slavicmyths.entity.boss.desert.rules.LamyaRules.SUN_WIND;
    public static final int FIRE_SUN = org.slavicmyths.entity.boss.desert.rules.LamyaRules.FIRE_SUN;
    public static final int ULTIMATE = org.slavicmyths.entity.boss.desert.rules.LamyaRules.ULTIMATE;
    public static final int SPAWN = org.slavicmyths.entity.boss.desert.rules.LamyaRules.SPAWN;
    public static final int PHASE = org.slavicmyths.entity.boss.desert.rules.LamyaRules.PHASE;
    public static final int HURT = org.slavicmyths.entity.boss.desert.rules.LamyaRules.HURT;
    public static final int DEATH = org.slavicmyths.entity.boss.desert.rules.LamyaRules.DEATH;
    public static final int[] LENGTH = org.slavicmyths.entity.boss.desert.rules.LamyaRules.LENGTH;
    public static final int[] COOLDOWN = org.slavicmyths.entity.boss.desert.rules.LamyaRules.COOLDOWN;
    public static final String[] SOUND = org.slavicmyths.entity.boss.desert.rules.LamyaRules.SOUND;
    public static final float HP = org.slavicmyths.entity.boss.desert.rules.LamyaRules.HP;
    public static final float INTERNAL_HP = org.slavicmyths.entity.boss.desert.rules.LamyaRules.INTERNAL_HP;

    public static int phase(float fraction) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.phase(fraction);
    }

    public static boolean attack(int a) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.attack(a);
    }

    public static int mask(int a) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.mask(a);
    }

    public static boolean active(int a, int age) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.active(a, age);
    }

    public static int release(int a) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.release(a);
    }

    public static int end(int a) {
        return org.slavicmyths.entity.boss.desert.rules.LamyaRules.end(a);
    }
}
