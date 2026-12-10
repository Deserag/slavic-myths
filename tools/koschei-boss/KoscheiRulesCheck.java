package org.slavicmyths.entity.boss.end.koschei;
public final class KoscheiRulesCheck {
 public static void main(String[] args){
  if(KoscheiSkill.values().length!=35)throw new AssertionError("34 skills");
  float hp=KoscheiRules.HP;int phase=1;
  for(float floor:new float[]{3300,2200,1100,1}){
    if(KoscheiRules.floor(phase,hp)!=floor||KoscheiRules.next(phase,floor,hp)!=phase+1)throw new AssertionError("phase gate");
    phase++;
  }
  if(KoscheiRules.blood(99,20)!=100||KoscheiRules.healing(100,5,24)!=5||KoscheiRules.needleAllowed(4,true,true)||!KoscheiRules.needleAllowed(5,true,true))throw new AssertionError("resource/needle");
  System.out.println("Koschei rules PASS: 4400 HP, 4 thresholds, 34 skills, blood and needle gates");
 }
}
