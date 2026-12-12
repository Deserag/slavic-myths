"""Verify early accessory registry metadata, PNG payloads, and nested loot references."""
from refactoring.equipment_source import read_text as equipment_source_text
import json, pathlib, re, struct, zlib
root=pathlib.Path("src/main/resources")
assets=root/"assets/slavicmyths"
data=root/"data/slavicmyths"
src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/EarlyAccessories.java"))
specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",(true|false)\)',src)
assert len(specs)==14 and sum(s[2]=="true" for s in specs)==3
def read(p): return json.loads(equipment_source_text(p, encoding="utf-8"))
ru=read(assets/"lang/ru_ru.json"); en=read(assets/"lang/en_us.json")
catalog=equipment_source_text(assets/"creative_catalog.tsv", encoding="utf-8").splitlines()
def png(p,wh):
    b=p.read_bytes()
    assert b[:8]==b"\x89PNG\r\n\x1a\n",p
    assert struct.unpack(">II",b[16:24])==wh,p
    pos=8; chunks=[]
    while pos<len(b):
        n=struct.unpack(">I",b[pos:pos+4])[0]; typ=b[pos+4:pos+8]; d=b[pos+8:pos+8+n]
        assert zlib.crc32(typ+d)==struct.unpack(">I",b[pos+8+n:pos+12+n])[0],p
        if typ==b"IDAT": chunks.append(d)
        pos+=12+n
    raw=zlib.decompress(b"".join(chunks))
    assert len(raw)==wh[1]*(1+wh[0]*4),p
    assert any(raw),p
for item,slot,rank in specs:
    assert "slavicmyths:"+item in read(root/f"data/curios/tags/item/{slot}.json")["values"],item
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert item+"\taccessories\t"+slot in catalog,item
    model=read(assets/f"models/item/{item}.json")
    assert model["textures"]["layer0"]=="slavicmyths:item/"+item
    png(assets/f"textures/item/{item}.png",(32,32))
png(assets/"textures/entity/early_accessories.png",(128,128))
loot=data/"loot_table"
tables=list((loot/"early_accessories").rglob("*.json"))
assert len(tables)>=30
def refs(obj):
    if isinstance(obj,dict):
        if obj.get("type")=="minecraft:loot_table":
            key=obj["value"]; assert key.startswith("slavicmyths:")
            assert (loot/(key.split(":",1)[1]+".json")).is_file(),key
        for v in obj.values(): refs(v)
    elif isinstance(obj,list):
        for v in obj: refs(v)
for table in tables: refs(read(table))
for tier in range(1,4):
    p=read(loot/f"early_accessories/camp_{tier}.json")["pools"]
    if tier==1: assert p[1]["conditions"][0]["chance"]==.5
    elif tier==2: assert p[1]["rolls"]==1 and p[2]["conditions"][0]["chance"]==.6
    else: assert p[1]["rolls"]==3
print("PASS: 14 item models/textures, wearable atlas, Curios tags, RU/EN names, creative tab, and all early loot references.")

# The approved exchange catalogue must stay complete across code, item resources,
# native Curios tags, creative inventory and both supported languages.
exchange_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/ExchangeAccessories.java"), encoding="utf-8")
exchange_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(RARE|EPIC)\)',exchange_src)
assert len(exchange_specs)==16 and sum(rank=="EPIC" for _,_,rank in exchange_specs)==2
exchange_ids={item for item,_,_ in exchange_specs}
assert len(exchange_ids)==16
menu_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/ExchangeAccessoryMenu.java"), encoding="utf-8")
offers=re.findall(r'offer\("([^"]+)","([^"]*)"',menu_src)
assert len(offers)==16 and {item for item,_ in offers}==exchange_ids
for item,slot,rank in exchange_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        values=read(root/f"data/curios/tags/item/{candidate}.json")["values"]
        assert ("slavicmyths:"+item in values)==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    model=read(assets/f"models/item/{item}.json")
    assert model["textures"]["layer0"]=="slavicmyths:item/"+item,item
    # Pillow is installed by the accessory audit workflow; verify the entire PNG
    # independently of palette/RGBA encoding and reject fully transparent sprites.
    from PIL import Image
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.format=="PNG" and sprite.size==(32,32),item
        sprite.verify()
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.convert("RGBA").getchannel("A").getbbox() is not None,item
for lang in (ru,en):
    for i in range(4): assert lang[f"exchange_accessories.title.{i}"]
    for _,gate in offers:
        if gate: assert lang["exchange_accessories.gate."+gate],gate
    assert lang["exchange_accessories.retry"] and lang["exchange_accessories.buy"]
