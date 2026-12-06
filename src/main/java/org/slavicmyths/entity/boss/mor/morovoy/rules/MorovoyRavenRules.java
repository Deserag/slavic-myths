package org.slavicmyths.entity.boss.mor.morovoy.rules;

/** Stable renderer/network pose IDs, registered HP and original attack cycle. */
public final class MorovoyRavenRules {
 public static final int CIRCLE = 0, HOVER = 1, PROJECTILE = 2, SUMMON = 3, DIVE = 4, RECOVER = 5, BEAK = 6, CLAWS = 7, WING = 8, PLAGUE = 9;
 public static final int LANDING = 10, GROUND_IDLE = 11, TAKEOFF = 12;
 public static final double BOSS_HP=2000,MINION_HP=28;
 public static int attack(int index){return switch(index%5){case 0->PROJECTILE;case 1->SUMMON;case 2->DIVE;case 3->PLAGUE;default->WING;};}
 public static final int DIVE_WINDUP=15,DIVE_STRIKE_START=18;
 public static boolean release(int pose,int tick){return switch(pose){
  case PROJECTILE -> tick==12||tick==24||tick==36;
  case SUMMON -> tick==24;
  case BEAK -> tick==13;
  case CLAWS -> tick==14;
  case WING -> tick==19;
  default -> false;
 };}
 public static boolean wingWarning(int tick){return tick>=11&&tick<=19&&tick%2==1;}
 public static int duration(int pose){return switch(pose){
  case HOVER->26;case PROJECTILE->48;case SUMMON->55;case DIVE->43;case BEAK->24;case CLAWS->27;case WING,RECOVER->36;case PLAGUE->720;default->0;
 };}
 public static int recoveryCooldown(int pose){return switch(pose){case PROJECTILE->48;case SUMMON->60;case CLAWS->52;case WING->54;case PLAGUE->55;default->0;};}
 public static boolean diveEnds(int ticks,java.util.function.BooleanSupplier collision){return ticks>=duration(DIVE)||ticks>DIVE_WINDUP&&collision.getAsBoolean();}
 private MorovoyRavenRules(){}
}
