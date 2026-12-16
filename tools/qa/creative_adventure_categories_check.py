"""Static regression for the reorganized creative tabs; no Minecraft launch."""
import json
from pathlib import Path
root = Path(__file__).resolve().parents[2]
a = root / "src/main/resources/assets/slavicmyths"
rows = [line.split("\t") for line in (a / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")]
assert len(rows) == len({row[0] for row in rows})
category = {item: tab for item, tab, group in rows}
adventure = ["lore_book","ancient_depths_map","path_stone","runic_anvil","putevodny_klubok","marine_compass","depths_lantern","buyan_return_stone","lost_halls_tuning_fork","ohotnichiy_rog","meshochek_trofeev","flying_broom","flying_mortar","pestle","sivka_whistle","tracker_sense","trial_key","uncommon_trial_key","legendary_trial_key"]
assert [item for item, tab, group in rows if tab == "slavicmyths"] == adventure
for item in ("firebird_feather", "bauk_claw", "viy_shard", "mytar_seal", "pharaohka_victory_token"):
    assert category[item] == "trophies", item
for item in ("silver_ingot", "linen_thread", "iron_spearhead", "winter_steel_ingot"):
    assert category[item] == "resources", item
assert category["hops"] == category["hops_cutting"] == "farming"
assert category["thunder_crystal_powder"] == "magic"
for lang in ("ru_ru", "en_us"):
    data = json.loads((a / "lang" / (lang + ".json")).read_text(encoding="utf-8"))
    assert data["itemGroup.slavicmyths.trophies"]
print("PASS creative adventure/trophy catalog")
