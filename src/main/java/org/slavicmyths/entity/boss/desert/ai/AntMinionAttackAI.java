package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.BooleanSupplier;
import static org.slavicmyths.entity.boss.desert.rules.AntRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class AntMinionAttackAI {
    private AntMinionAttackAI() {}

    public static int choose(boolean flying, int rest, double d, BooleanSupplier onGround, BooleanSupplier sight) {
        if(flying&&onGround.getAsBoolean())return TAKEOFF;
        if(rest==0&&sight.getAsBoolean()&&(flying?d<12:d<2.1))return flying?DIVE:BITE;
        return IDLE;
    }
}
