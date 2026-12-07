package org.slavicmyths.desert;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class IndrikRules {
    private IndrikRules() {}

    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.IndrikRules.IDLE;
    public static final int WALK = org.slavicmyths.entity.boss.desert.rules.IndrikRules.WALK;
    public static final int RUN = org.slavicmyths.entity.boss.desert.rules.IndrikRules.RUN;
    public static final int CLAW = org.slavicmyths.entity.boss.desert.rules.IndrikRules.CLAW;
    public static final int TAIL = org.slavicmyths.entity.boss.desert.rules.IndrikRules.TAIL;
    public static final int QUAKE = org.slavicmyths.entity.boss.desert.rules.IndrikRules.QUAKE;
    public static final int BURROW = org.slavicmyths.entity.boss.desert.rules.IndrikRules.BURROW;
    public static final int CHARGE = org.slavicmyths.entity.boss.desert.rules.IndrikRules.CHARGE;
    public static final int MINERAL = org.slavicmyths.entity.boss.desert.rules.IndrikRules.MINERAL;
    public static final int ROAR = org.slavicmyths.entity.boss.desert.rules.IndrikRules.ROAR;
    public static final int ENRAGED = org.slavicmyths.entity.boss.desert.rules.IndrikRules.ENRAGED;
    public static final int DEATH = org.slavicmyths.entity.boss.desert.rules.IndrikRules.DEATH;
    public static final int HURT = org.slavicmyths.entity.boss.desert.rules.IndrikRules.HURT;
    public static final int[] LENGTH = org.slavicmyths.entity.boss.desert.rules.IndrikRules.LENGTH;
    public static final int[] RELEASE = org.slavicmyths.entity.boss.desert.rules.IndrikRules.RELEASE;
    public static final int[] COOLDOWN = org.slavicmyths.entity.boss.desert.rules.IndrikRules.COOLDOWN;
    public static final float HP = org.slavicmyths.entity.boss.desert.rules.IndrikRules.HP;
    public static final float INTERNAL_HP = org.slavicmyths.entity.boss.desert.rules.IndrikRules.INTERNAL_HP;
    public static final float SCALE = org.slavicmyths.entity.boss.desert.rules.IndrikRules.SCALE;

    public static float logicalHealth(float health, float max) {
        return org.slavicmyths.entity.boss.desert.rules.IndrikRules.logicalHealth(health, max);
    }

    public static float internalDamage(float amount, float max) {
        return org.slavicmyths.entity.boss.desert.rules.IndrikRules.internalDamage(amount, max);
    }

    public static int phase(float fraction) {
        return org.slavicmyths.entity.boss.desert.rules.IndrikRules.phase(fraction);
    }

    public static boolean underground(float p) {
        return org.slavicmyths.entity.boss.desert.rules.IndrikRules.underground(p);
    }

    public static int charges(int phase) {
        return org.slavicmyths.entity.boss.desert.rules.IndrikRules.charges(phase);
    }
}
