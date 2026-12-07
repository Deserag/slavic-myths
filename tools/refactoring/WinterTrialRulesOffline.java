package org.slavicmyths.refactoring;
import java.util.Random;
import java.util.function.DoubleSupplier;
import org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules;
import org.slavicmyths.entity.boss.winter.morozko.rules.MorozkoAttackRules;
import org.slavicmyths.entity.boss.winter.karachun.rules.KarachunAttackRules;
public final class WinterTrialRulesOffline {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Winter trial rules "+checks);}
    private static int frost(int ticks,int children,int storm,long now,long[] r,DoubleSupplier d){
        if(ticks>=400&&children<3&&now>=r[7])return 7;
        else if(ticks>=240&&storm==0&&now>=r[3])return 3;
        else if(ticks>=160&&now>=r[4])return 4;
        else if(ticks>=100&&now>=r[5])return 5;
        else if(ticks>=200&&now>=r[6])return 6;
        else if(d.getAsDouble()<16&&now>=r[1])return 1;
        else if(d.getAsDouble()>=16&&d.getAsDouble()<=400&&now>=r[2])return 2;
        return 0;
    }
    private static int night(int ticks,boolean marker,int night,long now,long[] r,DoubleSupplier d){
        if(ticks>120&&marker&&now>=r[9])return 9;
        else if(ticks>80&&night==0&&now>=r[7])return 7;
        else if(ticks>180&&now>=r[8])return 8;
        else if(now>=r[4]&&d.getAsDouble()>16)return 4;
        else if(d.getAsDouble()<81&&now>=r[5])return 5;
        else if(d.getAsDouble()<25&&now>=r[6])return 6;
        else if(d.getAsDouble()<36&&now>=r[1])return 1;
        return 0;
    }
    public static void main(String[] args){
        Random input=new Random(98213),a=new Random(429),b=new Random(429);
        double[] limits={Double.NaN,-1,0,9,Math.nextDown(16D),16,Math.nextUp(16D),25,36,81,400,Math.nextUp(400D),Double.POSITIVE_INFINITY};
        for(int i=0;i<100000;i++){
            int phase=input.nextInt(5),ticks=input.nextInt(650),children=input.nextInt(5),storm=input.nextInt(3);
            boolean marker=input.nextBoolean();long now=input.nextInt(10);long[] ready=new long[10];
            for(int j=0;j<10;j++)ready[j]=input.nextInt(10);
            double distance=i%2==0?limits[input.nextInt(limits.length)]:input.nextDouble()*500;
            int[] calls=new int[2];DoubleSupplier d1=()->{calls[0]++;return distance;},d2=()->{calls[1]++;return distance;};
            check(frost(ticks,children,storm,now,ready,d1)==MorozkoAttackRules.select(ticks,children,storm,now,ready,d2));
            check(calls[0]==calls[1]);calls[0]=calls[1]=0;
            check(night(ticks,marker,storm,now,ready,d1)==KarachunAttackRules.select(ticks,marker,storm,now,ready,d2));
            check(calls[0]==calls[1]);
            int expected=phase==2&&distance<=25?new int[]{5,6,7,8}[a.nextInt(4)]:a.nextInt(3)==0?2:1;
            check(expected==QueenCombatRules.choose(phase,distance,b::nextInt));check(a.nextLong()==b.nextLong());
            int action=input.nextInt(14)-1;
            check(QueenCombatRules.duration(action)==(action==10?55:action==8?40:25));
            check(QueenCombatRules.cooldown(action)==(switch(action){case 5->50;case 6->100;case 7->160;case 8->240;case 2->140;default->60;}));
            check(MorozkoAttackRules.cooldown(action,phase)==(switch(action){case 7->(phase==1?700:560)+40;case 3->50+240+560;case 4->(phase>=2?168:200)+23;case 5->(phase>=2?240:290)+63;case 6->392;case 1->28;case 2->34;default->0;}));
            check(MorozkoAttackRules.duration(action)==(switch(action){case 1->18;case 2->21;case 3->50;case 4->23;case 5->63;case 6->42;case 7->40;case 8->48;default->0;}));
            check(KarachunAttackRules.duration(action)==(switch(action){case 1,2->28;case 3->40;case 4,6->32;case 5->36;case 7,8->40;case 9->26;default->1;}));
        }
        System.out.println("PASS "+checks+" winter trial priority, distance query, RNG, duration and cooldown assertions");
    }
}
