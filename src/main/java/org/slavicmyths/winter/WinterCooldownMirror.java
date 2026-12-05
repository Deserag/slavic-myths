package org.slavicmyths.winter;

import java.util.ArrayList;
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
        for (String key : new ArrayList<>(tag.getAllKeys())) {
            if (WinterWeaponState.isCooldownKey(key) && !data.contains(key)) {
                tag.remove(key);
                changed = true;
            }
        }
        return changed;
    }
}
