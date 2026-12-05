package org.slavicmyths.worldgen;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

/** Read-only selection from an already published record list. Never loads or creates a site. */
final class SavedSiteSearch {
    static final int DEFAULT_RADIUS = 1024;

    private SavedSiteSearch() {
    }

    static Optional<ManualStructureRecords.Entry> nearest(
            List<ManualStructureRecords.Entry> entries, BlockPos origin, int radius,
            Predicate<ManualStructureRecords.Entry> matches,
            Predicate<ManualStructureRecords.Entry> valid) {
        double radiusSquared = (double) radius * radius;
        // Match before distance; perform caller-specific validation only inside the radius.
        // Ordered min retains the first equal-distance record.
        return entries.stream()
                .filter(matches)
                .filter(entry -> entry.arrival().distSqr(origin) <= radiusSquared)
                .filter(valid)
                .min(Comparator.comparingDouble(entry -> entry.arrival().distSqr(origin)));
    }

    static Optional<ManualStructureRecords.Entry> nearestFamily(
            List<ManualStructureRecords.Entry> entries, BlockPos origin, String family) {
        return nearest(entries, origin, DEFAULT_RADIUS, entry -> entry.family().equals(family),
                entry -> true);
    }

    static Optional<ManualStructureRecords.Entry> nearestTier(
            List<ManualStructureRecords.Entry> entries, BlockPos origin, String family, int tier) {
        return nearest(entries, origin, DEFAULT_RADIUS,
                entry -> entry.family().equals(family) && entry.tier() == tier, entry -> true);
    }
}
