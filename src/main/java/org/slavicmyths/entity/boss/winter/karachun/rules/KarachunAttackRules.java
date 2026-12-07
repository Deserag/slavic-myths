package org.slavicmyths.entity.boss.winter.karachun.rules;

import java.util.function.DoubleSupplier;

/** Karachun's native trial priority. The config clock and combo counter remain caller-owned. */
public final class KarachunAttackRules {
    private KarachunAttackRules() {}
    public static int select(int battleTicks,boolean noMarker,int nightTicks,long now,long[] ready,DoubleSupplier distance){
        if(battleTicks>120&&noMarker&&now>=ready[9])return 9;
        if(battleTicks>80&&nightTicks==0&&now>=ready[7])return 7;
        if(battleTicks>180&&now>=ready[8])return 8;
        if(now>=ready[4]&&distance.getAsDouble()>16)return 4;
        if(distance.getAsDouble()<81&&now>=ready[5])return 5;
        if(distance.getAsDouble()<25&&now>=ready[6])return 6;
        if(distance.getAsDouble()<36&&now>=ready[1])return 1;
        return 0;
    }
    public static int duration(int a){return switch(a){case 1,2->28;case 3->40;case 4,6->32;case 5->36;case 7,8->40;case 9->26;default->1;};}
}
