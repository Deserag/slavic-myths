package org.slavicmyths.entity.boss.sisters.ai;

import java.util.function.*;
import org.slavicmyths.entity.boss.sisters.ViyBoss;
import org.slavicmyths.entity.boss.sisters.NeveyaBoss;
import org.slavicmyths.entity.boss.sisters.LomeyaBoss;

/** Distinct authored selectors; native movement/cooldown and counter side effects remain at call sites. */
public final class SistersAttackSelection {
    private SistersAttackSelection(){}
    public static int viyClose(BooleanSupplier phaseTwo,IntSupplier counter){
        int option=counter.getAsInt()%(phaseTwo.getAsBoolean()?7:4);
        int attack=phaseTwo.getAsBoolean()?switch(option){
            case 0->ViyBoss.FIST;case 1->ViyBoss.STOMP;case 2->ViyBoss.IRON_HAND;case 3->ViyBoss.RIFT;
            case 4->ViyBoss.EYE_WAVE;case 5->ViyBoss.FINGER;default->ViyBoss.IRON_HAND;
        }:switch(option){case 0->ViyBoss.FIST;case 1->ViyBoss.STOMP;case 2->ViyBoss.IRON_HAND;default->ViyBoss.RIFT;};
        return attack;
    }
    public static int viyRanged(int counter){return counter%2==0?ViyBoss.FINGER:ViyBoss.EYE_WAVE;}
    public static int neveyaClose(BooleanSupplier phaseTwo,IntSupplier counter){
        int choice=counter.getAsInt()%(phaseTwo.getAsBoolean()?7:5);
        int kind=phaseTwo.getAsBoolean()?switch(choice){
            case 0->NeveyaBoss.COMBO;case 1->NeveyaBoss.MARK;case 2->NeveyaBoss.HARVEST;case 3->NeveyaBoss.CIRCLES;
            case 4->NeveyaBoss.DIVE;case 5->NeveyaBoss.SWEEP;default->NeveyaBoss.BOLT;
        }:switch(choice){
            case 0->NeveyaBoss.COMBO;case 1->NeveyaBoss.MARK;case 2->NeveyaBoss.SWEEP;case 3->NeveyaBoss.BOLT;default->NeveyaBoss.DASH;
        };
        return kind;
    }
    public static int neveyaRanged(int counter){return counter%2==0?NeveyaBoss.DASH:NeveyaBoss.BOLT;}
    public static int lomeya(boolean phaseTwo,int choice,double reach){return phaseTwo?(choice==2&&reach<=12.96?LomeyaBoss.GRAB:LomeyaBoss.GIANT_STRIKE):(choice==0&&reach<=14.44?LomeyaBoss.COMBO:choice==1&&reach<=12.96?LomeyaBoss.GRAB:LomeyaBoss.SLAM);}
}
