package org.slavicmyths.refactoring;

import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules;

public final class RavenAttackRulesOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Raven timeline check "+checks);}
 public static void main(String[] args){
  for(int pose=-1;pose<=13;pose++)for(int t=-2;t<=802;t++){
   boolean expected=switch(pose){case 2->t==12||t==24||t==36;case 3->t==24;case 6->t==13;case 7->t==14;case 8->t==19;default->false;};
   check(MorovoyRavenRules.release(pose,t)==expected);
   check(MorovoyRavenRules.duration(pose)==switch(pose){case 1->26;case 2->48;case 3->55;case 4->43;case 6->24;case 7->27;case 8,5->36;case 9->720;default->0;});
   check(MorovoyRavenRules.recoveryCooldown(pose)==switch(pose){case 2->48;case 3->60;case 7->52;case 8->54;case 9->55;default->0;});
   check(MorovoyRavenRules.wingWarning(t)==(t>=11&&t<=19&&t%2==1));
  }
  for(int t=-2;t<=100;t++)for(boolean collision:new boolean[]{false,true}){
   int[] calls={0};check(MorovoyRavenRules.diveEnds(t,()->{calls[0]++;return collision;})==(t>=43||t>15&&collision));check(calls[0]==(t<43&&t>15?1:0));
  }
  check(MorovoyRavenRules.DIVE_WINDUP==15&&MorovoyRavenRules.DIVE_STRIKE_START==18);
  System.out.println("PASS "+checks+" Raven native timeline and lazy collision assertions");
 }
}
