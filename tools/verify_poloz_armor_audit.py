"""Check approved Poloz armor resources and preservation of existing item IDs."""
from pathlib import Path
import json
import math
from PIL import Image

a=Path(__file__).resolve().parents[1]/"src/main/resources/assets/slavicmyths"
rig=json.loads((a/"poloz_armor/rig.json").read_text())
assert rig["atlas"]==[256,128] and len(set(rig["materials"]))==8
slots={"head":{"head"},"chest":{"body","left_arm","right_arm","cape"},"legs":{"body","left_leg","right_leg"},"feet":{"left_leg","right_leg"}}
parts=rig["parts"]
assert len(parts)==len(set(map(tuple,parts)))
for slot,bone,material,x,y,z,w,h,d in parts:
    assert bone in slots[slot] and material in rig["materials"]
    assert all(map(math.isfinite,(x,y,z,w,h,d))) and min(w,h,d)>0
    assert 2*(w+d)<=64 and h+d<=64
for slot,bones in slots.items():
    assert {p[1] for p in parts if p[0]==slot}==bones
left=[p[2:] for p in parts if p[:2]==["feet","left_leg"]]
right=[p[2:] for p in parts if p[:2]==["feet","right_leg"]]
assert len(left)==len(right)
for l,r in zip(left,right):
    assert l[0]==r[0] and l[2:]==r[2:] and abs(l[1]+l[4]+r[1])<.02
atlas=Image.open(a/"textures/models/armor/poloz.png").convert("RGBA")
assert atlas.size==(256,128) and atlas.getchannel("A").getextrema()==(255,255)
for part in ("helmet","chestplate","leggings","boots"):
    icon=Image.open(a/f"textures/item/poloz_{part}.png").convert("RGBA")
    assert icon.size==(32,32) and icon.getchannel("A").getextrema()==(0,255)
    assert json.loads((a/f"models/item/poloz_{part}.json").read_text())["textures"]["layer0"]==f"slavicmyths:item/poloz_{part}"
    if part=="boots":
        assert icon.crop((0,0,16,32)).tobytes()==icon.crop((16,0,32,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT).tobytes()
print(f"POLOZ_STATIC_PASS: {len(parts)} cuboids, 4 icons, 1 atlas, symmetric boots")
