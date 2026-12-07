package org.slavicmyths.storage;

/** Shared drying parameters and pure calculations for recipes, saves and rendering. */
public final class DryingRules {
    public static final int SLOT_COUNT = 4;
    public static final int MAX_DURATION_TICKS = 120000;
    private static final int FIRST_STAGE_PERCENT = 40;
    private static final int SECOND_STAGE_PERCENT = 80;

    private DryingRules() {}

    public static int stage(boolean empty, int progress, int duration) {
        if (empty) {
            return 0;
        }
        if (duration == 0) {
            return 4;
        }
        int percent = progress * 100 / duration;
        return percent < FIRST_STAGE_PERCENT ? 1 : percent < SECOND_STAGE_PERCENT ? 2 : 3;
    }

    public static int savedDuration(int duration) {
        return Math.max(0, Math.min(MAX_DURATION_TICKS, duration));
    }

    public static int savedProgress(int progress, int duration) {
        return Math.max(0, Math.min(duration, progress));
    }
}
