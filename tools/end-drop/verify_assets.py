from pathlib import Path
import json
from PIL import Image

root=Path(__file__).resolve().parents[2]
res=root/"src/main/resources"
assets=res/"assets/slavicmyths"
sets=("end_wanderer","end_lord","academy_magister","academy_primordial")
slots=("helmet","chestplate","leggings","boots")
catalog={row.split("\t")[0] for row in (assets/"creative_catalog.tsv").read_text(encoding="utf-8").splitlines()}
sprites=set()
for name in sets:
    for slot in slots:
        item=f"{name}_{slot}"
        assert item in catalog,item
        model=json.loads((assets/"models/item"/f"{item}.json").read_text())
        assert model["parent"]=="minecraft:item/generated" and model["textures"]["layer0"]==f"slavicmyths:item/{item}",item
        with Image.open(assets/"textures/item"/f"{item}.png") as raw:
            image=raw.convert("RGBA")
            assert image.size==(32,32) and image.getchannel("A").getbbox() and image.getchannel("A").getextrema()==(0,255),item
            assert image.tobytes() not in sprites,item
            sprites.add(image.tobytes())
        if name!="academy_primordial":
            recipe=json.loads((res/"data/slavicmyths/recipe"/f"{item}.json").read_text())
            assert recipe["result"]["id"]==f"slavicmyths:{item}" and len(recipe["key"])>=2,item
    if name!="academy_primordial":
        rig=json.loads((assets/"armor/end_drop"/f"{name}_rig.json").read_text())
        parts=rig["parts"]
        assert len(parts)>=100 and {part["slot"] for part in parts}=={"head","chest","legs","feet"},name
        assert len({part["name"] for part in parts})==len(parts)
        assert any(part["animation"] for part in parts),name
        with Image.open(assets/"textures/armor/end_drop"/f"{name}.png") as img:
            assert img.size==tuple(v*rig.get("textureScale",1) for v in rig["atlas"]),name
for lang in ("ru_ru","en_us"):
    loc=json.loads((assets.parent/"slavicmyths_end_drop/lang"/f"{lang}.json").read_text(encoding="utf-8"))
    for name in sets[:-1]:
        assert loc[f"armor.slavicmyths.{name}.set"]
        for slot in slots:
            assert loc[f"item.slavicmyths.{name}_{slot}"] and loc[f"armor.slavicmyths.{name}_{slot}"]
print("End drop assets PASS: 16 unique inventory sprites, 12 recipes, 3 articulated armor rigs")

# Verify all five wearable variants, including both primordial forms.
for name in (*sets[:-1],"creator","devourer"):
    mor=name in ("creator","devourer")
    rig_path=assets/("academy/armor_"+name+"_rig.json" if mor else "armor/end_drop/"+name+"_rig.json")
    rig=json.loads(rig_path.read_text())
    width,height=rig["atlas"]
    parts=rig["parts"]
    assert len({p["name"] for p in parts})==len(parts),name
    assert {p["slot"] for p in parts}=={"head","chest","legs","feet"},name
    for part in parts:
        w,h,d=part["size"]
        assert min(w,h,d)>0 and 2*(w+d)<=32 and h+d<=32,(name,part["name"])
        assert 0<=part["mat"]<(width//32)*(height//32),(name,part["name"])
    texture_names=[f"academy/{name}_layer_{i}.png" for i in (1,2)] if mor else [f"end_drop/{name}.png"]
    for texture in texture_names:
        with Image.open(assets/"textures/armor"/texture) as img:
            assert img.size==(width*rig["textureScale"],height*rig["textureScale"]),(name,texture)
            img.verify()
print("Five wearable armor variants: UV tile bounds and atlas size PASS")
