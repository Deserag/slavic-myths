package org.slavicmyths.entity.boss.badlands.ai;

import java.util.function.*;
import static org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules.*;

 /** Pure attack selection; the native entity owns execution and encounter state. */
public final class GoldLizardAttackAI {
    private GoldLizardAttackAI() {}

    public static BadlandsAttackChoice choose(int sequence, double d, IntSupplier phase, long[] ready, LongSupplier now, BooleanSupplier sight) {
        int[] order={BITE,TAIL,CHARGE,QUAKE,BURROW,SCALES,RIFT};
  for(int i=0;i<order.length;i++){int a=order[Math.floorMod(sequence+i,order.length)];double reach=switch(a){case BITE->6;case TAIL->7;case CHARGE->24;case QUAKE->12;case BURROW->28;case SCALES->20;case RIFT->18;default->0;};
   if(allowed(a,phase.getAsInt())&&ready[a]<=now.getAsLong()&&d<=reach&&(a==BURROW||sight.getAsBoolean())&&(a!=CHARGE||d>5)&&(a!=SCALES||d>6)){return new BadlandsAttackChoice(a,i+1);}}
        return new BadlandsAttackChoice(IDLE,0);
    }
}
