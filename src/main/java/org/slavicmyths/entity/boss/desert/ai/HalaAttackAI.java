package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.BooleanSupplier;
import static org.slavicmyths.entity.boss.desert.rules.HalaRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class HalaAttackAI {
    private HalaAttackAI() {}

    public static int choose(double dist, int phase, int sequence, int[] cd, BooleanSupplier onGround) {
   int a=IDLE;
   if(dist<=5&&cd[CLAW]==0)a=CLAW;
   else if(dist<=12&&cd[FLASH]==0)a=FLASH;
   else if(phase==3&&dist<=30&&cd[ULTIMATE]==0&&sequence>=3&&sequence%5==0)a=ULTIMATE;
   else if(phase>=2&&dist>=7&&dist<=12&&cd[DIVE]==0&&sequence>=4&&sequence%6==0&&onGround.getAsBoolean())a=DIVE;
   else {int[] spells={VOLLEY,BEAM,PILLARS,ORB};for(int i=0;i<spells.length;i++){int k=spells[(sequence+i)%spells.length];if(cd[k]==0&&dist<= (k==BEAM?40:32)){a=k;break;}}}
        return a;
    }
}
