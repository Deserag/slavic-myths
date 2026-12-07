package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original OceanZmeyEntity native action IDs and ordered attack policy. */
public final class OceanZmeyRules {
    private OceanZmeyRules() {}
    public static final int IDLE=0,SWIM=1,BITE=2,TAIL=3,GRAB=4,STORM=5,TAKEOFF=6,FLIGHT=7,LAND=8;
    public static final float BODY_LENGTH=26F;
    public static final float MAX_HP=1800F, BASE_DAMAGE=26F;
    public static int select(int biteCd,int grabCd,int tailCd,int stormCd,double distance){
        if(biteCd==0&&distance<9*9)return BITE;
        if(grabCd==0&&distance<7*7)return GRAB;
        if(tailCd==0&&distance<11*11)return TAIL;
        if(stormCd==0&&distance<23*23)return STORM;
        return IDLE;
    }
}
