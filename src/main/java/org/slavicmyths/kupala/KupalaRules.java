package org.slavicmyths.kupala;

import java.util.List;

/** Shared deterministic server/renderer attack timings. Tick zero is the wind-up. */
public final class KupalaRules {
 public static final float MAX_HP=1800F;
 public static final int FIRE_TICKS=160,WATER_TICKS=120;
 public static final float STEAM_DAMAGE=16F;
 public static final int STEAM_HEAT=30;
 public static final double REACH=5.0, TARGET_RANGE=48.0, ARENA_RANGE=54.0;
 public enum Element { FIRE,WATER,BOTH }
 public enum Arc { HORIZONTAL,LOW,DIAGONAL,THRUST,UPPER,OVERHEAD,SPIN,SLAM }
 public enum Reaction { FIRE,WATER,STEAM }
 public record Strike(int tick,Element element,Arc arc,float damage,double reach,double angle){}
 private static Strike s(int t,Element e,Arc a,float d,double r,double angle){return new Strike(t,e,a,d,r,angle);}
 public enum Skill {
  NONE(0,0,0,0,false,false),
  FIRE_SWEEP(1,1,29,0,false,false,s(13,Element.FIRE,Arc.HORIZONTAL,22,5,120)),
  WATER_LOW(2,1,28,0,false,false,s(13,Element.WATER,Arc.LOW,18,5,120)),
  CROSS(3,1,36,0,false,false,s(13,Element.FIRE,Arc.DIAGONAL,14,5,110),s(22,Element.WATER,Arc.DIAGONAL,14,5,110)),
  LUNGE(4,1,30,10,false,false,s(19,Element.FIRE,Arc.THRUST,26,5,65)),
  DANCE(5,2,53,0,false,false,s(12,Element.FIRE,Arc.HORIZONTAL,12,5,125),s(21,Element.WATER,Arc.LOW,12,5,125),s(30,Element.FIRE,Arc.DIAGONAL,12,5,125),s(39,Element.WATER,Arc.OVERHEAD,12,5,100)),
  FIRE_WHEEL(6,2,35,0,false,false,s(17,Element.FIRE,Arc.SPIN,30,5.5,360)),
  WATER_COUNTER(7,2,31,0,false,true,s(19,Element.WATER,Arc.HORIZONTAL,26,5,130)),
  SKY_CUT(8,1,46,22,true,false,s(30,Element.WATER,Arc.UPPER,30,5,130)),
  DOUBLE_DASH(9,2,46,12,false,false,s(18,Element.FIRE,Arc.THRUST,20,5,85),s(34,Element.WATER,Arc.THRUST,20,5,85)),
  WHIRLWIND(10,3,56,5,false,false,s(13,Element.FIRE,Arc.SPIN,16,5.5,360),s(23,Element.WATER,Arc.SPIN,16,5.5,360),s(33,Element.FIRE,Arc.SPIN,16,5.5,360),s(43,Element.WATER,Arc.SPIN,16,5.5,360)),
  SIX_BLADES(11,3,65,0,false,false,s(12,Element.FIRE,Arc.HORIZONTAL,10,5,120),s(20,Element.WATER,Arc.LOW,10,5,120),s(28,Element.FIRE,Arc.DIAGONAL,10,5,120),s(36,Element.WATER,Arc.OVERHEAD,10,5,100),s(44,Element.FIRE,Arc.THRUST,10,5,80),s(52,Element.WATER,Arc.DIAGONAL,10,5,120)),
  DUAL_FALL(12,3,46,13,true,false,s(32,Element.BOTH,Arc.SLAM,42,5,360)),
  UNITY(13,3,65,8,false,false,s(18,Element.FIRE,Arc.DIAGONAL,16,5,110),s(29,Element.WATER,Arc.HORIZONTAL,16,5,120),s(40,Element.FIRE,Arc.OVERHEAD,16,5,100),s(52,Element.BOTH,Arc.SLAM,34,5,360)),
  HUNT(14,1,43,22,false,false,s(25,Element.FIRE,Arc.THRUST,14,5,100),s(34,Element.WATER,Arc.DIAGONAL,14,5,110)),
  PARRY(15,1,23,0,false,true),
  SKY_PURSUIT(16,3,53,28,true,false,s(31,Element.FIRE,Arc.UPPER,19,5,130),s(42,Element.WATER,Arc.UPPER,19,5,130));
  public final int id,minPhase,duration;
  public final double approach;
  public final boolean aerial,guard;
  public final List<Strike> strikes;
  Skill(int id,int phase,int duration,double approach,boolean aerial,boolean guard,Strike... strikes){this.id=id;minPhase=phase;this.duration=duration;this.approach=approach;this.aerial=aerial;this.guard=guard;this.strikes=List.of(strikes);}
  public boolean allowed(int phase){return this!=NONE&&phase>=minPhase;}
  public boolean exclusiveThird(){return minPhase==3;}
  public static Skill byId(int id){for(Skill a:values())if(a.id==id)return a;return NONE;}
 }
 public static int phase(float hp){return hp>1200?1:hp>450?2:3;}
 public static int cooldown(int phase){return phase==1?30:phase==2?20:10;}
 public static double speed(int phase){return phase==1?1.35:phase==2?1.69:1.9;}
 public static boolean airTarget(double dy,boolean flying){return flying||dy>2.8;}
 public static Reaction reaction(boolean fire,boolean water,Element incoming){
  if(incoming==Element.BOTH||incoming==Element.FIRE&&water||incoming==Element.WATER&&fire)return Reaction.STEAM;
  return incoming==Element.FIRE?Reaction.FIRE:Reaction.WATER;
 }
 public static double threat(double previous,float damage,double distance,boolean ranged){
  return Math.min(300,Math.max(0,previous)+Math.min(60,Math.max(0,damage))*1.4+(ranged?18:0)+(distance>=10?Math.min(24,distance*.7):0));
 }
 public static double decay(double score,long elapsed){return Math.max(0,score)*Math.pow(.5,Math.max(0,elapsed)/200.0);}
 public static double priority(double threat,double distance,boolean current){return threat+Math.max(0,12-distance*.25)+(current?8:0);}
 public static boolean inArc(double distance,double dot,double reach,double angle){return distance<=reach&&(angle>=360||distance<.1||dot>=Math.cos(Math.toRadians(angle*.5)));}
 public static boolean guardWindow(Skill s,int age){return s.guard&&age>=5&&age<=(s==Skill.PARRY?16:15);}
 private KupalaRules(){}
}
