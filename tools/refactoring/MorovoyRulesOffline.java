package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules;
import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules;
import org.slavicmyths.morovoy.MorovoyZmeyRules;

public final class MorovoyRulesOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Morovoy rule "+checks);}
 private static int original(int state,double d,int turn){
  int[] far=state==3?new int[]{5,3,4,11,12,1,2}:new int[]{1,2,3,4,5,11};
  int[] close={6,7,8,9,10,3,4};int[] choices=d<64?close:far;return choices[Math.floorMod(turn,choices.length)];
 }
 public static void main(String[] args){
  Random random=new Random(71031);
  for(int state=-1;state<=6;state++)for(double d:new double[]{Double.NaN,Double.NEGATIVE_INFINITY,-1,0,Math.nextDown(64.0),64,Math.nextUp(64.0),100,Double.POSITIVE_INFINITY})
   for(int i=0;i<2000;i++){
    int turn=i==0?Integer.MIN_VALUE:i==1?Integer.MAX_VALUE:random.nextInt();
    check(MorovoyZmeyCombatRules.choose(state,d,turn)==original(state,d,turn));
    check(MorovoyRavenRules.attack(turn)==switch(turn%5){case 0->2;case 1->3;case 2->4;case 3->9;default->8;});
   }
  for(int action=-2;action<=14;action++)for(int age=-2;age<=100;age++){
   boolean expected=switch(action){case 1,2->age==18;case 3,4->age>=18&&age<=55&&age%4==0;case 5->age==20||age==30;case 6->age==22;case 7->age==24;case 8,9->age==20;case 10->age==17;case 11->age==35;case 12->age>=12&&age<=70&&age%10==0;default->false;};
   check(MorovoyZmeyRules.hitsAt(action,age)==expected);
   check(MorovoyZmeyCombatRules.duration(action)==switch(action){case 3,4->65;case 12->80;case 11->55;case 5->45;default->38;});
  }
  for(int life=-50;life<200;life++)check(MorovoyZmeyRules.fieldLife(life)==Math.clamp(life,20,120));
  for(double d:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,-1,0,Math.nextDown(9.25*9.25),9.25*9.25,Math.nextUp(9.25*9.25)})check(MorovoyZmeyRules.shouldWake(d)==(Double.isFinite(d)&&d<=9.25*9.25));
  for(float hp:new float[]{Float.NaN,-1,0,49.999f,50,50.001f,100,Float.POSITIVE_INFINITY})for(float max:new float[]{Float.NaN,-1,0,100,Float.POSITIVE_INFINITY})check(MorovoyZmeyRules.secondPhase(hp,max)==(max>0&&hp>0&&hp<=max*.5f));
  check(MorovoyRavenRules.BOSS_HP==2000&&MorovoyRavenRules.MINION_HP==28);
  check(MorovoyZmeyRules.EFFECTIVE_HP==2600&&MorovoyZmeyCombatRules.INTERNAL_HP==1024);
  System.out.println("PASS "+checks+" Morovoy attack order, state and historical rule assertions");
 }
}
