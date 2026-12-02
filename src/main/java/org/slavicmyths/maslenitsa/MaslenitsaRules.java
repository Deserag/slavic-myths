package org.slavicmyths.maslenitsa;

/** Deterministic encounter timings. Damage is raw HP before armour, not hearts. */
public final class MaslenitsaRules {
 public static final float MAX_HP=1500;
 public static int phase(float hp){return hp>900?1:hp>400?2:3;}
 public enum Skill {
  NONE(0,0,0,0,0), SWEEP(1,13,22,18,7), RIBBON(2,16,25,24,9), SPIN(3,19,29,30,7),
  FIRE_NOTE(4,14,23,22,30), ASH_WAVE(5,20,29,24,25), RING(6,23,42,30,16),
  CHORD(7,18,27,34,11), DANCE(8,26,47,30,32), FINALE(9,34,69,42,30);
  public final int id,impact,duration;public final float damage;public final double reach;
  Skill(int i,int h,int d,float dmg,double r){id=i;impact=h;duration=d;damage=dmg;reach=r;}
  public static Skill byId(int i){for(Skill a:values())if(a.id==i)return a;return NONE;}
  public boolean musical(){return id>=4;}
  public boolean allowed(int phase){return this!=NONE&&(phase==1?id<=3:id>=4&&(this!=FINALE||phase==3));}
 }
 public static int cooldown(int phase){return phase==1?10:phase==2?7:4;}
 public static boolean retreat(int phase,double distance){return phase>=2&&distance<9;}
 public static double preferred(int phase){return phase==2?15:18;}
 public static boolean ring(double distance,double radius){return Math.abs(distance-radius)<=1.35;}
 public static float damage(Skill s,int phase){return s.damage*(phase==3?1.18F:1F);}
 private MaslenitsaRules(){}
}
