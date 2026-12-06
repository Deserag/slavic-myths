package org.slavicmyths.desert;

import net.minecraft.world.phys.Vec3;

/** Compatibility facade; authoritative rules are in entity/boss/desert/rules. */
public final class StormIdolRules {
    private StormIdolRules() {}

    public static final int IDLE = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.IDLE;
    public static final int COMBO = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.COMBO;
    public static final int LAUNCH = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.LAUNCH;
    public static final int SLAM = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.SLAM;
    public static final int UPDRAFT = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.UPDRAFT;
    public static final int STORM = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.STORM;
    public static final int[] LENGTH = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.LENGTH;
    public static final int[] COOLDOWN = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.COOLDOWN;
    public static final float HP = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.HP;
    public static final float INTERNAL_HP = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.INTERNAL_HP;
    public static final float SCALE = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.SCALE;
    public static final int FISTS = org.slavicmyths.entity.boss.desert.rules.StormIdolRules.FISTS;

    public static int phase(float f) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.phase(f);
    }

    public static double smooth(double t) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.smooth(t);
    }

    public static double envelope(double t, double a, double b, double c, double d) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.envelope(t, a, b, c, d);
    }

    public static Vec3 rest(int i, float time) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.rest(i, time);
    }

    public static double bob(float time) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.bob(time);
    }

    public static Vec3 fist(int a, int i, float t, float time, Vec3 target) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.fist(a, i, t, time, target);
    }

    public static boolean active(int a, int i, int t) {
        return org.slavicmyths.entity.boss.desert.rules.StormIdolRules.active(a, i, t);
    }
}
