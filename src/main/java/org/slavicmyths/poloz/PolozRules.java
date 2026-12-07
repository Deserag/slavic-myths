package org.slavicmyths.poloz;

/** Compatibility API: canonical balance and geometry rules live with the entity family. */
public final class PolozRules {
    public static final int MAX_HEALTH = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.MAX_HEALTH;
    public static final double BASE_MOVEMENT_SPEED = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.BASE_MOVEMENT_SPEED;
    public static final double WATER_MOVEMENT_SPEED = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.WATER_MOVEMENT_SPEED;
    public static final double KNOCKBACK_RESISTANCE = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.KNOCKBACK_RESISTANCE;
    public static final double FOLLOW_RANGE = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.FOLLOW_RANGE;
    public static final int BASE_DAMAGE = org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.BASE_DAMAGE;
    private PolozRules() {}
    public static int phase(float hp) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.phase(hp); }
    public static float multiplier(int phase, int segment, boolean scar) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.multiplier(phase, segment, scar); }
    public static float damage(int skill) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.damage(skill); }
    public static double movementSpeed(boolean surfaceWater, int phase) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.movementSpeed(surfaceWater, phase); }
    public static float width(int i) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.width(i); }
    public static double offset(int i) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.offset(i); }
    public static int cooldown(int skill, int phase) { return org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules.cooldown(skill, phase); }
}
