"""Verify early accessory registry metadata, PNG payloads, and nested loot references."""
import json, pathlib, re, struct, zlib
root=pathlib.Path("src/main/resources")
assets=root/"assets/slavicmyths"
data=root/"data/slavicmyths"
src=pathlib.Path("src/main/java/org/slavicmyths/accessories/EarlyAccessories.java").read_text()
specs=re.findall(r'new Spec\("([^"]+)","([^"]+)",(true|false)\)',src)
assert len(specs)==14 and sum(s[2]=="true" for s in specs)==3
def read(p): return json.loads(p.read_text(encoding="utf-8"))
ru=read(assets/"lang/ru_ru.json"); en=read(assets/"lang/en_us.json")
catalog=(assets/"creative_catalog.tsv").read_text(encoding="utf-8").splitlines()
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
