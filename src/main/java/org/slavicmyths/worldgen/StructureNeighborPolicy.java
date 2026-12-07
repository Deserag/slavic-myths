package org.slavicmyths.worldgen;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** Existing exclusions for two distinct structure-planning paths. */
final class StructureNeighborPolicy {
    private static final Set<String> ACCEPTED_EXCLUSIONS = Set.of(
            "chud_city", "chud_abandoned", "serpent_hill", "desert_trial_dungeon",
            "badlands_trial_dungeon", "badlands_mountain_mine", "basilisk_temple",
            "malachite_kingdom", "morovoy_raven_arena", "morovoy_fire_zmey_arena");

    private StructureNeighborPolicy() {
    }

    static boolean excludesSimple(ResourceLocation id) {
        return id != null && id.getNamespace().equals("slavicmyths")
                && id.getPath().equals("malachite_kingdom");
    }

    static boolean excludesAccepted(ResourceLocation id) {
        return id != null && id.getNamespace().equals("slavicmyths")
                && ACCEPTED_EXCLUSIONS.contains(id.getPath());
    }
}
