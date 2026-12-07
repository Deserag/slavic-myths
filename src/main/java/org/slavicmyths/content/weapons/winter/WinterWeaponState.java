package org.slavicmyths.content.weapons.winter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slavicmyths.combat.abilities.WeaponActionSpec;

/** Stable persisted winter and Kalin protocol. Never rename keys during refactoring. */
public final class WinterWeaponState {
    public static final String CLAW_TARGET = "WinterClawFlurryTarget";
    public static final String CLAW_LEFT = "WinterClawFlurryLeft";
    public static final String CLAW_NEXT = "WinterClawFlurryNext";
    public static final String CAPTAIN_SPIN = "WinterCaptainSpinUntil";
    public static final String CAPTAIN_NEXT = "WinterCaptainSpinNext";
    public static final String SILENCE_CAST = "WinterSilenceCast";
    public static final String SILENCE_HITS = "WinterSilenceHits";
    public static final String SILENCE_CAST_UNTIL = "WinterSilenceCastUntil";
    public static final String SILENCE_MARK = "WinterSilenceMark";
    public static final String SILENCE_MARK_UNTIL = "WinterSilenceMarkUntil";
    public static final String KALIN_LAST = "KalinLastTarget";
    public static final String KALIN_LAST_TICK = "KalinLastTargetTick";
    public static final String KALIN_TARGET = "KalinSummonTarget";
    public static final String KALIN_LEFT = "KalinSummonLeft";
    public static final String KALIN_NEXT = "KalinSummonNext";
    public static final String ARROW_SHOT = "SlavicWinterArrow";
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

    // Immutable cached keys for every existing numbered family. Unknown names retain the legacy format.
    private static final Map<String, List<String>> DEADLINES = buildDeadlines();

    private static Map<String, List<String>> buildDeadlines() {
        var result = new HashMap<String, List<String>>();
        for (String family : List.of("captain", "hammers", "silence", "BLADES", "CLAWS",
                "SWORD", "AXE", "MACE", "HALBERD", "SCYTHE", "bow", "spear", "staff")) {
            result.put(family, List.of(legacyKey(family, 0), legacyKey(family, 1),
                    legacyKey(family, 2), legacyKey(family, 3)));
        }
        return Map.copyOf(result);
    }

    private static String legacyKey(String family, int action) {
        return PREFIX + family + "_" + action;
    }

    private WinterWeaponState() {}

    public static String deadline(String family, WeaponActionSpec action) {
        var keys = family == null ? null : DEADLINES.get(family);
        return keys == null ? legacyKey(family, action.wireId) : keys.get(action.wireId);
    }

    public static List<String> kalinKeys() {
        return KALIN_KEYS;
    }

    public static boolean isCooldownKey(String key) {
        // Keep prefix matching, including unknown legacy/future winter keys.
        return key.startsWith(PREFIX) || KALIN_KEYS.contains(key);
    }
}
