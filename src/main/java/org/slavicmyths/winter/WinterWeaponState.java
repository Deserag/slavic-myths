package org.slavicmyths.winter;

import java.util.List;
import org.slavicmyths.combat.abilities.WeaponActionSpec;

/** Stable persisted winter and Kalin protocol. Never rename keys during refactoring. */
public final class WinterWeaponState {
    private static final String PREFIX = "CD_winter_";
    public static final String STAFF_MODE = "WinterStaffMode";
    public static final String CROSSBOW_CHARGED = "WinterCharged";
    public static final String CROSSBOW_READY = "WinterChargeReady";
    public static final String MODE_COOLDOWN = PREFIX + "mode";
    public static final String CROSSBOW_CHARGE = PREFIX + "crossbow_charge";
    public static final String CROSSBOW_FIRE = PREFIX + "crossbow_fire";
    public static final String KALIN_WAVE = "KalinWaveReady";
    public static final String KALIN_SUMMON = "KalinSummonReady";
    public static final String KALIN_THRUST = "KalinThrustReady";
    private static final List<String> KALIN_KEYS = List.of(KALIN_WAVE, KALIN_SUMMON, KALIN_THRUST);

    private WinterWeaponState() {}

    static String deadline(String family, WeaponActionSpec action) {
        return PREFIX + family + "_" + action.wireId;
    }

    public static List<String> kalinKeys() {
        return KALIN_KEYS;
    }

    public static boolean isCooldownKey(String key) {
        // Keep prefix matching, including unknown legacy/future winter keys.
        return key.startsWith(PREFIX) || KALIN_KEYS.contains(key);
    }
}
