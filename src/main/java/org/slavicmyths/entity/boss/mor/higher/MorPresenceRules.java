package org.slavicmyths.entity.boss.mor.higher;

import org.slavicmyths.entity.boss.mor.higher.rules.HigherPresenceRules;

/** Compatibility facade for the original passive presence rules. */
public final class MorPresenceRules {
    public static final int SAMPLE_TICKS = HigherPresenceRules.SAMPLE_TICKS;
    public static final int DWELL_TICKS = HigherPresenceRules.DWELL_TICKS;
    public static final int PERIOD_TICKS = HigherPresenceRules.PERIOD_TICKS;
    public static final int AIR_GRACE_TICKS = HigherPresenceRules.AIR_GRACE_TICKS;
    public static final double RADIUS = HigherPresenceRules.RADIUS;
    public static final double HEIGHT = HigherPresenceRules.HEIGHT;
    public static boolean near(double dx, double dy, double dz) { return HigherPresenceRules.near(dx, dy, dz); }
    public static boolean ready(long now, long entered) { return HigherPresenceRules.ready(now, entered); }
    public static boolean retainInAir(long now, long lastGround) { return HigherPresenceRules.retainInAir(now, lastGround); }
    public static boolean mayHit(long now, long next) { return HigherPresenceRules.mayHit(now, next); }
    private MorPresenceRules() {}
}
