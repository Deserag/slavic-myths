package org.slavicmyths.content.weapons.base;

import org.slavicmyths.combat.definitions.WeaponDefinition;

/** Registration-time definitions. Native tiers still own durability, repair and tier bonus. */
public enum BaseWeaponSpec implements WeaponDefinition {
    STONE_SPEAR("spear", "stone", Form.SPEAR),
    STONE_SULITSA("stone_sulitsa", "stone", Form.SULITSA),
    STONE_THROWING_KNIFE("stone_throwing_knife", "stone", Form.THROWING_KNIFE),
    IRON_SPEAR("iron_spear", "iron", Form.SPEAR),
    IRON_SULITSA("iron_sulitsa", "iron", Form.SULITSA),
    IRON_THROWING_KNIFE("iron_throwing_knife", "iron", Form.THROWING_KNIFE),
    GOLD_SPEAR("gold_spear", "gold", Form.SPEAR),
    GOLD_SULITSA("gold_sulitsa", "gold", Form.SULITSA),
    GOLD_THROWING_KNIFE("gold_throwing_knife", "gold", Form.THROWING_KNIFE),
    DIAMOND_SPEAR("diamond_spear", "diamond", Form.SPEAR),
    DIAMOND_SULITSA("diamond_sulitsa", "diamond", Form.SULITSA),
    DIAMOND_THROWING_KNIFE("diamond_throwing_knife", "diamond", Form.THROWING_KNIFE),
    NETHERITE_SPEAR("netherite_spear", "netherite", Form.SPEAR, 10F),
    NETHERITE_SULITSA("netherite_sulitsa", "netherite", Form.SULITSA),
    NETHERITE_THROWING_KNIFE("netherite_throwing_knife", "netherite", Form.THROWING_KNIFE),
    SILVER_SPEAR("silver_spear", "silver", Form.SPEAR),
    SILVER_SULITSA("silver_sulitsa", "silver", Form.SULITSA),
    SILVER_THROWING_KNIFE("silver_throwing_knife", "silver", Form.THROWING_KNIFE),
    PERUNITE_SPEAR("perunite_spear", "perunite", Form.SPEAR, 8.5F),
    PERUNITE_SULITSA("perunite_sulitsa", "perunite", Form.SULITSA),
    PERUNITE_THROWING_KNIFE("perunite_throwing_knife", "perunite", Form.THROWING_KNIFE);

    public enum Form { SPEAR, SULITSA, THROWING_KNIFE }

    private final String id;
    private final String material;
    private final Form form;
    private final float spearDamageOverride;

    BaseWeaponSpec(String id, String material, Form form) {
        this(id, material, form, 0);
    }

    BaseWeaponSpec(String id, String material, Form form, float spearDamageOverride) {
        this.id = id;
        this.material = material;
        this.form = form;
        this.spearDamageOverride = spearDamageOverride;
    }

    @Override public String id() { return id; }
    @Override public Family family() { return Family.BASE; }
    @Override public Rarity rarity() { return Rarity.COMMON; }
    public String material() { return material; }
    public Form form() { return form; }

    /** Total spear damage in HP, including vanilla base damage; not the modifier amount. */
    public float spearDamage(float tierBonus) {
        if (form != Form.SPEAR) throw new IllegalStateException("Not a spear: " + id);
        return spearDamageOverride > 0 ? spearDamageOverride : 4 + tierBonus;
    }

    /** Compatibility lookup: unknown material/form combinations remain owned by the caller. */
    public static BaseWeaponSpec find(String material, String form) {
        for (BaseWeaponSpec spec : values())
            if (spec.material.equals(material) && spec.form.name().toLowerCase(java.util.Locale.ROOT).equals(form)) return spec;
        return null;
    }
}
