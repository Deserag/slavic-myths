package org.slavicmyths.verify;

import java.io.StringReader;
import java.util.*;
import org.slavicmyths.registry.CreativeCatalog;

/** Java catalog/parser contracts only. No Minecraft classes, bootstrap, client, server or world. */
public final class CreativeCatalogChecks {
    private static int checks;
    private static void check(boolean ok, String label) { checks++; if (!ok) throw new AssertionError(label); }
    private static void invalid(String rows) throws Exception {
        try { CreativeCatalog.read(new StringReader(rows)); throw new AssertionError("Invalid catalog accepted"); }
        catch (IllegalArgumentException expected) { checks++; }
    }
    public static void main(String[] args) throws Exception {
        var entries = CreativeCatalog.entries();
        check(entries.size() >= 3174, "At least 3174 catalogued IDs");
        invalid("sword\tweapons\ta\nsword\ttools\tb\n");
        invalid("sword\tunknown\ta\n");
        invalid("sword\tweapons\n");
        invalid("BAD ID\tweapons\ta\n");
        invalid("sword\tweapons\t\n");
        var parsed = CreativeCatalog.read(new StringReader("# comment\n\nsword\tweapons\ta\nbook\tslavicmyths\tb\nknife\tweapons\tc\n"));
        check(parsed.get("sword").order() == 0 && parsed.get("knife").order() == 1 && parsed.get("book").order() == 0, "Independent tab order");
        try { entries.clear(); throw new AssertionError("Mutable catalog"); }
        catch (UnsupportedOperationException expected) { checks++; }
        check(CreativeCatalog.entry("unregistered_future_item") == null, "Unknown is distinguishable from intentionally hidden");
        check(CreativeCatalog.order("unregistered_future_item") == Integer.MAX_VALUE, "Fallback follows known items");
        check(CreativeCatalog.category("bear_cub_spawn_egg") == -1 && CreativeCatalog.category("doe_spawn_egg") == -1, "Family eggs remain hidden");
        for (var entry : entries.entrySet()) {
            var e = entry.getValue();
            check(e.tab().equals("hidden") || CreativeCatalog.category(entry.getKey()) >= 0, "Valid category " + entry.getKey());
        }
        for (var tab : CreativeCatalog.TABS) {
            var orders = entries.values().stream().filter(e -> e.tab().equals(tab)).map(CreativeCatalog.Entry::order).sorted().toList();
            check(!orders.isEmpty(), "Nonempty tab " + tab);
            for (int i = 0; i < orders.size(); i++) check(orders.get(i) == i, "Contiguous order " + tab);
        }
        check(CreativeCatalog.category("karachun_scythe") == 9 && CreativeCatalog.category("morozko_staff") == 9, "Boss combat items");
        check(CreativeCatalog.category("butchering_knife") == 4 && CreativeCatalog.category("perunite_axe") == 4, "Work purpose overrides sword/axe type");
        check(CreativeCatalog.category("three_breath_crossbow") == 9, "Special ranged weapon");
        check(CreativeCatalog.category("thunder_crystal_powder") == 7, "Magical brewing component");
        check(CreativeCatalog.category("wheat_flour") == 3 && CreativeCatalog.category("hearth") == 6, "Kitchen purpose");
        check(entries.values().stream().filter(e -> e.tab().equals("furniture")).count() == 138, "Wood and stone palettes, throne and ten storage entries");
        check(CreativeCatalog.category("pine_chair") == 12 && CreativeCatalog.category("blackwood_weapon_rack") == 12, "Furniture category does not shift old indices");
        check(entries.values().stream().filter(e -> e.tab().equals("heads")).count() == 22, "Twenty-two trophy heads in dedicated tab");
        for (String id : List.of("grove_guardian_head","zharenitsa_head","posten_head","magma_lord_head"))
            check(CreativeCatalog.entry(id).tab().equals("heads"), "Nether boss head category " + id);
        for (String id : List.of("chud_mining_lantern","chud_master_pickaxe","chud_multitool_axe","chud_mining_lift"))
            check(CreativeCatalog.category(id) == 4, "Functional Chud item in tools " + id);
        for (String id : List.of("chud_multitool_pickaxe","chud_multitool_shovel"))
            check(CreativeCatalog.entry(id).tab().equals("hidden") && CreativeCatalog.category(id) == -1, "Internal multitool mode stays hidden " + id);
        check(CreativeCatalog.TABS.get(13).equals("runes"), "Dedicated rune tab preserves previous indices");
        var expectedRunes = List.of("rune_strength", "rune_speed", "rune_resilience", "rune_heat", "rune_crushing", "rune_wind", "rune_blood", "rune_fortitude", "rune_counterstrike_iii", "rune_hunter_iii", "rune_last_stand_iii", "rune_depths_iii", "rune_miner_iii", "rune_excavator_iii", "rune_farmer_iii", "rune_lumberjack_iii", "rune_unbreakable_iv", "rune_perun_rage_iv", "rune_forest_spirit_iv", "rune_mastery_iv", "rune_miner_iv", "rune_excavator_iv", "rune_farmer_iv", "rune_lumberjack_iv", "rune_thunder", "rune_forest", "rune_midday", "rune_shadow", "rune_protection", "rune_life", "mining_rune_1", "mining_rune_2", "fortune_rune_1", "rune_floating_weapon", "rune_flight", "rune_rare_protection", "rune_death", "rune_berserker", "rune_sacrifice", "rune_ominous_aura", "rune_earth_heart_iii", "rune_earth_lord_iv", "rune_veles_oath_iv", "rune_stomp", "rune_dispelling", "rune_pursuit", "rune_suppression", "rune_battle_line", "frost_resistance_rune", "frost_rune", "rune_of_waning", "rune_mor_breath", "rune_dragon_flame", "rune_storm_strike", "rune_ash_mantle", "rune_magma_1", "rune_magma_2", "rune_shadow_face", "rune_morova_lingering", "rune_trizna_ember_ward", "rune_navya_roots", "rune_unpaid_debt", "rune_beast_hunger", "rune_tide", "rune_abyss", "rune_storm", "rune_crushing_pressure", "rune_icy_fever", "rune_fiery_retribution", "rune_silence", "rune_fracture", "rune_deadly_harvest", "rune_cursed_gaze", "rune_tremor_iii", "rune_eternal_flame", "rune_elemental_union", "rune_unyielding", "rune_trial_health", "rune_trial_guard", "rune_trial_might", "rune_trial_recovery", "rune_trial_tempering", "rune_trial_vitality", "rune_trial_blood", "rune_trial_fire", "rune_trial_ice", "rune_trial_toxin", "rune_trial_mor", "rune_trial_focus", "rune_trial_laceration", "rune_trial_frostbite", "rune_trial_poison", "rune_trial_stagger", "rune_trial_thunder", "rune_trial_ignition", "rune_trial_mastery", "rune_trial_fortress", "rune_trial_steel", "rune_trial_echo", "rune_trial_titan", "rune_trial_bastion", "rune_trial_elements", "rune_trial_time", "rune_trial_doom", "rune_trial_immortal", "blank_rune_1", "blank_rune_2", "blank_rune_3", "blank_rune_4", "rune_flight_fragment", "rune_rare_protection_fragment", "rune_death_fragment", "rune_berserker_fragment", "magma_rune_fragment", "ancient_rune_fragment");
        var actualRunes = entries.entrySet().stream().filter(e -> e.getValue().tab().equals("runes")).sorted(java.util.Comparator.comparingInt(e -> e.getValue().order())).map(java.util.Map.Entry::getKey).toList();
        check(actualRunes.equals(expectedRunes), "All 115 rune items in exact family/rarity order");
        check(CreativeCatalog.category("rune_chisel") == 4, "Rune chisel remains a tool");
        System.out.println("CREATIVE_CATALOG_OFFLINE_PASS checks=" + checks + " items=" + entries.size() + " game_starts=0");
    }
}
