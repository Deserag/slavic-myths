package org.slavicmyths.entity.boss.targeting;

/** Pure scoring policy; clocks, target selection and callbacks remain in BossThreat. */
final class BossThreatScoring {
    private BossThreatScoring() {}

    static double decay(double score, long now, long last) {
        return score * Math.pow(.5, Math.max(0, now - last) / 160D);
    }

    static double credit(double score, double amount) {
        return Math.min(100000, score + amount);
    }

    static double livingDamage(double score, float damage, boolean projectile) {
        return credit(score, damage * (projectile ? 1.5 : 1));
    }

    static boolean exceedsLivingSwitch(double highest, double baseline) {
        return highest > Math.max(4, baseline * 1.3 + 2);
    }

    static boolean exceedsPlayerSwitch(double highest, double baseline) {
        return highest > Math.max(12, baseline * 1.3 + 5);
    }
}
