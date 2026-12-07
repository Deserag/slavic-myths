package org.slavicmyths.refactoring;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import org.slavicmyths.entity.boss.marine.rules.*;

public final class MarineRulesOffline {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Marine policy "+checks);}
    private static final class Calls {
        final boolean[] values;
        final List<Integer> trace=new ArrayList<>();
        Calls(boolean[] values){this.values=values;}
        boolean get(int i){trace.add(i);return values[i];}
        BooleanSupplier call(int i){return ()->get(i);}
    }
    private static int serpent(int v,int g,int b,double d,Calls c){
        if(v==0&&d<16*16&&d>7*7&&c.get(0))return 7;
        if(g==0&&d<5*5&&d>2*2&&c.get(1)&&c.get(0))return 4;
        if(b==0&&d<5.5*5.5&&c.get(0))return 3;
        return 0;
    }
    private static int ocean(int b,int g,int t,int s,double d){
        if(b==0&&d<9*9)return 2;
        if(g==0&&d<7*7)return 4;
        if(t==0&&d<11*11)return 3;
        if(s==0&&d<23*23)return 5;
        return 0;
    }
    private static int pike(boolean wet,int t,int g,int l,int b,double d,Calls c){
        if(wet&&t==0&&c.get(0)&&d<27)return 8;
        if(wet&&g==0&&d>6&&d<144&&c.get(1)&&c.get(3))return 4;
        if(wet&&l==0&&d<80&&c.get(2))return 9;
        if(wet&&b==0&&d<36&&c.get(3))return 3;
        return 0;
    }
    private static int bird(double d,int s,int g,int v,int t,int b){
        if(d<18*18&&s==0)return 6;
        if(d<15*15&&g==0)return 5;
        if(d>9*9&&d<27*27&&v==0)return 4;
        if(d<6*6&&t==0)return 3;
        if(d<5*5&&b==0)return 2;
        return 0;
    }
    private static int pharaohka(int melee,int shield,int dash,int summon,int current,double d,Calls c){
        if(melee==0&&c.get(1)&&c.get(3))return 1;
        if(c.get(0)&&shield==0&&c.get(2)&&c.get(3))return 6;
        if(c.get(0)&&dash==0&&c.get(4)&&d>12&&d<256)return 2;
        if(c.get(0)&&summon==0&&d<400)return 3;
        if(c.get(0)&&current==0&&d<144)return 4;
        return 0;
    }
    private static int turtle(int phase,int selection,double horizontal,double height){
        if(height>5.5||horizontal>15*15)return 11;
        else if(horizontal<6.6*6.6){
            if(phase==3&&selection%5==0)return 10;
            else if(phase>=2&&selection%5==0)return 6;
            else if(selection%3==0)return 2;
            else if(selection%3==1)return 3;
            else return 4;
        }else if(horizontal<13*13){
            if(phase>=2&&selection%3==0)return 7;
            else if(phase==3&&selection%3==1)return 9;
            else if(phase>=2&&selection%3==2)return 8;
            else return 5;
        }
        return 0;
    }
    public static void main(String[] args){
        Random r=new Random(781523);
        double[] limits={Double.NaN,Double.NEGATIVE_INFINITY,-1,0,4,6,12,25,27,5.5*5.5,36,49,6.6*6.6,64,80,81,121,144,169,225,256,324,400,529,729,Double.POSITIVE_INFINITY};
        for(int i=0;i<100000;i++){
            double d=i%2==0?limits[r.nextInt(limits.length)]:r.nextDouble()*800;
            if(i%7==1)d=Math.nextUp(d);else if(i%7==2)d=Math.nextDown(d);
            double h=i%3==0?5.5:r.nextDouble()*60-30;
            int a=r.nextInt(4)-1,b=r.nextInt(4)-1,c=r.nextInt(4)-1,e=r.nextInt(4)-1,f=r.nextInt(4)-1;
            int phase=r.nextInt(6),selection=i%4==0?r.nextInt():r.nextInt(20);
            boolean wet=r.nextBoolean();boolean[] choices=new boolean[5];
            for(int j=0;j<choices.length;j++)choices[j]=r.nextBoolean();
            Calls old=new Calls(choices),now=new Calls(choices);
            check(serpent(a,b,c,d,old)==DeepSeaSerpentRules.select(a,b,c,d,now.call(1),now.call(0)));
            check(old.trace.equals(now.trace));
            check(DeepSeaSerpentRules.locomotion(d)==(d>36?2:1));
            check(ocean(a,b,c,e,d)==OceanZmeyRules.select(a,b,c,e,d));
            old.trace.clear();now.trace.clear();
            check(pike(wet,a,b,c,e,d,old)==TsarPikeRules.select(wet,a,b,c,e,d,now.call(0),now.call(1),now.call(2),now.call(3)));
            check(old.trace.equals(now.trace));
            check(TsarPikeRules.locomotion(d)==(d>36&&d<256?2:1));
            check(bird(d,a,b,c,e,f)==StratimBirdRules.select(d,a,b,c,e,f));
            old.trace.clear();now.trace.clear();
            check(pharaohka(a,b,c,e,f,d,old)==PharaohkaRules.select(now.call(0),a,b,c,e,f,d,now.call(1),now.call(2),now.call(3),now.call(4)));
            check(old.trace.equals(now.trace));
            check(turtle(phase,selection,d,h)==ZhelvaRules.select(phase,selection,d,h));
            check(ZhelvaRules.recovery(phase)==(phase==3?10:phase==2?15:21));
            float ratio=Float.intBitsToFloat(r.nextInt());
            check(ZhelvaRules.phaseAt(ratio)==(ratio<=.32F?3:ratio<=.66F?2:1));
        }
        for(int a=-1;a<=12;a++)check(ZhelvaRules.duration(a)==switch(a){
            case 11->44;case 10->56;case 6->42;case 2->34;case 3,4->38;case 7->52;case 9->54;case 8->53;case 5->48;default->0;
        });
        check(DeepSeaSerpentRules.MAX_HP==1400F&&DeepSeaSerpentRules.BASE_DAMAGE==20F&&DeepSeaSerpentRules.MAX_HOLD==80);
        check(OceanZmeyRules.MAX_HP==1800F&&OceanZmeyRules.BASE_DAMAGE==26F&&OceanZmeyRules.BODY_LENGTH==26F);
        check(TsarPikeRules.MAX_HP==600F&&TsarPikeRules.BITE_DAMAGE==18F*.65F&&TsarPikeRules.TAIL_DAMAGE==18F*.70F);
        check(StratimBirdRules.MAX_HP==1024F&&PharaohkaRules.LEADER_HP==550F&&PharaohkaRules.COMMON_HP==32F);
        check(PharaohkaRules.DASH_DAMAGE==18F*1.15F&&PharaohkaRules.SHIELD_BASH_DAMAGE==18F*1.35F&&ZhelvaRules.HEALTH==540F&&ZhelvaRules.BASE_DAMAGE==14F);
        System.out.println("PASS "+checks+" marine native action, priority, lazy callback and phase assertions");
    }
}
