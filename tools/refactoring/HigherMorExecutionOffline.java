package org.slavicmyths.refactoring;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.slavicmyths.entity.boss.mor.higher.combat.HigherHitLedger;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules;

public final class HigherMorExecutionOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("higher Mor execution check "+checks);}
 public static void main(String[] args){
  for(int skill=-1;skill<=20;skill++)for(int t=-2;t<=80;t++){
   check(HigherCombatRules.phaseCloudRelease(skill,t)==(skill==15&&t==20));
   check(HigherCombatRules.cloudRelease(skill,t)==(skill==12&&t==24));
   check(HigherCombatRules.beamRelease(skill,t)==(skill==10&&t==30));
   check(HigherCombatRules.emberRelease(skill,t)==(skill==13&&(t==24||t==29||t==34)));
   check(HigherCombatRules.sweepRelease(skill,t)==(skill==11&&t==22));
   check(HigherCombatRules.duration(skill)==(skill==13?48:skill==10?46:42));
   check(HigherCombatRules.validSkill(skill)==(skill==10||skill==11||skill==12||skill==13||skill==15));
  }
  var ledger=new HigherHitLedger<Integer>();Map<Integer,Long> original=new HashMap<>();
  var random=new Random(71031L);
  int[] calls={0};
  for(int i=0;i<100000;i++){
   int key=random.nextInt(16),cooldown=random.nextInt(130)-40;
   long now=i%23==0?Long.MAX_VALUE-5:i%29==0?Long.MIN_VALUE+5:random.nextInt(2000)-500;
   boolean accepted=random.nextBoolean(),allowed=now>=original.getOrDefault(key,Long.MIN_VALUE);
   boolean expected=allowed&&accepted;
   int before=calls[0];
   boolean actual=ledger.tryHit(key,now,cooldown,()->{calls[0]++;return accepted;});
   check(actual==expected);check(calls[0]-before==(allowed?1:0));
   if(expected)original.put(key,now+Math.max(20,cooldown));
  }
  var nested=new HigherHitLedger<String>();
  check(nested.tryHit("same",0,20,()->nested.tryHit("same",0,80,()->true)));
  check(!nested.tryHit("same",19,20,()->{throw new AssertionError("early callback");}));
  check(nested.tryHit("same",20,20,()->true));
  System.out.println("PASS "+checks+" higher Mor release timeline and accepted-hit ledger assertions");
 }
}
