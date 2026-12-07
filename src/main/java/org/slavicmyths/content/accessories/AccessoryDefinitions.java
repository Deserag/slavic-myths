package org.slavicmyths.content.accessories;

import java.util.List;
import java.util.Map;

/** Immutable bootstrap identities; never initializes registries, effects, worlds or clients. */
public final class AccessoryDefinitions {
    public enum Rank { COMMON, UNCOMMON, RARE, EPIC }
    public record Definition(String id, String slot, Rank rarity) { }

    public static final List<Definition> BOSSACCESSORIES = List.of(
        new Definition("crusher_ring", "ring", Rank.RARE),
        new Definition("suppression_charm", "charm", Rank.RARE),
        new Definition("commander_belt", "belt", Rank.RARE),
        new Definition("beast_essence_ring", "ring", Rank.RARE),
        new Definition("swamp_guard_necklace", "necklace", Rank.UNCOMMON),
        new Definition("mor_blood_ring", "ring", Rank.RARE),
        new Definition("corruption_necklace", "necklace", Rank.RARE),
        new Definition("morok_cloak", "charm", Rank.EPIC),
        new Definition("firebird_amulet", "necklace", Rank.EPIC),
        new Definition("three_elements_headband", "head", Rank.EPIC),
        new Definition("great_poloz_belt", "belt", Rank.EPIC)
    );

    public static final List<Definition> EARLYACCESSORIES = List.of(
        new Definition("copper_ring", "ring", Rank.COMMON),
        new Definition("iron_ring", "ring", Rank.COMMON),
        new Definition("silver_ring", "ring", Rank.COMMON),
        new Definition("archer_ring", "ring", Rank.COMMON),
        new Definition("bronze_torc", "necklace", Rank.COMMON),
        new Definition("amber_beads", "necklace", Rank.COMMON),
        new Definition("druzhinnik_belt", "belt", Rank.COMMON),
        new Definition("bandit_belt", "belt", Rank.COMMON),
        new Definition("fortitude_charm", "charm", Rank.COMMON),
        new Definition("copper_headband", "head", Rank.COMMON),
        new Definition("leather_headband", "head", Rank.COMMON),
        new Definition("blood_sacrifice_ring", "ring", Rank.UNCOMMON),
        new Definition("seer_headband", "head", Rank.UNCOMMON),
        new Definition("ratnik_belt", "belt", Rank.UNCOMMON)
    );

    public static final List<Definition> EXCHANGEACCESSORIES = List.of(
        new Definition("spellcaster_headband", "head", Rank.RARE),
        new Definition("exhaustion_ring", "ring", Rank.RARE),
        new Definition("reflection_necklace", "necklace", Rank.RARE),
        new Definition("second_wind_charm", "charm", Rank.EPIC),
        new Definition("lucky_ring", "ring", Rank.RARE),
        new Definition("dream_necklace", "necklace", Rank.RARE),
        new Definition("catstep_belt", "belt", Rank.RARE),
        new Definition("timeless_ring", "ring", Rank.EPIC),
        new Definition("longevity_necklace", "necklace", Rank.RARE),
        new Definition("healer_charm", "charm", Rank.RARE),
        new Definition("pure_blood_headband", "head", Rank.RARE),
        new Definition("vital_regen_ring", "ring", Rank.RARE),
        new Definition("vitality_belt", "belt", Rank.RARE),
        new Definition("heavyweight_belt", "belt", Rank.RARE),
        new Definition("weapon_master_ring", "ring", Rank.RARE),
        new Definition("guardian_headband", "head", Rank.RARE)
    );

    public static final List<Definition> NETHERACCESSORIES = List.of(
        new Definition("bone_spike_necklace", "necklace", Rank.UNCOMMON),
        new Definition("ash_headband", "head", Rank.UNCOMMON),
        new Definition("pekelnik_headband", "head", Rank.UNCOMMON),
        new Definition("salamander_belt", "belt", Rank.UNCOMMON),
        new Definition("whisper_necklace", "necklace", Rank.UNCOMMON),
        new Definition("spore_charm", "charm", Rank.UNCOMMON),
        new Definition("living_roots_belt", "belt", Rank.RARE),
        new Definition("absorbed_flame_necklace", "necklace", Rank.RARE),
        new Definition("volcanic_heart_ring", "ring", Rank.RARE),
        new Definition("four_faces_accessory_crown", "head", Rank.EPIC),
        new Definition("soul_eater_ring", "ring", Rank.EPIC),
        new Definition("devastation_charm", "charm", Rank.EPIC),
        new Definition("unyielding_crown", "head", Rank.EPIC)
    );

    public static final List<Definition> PEACEFULACCESSORIES = List.of(
        new Definition("wisdom_ring", "ring", Rank.UNCOMMON),
        new Definition("worker_ring", "ring", Rank.UNCOMMON),
        new Definition("craftsman_belt", "belt", Rank.UNCOMMON),
        new Definition("builder_belt", "belt", Rank.UNCOMMON),
        new Definition("fisher_necklace", "necklace", Rank.UNCOMMON),
        new Definition("herder_necklace", "necklace", Rank.UNCOMMON),
        new Definition("butcher_amulet", "necklace", Rank.UNCOMMON),
        new Definition("merchant_charm", "charm", Rank.UNCOMMON),
        new Definition("cook_charm", "charm", Rank.UNCOMMON),
        new Definition("defender_amulet", "ring", Rank.RARE),
        new Definition("alchemist_headband", "head", Rank.UNCOMMON),
        new Definition("loyal_companion_belt", "belt", Rank.UNCOMMON),
        new Definition("voivode_belt", "belt", Rank.RARE)
    );

