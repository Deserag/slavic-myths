package org.slavicmyths.refactoring;

import java.util.List;
import java.util.Set;
import org.slavicmyths.content.runes.marine.MarineRuneDefinition;

/** Literal baseline independent of Minecraft, event executors and the extraction fixture. */
public final class MarineRuneDefinitionOffline {
    private static int checks;

    private static void check(boolean value, String message) {
        checks++;
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static void exact(double actual, double expected) {
        check(Double.doubleToLongBits(actual) == Double.doubleToLongBits(expected), "Exact scalar");
    }

    public static void main(String[] args) {
        String[] ids = {"tide", "abyss", "storm"};
        var values = MarineRuneDefinition.values();
        check(values.length == 3, "Definition count");
        check(MarineRuneDefinition.IDS.equals(List.of(ids)), "Original catalog insertion order");
        check(MarineRuneDefinition.LEGACY_CATEGORIES.equals(Set.of("armor", "spear")), "Legacy descriptive categories");
        for (int i = 0; i < ids.length; i++) {
            check(values[i].id().equals(ids[i]), "Existing saved rune ID");
            check(values[i].itemId().equals("rune_" + ids[i]), "Registered item ID");
            check(MarineRuneDefinition.contains(ids[i]), "Known rune");
        }
        for (String id : List.of("", "TIDE", "rune_tide", "tide ", "unknown", "storm_iv")) {
            check(!MarineRuneDefinition.contains(id), "Unknown IDs remain rejected");
        }
        try {
            MarineRuneDefinition.contains(null);
            throw new AssertionError("Null facade semantics changed");
        } catch (NullPointerException expected) {
            checks++;
        }
        check(MarineRuneDefinition.WALK_MODIFIER.equals("rune_tide_walk"), "Walk modifier identity");
        check(MarineRuneDefinition.SWIM_MODIFIER.equals("rune_tide_swim"), "Swim modifier identity");
        check(MarineRuneDefinition.VISION_KEY.equals("SlavicMarineRuneAbyssNightVision"), "Vision ownership key");
        check(MarineRuneDefinition.STORM_READY_KEY.equals("SlavicMarineRuneStormReady"), "Cooldown key");
        check(MarineRuneDefinition.VISION_TICKS == 260, "Vision duration");
        check(MarineRuneDefinition.VISION_REFRESH_BELOW == 220, "Strict refresh threshold");
        check(MarineRuneDefinition.STORM_COOLDOWN_TICKS == 160, "Eight-second cooldown");
        check(MarineRuneDefinition.CHAIN_TARGET_LIMIT == 2, "Chain cap");
        exact(MarineRuneDefinition.WALK_BONUS, .10D);
        exact(MarineRuneDefinition.SWIM_BONUS, .15D);
        exact(MarineRuneDefinition.CHAIN_RADIUS, 2D);
        check(Float.floatToIntBits(MarineRuneDefinition.CHAIN_DAMAGE) == Float.floatToIntBits(1F), "Chain HP");
        check(Float.floatToIntBits(MarineRuneDefinition.DIRECT_DAMAGE) == Float.floatToIntBits(2F), "Primary HP");
        try {
            MarineRuneDefinition.IDS.clear();
            throw new AssertionError("Mutable IDs");
        } catch (UnsupportedOperationException expected) {
            checks++;
        }
        try {
            MarineRuneDefinition.LEGACY_CATEGORIES.clear();
            throw new AssertionError("Mutable categories");
        } catch (UnsupportedOperationException expected) {
            checks++;
        }
        values[0] = null;
        check(MarineRuneDefinition.values()[0] == MarineRuneDefinition.TIDE, "Enum copy isolation");
        System.out.println("Marine rune definitions PASS: " + checks + " independent baseline assertions");
    }
}
