"""Check consecutive material types in the creative inventory catalog."""
from pathlib import Path

root = Path(__file__).resolve().parents[2]
catalog = root / "src/main/resources/assets/slavicmyths/creative_catalog.tsv"
rows = [line.split("\t") for line in catalog.read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")]
assert len(rows) == len({row[0] for row in rows}), "Duplicate registry path"
groups = {
    "natural": "birch_bark_scroll birch_bark animal_fat goat_hide large_animal_bone flax_stalk flax_fiber linen_thread linen_cloth marula_fruit".split(),
    "ores": "bog_iron_ore silver_ore perunite_ore malachite_ore jasper_ore agate_ore sulfur_ore deepslate_sulfur_ore fire_coal_ore livingstone_ore alatyrite_ore runnik_ore infernal_ore sulfur_deposit".split(),
    "storage": "silver_block amber_block purified_iron_block hardened_iron_block purified_copper_block perunite_block alatyr_block winter_steel_block winter_armor_block fiery_iron_block fiery_gold_block steppe_block malachite_bronze_block jasper_steel_block agate_gold_block ancient_serpent_steel_block cursed_steel_block".split(),
    "ingots": "purified_iron_ingot hardened_iron purified_copper_ingot silver_ingot perunite alatyr_ingot winter_steel_ingot winter_armor_ingot fiery_iron_ingot fiery_gold_ingot steppe_ingot malachite_bronze_ingot jasper_steel_ingot agate_gold_ingot ancient_serpent_steel cursed_steel".split(),
    "minerals": "bog_iron_lump silver_nugget amber fossil_amber malachite jasper agate solar_crystal sulfur lightvein_shard end_crystal_shard infected_prismarine".split(),
    "raw": "raw_livingstone raw_alatyrite raw_runnik raw_infernal_shard".split(),
    "roasted": "roasted_livingstone roasted_alatyrite roasted_runnik roasted_infernal_shard".split(),
    "fuel": "infernal_coal fire_coal sky_coal".split(),
    "crafting": "iron_blank purification_flux zhara_plate nether_hardening_template weapon_wrap silver_fitting iron_rings spear_shaft short_shaft flail_handle flail_chain".split(),
    "spearheads": "stone_spearhead gold_spearhead iron_spearhead silver_spearhead diamond_spearhead perunite_spearhead netherite_spearhead".split(),
    "light_spearheads": "stone_light_spearhead gold_light_spearhead iron_light_spearhead silver_light_spearhead diamond_light_spearhead perunite_light_spearhead netherite_light_spearhead".split(),
    "flail_balls": "stone_flail_ball gold_flail_ball iron_flail_ball silver_flail_ball diamond_flail_ball perunite_flail_ball netherite_flail_ball".split(),
    "special": "pure_spring_drop posad_test_proof posad_test_receipt".split(),
}
expected = [item for group in groups.values() for item in group]
actual = [item for item, tab, group in rows if tab == "resources"]
assert actual == expected, "Materials type order or coverage changed"
assert len(actual) == 115
assert [item for item in actual if item.endswith("_ore") or item == "sulfur_deposit"] == groups["ores"]
print("PASS materials catalog: 115 entries in consecutive type groups")
