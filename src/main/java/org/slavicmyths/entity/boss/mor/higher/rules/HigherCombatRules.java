package org.slavicmyths.entity.boss.mor.higher.rules;
/** Shared arena limits and boundary policy, expressed in loaded game ticks. */
public final class HigherCombatRules {
 public static final int MAX_ZONES=12;
 public static boolean phase2(float hp,float max){return max>0&&hp<=max*.5F;}
 public static int groundPeriod(int kind,boolean phase){return kind==6&&phase?30:60;}
 public static int life(boolean cloud){return cloud?120:180;}
 public static boolean harms(boolean cloud,int exposure){return cloud||exposure>=60;}
 public static boolean ember(int tick){return tick==24||tick==29||tick==34;}
 public static final int PHASE_CLOUD=15,CLOUD=12,BEAM=10,EMBER=13,SWEEP=11;
 public static boolean phaseCloudRelease(int skill,int tick){return skill==PHASE_CLOUD&&tick==20;}
 public static boolean cloudRelease(int skill,int tick){return skill==CLOUD&&tick==24;}
 public static boolean beamRelease(int skill,int tick){return skill==BEAM&&tick==30;}
 public static boolean emberRelease(int skill,int tick){return skill==EMBER&&ember(tick);}
 public static boolean sweepRelease(int skill,int tick){return skill==SWEEP&&tick==22;}
 public static int duration(int skill){return skill==EMBER?48:skill==BEAM?46:42;}
 public static boolean validSkill(int skill){return skill==BEAM||skill==SWEEP||skill==CLOUD||skill==EMBER||skill==PHASE_CLOUD;}
 private HigherCombatRules(){}
}
