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
