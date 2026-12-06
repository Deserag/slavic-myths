package org.slavicmyths.entity.boss.serpent.poloz.rules;

/** Static production balance and pure combat rules. Health and damage are HP; time is ticks. */
public final class PolozRules {
    public static final int MAX_HEALTH = 3000;
    public static final double BASE_MOVEMENT_SPEED = 0.23;
    public static final double WATER_MOVEMENT_SPEED = 0.18;
    public static final double KNOCKBACK_RESISTANCE = 1;
    public static final double FOLLOW_RANGE = 80;
    public static final int BASE_DAMAGE = 26;

    private static final int PHASE_TWO_HEALTH = 2100;
    private static final int PHASE_THREE_HEALTH = 900;

    // Immutable to callers; avoid constructing a new array for each cooldown lookup.
    private static final int[] BITE_COOLDOWNS = {440, 360, 300};
    private static final int[] BURROW_COOLDOWNS = {600, 520, 440};
    private static final int[] RAIN_COOLDOWNS = {560, 460, 380};
    private static final int[] TAIL_COOLDOWNS = {360, 320, 280};

    private PolozRules() {}

    public static int phase(float hp) {
        return hp <= PHASE_THREE_HEALTH ? 3 : hp <= PHASE_TWO_HEALTH ? 2 : 1;
    }

    public static float multiplier(int phase, int segment, boolean scar) {
        return 1;
    }

    public static float damage(int skill) {
        return BASE_DAMAGE * switch (skill) {
            case 1 -> 1f;
            case 2 -> 1.35f;
            case 3 -> .8f;
            case 4 -> .7f;
            case 5 -> .65f;
            default -> 0f;
        };
    }

    public static double movementSpeed(boolean surfaceWater, int phase) {
        return (surfaceWater ? WATER_MOVEMENT_SPEED : BASE_MOVEMENT_SPEED)
                * (phase == 1 ? 1 : phase == 2 ? 1.1 : 1.2);
    }

    public static float width(int i) {
        return i < 20 ? (float) (3.1 + .8 * Math.sin(i * Math.PI / 20)) : (float) (2.2 - (i - 20) * .4);
    }

    public static double offset(int i) {
        return i < 20 ? 3.0 + i * 1.5 : 33 + (i - 20) * 1.0;
    }

    public static int cooldown(int skill, int phase) {
        return switch (skill) {
            case 1 -> BITE_COOLDOWNS[phase - 1];
            case 2 -> BURROW_COOLDOWNS[phase - 1];
            case 3 -> RAIN_COOLDOWNS[phase - 1];
            case 4 -> TAIL_COOLDOWNS[phase - 1];
            case 5 -> 1100;
            default -> phase == 3 ? 700 : 900;
        };
    }
}
