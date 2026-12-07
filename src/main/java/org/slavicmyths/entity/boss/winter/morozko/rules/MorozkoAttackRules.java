package org.slavicmyths.entity.boss.winter.morozko.rules;

import java.util.function.DoubleSupplier;

/** Trial-only attack selection; preserve independent priorities and lazy distance queries. */
public final class MorozkoAttackRules {
    private MorozkoAttackRules() {}
    public static int select(int battleTicks,int children,int stormTicks,long now,long[] ready,DoubleSupplier distance){
        if(battleTicks>=400&&children<3&&now>=ready[7])return 7;
        if(battleTicks>=240&&stormTicks==0&&now>=ready[3])return 3;
        if(battleTicks>=160&&now>=ready[4])return 4;
        if(battleTicks>=100&&now>=ready[5])return 5;
        if(battleTicks>=200&&now>=ready[6])return 6;
        if(distance.getAsDouble()<16&&now>=ready[1])return 1;
        if(distance.getAsDouble()>=16&&distance.getAsDouble()<=400&&now>=ready[2])return 2;
        return 0;
    }
    public static int cooldown(int a,int phase){return switch(a){case 7->(phase==1?700:560)+40;case 3->50+240+560;case 4->(phase>=2?168:200)+23;case 5->(phase>=2?240:290)+63;case 6->350+42;case 1->28;case 2->34;default->0;};}
    public static int duration(int a){return switch(a){case 1->18;case 2->21;case 3->50;case 4->23;case 5->63;case 6->42;case 7->40;case 8->48;default->0;};}
}