print("PASS: 16 exchange items, unique offers, rarity counts, exclusive slots, PNGs, models, RU/EN effects and gate labels.")

# Nether catalogue integrity and distinct inventory art.
nether_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/NetherAccessories.java"), encoding="utf-8")
nether_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(UNCOMMON|RARE|EPIC)\)',nether_src)
assert len(nether_specs)==13 and len({item for item,_,_ in nether_specs})==13
from collections import Counter
assert Counter(slot for _,slot,_ in nether_specs)=={"head":4,"ring":2,"necklace":3,"belt":2,"charm":2}
assert Counter(rank for _,_,rank in nether_specs)=={"UNCOMMON":6,"RARE":3,"EPIC":4}
pixels=set()
for item,slot,rank in nether_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        values=read(root/f"data/curios/tags/item/{candidate}.json")["values"]
        assert ("slavicmyths:"+item in values)==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item
    png(assets/f"textures/item/{item}.png",(32,32))
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getbbox() is not None,item
        pixels.add(sprite.tobytes())
assert len(pixels)==13
with Image.open(assets/"textures/entity/nether_accessories.png") as atlas:
    assert atlas.size==(128,128)
    atlas.verify()
print("PASS: thirteen Nether item sprites, models, slots, ranks, localizations and wearable atlas.")

winter_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/winter/RegionalWinterAccessories.java"), encoding="utf-8")
winter_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(UNCOMMON|RARE|EPIC)\)',winter_src)
assert len(winter_specs)==12 and len({item for item,_,_ in winter_specs})==12
assert Counter(slot for _,slot,_ in winter_specs)=={"head":3,"ring":2,"necklace":2,"belt":2,"charm":3}
assert Counter(rank for _,_,rank in winter_specs)=={"UNCOMMON":4,"RARE":5,"EPIC":3}
pixels=set()
for item,slot,rank in winter_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        assert ("slavicmyths:"+item in read(root/f"data/curios/tags/item/{candidate}.json")["values"])==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item
    png(assets/f"textures/item/{item}.png",(32,32))
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getbbox() is not None,item
        pixels.add(sprite.tobytes())
assert len(pixels)==12
png(assets/"textures/entity/winter_accessories_new.png",(128,128))
print("PASS: twelve new winter accessories, sprites, ranks, slots, translations and wearable atlas.")

desert_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/desert/RegionalDesertAccessories.java"), encoding="utf-8")
desert_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(UNCOMMON|RARE|EPIC)\)',desert_src)
assert len(desert_specs)==16 and len({item for item,_,_ in desert_specs})==16
assert Counter(slot for _,slot,_ in desert_specs)=={"head":4,"ring":3,"necklace":4,"belt":2,"charm":3}
assert Counter(rank for _,_,rank in desert_specs)=={"UNCOMMON":5,"RARE":6,"EPIC":5}
pixels=set()
for item,slot,rank in desert_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        assert ("slavicmyths:"+item in read(root/f"data/curios/tags/item/{candidate}.json")["values"])==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item
    png(assets/f"textures/item/{item}.png",(32,32))
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getbbox() is not None,item
        pixels.add(sprite.tobytes())
assert len(pixels)==16
png(assets/"textures/entity/desert_accessories.png",(128,128))
for item in ("dune_belt","chitin_necklace","scorching_sand_charm","venom_blood_ring","infected_wound_ring","scorching_sun_necklace"):
    assert read(root/f"data/slavicmyths/recipe/{item}.json")["result"]["id"]=="slavicmyths:"+item
