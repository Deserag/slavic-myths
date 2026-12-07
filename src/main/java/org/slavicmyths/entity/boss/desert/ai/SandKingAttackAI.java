package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.IntSupplier;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import static org.slavicmyths.entity.boss.desert.rules.SandKingRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class SandKingAttackAI {
    private SandKingAttackAI() {}

    public static int choose(double dist, int near, IntSupplier phase, IntPredicate ready, IntUnaryOperator roll) {
   if(phase.getAsInt()==3&&dist<=10&&ready.test(SLAM)&&(near>=2||roll.applyAsInt(5)==0)){return SLAM;}
   if(dist>6.5&&dist<=16&&ready.test(JUMP)){return JUMP;}
   if(dist<=6&&phase.getAsInt()>=2&&ready.test(COMBO)&&(near>1||roll.applyAsInt(4)==0)){return COMBO;}
   if(dist<=4.4&&ready.test(STING)){return STING;}
   if(dist<=6&&ready.test(CLAW)){return CLAW;}
        return IDLE;
    }
}
