package org.slavicmyths.content.weapons.marine;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.nbt.CompoundTag;

/** Stable weapon-only saved protocol. Player-local clock and state ownership are unchanged. */
public final class MarineWeaponState {
    public static final String PREFIX = "MarineWeapon_";
    public static final String HARPOON_HITS = "MarineHarpoonHits";
    public static final String HARPOON_READY = "MarineHarpoonReady";
    private static final List<String> ACTIONS = List.of("slam", "anchor", "wave", "vortex", "bubble", "staffShot", "perfectBlock");
    private static final Map<String, String> KEYS = ACTIONS.stream()
            .collect(Collectors.toUnmodifiableMap(Function.identity(), action -> PREFIX + action));

    public static String cooldownKey(String action) {
        String key = action == null ? null : KEYS.get(action);
        return key == null ? PREFIX + action : key;
    }

    public static boolean mirror(CompoundTag source, CompoundTag target) {
        boolean changed = false;
        for (String action : ACTIONS) {
            changed |= mirrorLong(source, target, KEYS.get(action));
        }
        int hits = source.getInt(HARPOON_HITS);
        if (!target.contains(HARPOON_HITS, 3) || target.getInt(HARPOON_HITS) != hits) {
            target.putInt(HARPOON_HITS, hits);
            changed = true;
        }
        changed |= mirrorLong(source, target, HARPOON_READY);
        return changed;
    }

    private static boolean mirrorLong(CompoundTag source, CompoundTag target, String key) {
        long value = source.getLong(key);
        if (target.contains(key, 4) && target.getLong(key) == value) return false;
        target.putLong(key, value);
        return true;
    }

    private MarineWeaponState() {}
}
