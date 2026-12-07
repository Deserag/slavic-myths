package org.slavicmyths.entity.boss.underground.rules;

/** Entity-owned heavy-strike and thrown-stone rules. Rune admission remains in its existing owner. */
public final class UndergroundAttackRules {
 private UndergroundAttackRules(){}
 public static final float HEAVY_DAMAGE=32,STONE_DAMAGE=5.5F;
 public static boolean inCone(double dot,double distance,boolean controlled){return distance<=3.1&&dot>=Math.cos(Math.toRadians(55))&&!controlled;}
}
