"""Verify the reversible storage blocks, registration, models, tags and catalog order."""
from pathlib import Path
import json
import struct
import zlib

ROOT = Path(__file__).resolve().parents[2] / "src/main"
ASSETS = ROOT / "resources/assets/slavicmyths"
DATA = ROOT / "resources/data"
PAIRS = [["purified_iron_block","purified_iron_ingot"],["hardened_iron_block","hardened_iron"],["purified_copper_block","purified_copper_ingot"],["perunite_block","perunite"],["alatyr_block","alatyr_ingot"],["winter_steel_block","winter_steel_ingot"],["winter_armor_block","winter_armor_ingot"],["fiery_iron_block","fiery_iron_ingot"],["fiery_gold_block","fiery_gold_ingot"],["steppe_block","steppe_ingot"],["malachite_bronze_block","malachite_bronze_ingot"],["jasper_steel_block","jasper_steel_ingot"],["agate_gold_block","agate_gold_ingot"],["ancient_serpent_steel_block","ancient_serpent_steel"],["cursed_steel_block","cursed_steel"]]
def read(path):
    return json.loads(path.read_text(encoding="utf-8"))
def texture(path):
    raw = path.read_bytes()
    assert raw[:8] == b"\x89PNG\r\n\x1a\n", path
    offset = 8
    compressed = b""
    while offset < len(raw):
        size = struct.unpack_from(">I", raw, offset)[0]
        kind, payload = raw[offset+4:offset+8], raw[offset+8:offset+8+size]
        assert zlib.crc32(kind + payload) & 0xffffffff == struct.unpack_from(">I", raw, offset+8+size)[0], path
        if kind == b"IHDR":
            assert struct.unpack(">IIBBBBB", payload) == (16,16,8,6,0,0,0), path
        if kind == b"IDAT":
            compressed += payload
        offset += size + 12
    pixels = zlib.decompress(compressed)
    assert len(pixels) == 16*65
    assert all(pixels[y*65] == 0 for y in range(16))
    assert all(pixels[y*65+4+x*4] == 255 for y in range(16) for x in range(16))
    return pixels

blocks = (ROOT / "java/org/slavicmyths/registry/ModBlocks.java").read_text(encoding="utf-8")
items = (ROOT / "java/org/slavicmyths/registry/ModItems.java").read_text(encoding="utf-8")
rows = [line.split("\t") for line in (ASSETS / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines() if line and not line.startswith("#")]
assert len(rows) == len({row[0] for row in rows})
resources = [row[0] for row in rows if row[1] == "resources"]
ids = [block for block, material in PAIRS]
assert resources[resources.index("amber_block")+1:resources.index("amber_block")+16] == ids
assert len(resources) == 115
pickaxe = read(DATA / "minecraft/tags/block/mineable/pickaxe.json")["values"]
iron = read(DATA / "minecraft/tags/block/needs_iron_tool.json")["values"]
textures = set()
for block, material in PAIRS:
    bid, mid = "slavicmyths:"+block, "slavicmyths:"+material
    assert f'BLOCKS.register("{block}"' in blocks
    assert f'ITEMS.register("{block}"' in items
    assert bid in pickaxe and bid in iron
    for lang in ("ru_ru", "en_us"):
        assert read(ASSETS / f"lang/{lang}.json")["block."+bid.replace(":",".")]
    pack = read(DATA / f"slavicmyths/recipe/{block}.json")
    unpack = read(DATA / f"slavicmyths/recipe/{block}_unpack.json")
    assert pack["pattern"] == ["SSS"]*3 and pack["key"] == {"S":{"item":mid}}
    assert pack["result"] == {"id":bid,"count":1}
    assert unpack["ingredients"] == [{"item":bid}] and unpack["result"] == {"id":mid,"count":9}
    loot = read(DATA / f"slavicmyths/loot_table/blocks/{block}.json")
    assert loot["pools"][0]["entries"] == [{"type":"minecraft:item","name":bid}]
    assert loot["pools"][0]["rolls"] == 1
    assert read(ASSETS / f"blockstates/{block}.json")["variants"][""]["model"] == "slavicmyths:block/"+block
    assert read(ASSETS / f"models/item/{block}.json")["parent"] == "slavicmyths:block/"+block
    model = read(ASSETS / f"models/block/{block}.json")
    assert model["parent"] == "minecraft:block/cube_column"
    for face, suffix in (("end","top"),("side","side")):
        assert model["textures"][face] == "slavicmyths:block/"+block+"_"+suffix
        pixels = texture(ASSETS / f"textures/block/{block}_{suffix}.png")
        assert pixels not in textures, (block, suffix)
        textures.add(pixels)
    adv = read(DATA / f"slavicmyths/advancement/recipes/storage/{block}.json")
    assert adv["rewards"]["recipes"] == [bid,bid+"_unpack"]
print("PASS: 15 storage blocks, 30 unique textures, 30 reversible recipes and grouped catalog")
