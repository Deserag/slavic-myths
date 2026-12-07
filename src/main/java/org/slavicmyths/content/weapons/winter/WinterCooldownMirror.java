package org.slavicmyths.content.weapons.winter;

import net.minecraft.nbt.CompoundTag;

/** Exact legacy prefix mirror, independent from player, held item and world. */
public final class WinterCooldownMirror {
    private WinterCooldownMirror() {}

    public static boolean mirror(CompoundTag data, CompoundTag tag) {
        boolean changed = false;
        for (String key : data.getAllKeys()) {
            if (!WinterWeaponState.isCooldownKey(key)) continue;
            long value = data.getLong(key);
            if (tag.getLong(key) != value) {
                tag.putLong(key, value);
                changed = true;
            }
        }
        // CompoundTag exposes its live key set; iterator removal avoids copying every key each tick.
        var keys = tag.getAllKeys().iterator();
        while (keys.hasNext()) {
            String key = keys.next();
            if (WinterWeaponState.isCooldownKey(key) && !data.contains(key)) {
                keys.remove();
                changed = true;
            }
        }
        return changed;
    }
}
