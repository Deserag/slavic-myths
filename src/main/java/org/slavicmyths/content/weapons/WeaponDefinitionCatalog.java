package org.slavicmyths.content.weapons;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.slavicmyths.combat.definitions.WeaponDefinition;
import org.slavicmyths.combat.definitions.WeaponDefinition.Family;
import org.slavicmyths.registry.CreativeCatalog;

/** Canonical logical ID catalogue. Normalized regional definitions remain the parameter owners. */
public final class WeaponDefinitionCatalog {
    public record Entry(String id, Family family, WeaponDefinition definition) {}
    private static final Set<String> LEGACY_IDS = Set.of(
            "ice_captain_axes", "snow_wanderer_hammers", "ice_queen_spear_staff",
            "absolute_silence_sword", "silence_blades", "northern_beast_claws",
            "ice_sword", "ice_axe", "ice_mace",
            "ice_halberd", "ice_scythe", "winter_hunt_bow",
            "ice_crossbow", "gneteya_great_hammer", "abyss_staff",
            "ancient_carolingian_sword", "ancient_chekan", "ancient_spear",
            "ashen_greatsword", "ataman_flail", "battle_axe",
            "berdysh", "bone_arrow", "bone_knife",
            "butchering_knife", "carved_staff", "chekan",
            "chud_multitool_axe", "club", "diamond_flail",
            "diamond_spear", "diamond_sulitsa", "diamond_throwing_knife",
            "empowered_infernal_bow", "finist_bow", "flail",
            "gift_ilya_shield", "gold_flail", "gold_spear",
            "gold_sulitsa", "gold_throwing_knife", "heavy_bow",
            "infernal_bow", "iron_spear", "iron_sulitsa",
            "iron_throwing_knife", "karachun_scythe", "likho_staff",
            "lomeya_hammer", "lomeya_hammer_offhand", "mace",
            "morovoy_staff", "morozko_staff", "mytar_shackled_sickle",
            "mytar_sickle", "navya_ostroga", "netherite_flail",
            "netherite_spear", "netherite_sulitsa", "netherite_throwing_knife",
            "neveya_scythe", "nightingale_dagger", "nine_mor_axe",
            "nine_mor_shield", "nine_mor_spear", "noon_sickle",
            "perunite_axe", "perunite_flail", "perunite_mace",
            "perunite_shield", "perunite_spear", "perunite_sulitsa",
            "perunite_sword", "perunite_throwing_knife", "pharaohka_trident",
            "poloz_whip", "pool_spear", "restored_carolingian_sword",
            "restored_spear", "retainer_shield", "ritual_knife",
            "serpent_crossbow", "shadow_throwing_knife", "short_bow",
            "silver_dagger", "silver_flail", "silver_mace",
            "silver_spear", "silver_sulitsa", "silver_sword",
            "silver_throwing_knife", "spear", "stone_flail",
            "stone_mace", "stone_sulitsa", "stone_throwing_knife",
            "storm_anchor", "storm_harpoon", "storm_staff",
            "three_breath_crossbow", "thunder_axe", "thunder_spear",
            "trophy_kalin_sabre", "tugarin_sword", "veles_staff",
            "victor_spear", "volcanic_heart_flail", "ward_shield",
            "wooden_mace", "zhara_axe", "zhara_flail",
            "zhara_spear", "zhara_sulitsa", "zhara_sword",
            "zhara_throwing_knife", "zhelva_shield");
    private static final Map<String,Entry> ENTRIES=build();

    private static Map<String,Entry> build() {
        var sorted=new java.util.TreeMap<String,Entry>();
        for(var entry:CreativeCatalog.entries().entrySet())if(entry.getValue().tab().equals("weapons"))
            sorted.put(entry.getKey(),new Entry(entry.getKey(),Family.LEGACY,null));
        for(String id:LEGACY_IDS)sorted.putIfAbsent(id,new Entry(id,Family.LEGACY,null));
        for(String id:java.util.List.of("steppe_veles_staff","ice_healing_staff","fire_healing_staff"))
            sorted.putIfAbsent(id,new Entry(id,Family.LEGACY,null));
        add(sorted,org.slavicmyths.content.weapons.base.BaseWeaponSpec.values());
        add(sorted,org.slavicmyths.savanna.SteppeWeaponSpec.values());
        add(sorted,org.slavicmyths.winter.WinterWeaponSpec.values());
        add(sorted,org.slavicmyths.desert.DesertWeaponSpec.values());
        add(sorted,org.slavicmyths.nethersmithing.NetherWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.marine.MarineWeaponSpec.values());
        return Collections.unmodifiableMap(new LinkedHashMap<>(sorted));
    }

    private static void add(Map<String,Entry> entries,WeaponDefinition... definitions) {
        for(var definition:definitions) {
            var previous=entries.get(definition.id());
            if(previous!=null && previous.definition()!=null)throw new IllegalStateException("Duplicate weapon definition: "+definition.id());
            entries.put(definition.id(),new Entry(definition.id(),definition.family(),definition));
        }
    }

    public static boolean contains(String id){return ENTRIES.containsKey(java.util.Objects.requireNonNull(id));}
    public static Entry find(String id){return ENTRIES.get(java.util.Objects.requireNonNull(id));}
    public static Set<String> ids(){return ENTRIES.keySet();}
    public static Map<String,Entry> entries(){return ENTRIES;}
    private WeaponDefinitionCatalog(){}
}
