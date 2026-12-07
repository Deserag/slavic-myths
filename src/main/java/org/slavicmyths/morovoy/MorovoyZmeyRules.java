package org.slavicmyths.morovoy;

import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules;

/** Compatibility facade for existing model, field and offline consumers. */
public final class MorovoyZmeyRules {
 public static final float EFFECTIVE_HP=MorovoyZmeyCombatRules.EFFECTIVE_HP;
 public static final double WAKE_RADIUS=MorovoyZmeyCombatRules.WAKE_RADIUS;
 public static boolean shouldWake(double distanceSquared){return MorovoyZmeyCombatRules.shouldWake(distanceSquared);}
 public static boolean secondPhase(float health,float max){return MorovoyZmeyCombatRules.secondPhase(health,max);}
 public static boolean hitsAt(int action,int age){return MorovoyZmeyCombatRules.hitsAt(action,age);}
 public static int fieldLife(int requested){return MorovoyZmeyCombatRules.fieldLife(requested);}
 private MorovoyZmeyRules(){}
}
