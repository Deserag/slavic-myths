package org.slavicmyths.entity.boss.winter.icequeen.rules;

import java.util.function.IntUnaryOperator;

/** Native action IDs and ordinary attack choice, separate from trial admission. */
public final class QueenCombatRules {
    private QueenCombatRules() {}
    public static final int IDLE=0,SHOT=1,VOLLEY=2,SUMMON=3,STORM=4,THRUST=5,SWEEP=6,SPIN=7,COMBO=8,GUARD=9,TRANSFORM=10,YIELD=11;
    private static final int[] MELEE={THRUST,SWEEP,SPIN,COMBO};
    public static int choose(int phase,double distanceSquared,IntUnaryOperator random){
        return phase==2&&distanceSquared<=25?MELEE[random.applyAsInt(4)]:random.applyAsInt(3)==0?VOLLEY:SHOT;
    }
    public static int duration(int a){return a==TRANSFORM?55:a==COMBO?40:25;}
    public static int cooldown(int a){return switch(a){case THRUST->50;case SWEEP->100;case SPIN->160;case COMBO->240;case VOLLEY->140;default->60;};}
}
