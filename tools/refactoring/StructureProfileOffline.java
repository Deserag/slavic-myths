package org.slavicmyths.refactoring;

import java.util.HashSet;
import org.slavicmyths.world.structures.StructureProfileCatalog;
import org.slavicmyths.world.structures.StructureFamilies;

public final class StructureProfileOffline {
    private static int assertions;
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        assertions++;
    }
    public static void main(String[] args) {
        var ids = new HashSet<String>();
        for (var definition : StructureProfileCatalog.definitions()) {
            check(ids.add(definition.id()), "Duplicate profile");
            check(definition.legacySpacing() > definition.legacyJitter() + 1, "Invalid legacy spacing");
            check(definition.legacyJitter() >= 0, "Invalid jitter");
            check(definition.legacySalt() >= 0, "Invalid salt");
            check(definition.water() >= 0 && definition.slope() >= 0, "Negative terrain limits");
            check(definition.foundationDepth() >= 0 && definition.budget() > 0, "Invalid construction policy");
        }
        check(ids.size() == 14, "Expected 14 profiles");
        check(ids.containsAll(StructureFamilies.KURGAN_IDS), "Kurgan IDs");
        check(ids.containsAll(StructureFamilies.CAMP_IDS), "Camp IDs");
        check(ids.containsAll(StructureFamilies.SWAMP_IDS), "Swamp IDs");
        check(StructureProfileCatalog.Tier.SMALL.hardDistance() == 1000, "Small distance");
        check(StructureProfileCatalog.Tier.MEDIUM.hardDistance() == 2000, "Medium distance");
        check(StructureProfileCatalog.Tier.LARGE.hardDistance() == 4000, "Large distance");
        System.out.println("PASS structure profile invariants: " + assertions + " assertions");
    }
}
