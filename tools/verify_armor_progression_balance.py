"""Static regression: optional regional armor, first-clear material budgets, retained bases."""
from refactoring.equipment_source import read_text as equipment_source_text
import json
import re
from pathlib import Path
from collections import Counter
ROOT = Path(__file__).resolve().parents[1]
D = ROOT / "src/main/resources/data/slavicmyths/recipe"
J = ROOT / "src/main/java/org/slavicmyths"
SLOTS = ("helmet", "chestplate", "leggings", "boots")
def read(name): return json.loads(equipment_source_text(D / (name + ".json"), encoding="utf-8"))
def count(names):
    total = Counter()
    for name in names:
        r = read(name)
        if "pattern" in r:
            total.update(r["key"][c]["item"] for row in r["pattern"] for c in row if c != " ")
        else:
            total.update(x["item"] for x in r["ingredients"])
    return total
def regional(prefix): return count([prefix + "_" + s for s in SLOTS])
def exact(counts, expected):
    for k, v in expected.items(): assert counts["slavicmyths:" + k] == v, (k, counts, v)
exact(regional("desert"), {"fiery_iron_ingot": 10, "fiery_gold_ingot": 1, "solar_crystal": 1, "desert_chitin": 4})
exact(regional("malachite"), {"malachite_bronze_ingot": 14, "agate_gold_ingot": 4, "jasper_steel_ingot": 4, "basilisk_eye": 1, "griffon_trophy_feather": 1, "living_clay_core": 1, "gold_lizard_scale": 1, "aspid_heart": 0})
exact(count(["tide_helmet", "abyss_chestplate", "storm_leggings", "waterwalk_boots"]), {"pharaohka_tide_pearl": 3, "deep_sea_serpent_scale": 5, "ocean_zmey_storm_heart": 3, "tsar_pike_fang": 3, "zhelva_shell_plate": 4})
exact(regional("rogue"), {"bauk_hide": 1, "bauk_wool": 1, "bauk_claw": 2})
exact(regional("earth_world"), {"gorynych_scale": 4, "poloz_scale": 8, "aspid_heart": 2, "poloz_core": 1, "deep_sea_serpent_scale": 5})
for slot in SLOTS:
    r = read("snow_" + slot)
    assert r["base"]["item"] == "minecraft:netherite_" + slot
    assert r["template"]["item"] == "minecraft:netherite_upgrade_smithing_template"
    assert r["addition"]["item"] == "slavicmyths:winter_armor_ingot"
r = read("winter_armor_ingot")
assert r["result"]["count"] == 4
exact(count(["winter_armor_ingot"]), {"winter_steel_ingot": 4, "gluheya_frost_shard": 1, "wolverine_frost_fang": 1, "auka_frost_core": 1})
source = equipment_source_text(J / "content/armor/regional/RegionalArmorDefinition.java", encoding="utf-8")
for name, key, defense, health, toughness, knockback in (
    ("MALACHITE", "malachite", [4,9,8,4], [4,6,5,3], "3.5F", ".125F"),
    ("EARTH_WORLD", "earth_world", [6,12,10,6], [5,9,7,5], "4.5F", ".175F"),
):
    pattern = name + r'\s*=\s*new RegionalArmorDefinition\("' + key + r'",\s*List.of\((.*?)\),\s*' + re.escape(toughness) + r',\s*' + re.escape(knockback) + r'\)'
    match = re.search(pattern, source, re.S)
    assert match, name + " material metadata"
    pieces = re.findall(r'new Piece\(([^)]+)\)', match[1])
    assert len(pieces) == 4
    assert [int(piece.split(',')[0]) for piece in pieces] == defense
    assert [int(piece.split(',')[1]) for piece in pieces] == health
poloz = equipment_source_text(J / "poloz/PolozRewards.java", encoding="utf-8")
assert "new ArmorItem(MATERIAL,type" in poloz and "Items.NETHERITE_HELMET" in poloz
gorynych = equipment_source_text(J / "gorynych/GorynychUpgrade.java", encoding="utf-8")
assert "Items.DIAMOND_HELMET" in gorynych and "PERUNITE_HELMET" in gorynych
print("Armor progression static checks PASS; runtime combat and drop availability require GameTests.")