print("PASS: sixteen desert accessories and six crafting recipes.")

# Fourteen original savanna ornaments. PNGs are indexed with an explicit transparent palette entry.
savanna_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/savanna/RegionalSavannaAccessories.java"), encoding="utf-8")
savanna_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(UNCOMMON|RARE|EPIC)\)',savanna_src)
assert len(savanna_specs)==14 and len({i for i,_,_ in savanna_specs})==14
assert Counter(rank for _,_,rank in savanna_specs)=={"UNCOMMON":5,"RARE":5,"EPIC":4}
assert Counter(slot for _,slot,_ in savanna_specs)=={"head":3,"belt":2,"ring":3,"necklace":3,"charm":3}
pixels=set()
for item,slot,rank in savanna_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        assert ("slavicmyths:"+item in read(root/f"data/curios/tags/item/{candidate}.json")["values"])==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item,item
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.size==(32,32),item
        sprite.verify()
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getextrema()==(0,255),item
        pixels.add(sprite.tobytes())
assert len(pixels)==14
with Image.open(assets/"textures/entity/savanna_accessories.png") as atlas:
    assert atlas.size==(128,128)
    atlas.verify()
for item in ("saiga_belt","swift_strike_ring","steppe_eagle_feather","predator_necklace","fragile_might_necklace"):
    assert read(root/f"data/slavicmyths/recipe/{item}.json")["result"]["id"]=="slavicmyths:"+item
assert 'ENABLED=Boolean.parseBoolean(System.getProperty("slavicmyths.trialCaskets","true"))' in equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/dungeon/TrialRegionalLoot.java")), "trial caskets default on after acceptance, explicit false override retained"
print("PASS: original fourteen savanna accessories and five crafting recipes.")

# Sixteen agreed badlands accessories, including cropped approved pixel-art icons.
badlands_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/badlands/RegionalBadlandsAccessories.java"), encoding="utf-8")
badlands_specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",Rarity\.(UNCOMMON|RARE|EPIC)\)',badlands_src)
assert len(badlands_specs)==16 and len({i for i,_,_ in badlands_specs})==16
assert Counter(rank for _,_,rank in badlands_specs)=={"UNCOMMON":5,"RARE":6,"EPIC":5}
assert Counter(slot for _,slot,_ in badlands_specs)=={"ring":3,"necklace":3,"belt":3,"head":3,"charm":4}
pixels=set()
for item,slot,rank in badlands_specs:
    for candidate in ("ring","head","necklace","belt","charm"):
        assert ("slavicmyths:"+item in read(root/f"data/curios/tags/item/{candidate}.json")["values"])==(candidate==slot),(item,candidate)
    for lang in (ru,en):
        assert lang["item.slavicmyths."+item] and lang["item.slavicmyths."+item+".effect"],item
    assert catalog.count(item+"\taccessories\t"+slot)==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item,item
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.size==(32,32),item
        sprite.verify()
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getextrema()==(0,255),item
        pixels.add(sprite.tobytes())
assert len(pixels)==16
png(assets/"textures/entity/badlands_accessories.png",(128,128))
for item in ("malachite_signet","jasper_necklace","stone_step_belt","mountain_wanderer_charm","jasper_crusher_headband","unbreakable_mountain_heart"):
    assert read(root/f"data/slavicmyths/recipe/{item}.json")["result"]["id"]=="slavicmyths:"+item
assert 'ENABLED=Boolean.parseBoolean(System.getProperty("slavicmyths.trialCaskets","true"))' in equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/dungeon/TrialRegionalLoot.java")), "trial caskets default on after acceptance, explicit false override retained"
print("PASS: sixteen badlands accessories, six recipes and approved sprite assets.")

