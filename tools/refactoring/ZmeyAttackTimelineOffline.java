package org.slavicmyths.refactoring;

import org.slavicmyths.entity.boss.mor.morovoy.ai.ZmeyAttackTimeline;
import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules;

public final class ZmeyAttackTimelineOffline {
 private static int checks;
 private static void equal(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
 private static final class Trace implements ZmeyAttackTimeline.Host<String> {
  final StringBuilder trace=new StringBuilder();final boolean hit;int initial,live,reads;
  Trace(int initial,int live,boolean hit){this.initial=initial;this.live=live;this.hit=hit;}
  public int action(){trace.append("A;");return reads++==0?initial:live;}
  public void bolt(String target,int element){trace.append("B").append(element).append(';');}
  public boolean strike(String target,int element,boolean tail){trace.append("S").append(element).append(tail?"T;":"N;");return hit;}
  public void tryGrab(String target){trace.append("G;");}
  public void move(String target,boolean dive){trace.append(dive?"D;":"M;");}
  public void wingField(int element){trace.append("F").append(element).append(';');}
 }
 private static String reference(int action,int live,int age,boolean hit){
  String t="A;";
  switch(action){
   case 1->{if(age==18)t+="B0;";}
   case 2->{if(age==18)t+="B1;";}
   case 5->{if(age==20)t+="B0;";if(age==30)t+="B1;";}
   case 6->{if(age==22)t+="S0T;";}
   case 7->{if(age==24)t+="S1T;";}
   case 8,9->{if(age==20)t+="A;"+(live==8?"S0N;":"S1N;")+(hit?"G;":"");}
   case 10->{if(age==17)t+="S1N;";}
   case 11->{if(age>=12&&age<=42)t+="D;";if(age==35)t+="S1N;";}
   case 12->{if(age>=12&&age<=70){t+="M;";if(age%10==0)t+="F"+((age/10)%2)+";";}}
  }
  return t;
 }
 public static void main(String[] args){
  for(int action=-2;action<=14;action++)for(int live=-1;live<=13;live++)for(int age=-2;age<=100;age++)for(boolean hit:new boolean[]{false,true}){
   Trace t=new Trace(action,live,hit);ZmeyAttackTimeline.execute(t,"native target",age);
   equal(reference(action,live,age,hit),t.trace.toString());
  }
  for(int age=-2;age<=100;age++)equal(age>=18&&age<=55&&age%4==0,MorovoyZmeyCombatRules.breathWindow(age));
  System.out.println("PASS "+checks+" Zmey native attack-window callback trace assertions");
 }
}
