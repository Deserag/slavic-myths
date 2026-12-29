package org.slavicmyths.dungeon;

import java.util.List;

/**
 * Stable region IDs and existing trial encounter roster policies.
 * Geometry and random draws remain owned by the versioned DungeonPlan.
 * This catalogue does not own boss attributes, items, rewards or loot.
 */
public enum DungeonRegion {
    DESERT("desert", List.of("ant_queen", "sand_king"), List.of()),
    BADLANDS("badlands", List.of("great_griffon_vulture", "gold_lizard", "basilisk", "clay_ivanushka"), List.of()),
    WINTER("winter", List.of("northern_wolverine", "winter_owl", "ship_captain"), List.of("northern_wolverine")),
    SAVANNA("savanna", List.of("black_hyena", "polkan", "div"), List.of("persian_leopard"));

    static final List<String> DESERT_LEGACY_EARLY = List.of("podzemnik", "large_podzemnik");
    static final List<String> DESERT_FIRST_V3 = List.of("large_podzemnik", "kladovik", "ovinnik", "fire_serpent");
    static final List<String> DESERT_REGIONAL_V3 = List.of("hala", "indrik_zmey", "storm_idol");
    private static final List<String> SECRET = List.of("kladovik");
    private static final List<String> OPTIONAL = List.of("large_podzemnik", "kladovik", "fire_serpent");

    private final String id;
    private final List<String> gateRoster;
    private final List<String> regionalOptional;

    DungeonRegion(String id, List<String> gateRoster, List<String> regionalOptional) {
        this.id = id;
        this.gateRoster = gateRoster;
        this.regionalOptional = regionalOptional;
    }

    public String id() {
        return id;
    }

    public List<String> gateRoster() {
        return gateRoster;
    }

    public static DungeonRegion require(String id) {
        return switch (id) {
            case "desert" -> DESERT;
            case "badlands" -> BADLANDS;
            case "winter" -> WINTER;
            case "savanna" -> SAVANNA;
            default -> throw new IllegalArgumentException("Unknown trial region " + id);
        };
    }

    public List<String> optionalRoster(boolean secret) {
        return regionalOptional.isEmpty() ? (secret ? SECRET : OPTIONAL) : regionalOptional;
    }

    public List<String> roamingRoster() {
        // Only wandering encounters change. Keep the same number of rooms and gate bosses.
        return switch (this) {
            case DESERT, BADLANDS -> List.of("podzemnik","large_podzemnik","ovinnik","fire_serpent","upyr","nav","kurgan_druzhinnik");
            case WINTER -> List.of("northern_wolverine","upyr","nav","kurgan_druzhinnik");
            case SAVANNA -> List.of("persian_leopard","upyr","nav","kurgan_druzhinnik");
        };
    }

    /** Substitute gate bosses only after the common graph is generated. */
    List<String> gateBosses(int index, int count, boolean doubled, List<String> early) {
        if (this == BADLANDS) {
            if (index == count - 1) {
                return doubled ? List.of(gateRoster.get(2), gateRoster.get(3)) : List.of(gateRoster.get(3));
            }
            if (index == count - 2 && !doubled) {
                return List.of(gateRoster.get(2));
            }
            return List.of(early.get(index % early.size()));
        }
        if (this == WINTER || this == SAVANNA) {
            if (index == count - 1) {
                return doubled ? List.of(gateRoster.get(1), gateRoster.get(2)) : List.of(gateRoster.get(2));
            }
            return List.of(gateRoster.get(index % 2));
        }
        throw new IllegalStateException("Desert gate roster belongs to the legacy plan RNG");
    }
}