# Marine audit only replaces the six existing inventory textures.
marine_src=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/marine/MarineAccessories.java"), encoding="utf-8")
marine_specs={"tide_ring":"ring","abyss_necklace":"necklace","storm_bracelet":"charm","tailwind_feather":"charm","tsar_pike_belt":"belt","zhelva_amulet":"charm","sea_lord_crown":"head"}
marine_def=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/accessories/marine/MarineAccessoryDefinition.java"), encoding="utf-8")
marine_definitions={name:(item,slot) for name,item,slot in re.findall(r'^\s*(\w+)\("([^"]+)", "([^"]+)"\)',marine_def,re.M)}
registered=set(re.findall(r'register\(MarineAccessoryDefinition\.(\w+)\.itemId\(\)\)',marine_src))
assert registered==set(marine_definitions)
assert {item:slot for item,slot in marine_definitions.values()}==marine_specs
pixels=set()
for item,slot in marine_specs.items():
    assert f'"{item}", "{slot}"' in marine_def,item
    assert catalog.count(item+"\taccessories\tmarine_accessories")==1,item
    texture = item if item=="sea_lord_crown" else "ocean/"+item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+texture,item
    with Image.open(assets/f"textures/item/{texture}.png") as sprite:
        assert sprite.size==(32,32),item
        sprite.verify()
    with Image.open(assets/f"textures/item/{texture}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getextrema()==(0,255),item
        assert sprite.getchannel("A").getbbox(),item
        pixels.add(sprite.tobytes())
assert len(pixels)==7
print("PASS: seven marine inventory icons and model references.")

# Three approved Nether boss rune inventory assets and installation definitions.
rune_ids=("navya_roots","unpaid_debt","beast_hunger")
rune_source=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/runes/Runes.java"), encoding="utf-8")
definition=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/runes/RuneDefinition.java"), encoding="utf-8")
pixels=set()
for rune in rune_ids:
    item="rune_"+rune
    assert '"'+rune+'"' in rune_source and '"'+rune+'"' in definition
    assert catalog.count(item+"\tmagic\tbosses_21x")==1
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item
    for lang in (ru,en):
        for suffix in ("",".desc",".compatible"):
            assert lang["item.slavicmyths."+item+suffix]
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.size==(32,32)
        sprite.verify()
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getextrema()==(0,255)
        pixels.add(sprite.tobytes())
assert len(pixels)==3
print("PASS: three approved Nether rune sprites, localization and installation IDs.")

# Sisters and Viy: seven new rune registrations plus the approved replacement Tremor sprite.
sister_ids=("crushing_pressure","icy_fever","fiery_retribution","silence","fracture","deadly_harvest","cursed_gaze")
rune_source=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/runes/Runes.java"), encoding="utf-8")
definition=equipment_source_text(pathlib.Path("src/main/java/org/slavicmyths/content/runes/RuneDefinition.java"), encoding="utf-8")
pixels=set()
for rune in (*sister_ids,"tremor_iii"):
    item="rune_"+rune
    assert '"'+rune+'"' in rune_source and '"'+rune+'"' in definition,rune
    assert catalog.count(item+"\tmagic\tsisters")==1,item
    assert read(assets/f"models/item/{item}.json")["textures"]["layer0"]=="slavicmyths:item/"+item,item
    if rune!="tremor_iii":
        for lang in (ru,en):
            for suffix in ("",".desc",".compatible"):
                assert lang["item.slavicmyths."+item+suffix],item
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        assert sprite.size==(32,32),item
        sprite.verify()
    with Image.open(assets/f"textures/item/{item}.png") as sprite:
        sprite=sprite.convert("RGBA")
        assert sprite.getchannel("A").getextrema()==(0,255),item
        pixels.add(sprite.tobytes())
assert len(pixels)==8
for effect in ("rune_pressure","rune_fracture","rune_silence","rune_harvest"):
    with Image.open(assets/f"textures/mob_effect/{effect}.png") as sprite:
        sprite.verify()
    for lang in (ru,en):
        assert lang["effect.slavicmyths."+effect]
print("PASS: seven Sisters/Viy runes, eight approved inventory sprites, effect assets and localization.")
