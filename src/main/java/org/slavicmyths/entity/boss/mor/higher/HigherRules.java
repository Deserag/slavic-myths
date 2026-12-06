package org.slavicmyths.entity.boss.mor.higher;

import org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules;

/** Compatibility facade for the original public arena-rule owner. */
public final class HigherRules {
    public static final int MAX_ZONES = HigherCombatRules.MAX_ZONES;
    public static boolean phase2(float hp, float max) { return HigherCombatRules.phase2(hp, max); }
    public static int groundPeriod(int kind, boolean phase) { return HigherCombatRules.groundPeriod(kind, phase); }
    public static int life(boolean cloud) { return HigherCombatRules.life(cloud); }
    public static boolean harms(boolean cloud, int exposure) { return HigherCombatRules.harms(cloud, exposure); }
    public static boolean ember(int tick) { return HigherCombatRules.ember(tick); }
    private HigherRules() {}
}
