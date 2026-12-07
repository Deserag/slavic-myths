"""Verify the actual packaged Badlands block resources, not just source declarations."""
import json, io
from pathlib import Path
from zipfile import ZipFile
from PIL import Image

families="terracotta_bricks cracked_terracotta_bricks polished_terracotta copper_bricks oxidized_copper_bricks polished_malachite".split()
solids="carved_terracotta malachite_block jasper_block agate_block terracotta_mosaic copper_inlaid_stone terracotta_pillar copper_pillar oxidized_copper_pillar malachite_pillar".split()
base=families+solids
ids=[n+s for n in families for s in ("","_stairs","_slab","_wall")]+solids
assert len(ids)==34
a="assets/slavicmyths/"
d="data/slavicmyths/"
jars=[p for p in Path("build/libs").glob("slavicmyths-*.jar") if not p.name.endswith(("-sources.jar","-javadoc.jar"))]
assert jars,"no production jar"
for jar in jars:
    with ZipFile(jar) as z:
        def read(p): return json.loads(z.read(p))
        def walk(v):
            if isinstance(v,dict):
                for k,x in v.items():
                    if k=="model" and isinstance(x,str): yield x
                    yield from walk(x)
            elif isinstance(v,list):
                for x in v: yield from walk(x)
        seen=set()
        def model(m):
            if not m.startswith("slavicmyths:") or m in seen: return
            seen.add(m)
            j=read(a+"models/"+m.split(":",1)[1]+".json")
            model(j.get("parent",""))
            for t in j.get("textures",{}).values():
                if t.startswith("slavicmyths:"): z.getinfo(a+"textures/"+t.split(":",1)[1]+".png")
        en=read(a+"lang/en_us.json"); ru=read(a+"lang/ru_ru.json")
        cat=[l.split("\t")[0] for l in z.read(a+"creative_catalog.tsv").decode().splitlines() if l.strip() and not l.startswith("#")]
        pick=read("data/minecraft/tags/block/mineable/pickaxe.json")["values"]
        walls=read("data/minecraft/tags/block/walls.json")["values"]
        for n in ids:
            key="slavicmyths:"+n
            for m in walk(read(a+"blockstates/"+n+".json")): model(m)
            model("slavicmyths:item/"+n)
            assert read(d+"recipe/"+n+".json")["result"]["id"]==key
            read(d+"loot_table/blocks/"+n+".json")
            assert "block."+key.replace(":",".") in en and "block."+key.replace(":",".") in ru,n
            assert cat.count(n)==1 and key in pick,n
            if n.endswith("_wall"): assert key in walls,n
        for n in base:
            im=Image.open(io.BytesIO(z.read(a+"textures/block/"+n+".png"))); im.load()
            assert im.size==(16,16) and len(im.getcolors(256))>4,n
        assert read(d+"worldgen/structure/badlands_trial_dungeon.json")["type"]=="slavicmyths:badlands_trial_dungeon"
        assert set(read(d+"tags/worldgen/biome/has_structure/badlands_trial_dungeon.json")["values"])=={"minecraft:badlands","minecraft:wooded_badlands","minecraft:eroded_badlands"}
        print(jar,": 34 regional blocks, 16 decoded textures, recipe/loot/model/catalog and worldgen resources verified")
        for n in ("malachite","jasper","agate"):
            mineral="slavicmyths:"+n
            ore=mineral+"_ore"
            assert "item.slavicmyths."+n in en and "item.slavicmyths."+n in ru,n
            assert cat.count(n)==1 and cat.count(n+"_ore")==1,n
            model("slavicmyths:item/"+n)
            for texture in ("item/"+n,"block/"+n+"_ore"):
                im=Image.open(io.BytesIO(z.read(a+"textures/"+texture+".png"))); im.load()
                assert im.size==(16,16) and len(im.getcolors(256))>4,texture
            recipe=read(d+"recipe/"+n+"_block.json")
            assert recipe["pattern"]==["SSS","SMS","SSS"] and recipe["key"]["S"]["item"]=="minecraft:stone"
            assert recipe["key"]["M"]["item"]==mineral and recipe["result"]["count"]==9,n
            children=read(d+"loot_table/blocks/"+n+"_ore.json")["pools"][0]["entries"][0]["children"]
            assert children[0]["name"]==ore and children[1]["name"]==mineral,n
            assert any(f.get("enchantment")=="minecraft:fortune" for f in children[1]["functions"]),n
            config=read(d+"worldgen/configured_feature/"+n+"_ore.json")["config"]
            assert all(t["state"]["Name"]==ore for t in config["targets"]),n
            for suffix,count,biomes in (("",1,"#minecraft:is_overworld"),("_badlands",3,"#slavicmyths:has_structure/badlands_mountain_mine")):
                feature=n+"_ore"+suffix
                placement=read(d+"worldgen/placed_feature/"+feature+".json")
                modifier=read(d+"neoforge/biome_modifier/add_"+feature+".json")
                assert placement["feature"]==ore and placement["placement"][0]["count"]==count,n
                assert modifier["biomes"]==biomes and modifier["features"]=="slavicmyths:"+feature,n
                assert modifier["step"]=="underground_ores",n
        print(jar,": mineral items, recipes, loot and global/Badlands ore features verified")