    public static final List<Definition> REGIONALBADLANDSACCESSORIES = List.of(
        new Definition("malachite_signet", "ring", Rank.UNCOMMON),
        new Definition("jasper_necklace", "necklace", Rank.UNCOMMON),
        new Definition("stone_step_belt", "belt", Rank.UNCOMMON),
        new Definition("agate_headband", "head", Rank.UNCOMMON),
        new Definition("mountain_wanderer_charm", "charm", Rank.UNCOMMON),
        new Definition("great_griffon_feather", "charm", Rank.RARE),
        new Definition("golden_scale_necklace", "necklace", Rank.RARE),
        new Definition("living_clay_charm", "charm", Rank.RARE),
        new Definition("basilisk_signet", "ring", Rank.RARE),
        new Definition("mountain_giant_belt", "belt", Rank.RARE),
        new Definition("jasper_crusher_headband", "head", Rank.RARE),
        new Definition("aspid_heart_signet", "ring", Rank.EPIC),
        new Definition("malachite_mistress_necklace", "necklace", Rank.EPIC),
        new Definition("unbreakable_titan_belt", "belt", Rank.EPIC),
        new Definition("petrification_crown", "head", Rank.EPIC),
        new Definition("unbreakable_mountain_heart", "charm", Rank.EPIC)
    );

    public static final List<Definition> REGIONALDESERTACCESSORIES = List.of(
        new Definition("desert_traveler_headband", "head", Rank.UNCOMMON),
        new Definition("dune_belt", "belt", Rank.UNCOMMON),
        new Definition("chitin_necklace", "necklace", Rank.UNCOMMON),
        new Definition("scorching_sand_charm", "charm", Rank.UNCOMMON),
        new Definition("venom_blood_ring", "ring", Rank.UNCOMMON),
        new Definition("scorpion_sting_ring", "ring", Rank.RARE),
        new Definition("serpent_venom_necklace", "necklace", Rank.RARE),
        new Definition("solar_eye_headband", "head", Rank.RARE),
        new Definition("ant_queen_charm", "charm", Rank.RARE),
        new Definition("sandstorm_belt", "belt", Rank.RARE),
        new Definition("solar_burn_necklace", "necklace", Rank.RARE),
        new Definition("venom_lord_crown", "head", Rank.EPIC),
        new Definition("infected_wound_ring", "ring", Rank.EPIC),
        new Definition("scorching_sun_necklace", "necklace", Rank.EPIC),
        new Definition("sand_king_diadem", "head", Rank.EPIC),
        new Definition("royal_swarm_charm", "charm", Rank.EPIC)
    );

    public static final List<Definition> REGIONALSAVANNAACCESSORIES = List.of(
        new Definition("steppe_wind_headband", "head", Rank.UNCOMMON),
        new Definition("saiga_belt", "belt", Rank.UNCOMMON),
        new Definition("swift_strike_ring", "ring", Rank.UNCOMMON),
        new Definition("steppe_eagle_feather", "charm", Rank.UNCOMMON),
        new Definition("predator_necklace", "necklace", Rank.UNCOMMON),
        new Definition("persian_leopard_ring", "ring", Rank.RARE),
        new Definition("polkan_belt", "belt", Rank.RARE),
        new Definition("black_hyena_necklace", "necklace", Rank.RARE),
        new Definition("recklessness_headband", "head", Rank.RARE),
        new Definition("broken_chains_charm", "charm", Rank.RARE),
        new Definition("reckless_warrior_crown", "head", Rank.EPIC),
        new Definition("thousand_strikes_ring", "ring", Rank.EPIC),
        new Definition("fragile_might_necklace", "necklace", Rank.EPIC),
        new Definition("elusive_shadow_charm", "charm", Rank.EPIC)
    );

    public static final List<Definition> REGIONALWINTERACCESSORIES = List.of(
        new Definition("northern_traveler_headband", "head", Rank.UNCOMMON),
        new Definition("snow_tracker_belt", "belt", Rank.UNCOMMON),
        new Definition("winter_hunter_charm", "charm", Rank.UNCOMMON),
        new Definition("ice_crystal_necklace", "necklace", Rank.UNCOMMON),
        new Definition("auka_crown", "head", Rank.RARE),
        new Definition("gluheya_charm", "charm", Rank.RARE),
        new Definition("northern_beast_ring", "ring", Rank.RARE),
        new Definition("polar_vision_headband", "head", Rank.RARE),
        new Definition("ice_captain_charm", "charm", Rank.RARE),
        new Definition("absolute_zero_belt", "belt", Rank.EPIC),
        new Definition("ice_shatter_ring", "ring", Rank.EPIC),
        new Definition("eternal_winter_necklace", "necklace", Rank.EPIC)
    );

    public static final Map<String, List<Definition>> FAMILIES = Map.ofEntries(
        Map.entry("BOSSACCESSORIES", BOSSACCESSORIES),
        Map.entry("EARLYACCESSORIES", EARLYACCESSORIES),
        Map.entry("EXCHANGEACCESSORIES", EXCHANGEACCESSORIES),
        Map.entry("NETHERACCESSORIES", NETHERACCESSORIES),
        Map.entry("PEACEFULACCESSORIES", PEACEFULACCESSORIES),
        Map.entry("REGIONALBADLANDSACCESSORIES", REGIONALBADLANDSACCESSORIES),
        Map.entry("REGIONALDESERTACCESSORIES", REGIONALDESERTACCESSORIES),
        Map.entry("REGIONALSAVANNAACCESSORIES", REGIONALSAVANNAACCESSORIES),
        Map.entry("REGIONALWINTERACCESSORIES", REGIONALWINTERACCESSORIES)
    );
    private AccessoryDefinitions() { }
}
