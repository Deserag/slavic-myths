package org.slavicmyths.entity.boss.guardians.ai;

import java.util.function.BooleanSupplier;

/** Distinct priority chains. Suppliers preserve lazy evaluation and native callback order. */
public final class GuardianAttackSelection {
 private GuardianAttackSelection(){}
 public enum Fire { LOCKDOWN, PULSE, SLAM, MELEE }
 public enum Spring { SEEK, WHIRL, PRISON, FLOOD, WHIP, MELEE }
 public static Fire fire(BooleanSupplier lock,BooleanSupplier pulse,BooleanSupplier slam){
  if(lock.getAsBoolean())return Fire.LOCKDOWN;
  if(pulse.getAsBoolean())return Fire.PULSE;
  if(slam.getAsBoolean())return Fire.SLAM;
  return Fire.MELEE;
 }
 public static Spring spring(BooleanSupplier seek,BooleanSupplier whirl,BooleanSupplier prison,BooleanSupplier flood,BooleanSupplier whip){
  if(seek.getAsBoolean())return Spring.SEEK;
  if(whirl.getAsBoolean())return Spring.WHIRL;
  if(prison.getAsBoolean())return Spring.PRISON;
  if(flood.getAsBoolean())return Spring.FLOOD;
  if(whip.getAsBoolean())return Spring.WHIP;
  return Spring.MELEE;
 }
}
