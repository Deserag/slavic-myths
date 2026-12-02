"""Static Perunite resource validation; does not replace client or GameTest checks."""
from pathlib import Path
import json
import math
from PIL import Image, ImageChops

assets = Path(__file__).resolve().parents[1] / "src/main/resources/assets/slavicmyths"
rig = json.loads((assets / "perunite_armor/rig.json").read_text())
assert rig["atlas"] == [256, 128]
materials = rig["materials"]
assert len(materials) == len(set(materials)) == 8
slots = {"head": {"head"}, "chest": {"body", "left_arm", "right_arm"},
         "legs": {"body", "left_leg", "right_leg"}, "feet": {"left_leg", "right_leg"}}
parts = rig["parts"]
assert len(parts) == len({tuple(p) for p in parts})
for slot, bone, material, x, y, z, w, h, depth in parts:
    assert bone in slots[slot] and material in materials
    assert all(map(math.isfinite, (x, y, z, w, h, depth)))
    assert min(w, h, depth) > 0
    assert 2 * (w + depth) <= 64 and h + depth <= 64
for slot, bones in slots.items():
    assert {p[1] for p in parts if p[0] == slot} == bones
feet = [p for p in parts if p[0] == "feet"]
left = [p[2:] for p in feet if p[1] == "left_leg"]
right = [p[2:] for p in feet if p[1] == "right_leg"]
assert len(left) == len(right)
for a, b in zip(left, right):
    assert a[0] == b[0] and a[2:] == b[2:]
    assert abs(a[1] + a[4] + b[1]) < 0.02
for part in ("helmet", "chestplate", "leggings", "boots"):
    icon = Image.open(assets / f"textures/item/perunite_{part}.png").convert("RGBA")
    assert icon.size == (32, 32)
    alpha = icon.getchannel("A")
    assert alpha.getextrema() == (0, 255)
    assert alpha.getbbox() and set(alpha.getdata()) <= {0, 255}
    model = json.loads((assets / f"models/item/perunite_{part}.json").read_text())
    assert model["textures"]["layer0"] == f"slavicmyths:item/perunite_{part}"
    if part == "boots":
        left_icon = icon.crop((0, 0, 16, 32))
        right_icon = icon.crop((16, 0, 32, 32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        assert left_icon.tobytes() == right_icon.tobytes()
layers = [Image.open(assets / f"textures/models/armor/perunite_layer_{i}.png").convert("RGBA") for i in (1, 2)]
assert layers[0].size == layers[1].size == (256, 128)
assert layers[0].tobytes() == layers[1].tobytes()
assert layers[0].getchannel("A").getextrema() == (255, 255)
print(f"PERUNITE_STATIC_PASS: 4 icons, 2 atlases, {len(parts)} cuboids, symmetric boots and valid material UV bounds")
