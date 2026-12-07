package org.slavicmyths.entity.boss.guardians.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import org.slavicmyths.entity.boss.guardians.GuardianEntity;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;

/** Native pursuit goal; scheduling and navigation semantics are unchanged. */
public final class GuardianPursuitGoal extends Goal {
 private final GuardianEntity guardian;
 public GuardianPursuitGoal(GuardianEntity guardian){this.guardian=guardian;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
 @Override public boolean canUse(){return guardian.fighting()&&guardian.state()==GuardianCombatRules.COMBAT&&guardian.getTarget()!=null;}
 @Override public boolean canContinueToUse(){return canUse()&&guardian.candidate(guardian.getTarget());}
 @Override public void tick(){var t=guardian.getTarget();guardian.getLookControl().setLookAt(t,30,30);if(guardian.tickCount%10==0&&guardian.arena().contains(t.position()))guardian.getNavigation().moveTo(t,1);}
 @Override public void stop(){guardian.getNavigation().stop();}
}
