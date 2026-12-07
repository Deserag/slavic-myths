package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original DeepSeaSerpentEntity native action IDs and ordered attack policy. */
public final class DeepSeaSerpentRules {
    private DeepSeaSerpentRules() {}
    public static final int IDLE=0,SWIM=1,FAST=2,BITE=3,GRAB=4,HOLD=5,RELEASE=6,
        VORTEX=7,HURT=8,DIE=9,RETURN=10;
    public static final float BASE_DAMAGE=20F,BITE_DAMAGE=20F,VORTEX_DAMAGE=14F;
    public static final float MAX_HP=1400F;
    public static final int MAX_HOLD=80, GRAB_COOLDOWN=210, VORTEX_COOLDOWN=270;
    public static int select(int vortexCd,int grabCd,int biteCd,double d,BooleanSupplier grabAdmission,BooleanSupplier sight){
        if(vortexCd==0&&d<16*16&&d>7*7&&sight.getAsBoolean())return VORTEX;
        if(grabCd==0&&d<5*5&&d>2*2&&grabAdmission.getAsBoolean()&&sight.getAsBoolean())return GRAB;
        if(biteCd==0&&d<5.5*5.5&&sight.getAsBoolean())return BITE;
        return IDLE;
    }
    public static int locomotion(double d){return d>36?FAST:SWIM;}
}
