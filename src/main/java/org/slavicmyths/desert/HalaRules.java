package org.slavicmyths.desert;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class HalaRules {
    private HalaRules() {}

    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.HalaRules.IDLE;
    public static final int WALK = org.slavicmyths.entity.boss.desert.rules.HalaRules.WALK;
    public static final int BEAM = org.slavicmyths.entity.boss.desert.rules.HalaRules.BEAM;
    public static final int VOLLEY = org.slavicmyths.entity.boss.desert.rules.HalaRules.VOLLEY;
    public static final int ORB = org.slavicmyths.entity.boss.desert.rules.HalaRules.ORB;
    public static final int PILLARS = org.slavicmyths.entity.boss.desert.rules.HalaRules.PILLARS;
    public static final int FLASH = org.slavicmyths.entity.boss.desert.rules.HalaRules.FLASH;
    public static final int DIVE = org.slavicmyths.entity.boss.desert.rules.HalaRules.DIVE;
    public static final int CLAW = org.slavicmyths.entity.boss.desert.rules.HalaRules.CLAW;
    public static final int ULTIMATE = org.slavicmyths.entity.boss.desert.rules.HalaRules.ULTIMATE;
    public static final int HURT = org.slavicmyths.entity.boss.desert.rules.HalaRules.HURT;
    public static final int DEATH = org.slavicmyths.entity.boss.desert.rules.HalaRules.DEATH;
    public static final int[] LENGTH = org.slavicmyths.entity.boss.desert.rules.HalaRules.LENGTH;
    public static final int[] RELEASE = org.slavicmyths.entity.boss.desert.rules.HalaRules.RELEASE;
    public static final int[] COOLDOWN = org.slavicmyths.entity.boss.desert.rules.HalaRules.COOLDOWN;
    public static final float HP = org.slavicmyths.entity.boss.desert.rules.HalaRules.HP;
    public static final double AURA_RADIUS = org.slavicmyths.entity.boss.desert.rules.HalaRules.AURA_RADIUS;
    public static final int AURA_DELAY = org.slavicmyths.entity.boss.desert.rules.HalaRules.AURA_DELAY;

    public static boolean auraPulse(int elapsed) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.auraPulse(elapsed);
    }

    public static int phase(float health) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.phase(health);
    }

    public static int stage(int heat) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.stage(heat);
    }

    public static int addHeat(int heat, int amount) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.addHeat(heat, amount);
    }

    public static int cool(int heat, boolean water) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.cool(heat, water);
    }

    public static float outgoing(int stage, float roll) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.outgoing(stage, roll);
    }

    public static float healing(int stage) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.healing(stage);
    }

    public static float vulnerability(int stage) {
        return org.slavicmyths.entity.boss.desert.rules.HalaRules.vulnerability(stage);
    }
}
