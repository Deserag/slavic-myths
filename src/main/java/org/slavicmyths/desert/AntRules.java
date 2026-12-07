package org.slavicmyths.desert;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class AntRules {
    private AntRules() {}

    public static final int LEVEL = org.slavicmyths.entity.boss.desert.rules.AntRules.LEVEL;
    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.AntRules.IDLE;
    public static final int WALK = org.slavicmyths.entity.boss.desert.rules.AntRules.WALK;
    public static final int BITE = org.slavicmyths.entity.boss.desert.rules.AntRules.BITE;
    public static final int LEGS = org.slavicmyths.entity.boss.desert.rules.AntRules.LEGS;
    public static final int ABDOMEN = org.slavicmyths.entity.boss.desert.rules.AntRules.ABDOMEN;
    public static final int SUMMON = org.slavicmyths.entity.boss.desert.rules.AntRules.SUMMON;
    public static final int AIR_SUMMON = org.slavicmyths.entity.boss.desert.rules.AntRules.AIR_SUMMON;
    public static final int PHEROMONE = org.slavicmyths.entity.boss.desert.rules.AntRules.PHEROMONE;
    public static final int HURT = org.slavicmyths.entity.boss.desert.rules.AntRules.HURT;
    public static final int DEATH = org.slavicmyths.entity.boss.desert.rules.AntRules.DEATH;
    public static final int EMERGE = org.slavicmyths.entity.boss.desert.rules.AntRules.EMERGE;
    public static final int TAKEOFF = org.slavicmyths.entity.boss.desert.rules.AntRules.TAKEOFF;
    public static final int FLIGHT = org.slavicmyths.entity.boss.desert.rules.AntRules.FLIGHT;
    public static final int DIVE = org.slavicmyths.entity.boss.desert.rules.AntRules.DIVE;
    public static final int LAND = org.slavicmyths.entity.boss.desert.rules.AntRules.LAND;
    public static final int QUEEN = org.slavicmyths.entity.boss.desert.rules.AntRules.QUEEN;
    public static final int WORKER = org.slavicmyths.entity.boss.desert.rules.AntRules.WORKER;
    public static final int FLYING = org.slavicmyths.entity.boss.desert.rules.AntRules.FLYING;
    public static final double QUEEN_HP = org.slavicmyths.entity.boss.desert.rules.AntRules.QUEEN_HP;
    public static final double WORKER_HP = org.slavicmyths.entity.boss.desert.rules.AntRules.WORKER_HP;
    public static final double FLYING_HP = org.slavicmyths.entity.boss.desert.rules.AntRules.FLYING_HP;

    public static int phase(float fraction) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.phase(fraction);
    }

    public static int duration(int a) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.duration(a);
    }

    public static int impact(int a) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.impact(a);
    }

    public static int cooldown(int a, int phase) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.cooldown(a, phase);
    }

    public static int count(boolean flying, int phase) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.count(flying, phase);
    }

    public static int cap(boolean flying, int phase) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.cap(flying, phase);
    }

    public static float damage(int a) {
        return org.slavicmyths.entity.boss.desert.rules.AntRules.damage(a);
    }
}
