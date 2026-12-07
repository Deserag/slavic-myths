package org.slavicmyths.entity.boss;

/** Presentation math only: legacy health labels use two distinct rounding policies. */
public final class BossHealthDisplay {
    private BossHealthDisplay() {}

    public static String direct(double current, double maximum) {
        if (!Double.isFinite(maximum) || maximum < 0) maximum = 0;
        if (!Double.isFinite(current)) current = 0;
        return "  " + (long) Math.ceil(Math.clamp(current, 0, maximum))
                + " / " + Math.round(maximum) + " HP";
    }

    public static String progress(float progress, double maximum) {
        long current = Math.max(0, Math.round(progress * maximum));
        return "  " + current + " / " + Math.round(maximum) + " HP";
    }
}
