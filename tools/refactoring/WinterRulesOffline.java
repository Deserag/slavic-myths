package org.slavicmyths.refactoring;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.slavicmyths.entity.boss.winter.rules.WolverineRules;
import org.slavicmyths.entity.boss.winter.rules.OwlRules;
import org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules;

public final class WinterRulesOffline {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Winter policy "+checks);}
    private static int oldChoose(boolean phase,int roar,int attack,double distance,Random random,List<Integer> calls){
        calls.add(1);
        if(phase&&roar==0&&distance<=12)return 7;
        if(attack>0)return 0;
        calls.add(1);
        if(phase&&distance>=5&&distance<14)return 5;
        if(distance<=3.6){
            calls.add(1);
            int bound=phase?5:3;calls.add(bound);
            int roll=random.nextInt(bound);
            return switch(roll){case 0->1;case 1->2;case 2->3;case 3->4;default->6;};
        }
        return 0;
    }
    public static void main(String[] args){
        Random input=new Random(41227);
        Random a=new Random(711),b=new Random(711);
        double[] limits={Double.NaN,Double.NEGATIVE_INFINITY,-1,0,Math.nextDown(3.6),3.6,Math.nextUp(3.6),Math.nextDown(5D),5,12,Math.nextUp(12D),Math.nextDown(14D),14,Double.POSITIVE_INFINITY};
        for(int i=0;i<50000;i++){
            boolean phase=input.nextBoolean();int roar=input.nextInt(4)-1,attack=input.nextInt(4)-1;
            double distance=i%2==0?limits[input.nextInt(limits.length)]:input.nextDouble()*20;
            List<Integer> left=new ArrayList<>(),right=new ArrayList<>();
            int expected=oldChoose(phase,roar,attack,distance,a,left);
            int got=WolverineRules.choose(()->{right.add(1);return phase;},roar,attack,distance,n->{right.add(n);return b.nextInt(n);});
            check(expected==got);check(left.equals(right));check(a.nextLong()==b.nextLong());
            check(WolverineRules.recovery(phase,attack)==(int)((phase?28:38)*(attack>0?.8333333:1)));
            check(WolverineRules.roarDamage(distance)==(distance<=3?12:distance<=6?8:distance<=9?5:3));
            float hp=Float.intBitsToFloat(input.nextInt()),max=Float.intBitsToFloat(input.nextInt());
            check(WolverineRules.phaseTwo(hp,max)==(hp<=max*.5F));
            check(OwlRules.phaseTwo(hp,max)==(hp<=max*.5F));
        }
        for(int i=-1000;i<=1000;i++){
            int[] first={5,8,7,6,9,10,11,12},second={13,5,14,6,15,7,17,8,16,9,10,11,12};
            check(OwlRules.attackAt(false,i)==first[Math.floorMod(i,first.length)]);
            check(OwlRules.attackAt(true,i)==second[Math.floorMod(i,second.length)]);
            for(int act=-1;act<19;act++){
                check(OwlRules.diveCycle(act,i)==(act==16?(i-1)%42+1:i));
                check(OwlRules.diveDuration(act)==(act==16?126:act==12?78:48));
            }
        }
        for(int act=-1;act<10;act++)check(WolverineRules.duration(act)==(switch(act){case 1->36;case 2->32;case 3->34;case 4->38;case 6->40;case 5->46;case 7->52;default->20;}));
        check(CaptainRules.MAX_HP==1200F&&CaptainRules.AXE_DAMAGE==19F&&CaptainRules.DOUBLE_DAMAGE==26F&&CaptainRules.THROW_DAMAGE==20F&&CaptainRules.SPIN_DAMAGE==8F&&CaptainRules.SLAM_DAMAGE==24F&&CaptainRules.VOLLEY_DAMAGE==9F&&CaptainRules.DASH_DAMAGE==18F);
        check(WolverineRules.MAX_HP==900F&&OwlRules.BOSS_HP==1100F&&OwlRules.SPIRIT_HP==35F);
        System.out.println("PASS "+checks+" winter action, lazy RNG, duration and native attribute assertions");
    }
}
