package org.slavicmyths.entity.boss.sisters;

import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.boss.LegacyAttackStatus;

/** Family-owned adapter for the existing native attack states. */
public final class SistersAttackState {
    private SistersAttackState() {}

    public static LegacyAttackStatus read(Mob b) {
      if(b instanceof org.slavicmyths.entity.boss.sisters.SisterBoss s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.sisters.LomeyaBoss s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.sisters.NeveyaBoss s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.sisters.ViyBoss s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.sisters.AgneyaBoss s)return LegacyAttackStatus.of(s.attackPoseTicks(0)>=0);
      if(b instanceof org.slavicmyths.entity.boss.sisters.LedeyaBoss s)return LegacyAttackStatus.of(s.attackTicks(0)>=0);
        return LegacyAttackStatus.UNHANDLED;
    }
}
