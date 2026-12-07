package org.slavicmyths.entity.boss.badlands.ai;

import java.util.function.*;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.*;

 /** Pure attack selection; the native entity owns execution and encounter state. */
public final class ClayGolemAttackAI {
    private ClayGolemAttackAI() {}

    public static BadlandsAttackChoice choose(int sequence, double d, IntSupplier phase, IntSupplier mask, int rebuilds, long[] ready, LongSupplier now, BooleanSupplier sight) {
        int[] order={SLAM,SWEEP,SPIKES,THROW,GRAB,QUAKE,BURIAL,MINIONS,REBUILD,WALL,BURST};
  for(int i=0;i<order.length;i++){
   int a=order[Math.floorMod(sequence+i,order.length)];double reach=switch(a){case SLAM,SWEEP->7;case QUAKE->16;case BURST->12;case SPIKES->18;case GRAB->16;case THROW,WALL,BURIAL->32;case MINIONS,REBUILD->24;default->0;};
   if(!allowed(a,phase.getAsInt(),mask.getAsInt(),rebuilds)||ready[a]>now.getAsLong()||d>reach||(!sight.getAsBoolean()&&a!=REBUILD&&a!=MINIONS)||a==THROW&&d<7||a==WALL&&d<10)continue;
   return new BadlandsAttackChoice(a,i+1);
  }
        return new BadlandsAttackChoice(IDLE,0);
    }
}
