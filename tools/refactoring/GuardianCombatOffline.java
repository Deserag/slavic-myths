package org.slavicmyths.refactoring;

import java.util.function.BooleanSupplier;
import org.slavicmyths.entity.boss.guardians.ai.GuardianAttackSelection;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;

public final class GuardianCombatOffline {
 private static int checks;
 private static void equal(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
 private static BooleanSupplier probe(StringBuilder trace,int mask,int bit){return ()->{trace.append(bit);return (mask&(1<<bit))!=0;};}
 private static int expected(int mask,int count){for(int i=0;i<count;i++)if((mask&(1<<i))!=0)return i;return count;}
 private static String expectedTrace(int choice,int count){StringBuilder s=new StringBuilder();for(int i=0;i<Math.min(choice+1,count);i++)s.append(i);return s.toString();}
 public static void main(String[] args){
  for(int mask=0;mask<8;mask++){var t=new StringBuilder();int e=expected(mask,3);equal(e,GuardianAttackSelection.fire(probe(t,mask,0),probe(t,mask,1),probe(t,mask,2)).ordinal());equal(expectedTrace(e,3),t.toString());}
  for(int mask=0;mask<32;mask++){var t=new StringBuilder();int e=expected(mask,5);equal(e,GuardianAttackSelection.spring(probe(t,mask,0),probe(t,mask,1),probe(t,mask,2),probe(t,mask,3),probe(t,mask,4)).ordinal());equal(expectedTrace(e,5),t.toString());}
  for(int pattern=-100;pattern<=100;pattern++)for(int wave=0;wave<3;wave++){
   int expected=switch(Math.floorMod(pattern,3)){case 0->wave;case 1->2-wave;default->wave==1?0:1;};
   equal(expected,GuardianCombatRules.safeStrip(pattern,wave));
  }
  for(int i=-1000;i<=1000;i++){double d=i/100.;equal(d<=3?8f:d<=6?5f:d<=10?2f:0f,GuardianCombatRules.pulse(d));}
  for(double d:new double[]{Math.nextDown(3d),3d,Math.nextUp(3d),Math.nextDown(6d),6d,Math.nextUp(6d),Math.nextDown(10d),10d,Math.nextUp(10d),Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY})equal(d<=3?8f:d<=6?5f:d<=10?2f:0f,GuardianCombatRules.pulse(d));
  for(int mask=-1;mask<=4;mask++)for(long now=-5;now<=5;now++)for(long blocked=-5;blocked<=5;blocked++)equal(mask!=3&&now>=blocked,GuardianCombatRules.healAllowed(mask,now,blocked));
  for(int hits=-1;hits<=5;hits++)equal(Math.min(3,hits+1),GuardianCombatRules.prisonHits(hits));
  for(int region=0;region<3;region++)equal(region*50,GuardianCombatRules.floodDelay(region));
  equal(1000f,GuardianCombatRules.maximum(false));equal(1000f,GuardianCombatRules.maximum(true));equal(50f,GuardianCombatRules.threshold(false));equal(50f,GuardianCombatRules.threshold(true));equal(18,GuardianCombatRules.lockWarning(true));equal(24,GuardianCombatRules.lockWarning(false));
  System.out.println("PASS "+checks+" guardian priority/callback and historical combat-rule assertions");
 }
}
