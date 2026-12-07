package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original StratimBirdEntity native action IDs and ordered attack policy. */
public final class StratimBirdRules {
    private StratimBirdRules() {}
    public static final int PATROL=0,CHASE=1,BEAK=2,TALONS=3,DIVE=4,GUST=5,STORM=6,RETURN=7;
    public static final float MAX_HP=1024F;
    public static int select(double dist,int stormCd,int gustCd,int diveCd,int talonsCd,int beakCd){
        if(dist<18*18&&stormCd==0)return STORM;
        if(dist<15*15&&gustCd==0)return GUST;
        if(dist>9*9&&dist<27*27&&diveCd==0)return DIVE;
        if(dist<6*6&&talonsCd==0)return TALONS;
        if(dist<5*5&&beakCd==0)return BEAK;
        return PATROL;
    }
}
