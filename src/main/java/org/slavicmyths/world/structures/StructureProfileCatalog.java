package org.slavicmyths.world.structures;

import java.util.List;

/**
 * Canonical numerical coverage-policy defaults for the 14 legacy profiled structures.
 * Native random-spread placement is owned by the active structure_set datapack.
 * The legacy spacing/jitter/salt triple is retained only for old Profile.placement()
 * consumers; it is not the authoritative natural placement, and four values differ.
 */
public final class StructureProfileCatalog {
    public enum Tier {
        SMALL(1000), MEDIUM(2000), LARGE(4000);

        private final int hardDistance;
        Tier(int hardDistance) {
            this.hardDistance = hardDistance;
        }
        public int hardDistance() {
            return hardDistance;
        }
    }

    public record Definition(String id, String family, Tier tier,
                             int legacySpacing, int legacyJitter, int legacySalt,
                             int water, int slope, int foundationDepth, int budget) {}

    private static final List<Definition> DEFINITIONS = List.of(
        new Definition(StructureFamilies.KURGAN_SMALL, "kurgan", Tier.SMALL, 20, 4, 841973, 0, 8, 0, 1000000),
        new Definition(StructureFamilies.KURGAN_WARRIOR, "kurgan", Tier.MEDIUM, 64, 8, 841974, 0, 10, 0, 4000000),
        new Definition(StructureFamilies.KURGAN_GREAT, "kurgan", Tier.LARGE, 128, 8, 841975, 0, 12, 0, 12000000),
        new Definition(StructureFamilies.CAMP_SMALL, "bandit", Tier.SMALL, 20, 4, 803701, 0, 6, 8, 4096),
        new Definition(StructureFamilies.CAMP_MEDIUM, "bandit", Tier.MEDIUM, 64, 8, 803729, 0, 8, 8, 8192),
        new Definition(StructureFamilies.CAMP_LARGE, "bandit", Tier.LARGE, 320, 81, 813797, 0, 10, 10, 16384),
        new Definition(StructureFamilies.BOG_CAUSEWAY, "swamp", Tier.SMALL, 16, 4, 731269, 7, 4, 8, 2048),
        new Definition(StructureFamilies.SWAMP_REMNANTS, "swamp", Tier.SMALL, 20, 4, 733745, 7, 4, 8, 2048),
        new Definition(StructureFamilies.FISHING_CAMP, "swamp", Tier.SMALL, 20, 4, 732507, 7, 4, 8, 4096),
        new Definition(StructureFamilies.SWAMP_HUT, "swamp", Tier.SMALL, 20, 4, 730031, 7, 4, 8, 4096),
        new Definition(StructureFamilies.SWAMP_WATCHTOWER, "swamp", Tier.MEDIUM, 48, 6, 970041, 7, 4, 8, 4096),
        new Definition(StructureFamilies.FLOODED_SHRINE, "swamp", Tier.MEDIUM, 48, 6, 731888, 7, 4, 8, 4096),
        new Definition(StructureFamilies.ABANDONED_SETTLEMENT, "swamp", Tier.LARGE, 96, 8, 730650, 7, 4, 8, 16384),
        new Definition(StructureFamilies.UNDERWATER_RUINS, "water", Tier.SMALL, 20, 4, 733126, 64, 6, 8, 4096)
    );

    public static List<Definition> definitions() {
        return DEFINITIONS;
    }

    private StructureProfileCatalog() {}
}
