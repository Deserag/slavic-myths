package org.slavicmyths.registry;

import java.util.Set;
import net.minecraft.world.item.Rarity;

/** One presentation tier for both creative order and tooltip title. No combat changes. */
public final class WeaponPresentation {
    private static final Set<String> ELDER_SERPENT_WEAPONS = Set.of(
        "serpent_crossbow", "three_breath_crossbow", "morovoy_staff", "storm_anchor", "storm_harpoon");
    public static boolean isElderSerpent(String id) { return ELDER_SERPENT_WEAPONS.contains(id); }
    public static int rank(String id, Rarity rarity) {
        if (isElderSerpent(id)) return 4;
        if (rarity == Rarity.EPIC) return 3;
        if (rarity == Rarity.RARE) return 2;
        if (rarity == Rarity.UNCOMMON) return 1;
        return 0;
    }
    public static int color(String id, Rarity rarity) {
        return switch (rank(id, rarity)) {
            case 4 -> 0xFFAA00;
            case 3 -> 0xAA55FF;
            case 2 -> 0x55FFFF;
            case 1 -> 0x55FF55;
            default -> 0xFFFFFF;
        };
    }
    private WeaponPresentation() {}
}
