package org.slavicmyths.refactoring;

import java.util.List;
import java.util.Objects;
import org.slavicmyths.world.structures.StructureFamilies;

public final class StructureFamiliesOffline {
    private static int assertions;
    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
        assertions++;
    }
    public static void main(String[] args) {
        equal(List.of("kurgan_small", "kurgan_warrior", "kurgan_great"), StructureFamilies.KURGAN_IDS);
        equal(List.of("bandit_camp_small", "bandit_camp_medium", "bandit_camp_large"), StructureFamilies.CAMP_IDS);
        equal(List.of("gorodishche", "serpent_hill", "sanctuary_unfading_fire", "abode_pure_spring"), StructureFamilies.LARGE_SITE_IDS);
        for (int i = -10; i <= 10; i++) {
            equal(i == 0 ? "kurgan_small" : i == 1 ? "kurgan_warrior" : "kurgan_great", StructureFamilies.kurganId(i));
        }
        for (String id : List.of("kurgan_small", "kurgan_warrior", "kurgan_great",
                "bandit_camp_small", "bandit_camp_medium", "bandit_camp_large",
                "kurgan_unknown", "bandit_camp_custom_small", "kurgan_large", "unknown", "")) {
            equal(id.startsWith("kurgan_") ? "kurgan" : id.startsWith("bandit_camp_") ? "bandit_camp" : null,
                StructureFamilies.legacyFamily(id));
            equal(id.endsWith("small") ? 0 : id.endsWith("great") || id.endsWith("large") ? 2 : 1,
                StructureFamilies.legacyTier(id));
        }
        System.out.println("PASS structure family baseline: " + assertions + " assertions");
    }
}
