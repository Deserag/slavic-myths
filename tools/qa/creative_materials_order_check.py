"""Check materials display order against the agreed creative catalog layout."""
from pathlib import Path

root = Path(__file__).resolve().parents[2]
catalog = root / "src/main/resources/assets/slavicmyths/creative_catalog.tsv"
rows = [line.split("\t") for line in catalog.read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")]
assert len(rows) == len({row[0] for row in rows}), "Duplicate registry path"
groups = {
    "natural": "birch_bark_scroll birch_bark animal_fat goat_hide large_animal_bone flax_stalk flax_fiber linen_thread linen_cloth marula_fruit".split(),
    "metals": "bog_iron_ore bog_iron_lump iron_blank purification_flux purified_iron_ingot hardened_iron purified_copper_ingot silver_ore silver_nugget silver_ingot silver_block perunite_ore perunite amber amber_block malachite_ore malachite jasper_ore jasper agate_ore agate".split(),
    "components": "weapon_wrap silver_fitting iron_rings spear_shaft short_shaft flail_handle flail_chain stone_spearhead stone_light_spearhead stone_flail_ball gold_spearhead gold_light_spearhead gold_flail_ball iron_spearhead iron_light_spearhead iron_flail_ball silver_spearhead silver_light_spearhead silver_flail_ball diamond_spearhead diamond_light_spearhead diamond_flail_ball perunite_spearhead perunite_light_spearhead perunite_flail_ball netherite_spearhead netherite_light_spearhead netherite_flail_ball".split(),
    "nether": "livingstone_ore raw_livingstone roasted_livingstone alatyrite_ore raw_alatyrite roasted_alatyrite alatyr_ingot runnik_ore raw_runnik roasted_runnik infernal_ore raw_infernal_shard roasted_infernal_shard sulfur_deposit sulfur infernal_coal zhara_plate nether_hardening_template lightvein_shard".split(),
    "regional": "winter_steel_ingot winter_armor_ingot fiery_iron_ingot fiery_gold_ingot solar_crystal fossil_amber sulfur_ore deepslate_sulfur_ore fire_coal_ore fire_coal sky_coal steppe_ingot malachite_bronze_ingot jasper_steel_ingot agate_gold_ingot".split(),
    "special": "pure_spring_drop ancient_serpent_steel cursed_steel infected_prismarine end_crystal_shard posad_test_proof posad_test_receipt".split(),
}
expected = [item for group in groups.values() for item in group]
actual = [item for item, tab, group in rows if tab == "resources"]
assert actual == expected, "Materials order or coverage changed"
assert len(actual) == 100
print("PASS materials catalog: 100 entries in 6 consecutive groups")
