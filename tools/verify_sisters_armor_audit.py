from pathlib import Path
import json
from PIL import Image

root = Path(__file__).resolve().parents[1] / "src/main/resources/assets/slavicmyths"
rig = json.loads((root / "sisters_armor/rig.json").read_text())
assert rig["atlas"] == [256, 128]
assert len(rig["materials"]) == 8
slots = {"head": {"head"}, "chest": {"body", "left_arm", "right_arm"}, "legs": {"body", "left_leg", "right_leg"}, "feet": {"left_leg", "right_leg"}}
for slot, bone, material, x, y, z, w, h, d in rig["parts"]:
    assert bone in slots[slot] and material in rig["materials"]
    assert min(w, h, d) > 0 and 2 * (w+d) <= 64 and h+d <= 64
assert len(set(map(tuple, rig["parts"]))) == len(rig["parts"])
for slot, bones in slots.items():
    assert {p[1] for p in rig["parts"] if p[0] == slot} == bones
    assert {"bone", "cyan"}.issubset({p[2] for p in rig["parts"] if p[0] == slot})
for name in ("ledeya_helmet", "gneteya_chestplate", "agneya_leggings", "tryaseya_boots"):
    model = json.loads((root / f"models/item/{name}.json").read_text())
    assert model.get("parent") == "minecraft:item/generated" and not model.get("elements")
    assert model["textures"]["layer0"] == f"slavicmyths:item/{name}"
    icon = Image.open(root / f"textures/item/{name}.png").convert("RGBA")
    assert icon.size == (32, 32) and icon.getchannel("A").getextrema() == (0, 255)
    assert icon.getpixel((0, 0))[3] == 0
    assert Image.open(root / f"textures/armor/sisters/{name}.png").size == (256, 128)
print("SISTERS_STATIC_PASS", len(rig["parts"]), "cuboids")
