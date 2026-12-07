package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules;

public final class NineMorRulesOffline {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Nine Mor rule check "+checks);}
 public static void main(String[] args){
  for(int head=-1;head<=10;head++)for(int roll=0;roll<5;roll++){
   final int value=roll;int[] calls={0};
   int expected=(head==0||head==7)?1:(head==2||head==5||head==8)&&roll==0?4:(head==2||head==5||head==8)?3:2;
   check(NineMorCombatRules.chooseMode(head,bound->{check(bound==5);calls[0]++;return value;})==expected);
   check(calls[0]==(head==2||head==5||head==8?1:0));
  }
  for(int mode=-1;mode<=6;mode++)for(int roll=0;roll<65;roll++){
   final int value=roll, currentMode=mode;int[] calls={0};
   check(NineMorCombatRules.headRest(mode,bound->{check(bound==(currentMode==4?75:65));calls[0]++;return value;})==(mode==4?185+roll:82+roll));check(calls[0]==1);
  }
  for(int tail=0;tail<3;tail++)for(int roll=0;roll<30;roll++){
   final int v=roll;check(NineMorCombatRules.tailRest(tail,bound->{check(bound==30);return v;})==95+tail*17+roll);
  }
  var random=new Random(71031L);
  for(int i=0;i<50000;i++){
   int age=random.nextInt(),mode=random.nextInt(),packed=(age<<4)|mode;
   check(NineMorCombatRules.pack(age,mode)==packed);check(NineMorCombatRules.mode(packed)==(packed&15));check(NineMorCombatRules.age(packed)==(packed>>>4));
   int assigned=random.nextInt(10);double d=Double.longBitsToDouble(random.nextLong());
   check(Double.doubleToLongBits(NineMorCombatRules.assignmentScore(assigned,d))==Double.doubleToLongBits(assigned*100000+d));
  }
  for(int age=-2;age<100;age++)check(NineMorCombatRules.telegraph(age)==(age<=24&&age%6==0));
  check(NineMorCombatRules.EFFECTIVE_MAX_HEALTH==3500F&&NineMorCombatRules.INTERNAL_MAX_HEALTH==1024F);
  check(NineMorCombatRules.HEAD_COUNT==9&&NineMorCombatRules.TAIL_COUNT==3&&NineMorCombatRules.MAX_ACTIVE_HEADS==3);
  check(NineMorCombatRules.HEAD_WARNING==17&&NineMorCombatRules.HEAD_RELEASE==25&&NineMorCombatRules.HEAD_RECOVERY==38&&NineMorCombatRules.HEAD_INVALID_REST==25);
  System.out.println("PASS "+checks+" Nine Mor packed clock, head selection, RNG and rule assertions");
 }
}
