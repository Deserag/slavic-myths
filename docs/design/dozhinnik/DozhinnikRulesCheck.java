package org.slavicmyths.dozhinnik;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;
public final class DozhinnikRulesCheck {
 private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  check(MAX_HP==1800&&phase(1800)==1&&phase(1200)==2&&phase(480)==3,"HP boundaries");
  int count=0;int[] counts=new int[4];var ids=new java.util.HashSet<Integer>();
  for(Skill s:Skill.values())if(s!=Skill.NONE){count++;counts[s.phase]++;check(ids.add(s.id)&&s.id!=12,"unique nonheal");int last=0;for(int t:s.impacts){check(t>last&&t<s.duration,"timing "+s);last=t;}check(s.available(s.phase),"phase");}
  check(count==17&&counts[1]==6&&counts[2]==5&&counts[3]==6,"17 skills");
  check(lifetime(Material.LOG)==600&&lifetime(Material.STONE)==400&&lifetime(Material.EARTH)==500&&lifetime(Material.VINE)==240,"block expiry");
  check(capacity(191,1023)&&!capacity(192,1023)&&!capacity(191,1024),"caps");
  check(!expires(10,11,false)&&expires(11,11,false)&&expires(10,11,true),"expiry");
  check(arc(8,.8,9,120)&&!arc(8,-1,9,120)&&!arc(10,1,9,360),"arcs");
  check(air(4,false)&&air(0,true)&&!air(1,false),"air");
  System.out.println("PASS: 1800 HP / 17 skills / phase thresholds / bounds / lease timings");
 }
}
