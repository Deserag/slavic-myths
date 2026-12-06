package org.slavicmyths.entity.boss.shared;

/** Health-ratio phase selection for the desert bosses with descending strict thresholds. */
public final class DesertPhaseRules {
    private DesertPhaseRules() {}

    public static int phase(float fraction) {
        return fraction > .70F ? 1 : fraction > .35F ? 2 : 3;
    }
}
