"""Static authored Zhara armor and emissive-overlay checks."""
from pathlib import Path
import json
import math
from PIL import Image
a=Path(__file__).resolve().parents[1]/"src/main/resources/assets/slavicmyths"
rig=json.loads((a/"zhara_armor/rig.json").read_text())
assert rig["atlas"]==[256,128] and len(set(rig["materials"]))==8
parts=rig["parts"]
slots={"head":{"head"},"chest":{"body","left_arm","right_arm","cape"},"legs":{"body","left_leg","right_leg"},"feet":{"left_leg","right_leg"}}
assert len(parts)==len(set(map(tuple,parts)))
for slot,bone,m,x,y,z,w,h,d in parts:
    assert bone in slots[slot] and m in rig["materials"]
    assert all(map(math.isfinite,(x,y,z,w,h,d))) and min(w,h,d)>0
    assert 2*(w+d)<=64 and h+d<=64
    if bone=="cape": assert m in {"cloth","brass"}
for slot,bones in slots.items(): assert {p[1] for p in parts if p[0]==slot}==bones
assert any(p[:3]==["chest","body","hot"] for p in parts)
left=[p[2:] for p in parts if p[:2]==["feet","left_leg"]]
right=[p[2:] for p in parts if p[:2]==["feet","right_leg"]]
assert len(left)==len(right)
for l,r in zip(left,right):
    assert l[0]==r[0] and l[2:]==r[2:] and abs(l[1]+l[4]+r[1])<.021
for part in ("helmet","chestplate","leggings","boots"):
    icon=Image.open(a/f"textures/item/zhara_{part}.png").convert("RGBA")
    assert icon.size==(32,32) and icon.getchannel("A").getextrema()==(0,255)
    assert json.loads((a/f"models/item/zhara_{part}.json").read_text())["textures"]["layer0"]==f"slavicmyths:item/zhara_{part}"
    base=Image.open(a/f"textures/armor/nether/zhara_{part}.png").convert("RGBA")
    glow=Image.open(a/f"textures/armor/nether/zhara_{part}_glow.png").convert("RGBA")
    assert base.size==glow.size==(256,128)
    assert base.getchannel("A").getextrema()==(255,255) and glow.getchannel("A").getextrema()==(0,255)
    for y in range(128):
        for x in range(256):
            px=glow.getpixel((x,y))
            hot=(y//64*4+x//64) in (4,5)
            assert bool(px[3])==hot
            if hot: assert px==base.getpixel((x,y))
    if part=="boots": assert icon.crop((0,0,16,32)).tobytes()==icon.crop((16,0,32,32)).transpose(Image.Transpose.FLIP_LEFT_RIGHT).tobytes()
print(f"ZHARA_STATIC_PASS: {len(parts)} cuboids, plain cape, symmetric boots, isolated emissive tiles")
