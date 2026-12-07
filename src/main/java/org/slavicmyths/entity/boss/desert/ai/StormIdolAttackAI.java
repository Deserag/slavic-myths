package org.slavicmyths.entity.boss.desert.ai;

import static org.slavicmyths.entity.boss.desert.rules.StormIdolRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class StormIdolAttackAI {
    private StormIdolAttackAI() {}

    public static int choose(double d, int phase, int[] cooldown, int sequence) {
   int a=IDLE;
   if(phase==3&&d<10&&cooldown[STORM]==0&&sequence%3==0)a=STORM;
   else if(phase>=2&&d<14&&cooldown[SLAM]==0&&sequence%3==1)a=SLAM;
   else if(d<14&&cooldown[UPDRAFT]==0&&sequence%3==2)a=UPDRAFT;
   else if(d<5&&cooldown[COMBO]==0)a=COMBO;
   else if(d<17&&cooldown[LAUNCH]==0)a=LAUNCH;
   else if(d<14&&cooldown[UPDRAFT]==0)a=UPDRAFT;
        return a;
    }
}
