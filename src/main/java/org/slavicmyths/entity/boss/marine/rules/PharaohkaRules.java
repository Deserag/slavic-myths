package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original PharaohkaEntity native action IDs and ordered attack policy. */
public final class PharaohkaRules {
    private PharaohkaRules() {}
    public static final int IDLE=0, STRIKE=1, DASH=2, SUMMON=3, CURRENT=4, BLOCK=5, BASH=6;
    public static final float BOSS_BASE_DAMAGE=18F;
    public static final float DASH_DAMAGE=BOSS_BASE_DAMAGE*1.15F;
    public static final float SHIELD_BASH_DAMAGE=BOSS_BASE_DAMAGE*1.35F;
    public static final float LEADER_HP=550F, COMMON_HP=32F;
    public static int select(BooleanSupplier leader,int meleeCd,int shieldCd,int dashCd,int summonCd,int currentCd,double d,
            BooleanSupplier melee,BooleanSupplier shield,BooleanSupplier sight,BooleanSupplier targetInWater){
        if(meleeCd==0&&melee.getAsBoolean()&&sight.getAsBoolean())return STRIKE;
        if(leader.getAsBoolean()&&shieldCd==0&&shield.getAsBoolean()&&sight.getAsBoolean())return BASH;
        if(leader.getAsBoolean()&&dashCd==0&&targetInWater.getAsBoolean()&&d>12&&d<256)return DASH;
        if(leader.getAsBoolean()&&summonCd==0&&d<400)return SUMMON;
        if(leader.getAsBoolean()&&currentCd==0&&d<144)return CURRENT;
        return IDLE;
    }
}
