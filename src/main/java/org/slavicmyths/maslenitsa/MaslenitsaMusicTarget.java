package org.slavicmyths.maslenitsa;

import java.util.Comparator;
import net.minecraft.client.Minecraft;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;

/** Existing local soundtrack encounter selection, independent of track scheduling. */
final class MaslenitsaMusicTarget {
    private MaslenitsaMusicTarget() {}

    static MaslenitsaBoss nearest(Minecraft mc) {
        return mc.player.isAlive() && !mc.player.isSpectator()
                ? mc.level.getEntitiesOfClass(MaslenitsaBoss.class, mc.player.getBoundingBox().inflate(48),
                        b -> b.isAlive() && !b.isRemoved() && b.active() && b.distanceToSqr(mc.player) < 48 * 48)
                        .stream().min(Comparator.comparingDouble(b -> b.distanceToSqr(mc.player))).orElse(null)
                : null;
    }
}
