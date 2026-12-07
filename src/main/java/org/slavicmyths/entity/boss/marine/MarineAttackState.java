package org.slavicmyths.entity.boss.marine;

import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.boss.LegacyAttackStatus;

/** Family-owned adapter for the existing native attack states. */
public final class MarineAttackState {
    private MarineAttackState() {}

    public static LegacyAttackStatus read(Mob b) {
      if(b instanceof org.slavicmyths.entity.boss.marine.StratimBirdEntity s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.marine.OceanZmeyEntity s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.marine.TsarPikeEntity s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.marine.PharaohkaEntity s)return LegacyAttackStatus.of(s.action()!=0);
      if(b instanceof org.slavicmyths.entity.boss.marine.ZhelvaEntity s)return LegacyAttackStatus.of(s.action()!=0);
        return LegacyAttackStatus.UNHANDLED;
    }
}
