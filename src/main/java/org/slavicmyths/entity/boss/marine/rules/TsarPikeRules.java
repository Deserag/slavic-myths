package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original TsarPikeEntity native action IDs and ordered attack policy. */
public final class TsarPikeRules {
    private TsarPikeRules() {}
    public static final int IDLE=0, SWIM=1, FAST=2, BITE=3, GRAB=4, HOLD=5,
        SHAKE=6, RELEASE=7, TAIL_SWEEP=8, LEAP=9;
    public static final float BASE_DAMAGE=18F, BITE_DAMAGE=BASE_DAMAGE*.65F,
        TAIL_DAMAGE=BASE_DAMAGE*.70F;
    public static final float MAX_HP=600F;
    public static int select(boolean wet,int tailCd,int grabCd,int leapCd,int biteCd,double distance,
            BooleanSupplier rear,BooleanSupplier grabAdmission,BooleanSupplier leapAdmission,BooleanSupplier sight){
        if(wet&&tailCd==0&&rear.getAsBoolean()&&distance<27)return TAIL_SWEEP;
        if(wet&&grabCd==0&&distance>6&&distance<144&&grabAdmission.getAsBoolean()&&sight.getAsBoolean())return GRAB;
        if(wet&&leapCd==0&&distance<80&&leapAdmission.getAsBoolean())return LEAP;
        if(wet&&biteCd==0&&distance<36&&sight.getAsBoolean())return BITE;
        return IDLE;
    }
    public static int locomotion(double distance){return distance>36&&distance<256?FAST:SWIM;}
}
