package org.slavicmyths.content.armor.hunt;

import java.util.List;

/** Intermediate survival armor, independent of the Minecraft runtime. */
public enum HuntArmorRules {
    NORTH_HUNTER("north_hunter", List.of(3,7,6,3), List.of(1,1,1,1), 20, 1.0F, "winter_steel_ingot"),
    VOLKOLAK("volkolak", List.of(3,7,5,3), List.of(1,1,1,1), 19, 0.5F, "klyk_volkolaka"),
    FIRE_SERPENT("fire_serpent", List.of(3,6,5,3), List.of(1,1,1,1), 19, 0.5F, "pylayuschaya_cheshuya"),
    HEARTH_GUARDIAN("hearth_guardian", List.of(3,7,5,3), List.of(1,1,1,1), 19, 0.5F, "ovinnaya_zola"),
    PODVEY("podvey", List.of(3,6,5,3), List.of(0,1,1,0), 18, 0.5F, "uzel_podveya");

    public final String key;
    public final List<Integer> defense, health;
    public final int durabilityMultiplier;
    public final float toughness;
    public final String repairMaterial;

    HuntArmorRules(String key, List<Integer> defense, List<Integer> health,
                   int durabilityMultiplier, float toughness, String repairMaterial) {
        this.key = key;
        this.defense = defense;
        this.health = health;
        this.durabilityMultiplier = durabilityMultiplier;
        this.toughness = toughness;
        this.repairMaterial = repairMaterial;
    }

    private static final List<Integer> BASE_DURABILITY = List.of(11,16,15,13);
    public int durability(int slot) { return BASE_DURABILITY.get(slot) * durabilityMultiplier; }
    public static double speed(HuntArmorRules fullSet, boolean night) {
        return fullSet == PODVEY || fullSet == VOLKOLAK ? .10 : 0;
    }
    public static float damageMultiplier(HuntArmorRules fullSet, boolean fire, boolean fall, boolean frost) {
        if (fullSet == FIRE_SERPENT && fire) return 0F;
        if (fullSet == HEARTH_GUARDIAN && fire) return .5F;
        if (fullSet == PODVEY && fall) return .5F;
        if (fullSet == NORTH_HUNTER && frost) return .5F;
        return 1F;
    }
    /** Shorten only new or extended burns, not every tick of an existing burn. */
    public static int burnTicks(int ticks, int previous) {
        return ticks > 0 && ticks > previous ? Math.max(1, (ticks + 1) / 2) : ticks;
    }
}
