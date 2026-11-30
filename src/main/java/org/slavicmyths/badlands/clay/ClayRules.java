package org.slavicmyths.badlands.clay;

/** Approved encounter constants; all durations are server ticks and damage is pre-armor. */
public final class ClayRules {
 public static final float HP=1500, PHASE_TWO_HP=750;
 public static final double MOVE_SPEED=.14, MAX_MOVE_SPEED=.19;
 public static final int MAX_REPAIRS=3, REPAIR_TICKS=120, REPAIR_INTERRUPT_HP=50;
 public static final int IDLE=0,WALK=1,SLAM=2,SWEEP=3,SPIKES=4,THROW=5,GRAB=6,QUAKE=7,MINIONS=8,RECONSTRUCT=9,WALL=10,BURST=11,BURIAL=12,PHASE=13,DEATH=14;
 public static final int[] LENGTH={40,40,100,54,76,70,64,100,80,120,70,100,80,65,60};
 public static final int[] RELEASE={0,0,60,28,40,38,34,36,44,120,40,60,40,32,0};
 public static final int[] COOLDOWN={0,0,140,80,180,120,240,360,600,900,360,700,500,0,0};
 public static final float[] DAMAGE_I={0,0,40,28,24,30,10,12,0,0,12,0,12,0,0};
 public static final float[] DAMAGE_II={0,0,48,34,28,36,12,15,0,0,12,55,16,0,0};
 public static int phase(float hp){return hp<=PHASE_TWO_HP?2:1;}
 public static int armor(int stage){return 24-6*Math.clamp(stage,0,3);}
 public static float speed(int stage){return switch(Math.clamp(stage,0,3)){case 0->1;case 1->1.15F;case 2->1.3F;default->1.5F;};}
 public static int duration(int action,int stage){return action==BURIAL||action==RECONSTRUCT||action==PHASE||action==DEATH?LENGTH[action]:Math.max(1,Math.round(LENGTH[action]/speed(stage)));}
 public static int release(int action,int stage,int phase){if(action==BURIAL)return phase==2?30:40;return action==RECONSTRUCT?REPAIR_TICKS:Math.min(duration(action,stage),Math.round(RELEASE[action]/speed(stage)));}
 public static float damage(int action,int phase){return (phase==2?DAMAGE_II:DAMAGE_I)[action];}
 public static int burialCount(int phase){return phase==2?5:3;}
 public static int burialLifetime(int phase){return phase==2?200:140;}
 public static int burialTickDamage(int phase){return phase==2?4:3;}
 public static int cooldown(int action,int stage,int phase){int n=action==BURIAL&&phase==2?360:COOLDOWN[action];return action==BURIAL||action==RECONSTRUCT? n:Math.round(n/speed(stage));}
 private ClayRules(){}
}
