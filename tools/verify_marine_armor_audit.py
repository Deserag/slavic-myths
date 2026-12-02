"""Static validation of streamlined marine armor resource geometry."""
from pathlib import Path
import json
import math
from PIL import Image

a=Path(__file__).resolve().parents[1]/"src/main/resources/assets/slavicmyths"
rig=json.loads((a/"marine_armor/rig.json").read_text())
assert rig["atlas"]==[256,128] and len(set(rig["materials"]))==8
slots={"head":{"head"},"chest":{"body","left_arm","right_arm"},"legs":{"body","left_leg","right_leg"},"feet":{"left_leg","right_leg"}}
parts=rig["parts"]
assert len(parts)==len(set(map(tuple,parts)))
for slot,bone,material,x,y,z,w,h,d in parts:
    assert bone in slots[slot] and material in rig["materials"]
    assert all(map(math.isfinite,(x,y,z,w,h,d))) and min(w,h,d)>0
    assert 2*(w+d)<=64 and h+d<=64
for slot,bones in slots.items():
    assert {p[1] for p in parts if p[0]==slot}==bones
head=[p for p in parts if p[0]=="head"]
assert any(p[2]=="deep" and p[3]<=-4 and p[3]+p[6]>=4 and p[4]<=-7.5 and p[4]+p[7]>=0 and p[5]<=-4.5 for p in head)
assert any(p[2]=="visor" for p in head)
left=[p[2:] for p in parts if p[:2]==["feet","left_leg"]]
right=[p[2:] for p in parts if p[:2]==["feet","right_leg"]]
assert len(left)==len(right)
for l,r in zip(left,right):
    assert l[0]==r[0] and l[2:]==r[2:] and abs(l[1]+l[4]+r[1])<.021
assert min(p[1]+1.9 for p in left)>max(p[1]+p[4]-1.9 for p in right)
assert min(p[3] for p in left)<-7
assert max(p[2]+p[5] for p in left)<=12.01
for i in (1,2):
    atlas=Image.open(a/f"textures/armor/marine/marine_armor_layer_{i}.png").convert("RGBA")
    assert atlas.size==(256,128) and atlas.getchannel("A").getextrema()==(255,255)
for part in ("tide_helmet","abyss_chestplate","storm_leggings","waterwalk_boots"):
    icon=Image.open(a/f"textures/item/marine/{part}.png").convert("RGBA")
    assert icon.size==(32,32) and icon.getchannel("A").getextrema()==(0,255)
    assert json.loads((a/f"models/item/{part}.json").read_text())["textures"]["layer0"]==f"slavicmyths:item/marine/{part}"
    if part=="waterwalk_boots":
        assert icon.crop((0,0,16,32)).tobytes()==icon.crop((16,0,32,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT).tobytes()
print(f"MARINE_STATIC_PASS: {len(parts)} cuboids, opaque mask, symmetric flippers, 4 icons, 2 atlases")
