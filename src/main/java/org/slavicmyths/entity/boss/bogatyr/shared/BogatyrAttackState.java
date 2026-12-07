package org.slavicmyths.entity.boss.bogatyr.shared;

import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.boss.LegacyAttackStatus;

/** Family-owned adapter for the existing native attack states. */
public final class BogatyrAttackState {
    private BogatyrAttackState() {}

    public static LegacyAttackStatus read(Mob b) {
      if(b instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity s)return LegacyAttackStatus.of(s.action()!=org.slavicmyths.skim.SkimAction.IDLE);
      if(b instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity s)return LegacyAttackStatus.of(s.action()!=org.slavicmyths.marinka.WitchAction.IDLE);
      if(b instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity s)return LegacyAttackStatus.of(s.action()!=org.slavicmyths.finist.FalconAction.IDLE);
        return LegacyAttackStatus.UNHANDLED;
    }
}
