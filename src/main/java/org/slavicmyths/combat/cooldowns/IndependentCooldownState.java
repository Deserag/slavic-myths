package org.slavicmyths.combat.cooldowns;

import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/**
 * Read-only shared contract for independent weapon cooldowns.
 * Keys are persisted on the player and mirrored to the held item for HUD rendering.
 * This class has no server event, player, item or registry dependency.
 */
public final class IndependentCooldownState {
    public static final String NEVEYA = "neveya_scythe";
    public static final String LOMEYA = "lomeya_hammer";
    public static final String SPEAR = "nine_mor_spear";
    public static final String AXE = "nine_mor_axe";
    public static final String MYTAR = "mytar_shackled_sickle";
    public static final String POLOZ = "poloz_whip";
    public static final String HARPOON = "storm_harpoon";
    public static final String SHADOW_KNIFE = "shadow_throwing_knife";
    public static final String HEALING_STAFF = "healing_staff";
    public static final String SEVEN_SEAS_CONTROL = "seven_seas_control";
    public static final String HALA_STAFF = "hala_solar_staff";

    private record Keys(String normal, String alternate) {
        private Keys(String weapon) {
            this(legacyKey(weapon, false), legacyKey(weapon, true));
        }
    }

    private static final Map<String, Keys> KEYS = Map.of(
            NEVEYA, new Keys(NEVEYA), LOMEYA, new Keys(LOMEYA),
            SPEAR, new Keys(SPEAR), AXE, new Keys(AXE),
            MYTAR, new Keys(MYTAR), POLOZ, new Keys(POLOZ),
            HARPOON, new Keys(HARPOON), SHADOW_KNIFE, new Keys(SHADOW_KNIFE),
            HEALING_STAFF, new Keys(HEALING_STAFF), HALA_STAFF, new Keys(HALA_STAFF));

    private IndependentCooldownState() {}

    private static String legacyKey(String weapon, boolean alternate) {
        return "SlavicSkillReady_" + weapon + (alternate ? "_shift" : "_normal");
    }

    public static String key(String weapon, boolean alternate) {
        Keys keys = weapon == null ? null : KEYS.get(weapon);
        if (keys == null) {
            return legacyKey(weapon, alternate);
        }
        return alternate ? keys.alternate() : keys.normal();
    }

    /** Canonical ledger for the actual held registry path; preserves existing aliases. */
    public static String heldWeapon(String path) {
        return switch (path) {
            case NEVEYA, LOMEYA, SPEAR, AXE, MYTAR, POLOZ, HARPOON, SHADOW_KNIFE, HALA_STAFF -> path;
            case "lomeya_hammer_offhand" -> LOMEYA;
            case "ice_healing_staff", "fire_healing_staff" -> HEALING_STAFF;
            default -> null;
        };
    }

    public static long remaining(CompoundTag tag, String weapon, boolean alternate, long now) {
        return Math.max(0L, tag.getLong(key(weapon, alternate)) - now);
    }
}
