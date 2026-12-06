package org.slavicmyths.kupala;
import java.util.*;
import static org.slavicmyths.kupala.KupalaRules.*;
public final class KupalaCombatCheck {
 static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 public static void main(String[] args){
  check(MAX_HP==1800&&phase(1800)==1&&phase(1200)==2&&phase(451)==2&&phase(450)==3,"phase boundaries");
  check(reaction(true,false,Element.WATER)==Reaction.STEAM&&reaction(false,true,Element.FIRE)==Reaction.STEAM,"both orders");
  check(reaction(true,false,Element.FIRE)==Reaction.FIRE&&reaction(false,true,Element.WATER)==Reaction.WATER,"same element refresh");
  check(reaction(false,false,Element.BOTH)==Reaction.STEAM,"dual strike");
  check(airTarget(3,false)&&airTarget(0,true)&&!airTarget(1,false),"air detection");
  check(Skill.SKY_CUT.allowed(1)&&Skill.SKY_PURSUIT.allowed(3)&&!Skill.SKY_PURSUIT.allowed(2),"aerial availability");
  check(threat(0,10,24,true)>threat(0,10,3,false),"ranged threat bonus");
  check(decay(100,200)==50&&priority(80,24,false)>priority(20,3,true),"decay and retarget");
  check(inArc(4,1,5,90)&&!inArc(4,-1,5,90)&&inArc(4,-1,5,360)&&!inArc(6,1,5,360),"hit geometry");
  check(!guardWindow(Skill.PARRY,4)&&guardWindow(Skill.PARRY,10)&&!guardWindow(Skill.PARRY,17),"guard duration");
  Set<Integer> ids=new HashSet<>();int hits=0,exclusive=0;
  for(Skill s:Skill.values()){
   check(ids.add(s.id),"duplicate skill id");if(s.exclusiveThird())exclusive++;
   int previous=0;for(Strike h:s.strikes){check(h.tick()>previous&&h.tick()<s.duration&&h.damage()>0&&h.reach()<=5.5,"strike timing/range");previous=h.tick();hits++;}
  }
  check(exclusive==5&&hits==33,"skill inventory"); // 16 actions including dedicated guard and air variants
  System.out.println("PASS: phase boundaries, reactions, threat/decay, guard, contact arcs, 16 skills / "+hits+" strikes");
 }
}
