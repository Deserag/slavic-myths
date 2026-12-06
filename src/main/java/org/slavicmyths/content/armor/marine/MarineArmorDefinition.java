package org.slavicmyths.content.armor.marine;

/** Registration-time values only; no registry, world, effects or client dependencies. */
public enum MarineArmorDefinition {
    HELMET("tide_helmet", 3, 407),
    CHESTPLATE("abyss_chestplate", 9, 592),
    LEGGINGS("storm_leggings", 7, 555),
    BOOTS("waterwalk_boots", 3, 481);

    public static final String MATERIAL_ID = "marine_armor";
    public static final int ENCHANTMENT_VALUE = 18;
    public static final float TOUGHNESS = 3F;
    public static final float KNOCKBACK_RESISTANCE = .05F;

    private final String itemId;
    private final int defense;
    private final int durability;

    MarineArmorDefinition(String itemId, int defense, int durability) {
        this.itemId = itemId;
        this.defense = defense;
        this.durability = durability;
    }

    public String itemId() { return itemId; }
    public int defense() { return defense; }
    public int durability() { return durability; }
}
