package org.slavicmyths.maslenitsa;

/** Deterministic encounter timings. Damage is raw HP before armour, not hearts. */
public final class MaslenitsaRules {
 public static final float MAX_HP=1500;
 public static final int DEATH_TICKS=84;
 public static int phase(float hp){return hp>900?1:hp>400?2:3;}
 public enum Skill {
  NONE(0,0,0,0,0), SWEEP(1,13,22,18,7), RIBBON(2,16,25,24,9), SPIN(3,19,29,30,7),
  FIRE_NOTE(4,14,26,22,30), ASH_WAVE(5,20,34,24,25), RING(6,23,42,30,16),
  CHORD(7,18,27,34,11), DANCE(8,26,47,30,32), FINALE(9,34,69,32,42),
  SKY_RIBBON(10,18,35,28,48), SKY_NOTE(11,20,37,30,48),
  ASH_LANCE(12,21,39,34,48), ASH_CAGE(13,25,44,37,48), ECHO_STORM(14,24,58,22,48);
  public final int id,impact,duration;public final float damage;public final double reach;
  Skill(int i,int h,int d,float dmg,double r){id=i;impact=h;duration=d;damage=dmg;reach=r;}
  public static Skill byId(int i){for(Skill a:values())if(a.id==i)return a;return NONE;}
  public boolean musical(){return id>=4&&this!=SKY_RIBBON;}
  public boolean exclusiveThird(){return this==FINALE||id>=12;}
  public boolean aerial(){return this==SKY_RIBBON||this==SKY_NOTE||id>=12||this==FINALE;}
  public boolean allowed(int phase){return this!=NONE&&(phase==1?(!musical()):musical()&&(!exclusiveThird()||phase==3));}
 }
 private static final Skill[] FINAL_CYCLE={Skill.ASH_CAGE,Skill.ASH_LANCE,Skill.ECHO_STORM,Skill.FINALE};
 public static Skill thirdSkill(int index){return FINAL_CYCLE[Math.floorMod(index,FINAL_CYCLE.length)];}
 public static int cooldown(int phase){return phase==1?12:phase==2?10:7;}
 public static boolean retreat(int phase,double distance){return phase>=2&&distance<9;}
 public static double preferred(int phase){return phase==2?15:18;}
 public static boolean airTarget(double vertical,boolean flight){return flight||Math.abs(vertical)>3.5;}
 public static boolean ring(double distance,double radius){return Math.abs(distance-radius)<=1.35;}
 public static float damage(Skill s,int phase){return s.damage*(phase==3?1.18F:1F);}
 private MaslenitsaRules(){}
}
