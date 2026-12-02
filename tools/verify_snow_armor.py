"""Static geometry and atlas check for the voxel snow armor."""
from collections import Counter
from pathlib import Path
import json, struct, zlib

assets = Path("src/main/resources/assets/slavicmyths")
rig = json.loads((assets / "snow_armor/rig.json").read_text())
assert rig["atlas"] == [256, 128]
assert set(rig["materials"]) == {"dark", "plate", "steel", "edge", "ice", "gem", "frost"}
valid = {"head": {"head"}, "chest": {"body", "left_arm", "right_arm"},
         "legs": {"body", "left_leg", "right_leg"}, "feet": {"left_leg", "right_leg"}}
counts = Counter()
for slot, bone, mat, x, y, z, w, h, depth in rig["parts"]:
    assert bone in valid[slot]
    assert mat in rig["materials"]
    assert min(w, h, depth) > 0
    assert 2 * (w + depth) <= 64 and h + depth <= 64, (slot, bone)
    counts[slot] += 1
    # Standard humanoid leg is four units wide. A fitted shell needs to cover it;
    # limit inner protrusion instead of narrowing armor inside the player skin.
    if bone == "left_leg":
        assert x >= -2.18
    if bone == "right_leg":
        assert x + w <= 2.181
assert all(counts[s] > 5 for s in valid)
assert min(p[4] for p in rig["parts"] if p[0] == "head") < -13
def check_png(path, expected):
    data = path.read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n"
    assert struct.unpack(">II", data[16:24]) == expected
    pos = 8
    packed = []
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos+4])[0]
        tag = data[pos+4:pos+8]
        payload = data[pos+8:pos+8+length]
        crc = struct.unpack(">I", data[pos+8+length:pos+12+length])[0]
        assert zlib.crc32(tag + payload) == crc
        if tag == b"IDAT":
            packed.append(payload)
        pos += length+12
    assert len(zlib.decompress(b"".join(packed))) == expected[1]*(1+expected[0]*4)
for i in (1, 2):
    check_png(assets / f"textures/models/armor/snow_armor_layer_{i}.png", (256, 128))
for piece in ("helmet", "chestplate", "leggings", "boots"):
    check_png(assets / f"textures/item/snow_{piece}.png", (32,32))
from PIL import Image
for slot in ("chest", "legs", "feet"):
    for left_bone, right_bone in (("left_arm", "right_arm"), ("left_leg", "right_leg")):
        left = [p for p in rig["parts"] if p[:2] == [slot, left_bone]]
        right = [p for p in rig["parts"] if p[:2] == [slot, right_bone]]
        assert len(left) == len(right)
        for l, r in zip(left, right):
            assert l[2] == r[2] and l[4:] == r[4:]
            assert abs(l[3] + l[6] + r[3]) < .021
for piece in ("helmet", "chestplate", "leggings", "boots"):
    icon = Image.open(assets / f"textures/item/snow_{piece}.png").convert("RGBA")
    assert icon.getchannel("A").getextrema() == (0, 255)
boot = Image.open(assets / "textures/item/snow_boots.png").convert("RGBA")
assert boot.crop((0,0,16,32)).tobytes() == boot.crop((16,0,32,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT).tobytes()
print("Snow armor geometry and 6 PNGs verified:", dict(counts))
