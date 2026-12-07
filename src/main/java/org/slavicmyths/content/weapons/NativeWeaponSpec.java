package org.slavicmyths.content.weapons;

import org.slavicmyths.combat.definitions.WeaponDefinition;

/**
 * Typed identity for registered native weapons whose damage, abilities and cooldowns
 * remain owned by their existing item/skill implementations. This descriptor carries
 * no second copy of numerical values or mutable stack state.
 */
public enum NativeWeaponSpec implements WeaponDefinition {
    ANCIENT_CAROLINGIAN_SWORD("ancient_carolingian_sword"),
    ANCIENT_CHEKAN("ancient_chekan"),
    ANCIENT_SPEAR("ancient_spear"),
    ATAMAN_FLAIL("ataman_flail"),
    BATTLE_AXE("battle_axe"),
    BERDYSH("berdysh"),
    BONE_KNIFE("bone_knife"),
    BUTCHERING_KNIFE("butchering_knife"),
    CARVED_STAFF("carved_staff"),
    CHEKAN("chekan"),
    CLUB("club"),
    DESERT_AXE("desert_axe"),
    DESERT_HALBERD("desert_halberd"),
    DESERT_MACE("desert_mace"),
    DESERT_SCYTHE("desert_scythe"),
    DESERT_SWORD("desert_sword"),
    FINIST_BOW("finist_bow"),
    FIRE_HEALING_STAFF("fire_healing_staff"),
    GNETEYA_GREAT_HAMMER("gneteya_great_hammer"),
    ICE_HEALING_STAFF("ice_healing_staff"),
    KARACHUN_SCYTHE("karachun_scythe"),
    LIKHO_STAFF("likho_staff"),
    LOMEYA_HAMMER("lomeya_hammer"),
    MACE("mace"),
    MOROVOY_STAFF("morovoy_staff"),
    MOROZKO_STAFF("morozko_staff"),
    MYTAR_SHACKLED_SICKLE("mytar_shackled_sickle"),
    MYTAR_SICKLE("mytar_sickle"),
    NEVEYA_SCYTHE("neveya_scythe"),
    NIGHTINGALE_DAGGER("nightingale_dagger"),
    NINE_MOR_AXE("nine_mor_axe"),
    NINE_MOR_SPEAR("nine_mor_spear"),
    NOON_SICKLE("noon_sickle"),
    PERUNITE_AXE("perunite_axe"),
    PERUNITE_MACE("perunite_mace"),
    PERUNITE_SWORD("perunite_sword"),
    POLOZ_WHIP("poloz_whip"),
    POOL_SPEAR("pool_spear"),
    RESTORED_CAROLINGIAN_SWORD("restored_carolingian_sword"),
    RESTORED_SPEAR("restored_spear"),
    RITUAL_KNIFE("ritual_knife"),
    SERPENT_CROSSBOW("serpent_crossbow"),
    SILVER_DAGGER("silver_dagger"),
    SILVER_MACE("silver_mace"),
    SILVER_SWORD("silver_sword"),
    STEPPE_VELES_STAFF("steppe_veles_staff"),
    STONE_MACE("stone_mace"),
    STORM_STAFF("storm_staff"),
    THREE_BREATH_CROSSBOW("three_breath_crossbow"),
    THUNDER_AXE("thunder_axe"),
    THUNDER_SPEAR("thunder_spear"),
    TUGARIN_SWORD("tugarin_sword"),
    VELES_STAFF("veles_staff"),
    VICTOR_SPEAR("victor_spear"),
    WOODEN_MACE("wooden_mace"),
    ZHARA_AXE("zhara_axe"),
    ZHARA_FLAIL("zhara_flail"),
    ZHARA_SPEAR("zhara_spear"),
    ZHARA_SULITSA("zhara_sulitsa"),
    ZHARA_SWORD("zhara_sword"),
    ZHARA_THROWING_KNIFE("zhara_throwing_knife");

    private final String id;
    NativeWeaponSpec(String id) { this.id = id; }
    @Override public String id() { return id; }
    @Override public Family family() { return Family.NATIVE; }
    @Override public Rarity rarity() {
        var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", this.id);
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id)
                .orElseThrow(() -> new IllegalStateException("Unregistered native weapon: " + id));
        return Rarity.valueOf(item.components().getOrDefault(net.minecraft.core.component.DataComponents.RARITY,
                net.minecraft.world.item.Rarity.COMMON).name());
    }
}
