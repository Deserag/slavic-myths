package org.slavicmyths.world.structures;

import java.util.List;

/** Stable structure-family IDs shared by registration, legacy commands and coverage profiles.
 * Actual natural biome/placement rules live in the active native datapack. */
public final class StructureFamilies {
    public static final String KURGAN_SMALL = "kurgan_small";
    public static final String KURGAN_WARRIOR = "kurgan_warrior";
    public static final String KURGAN_GREAT = "kurgan_great";
    public static final String CAMP_SMALL = "bandit_camp_small";
    public static final String CAMP_MEDIUM = "bandit_camp_medium";
    public static final String CAMP_LARGE = "bandit_camp_large";

    public static final String SWAMP_HUT = "swamp_hut";
    public static final String ABANDONED_SETTLEMENT = "abandoned_settlement";
    public static final String BOG_CAUSEWAY = "bog_causeway";
    public static final String FLOODED_SHRINE = "flooded_shrine";
    public static final String FISHING_CAMP = "fishing_camp";
    public static final String UNDERWATER_RUINS = "underwater_ruins";
    public static final String SWAMP_REMNANTS = "swamp_remnants";
    public static final String SWAMP_WATCHTOWER = "swamp_watchtower";

    public static final List<String> SWAMP_IDS = List.of(
        SWAMP_HUT, ABANDONED_SETTLEMENT, BOG_CAUSEWAY, FLOODED_SHRINE,
        FISHING_CAMP, UNDERWATER_RUINS, SWAMP_REMNANTS, SWAMP_WATCHTOWER);

    public static final List<String> KURGAN_IDS = List.of(KURGAN_SMALL, KURGAN_WARRIOR, KURGAN_GREAT);
    public static final List<String> CAMP_IDS = List.of(CAMP_SMALL, CAMP_MEDIUM, CAMP_LARGE);
    public static final List<String> LARGE_SITE_IDS = List.of(
        "gorodishche", "serpent_hill", "sanctuary_unfading_fire", "abode_pure_spring");

    public static String kurganId(int tier) {
        return tier == 0 ? KURGAN_SMALL : tier == 1 ? KURGAN_WARRIOR : KURGAN_GREAT;
    }

    /** Preserve historical prefix semantics even for non-registered paths. */
    public static String legacyFamily(String id) {
        return id.startsWith("kurgan_") ? "kurgan" : id.startsWith("bandit_camp_") ? "bandit_camp" : null;
    }

    /** Preserve historical suffix semantics, including the default medium tier. */
    public static int legacyTier(String id) {
        return id.endsWith("small") ? 0 : id.endsWith("great") || id.endsWith("large") ? 2 : 1;
    }

    private StructureFamilies() {}
}
