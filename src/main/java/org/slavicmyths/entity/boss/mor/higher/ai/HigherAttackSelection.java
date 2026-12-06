package org.slavicmyths.entity.boss.mor.higher.ai;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;

/** Original higher-form attack priority, with short-circuit evaluation of native queries. */
public final class HigherAttackSelection {
    private HigherAttackSelection() {}

    public static int choose(BooleanSupplier groupSweep, BooleanSupplier cloud, BooleanSupplier near,
                             BooleanSupplier ranged, IntSupplier kind) {
        if (groupSweep.getAsBoolean()) {
            return 11;
        }
        if (cloud.getAsBoolean()) {
            return 12;
        }
        if (near.getAsBoolean()) {
            return 11;
        }
        if (ranged.getAsBoolean()) {
            return kind.getAsInt() == 5 ? 10 : 13;
        }
        return 0;
    }
}
