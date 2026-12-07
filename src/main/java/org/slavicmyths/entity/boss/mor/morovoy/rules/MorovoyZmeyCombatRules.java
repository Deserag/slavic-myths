package org.slavicmyths.entity.boss.mor.morovoy.rules;

/** Pure deterministic gate rules; safe to exercise with Java 21 without loading Minecraft. */
public final class MorovoyZmeyCombatRules {
 public static final float EFFECTIVE_HP=2600f;
 public static final double INTERNAL_HP=1024;
 public static final int SLEEPING=0,WAKING=1,PHASE_I=2,PHASE_II=3,DYING=4;
 public static final int IDLE=0,MOR_BOLT=1,FIRE_BOLT=2,MOR_BREATH=3,FIRE_BREATH=4,DOUBLE_BOLT=5,MOR_TAIL=6,FIRE_TAIL=7,BITE_MOR=8,BITE_FIRE=9,CLAW=10,DIVE=11,WING_STREAK=12;
 private static final int[] FAR_I={MOR_BOLT,FIRE_BOLT,MOR_BREATH,FIRE_BREATH,DOUBLE_BOLT,DIVE};
 private static final int[] FAR_II={DOUBLE_BOLT,MOR_BREATH,FIRE_BREATH,DIVE,WING_STREAK,MOR_BOLT,FIRE_BOLT};
 private static final int[] CLOSE={MOR_TAIL,FIRE_TAIL,BITE_MOR,BITE_FIRE,CLAW,MOR_BREATH,FIRE_BREATH};
 public static int choose(int state,double distanceSquared,int turn){int[] choices=distanceSquared<64?CLOSE:state==PHASE_II?FAR_II:FAR_I;return choices[Math.floorMod(turn,choices.length)];}
 public static int duration(int a){return switch(a){case MOR_BREATH,FIRE_BREATH->65;case WING_STREAK->80;case DIVE->55;case DOUBLE_BOLT->45;default->38;};}
 public static final double WAKE_RADIUS=9.25; // approx seven blocks beyond the visible body
 public static boolean shouldWake(double distanceSquared){return Double.isFinite(distanceSquared)&&distanceSquared<=WAKE_RADIUS*WAKE_RADIUS;}
 public static boolean secondPhase(float health,float max){return max>0&&health>0&&health<=max*.5f;}
 public static boolean hitsAt(int action,int age){return switch(action){
  case MOR_BOLT,FIRE_BOLT->age==18;
  case MOR_BREATH,FIRE_BREATH->breathWindow(age);
  case DOUBLE_BOLT->age==20||age==30;
  case MOR_TAIL->age==22;
  case FIRE_TAIL->age==24;
  case BITE_MOR,BITE_FIRE->age==20;
  case CLAW->age==17;
  case DIVE->age==35;
  case WING_STREAK->age>=12&&age<=70&&age%10==0;
  default->false;
 };}
 public static int fieldLife(int requested){return Math.clamp(requested,20,120);}
 public static boolean breathWindow(int age){return age>=18&&age<=55&&age%4==0;}
 private MorovoyZmeyCombatRules(){}
}
