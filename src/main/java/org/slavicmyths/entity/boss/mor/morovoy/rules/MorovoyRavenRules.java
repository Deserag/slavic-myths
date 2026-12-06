package org.slavicmyths.entity.boss.mor.morovoy.rules;

/** Stable renderer/network pose IDs, registered HP and original attack cycle. */
public final class MorovoyRavenRules {
 public static final int CIRCLE = 0, HOVER = 1, PROJECTILE = 2, SUMMON = 3, DIVE = 4, RECOVER = 5, BEAK = 6, CLAWS = 7, WING = 8, PLAGUE = 9;
 public static final int LANDING = 10, GROUND_IDLE = 11, TAKEOFF = 12;
 public static final double BOSS_HP=2000,MINION_HP=28;
 public static int attack(int index){return switch(index%5){case 0->PROJECTILE;case 1->SUMMON;case 2->DIVE;case 3->PLAGUE;default->WING;};}
 private MorovoyRavenRules(){}
}
