"""Four-direction static coverage regression and diagnostic orthographic sheet.

This deliberately uses the same authored cuboids and material atlases as the
client. It is not a replacement for a native client screenshot or pose test.
"""
import json
from pathlib import Path
from PIL import Image, ImageDraw, ImageStat

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/slavicmyths"
OUT = ROOT / "work/armor-revision/armor360.png"
FAMILIES = {
    "perunite": ("textures/models/armor/perunite_layer_1.png", ["perunite_" + s for s in ("helmet", "chestplate", "leggings", "boots")]),
    "serpent": ("textures/models/armor/dragon.png", ["dragon_" + s for s in ("helmet", "chestplate", "leggings", "boots")]),
    "poloz": ("textures/models/armor/poloz.png", ["poloz_" + s for s in ("helmet", "chestplate", "leggings", "boots")]),
    "marine": ("textures/armor/marine/marine_armor_layer_1.png", ["tide_helmet", "abyss_chestplate", "storm_leggings", "waterwalk_boots"]),
    "zhara": ("textures/armor/nether/zhara_helmet.png", ["zhara_" + s for s in ("helmet", "chestplate", "leggings", "boots")]),
    "snow": ("textures/models/armor/snow_armor_layer_1.png", ["snow_" + s for s in ("helmet", "chestplate", "leggings", "boots")]),
    "sisters": ("textures/armor/sisters/ledeya_helmet.png", ["ledeya_helmet", "gneteya_chestplate", "agneya_leggings", "tryaseya_boots"]),
}
BONES = {"head": (0, 0, 0), "body": (0, 0, 0), "left_arm": (5, 2, 0), "right_arm": (-5, 2, 0),
         "left_leg": (1.9, 12, 0), "right_leg": (-1.9, 12, 0), "cape": (0, .8, 3.75)}
SAMPLE_Y = (.5, 2, 4, 6, 7.8, 8.5, 10, 11.8)
SAMPLE_XZ = [(s*2.01, t) for s in (-1, 1) for t in (-1.7, 0, 1.7)] + [(t, s*2.01) for s in (-1, 1) for t in (-1.7, 0, 1.7)]

def contains(p, x, y, z):
    a, b, c, w, h, d = p[3:]
    return a-1e-6 <= x <= a+w+1e-6 and b-1e-6 <= y <= b+h+1e-6 and c-1e-6 <= z <= c+d+1e-6

def icon_check(item, family):
    model = json.loads((ASSETS / f"models/item/{item}.json").read_text())
    expected = f"slavicmyths:item/{'marine/' if family == 'marine' else ''}{item}"
    assert model.get("parent") in ("minecraft:item/generated", "item/generated"), (item, "not a sprite model")
    assert not model.get("elements"), (item, "old 3D inventory model")
    assert model["textures"]["layer0"] == expected, (item, "wrong texture")
    icon = Image.open(ASSETS / f"textures/{expected.split(':', 1)[1]}.png").convert("RGBA")
    assert icon.size == (32, 32) and icon.getchannel("A").getextrema() == (0, 255), item
    return icon

def box(x, y, z, w, h, d, color):
    return ((x, y, z), (x+w, y+h, z+d), color)

def geometry(parts, colors):
    skin = (193, 148, 127)
    boxes = [
        box(-4,-8,-4,8,8,8,skin), box(-4,0,-2,8,12,4,skin),
        box(-8,0,-2,4,12,4,skin), box(4,0,-2,4,12,4,skin),
        box(-3.9,12,-2,4,12,4,skin), box(-.1,12,-2,4,12,4,skin),
    ]
    for _, bone, mat, x, y, z, w, h, d in parts:
        a,b,c = BONES[bone]
        boxes.append(box(x+a,y+b,z+c,w,h,d,colors[mat]))
    return boxes

def view(boxes, k):
    width, height, scale = 116, 164, 4
    im = Image.new("RGB", (width,height), (235,235,235))
    draw = ImageDraw.Draw(im)
    horizontal, depth = (0,2) if k < 2 else (2,0)
    sign = 1 if k in (0,2) else -1
    flip = -1 if k in (1,2) else 1
    # Draw back-to-front, at the exact projected rectangle and material mean.
    key = lambda b: b[0][depth] if sign == 1 else -b[1][depth]
    for lo,hi,c in sorted(boxes,key=key,reverse=True):
        x1,x2 = sorted((width/2+flip*lo[horizontal]*scale,width/2+flip*hi[horizontal]*scale))
        y1,y2 = (56+lo[1]*scale,56+hi[1]*scale)
        if x2-x1 >= .25 and y2-y1 >= .25:
            draw.rectangle((round(x1),round(y1),max(round(x1),round(x2)-1),max(round(y1),round(y2)-1)),fill=c)
    return im

sheet = Image.new("RGB", (620, 36 + 170*len(FAMILIES)), (250,250,250))
draw = ImageDraw.Draw(sheet)
for i, title in enumerate(("FRONT","BACK","LEFT","RIGHT")):
    draw.text((108+i*128,12),title,fill=(30,30,30))
checks = 0
for i, (family,(atlas_path,items)) in enumerate(FAMILIES.items()):
    rig = json.loads((ASSETS / f"{family}_armor/rig.json").read_text())
    parts = rig["parts"]
    for bone in ("left_leg","right_leg"):
        leg = [p for p in parts if p[:2] == ["legs",bone]]
        for y in SAMPLE_Y:
            for x,z in SAMPLE_XZ:
                assert any(contains(p,x,y,z) for p in leg), (family,bone,x,y,z,"exposed leg")
                checks += 1
    for p in parts:
        if p[0] == "chest" and p[1].endswith("_arm") and p[4] >= 3:
            assert family == "sisters" and p[2] in ("cloth","spectral"), (family,"detached forearm guard",p)
    for item in items:
        icon_check(item,family)
    atlas = Image.open(ASSETS / atlas_path).convert("RGB")
    colors = {}
    for j,mat in enumerate(rig["materials"]):
        x,y = j%4*64,j//4*64
        colors[mat] = tuple(round(v) for v in ImageStat.Stat(atlas.crop((x,y,x+64,y+64))).mean)
    boxes = geometry(parts,colors)
    yy = 34+i*170
    draw.text((5,yy+70),family,fill=(30,30,30))
    for k in range(4):
        sheet.paste(view(boxes,k),(96+k*128,yy))
    print(f"{family}: full leg shell, no detached bracers, 4 active inventory sprites")
for item in ("infernal_crown_helmet","infernal_king_cuirass","infernal_king_leggings","infernal_king_boots"):
    icon_check(item,"infernal")
OUT.parent.mkdir(parents=True,exist_ok=True)
sheet.save(OUT)
print(f"ARMOR360_PASS {checks} leg-surface samples; 32 inventory model references; {OUT}")
