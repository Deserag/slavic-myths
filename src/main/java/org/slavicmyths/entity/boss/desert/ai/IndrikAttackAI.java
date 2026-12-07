package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.IntSupplier;
import static org.slavicmyths.entity.boss.desert.rules.IndrikRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class IndrikAttackAI {
    private IndrikAttackAI() {}

    public static int choose(double d, IntSupplier phase, int[] cd, int sequence) {
   int a=IDLE;if(phase.getAsInt()>=2&&d<=20&&cd[BURROW]==0&&sequence%4==0)a=BURROW;else if(phase.getAsInt()>=2&&d<=10&&cd[QUAKE]==0&&sequence%3==0)a=QUAKE;else if(d<=6&&cd[CLAW]==0)a=CLAW;else if(d<=9&&cd[TAIL]==0)a=TAIL;else if(d>=5&&d<=24&&cd[CHARGE]==0)a=CHARGE;else if(phase.getAsInt()==3&&d<=12&&cd[ROAR]==0&&sequence%4==2)a=ROAR;else if(d<=24&&cd[MINERAL]==0)a=MINERAL;
        return a;
    }
}
