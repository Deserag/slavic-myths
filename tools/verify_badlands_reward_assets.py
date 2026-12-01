"""Validate packaged Badlands art; no screenshots or gameplay are claimed."""
from pathlib import Path
import json
from PIL import Image

root = Path("src/main/resources/assets/slavicmyths")
generated = Path("build/generated/badlandsRewardResources/assets/slavicmyths")
models = root / "models/item"
clones = {
    "badlands_sword": "desert_sword", "badlands_axe": "desert_axe",
    "badlands_mace": "desert_mace", "badlands_scythe": "desert_scythe",
    "badlands_berdysh": "desert_halberd",
    "badlands_bow": "winter_hunt_bow", "badlands_crossbow": "ice_crossbow",
}
def load(path):
    return json.loads(path.read_text(encoding="utf-8"))
def physical(model):
    return model.get("base", model)
def mesh(model):
    return physical(model)["model"]
for dst, src in clones.items():
    a = load(models / (src + ".json"))
    b = load(generated / "models/item" / (dst + ".json"))
    assert mesh(a) == mesh(b), dst + " changed existing geometry"
    assert physical(a).get("display") == physical(b).get("display"), dst + " changed held pose"
spear = load(generated / "models/item/badlands_spear.json")["base"]
assert spear["elements"] == load(models / "steppe_spear.json")["elements"]
ranks = {
    **{k: 1 for k in (*clones, "badlands_spear")},
    "badlands_wind_horn": 2, "badlands_gold_tongs": 2,
    "badlands_clay_heart": 4, "badlands_great_bow": 4,
    "badlands_aspid_furnace": 4, "badlands_malachite_gauntlets": 4,
    "badlands_copper_crown": 4,
}
assert len(ranks) == 15 and sum(ranks.values()) == 32
seen = set()
for name, count in ranks.items():
    for i in range(count):
        p = generated / "textures/gui/weapon_skills" / f"{name}_{i}.png"
        with Image.open(p) as im:
            assert im.size == (32, 32), p
            data = im.convert("RGBA").tobytes()
            assert data not in seen, "duplicate skill art: " + str(p)
            seen.add(data)
for name in (*[k for k, n in ranks.items() if n > 1], "basilisk_spear_arrow"):
    for suffix in ("", "_pull_0", "_pull_1", "_pull_2") if name == "badlands_great_bow" else ("",):
        model = load(models / (name + suffix + ".json"))
        assert model["loader"] == "neoforge:separate_transforms"
        assert model["perspectives"]["gui"]["parent"] == "minecraft:item/generated"
        obj = root / mesh(model).split(":", 1)[1]
        vertices = [tuple(map(float, s.split()[1:4])) for s in obj.read_text().splitlines() if s.startswith("v ")]
        assert vertices and all(max(v[i] for v in vertices) > min(v[i] for v in vertices) for i in range(3)), name + " flat mesh"
print("Badlands asset contract PASS: 8 exact base models, 7 unique 3D items, 4 bow states, spear-arrow mesh, 32 distinct skill PNGs")
