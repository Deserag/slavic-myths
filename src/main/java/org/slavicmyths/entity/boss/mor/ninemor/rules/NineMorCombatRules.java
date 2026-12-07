package org.slavicmyths.entity.boss.mor.ninemor.rules;

import java.util.function.IntUnaryOperator;

/** Canonical Nine Mor boss health, independent head scheduler and attack timing. */
public final class NineMorCombatRules {
 public static final float EFFECTIVE_MAX_HEALTH=3500F,INTERNAL_MAX_HEALTH=1024F;
 public static final int HEAD_COUNT=9,TAIL_COUNT=3,MAX_ACTIVE_HEADS=3;
 public static final int GRAB=1,PROJECTILE=2,BEAM=3,AREA=4;
 public static final int HEAD_WARNING=17,HEAD_RELEASE=25,HEAD_RECOVERY=38,HEAD_INVALID_REST=25;
 public static final double GRAB_RANGE_SQUARED=100D;
 public static final int TAIL_SWING=22;
 private NineMorCombatRules(){}
 public static int mode(int packed){return packed&15;}
 public static int age(int packed){return packed>>>4;}
 public static int pack(int age,int mode){return (age<<4)|mode;}
 public static boolean telegraph(int age){return age<=24&&age%6==0;}
 public static int chooseMode(int head,IntUnaryOperator roll){
  return (head==0||head==7)?GRAB:(head==2||head==5||head==8)&&roll.applyAsInt(5)==0?AREA:(head==2||head==5||head==8)?BEAM:PROJECTILE;
 }
 public static int headRest(int mode,IntUnaryOperator roll){return mode==AREA?185+roll.applyAsInt(75):82+roll.applyAsInt(65);}
 public static int tailRest(int tail,IntUnaryOperator roll){return 95+tail*17+roll.applyAsInt(30);}
 public static double assignmentScore(int assigned,double distanceSquared){return assigned*100000+distanceSquared;}
}
