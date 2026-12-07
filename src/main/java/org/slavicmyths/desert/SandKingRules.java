package org.slavicmyths.desert;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class SandKingRules {
    private SandKingRules() {}

    public static final int LEVEL = org.slavicmyths.entity.boss.desert.rules.SandKingRules.LEVEL;
    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.SandKingRules.IDLE;
    public static final int WALK = org.slavicmyths.entity.boss.desert.rules.SandKingRules.WALK;
    public static final int STING = org.slavicmyths.entity.boss.desert.rules.SandKingRules.STING;
    public static final int CLAW = org.slavicmyths.entity.boss.desert.rules.SandKingRules.CLAW;
    public static final int JUMP = org.slavicmyths.entity.boss.desert.rules.SandKingRules.JUMP;
    public static final int COMBO = org.slavicmyths.entity.boss.desert.rules.SandKingRules.COMBO;
    public static final int SLAM = org.slavicmyths.entity.boss.desert.rules.SandKingRules.SLAM;
    public static final int[] COMBO_TICKS = org.slavicmyths.entity.boss.desert.rules.SandKingRules.COMBO_TICKS;

    public static int phase(float ratio) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.phase(ratio);
    }

    public static int duration(int a) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.duration(a);
    }

    public static int cooldown(int a, int phase) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.cooldown(a, phase);
    }

    public static int recovery(int a) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.recovery(a);
    }

    public static boolean canUse(int a, int phase) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.canUse(a, phase);
    }

    public static double speed(int phase) {
        return org.slavicmyths.entity.boss.desert.rules.SandKingRules.speed(phase);
    }
}
