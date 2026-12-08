package org.slavicmyths.entity.boss.winter.persistence;

import java.util.UUID;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

/** Shared legacy restart cancellation, without rewards, item state or world callbacks. */
public final class WinterTrialRecovery {
    private WinterTrialRecovery() {}

    public static void cancelUnfinished(CompoundTag root, Function<UUID, CompoundTag> player) {
        var sessions = root.getCompound("Sessions");
        for (String key : sessions.getAllKeys()) {
            var n = sessions.getCompound(key);
            if (!n.getBoolean("Complete") && !n.getBoolean("Cancelled")) {
                n.putBoolean("Cancelled", true);
                if (n.hasUUID("Owner")) player.apply(n.getUUID("Owner")).putBoolean("CancelledNotice", true);
                for (String id : n.getCompound("Participants").getAllKeys()) {
                    player.apply(UUID.fromString(id)).putBoolean("CancelledNotice", true);
                }
            }
        }
    }
}
