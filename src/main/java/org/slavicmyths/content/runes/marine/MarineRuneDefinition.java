package org.slavicmyths.content.runes.marine;

import java.util.List;
import java.util.Set;

/** Immutable bootstrap identities and existing effective values; no reload or world lifecycle. */
public enum MarineRuneDefinition {
    TIDE(org.slavicmyths.content.runes.RuneIds.TIDE),
    ABYSS(org.slavicmyths.content.runes.RuneIds.ABYSS),
    STORM(org.slavicmyths.content.runes.RuneIds.STORM);

    public static final List<String> IDS = List.of(TIDE.id, ABYSS.id, STORM.id);
    // Legacy descriptive categories are retained; MarineRunes.supports is the item eligibility policy.
    public static final Set<String> LEGACY_CATEGORIES = Set.of("armor", "spear");
    public static final String WALK_MODIFIER = "rune_tide_walk";
    public static final String SWIM_MODIFIER = "rune_tide_swim";
    public static final String VISION_KEY = "SlavicMarineRuneAbyssNightVision";
    public static final String STORM_READY_KEY = "SlavicMarineRuneStormReady";
    public static final int VISION_TICKS = 260;
    public static final int VISION_REFRESH_BELOW = 220;
    public static final int STORM_COOLDOWN_TICKS = 160;
    public static final double WALK_BONUS = .10D;
    public static final double SWIM_BONUS = .15D;
    public static final double CHAIN_RADIUS = 2D;
    public static final int CHAIN_TARGET_LIMIT = 2;
    public static final float CHAIN_DAMAGE = 1F;
    public static final float DIRECT_DAMAGE = 2F;

    private final String id;

    MarineRuneDefinition(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String itemId() {
        return "rune_" + id;
    }

    public static boolean contains(String id) {
        // Preserve the public facade's existing null rejection.
        return id.equals(TIDE.id) || id.equals(ABYSS.id) || id.equals(STORM.id);
    }
}
