package org.slavicmyths.entity.boss.desert.ai;

import java.util.function.IntSupplier;
import static org.slavicmyths.entity.boss.desert.rules.LamyaRules.*;

/** Attack selection only; entity retains target acquisition and native execution. */
public final class LamyaAttackAI {
    private LamyaAttackAI() {}

    public static int choose(int p, int sequence, int[] cooldown, double d, IntSupplier stagger) {
   int[] choices=p==3?new int[]{ULTIMATE,FIRE_WIND,SUN_WIND,FIRE_SUN,DROUGHT,FIRE,SOLAR,WIND,CLAW,SWEEP,STING}:p==2?new int[]{FIRE_WIND,SUN_WIND,FIRE_SUN,DROUGHT,FIRE,SOLAR,WIND,CLAW,SWEEP,STING}:new int[]{FIRE,SOLAR,WIND,CLAW,SWEEP,STING};
   for(int i=0;i<choices.length;i++){int a=choices[(sequence+i)%choices.length];if(cooldown[a]>0||(mask(a)&stagger.getAsInt())!=0||((a==CLAW||a==STING)&&d>3.5)||(a==SWEEP&&d>5))continue;return a;}
        return IDLE;
    }
}
