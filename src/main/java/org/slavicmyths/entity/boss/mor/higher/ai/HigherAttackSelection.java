package org.slavicmyths.entity.boss.mor.higher.ai;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules;

/** Original higher-form attack priority, with short-circuit evaluation of native queries. */
public final class HigherAttackSelection {
    private HigherAttackSelection() {}

    public static int choose(BooleanSupplier groupSweep, BooleanSupplier cloud, BooleanSupplier near,
                             BooleanSupplier ranged, IntSupplier kind) {
        if (groupSweep.getAsBoolean()) {
            return HigherCombatRules.SWEEP;
        }
        if (cloud.getAsBoolean()) {
            return HigherCombatRules.CLOUD;
        }
        if (near.getAsBoolean()) {
            return HigherCombatRules.SWEEP;
        }
        if (ranged.getAsBoolean()) {
            return kind.getAsInt() == 5 ? HigherCombatRules.BEAM : HigherCombatRules.EMBER;
        }
        return 0;
    }
}
