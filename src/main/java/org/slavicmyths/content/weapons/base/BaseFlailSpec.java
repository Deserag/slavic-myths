package org.slavicmyths.content.weapons.base;

import org.slavicmyths.combat.definitions.WeaponDefinition;

/** Immutable registration profile for the seven material flails. */
public enum BaseFlailSpec implements WeaponDefinition {
    STONE("stone_flail", "stone", 1F),
    IRON("flail", "iron", 1F),
    GOLD("gold_flail", "gold", 1F),
    DIAMOND("diamond_flail", "diamond", 1.15F),
    NETHERITE("netherite_flail", "netherite", 1.3F),
    SILVER("silver_flail", "silver", 1F),
    PERUNITE("perunite_flail", "perunite", 1.35F);

    private final String id;
    private final String material;
    private final float directMultiplier;

    BaseFlailSpec(String id, String material, float directMultiplier) {
        this.id = id;
        this.material = material;
        this.directMultiplier = directMultiplier;
    }

    @Override public String id() { return id; }
    @Override public Family family() { return Family.BASE; }
    @Override public Rarity rarity() { return Rarity.COMMON; }
    public String material() { return material; }
    public float directMultiplier() { return directMultiplier; }

    public static BaseFlailSpec find(String material) {
        for (var spec : values()) if (spec.material.equals(material)) return spec;
        return null;
    }
}
