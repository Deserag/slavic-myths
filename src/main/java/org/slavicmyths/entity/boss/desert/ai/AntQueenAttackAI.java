package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.DoubleSupplier;
import static org.slavicmyths.entity.boss.desert.rules.AntRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class AntQueenAttackAI {
    private AntQueenAttackAI() {}

    public static int chooseColony(double dist, int p, int[] cd, long ground, long air, int colonySize) {
   if(dist<=24&&cd[SUMMON]==0&&ground<cap(false,p)){return SUMMON;}
   if(dist<=24&&p>=2&&cd[AIR_SUMMON]==0&&air<cap(true,p)){return AIR_SUMMON;}
   if(dist<=24&&p>=2&&cd[PHEROMONE]==0&&colonySize>=5){return PHEROMONE;}
        return IDLE;
    }

    public static int chooseMelee(double dist, int[] cd, DoubleSupplier rearDot) {
   if(dist<=4.5&&rearDot.getAsDouble()<-1&&cd[ABDOMEN]==0){return ABDOMEN;}
   if(dist<=4&&cd[BITE]==0){return BITE;}
   if(dist<=4&&cd[LEGS]==0){return LEGS;}
        return IDLE;
    }
}
