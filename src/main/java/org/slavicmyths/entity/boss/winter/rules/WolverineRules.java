package org.slavicmyths.entity.boss.winter.rules;

import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;

/** Immutable action IDs and exact ordered selection, timing and damage policy. */
public final class WolverineRules {
    private WolverineRules() {}
    public static final int IDLE=0, CLAWS=1, BITE=2, SWEEP=3, SPIKES=4, BURROW=5, GRIP=6, ROAR=7, RECOVERY=8;
    public static final float MAX_HP=900F;
    public static boolean phaseTwo(float hp,float max){return hp<=max*.5F;}
    public static float strength(float amount,int buffTicks){return buffTicks>0?amount*1.2F:amount;}
    public static float roarDamage(double distance){return distance<=3?12:distance<=6?8:distance<=9?5:3;}
    public static int duration(int a){return switch(a){case CLAWS->36;case BITE->32;case SWEEP->34;case SPIKES->38;case GRIP->40;case BURROW->46;case ROAR->52;default->20;};}
    public static int recovery(boolean phaseTwo,int buffTicks){return (int)((phaseTwo?28:38)*(buffTicks>0?.8333333:1));}
    public static int choose(BooleanSupplier phaseTwo,int roarCooldown,int attackCooldown,double distance,IntUnaryOperator random){
        if(phaseTwo.getAsBoolean()&&roarCooldown==0&&distance<=12)return ROAR;
        if(attackCooldown>0)return IDLE;
        if(phaseTwo.getAsBoolean()&&distance>=5&&distance<14)return BURROW;
        if(distance<=3.6){
            int roll=random.applyAsInt(phaseTwo.getAsBoolean()?5:3);
            return switch(roll){case 0->CLAWS;case 1->BITE;case 2->SWEEP;case 3->SPIKES;default->GRIP;};
        }
        return IDLE;
    }
}
