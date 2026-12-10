"""Audit the eight End biomes using actual registry sources and resource graph."""
import collections
import json
from pathlib import Path
import re
import struct
import zlib

ROOT = Path(__file__).resolve().parents[3]
SRC = ROOT / "src/main/java/org/slavicmyths"
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/slavicmyths"
DATA = RES / "data/slavicmyths"
END = SRC / "world/dimensions/end"

BIOMES = {
    "silent_islands": "SilentIslandBlocks",
    "obsidian_ridges": "ObsidianRidgeBlocks",
    "forgotten_lands": "ForgottenLandBlocks",
    "star_wasteland": "StarWastelandBlocks",
    "celestial_grove": "CelestialGroveBlocks",
    "celestial_lakes": "CelestialLakeBlocks",
    "crimson_archipelago": "CrimsonIslandBlocks",
    "deep_islands": "DeepIslandBlocks",
}
errors = []
models = set()
textures = set()

def require(condition, message):
    if not condition:
        errors.append(message)

def load(path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError) as exc:
        errors.append(f"{path.relative_to(ROOT)}: {exc}")
        return {}

def values(node, key):
    if isinstance(node, dict):
        for k, v in node.items():
            if k == key and isinstance(v, str):
                yield v
            yield from values(v, key)
    elif isinstance(node, list):
        for v in node:
            yield from values(v, key)

def texture(ref):
    if not ref.startswith("slavicmyths:") or ref in textures:
        return
    textures.add(ref)
    path = ASSETS / "textures" / (ref.split(":", 1)[1] + ".png")
    try:
        data = path.read_bytes()
        assert data[:8] == b"\x89PNG\r\n\x1a\n", "PNG signature"
        pos = 8
        chunks = []
        compressed = bytearray()
        while pos < len(data):
            size = struct.unpack_from(">I", data, pos)[0]
            name = data[pos+4:pos+8]
            body = data[pos+8:pos+8+size]
            crc = struct.unpack_from(">I", data, pos+8+size)[0]
            assert zlib.crc32(name + body) & 0xffffffff == crc, "PNG CRC"
            chunks.append(name)
            if name == b"IHDR":
                width, height = struct.unpack_from(">II", body)
                assert width > 0 and height > 0, "PNG dimensions"
            if name == b"IDAT":
                compressed.extend(body)
            pos += 12 + size
            if name == b"IEND":
                break
        assert chunks and chunks[0] == b"IHDR" and chunks[-1] == b"IEND", "PNG chunks"
        assert zlib.decompress(compressed), "PNG image data"
    except (OSError, AssertionError, struct.error, zlib.error) as exc:
        errors.append(f"{path.relative_to(ROOT)}: {exc}")

def model(ref):
    if not ref.startswith("slavicmyths:") or ref in models:
        return
    models.add(ref)
    path = ASSETS / "models" / (ref.split(":", 1)[1] + ".json")
    content = load(path)
    parent = content.get("parent")
    if parent:
        model(parent)
    for tex in content.get("textures", {}).values():
        if isinstance(tex, str):
            texture(tex)

rows = collections.defaultdict(list)
for row in (ASSETS / "creative_catalog.tsv").read_text(encoding="utf-8").splitlines():
    if row.strip() and not row.startswith("#"):
        fields = row.split("\t")
        require(len(fields) == 3, f"invalid catalog row: {row}")
        if len(fields) == 3:
            rows[fields[0]].append(fields[1:])
langs = {lang: load(ASSETS / f"lang/{lang}.json") for lang in ("ru_ru", "en_us")}
registry = (SRC / "registry/ModFeatures.java").read_text(encoding="utf-8")
catalog = (END / "EndBiomeCatalog.java").read_text(encoding="utf-8")
layout = (END / "EndRegionLayout.java").read_text(encoding="utf-8")
bootstrap = (SRC / "SlavicMyths.java").read_text(encoding="utf-8")
end_tag = load(RES / "data/minecraft/tags/worldgen/biome/is_end.json")
require(end_tag.get("replace") is False, "End biome tag must preserve vanilla membership")
require({f"slavicmyths:{biome}" for biome in BIOMES}.issubset(set(end_tag.get("values", []))), "End biome tag missing custom biome")
mining_tags = {
    "shovel": [
        "lake_sediment",
        "crimson_island_soil"
    ],
    "hoe": [
        "silent_moss",
        "ridge_moss",
        "forgotten_moss",
        "luminous_grove_moss",
        "lake_moss",
        "crimson_island_moss",
        "deep_island_moss",
        "crimson_bloom_stem",
        "crimson_bloom_petal",
        "crimson_bloom_heart",
        "crimson_coral_branch",
        "celestial_giant_leaves",
        "azure_willow_leaves",
        "star_conifer_leaves"
    ]
}
for tool, ids in mining_tags.items():
    tag = load(RES / f"data/minecraft/tags/block/mineable/{tool}.json")
    require(tag.get("replace") is False, f"{tool} tag must preserve vanilla membership")
    require({f"slavicmyths:{block}" for block in ids}.issubset(set(tag.get("values", []))), f"missing {tool} mining tag")
all_ids = set()
for biome, cls in BIOMES.items():
    source = (END / f"{cls}.java").read_text(encoding="utf-8")
    ids = re.findall(r'\badd\("([a-z0-9_]+)"', source)
    require(bool(ids), f"no registrations: {cls}")
    require(f"{cls}.init();" in bootstrap, f"not initialized: {cls}")
    require(f'key("{biome}")' in catalog, f"biome missing from catalog: {biome}")
    require(biome.upper() in layout, f"region missing: {biome}")
    definition = load(DATA / f"worldgen/biome/{biome}.json")
    for lang, translations in langs.items():
        require(bool(translations.get(f"biome.slavicmyths.{biome}")), f"{lang}: biome {biome}")
    features = [f for step in definition.get("features", []) for f in step]
    require(bool(features), f"no biome features: {biome}")
    for f in features:
        if not isinstance(f, str) or not f.startswith("slavicmyths:"):
            continue
        placed = load(DATA / f"worldgen/placed_feature/{f.split(':', 1)[1]}.json")
        configured_id = placed.get("feature", "")
        require(isinstance(configured_id, str) and configured_id.startswith("slavicmyths:"), f"invalid configured feature: {f}")
        if isinstance(configured_id, str) and configured_id.startswith("slavicmyths:"):
            configured = load(DATA / f"worldgen/configured_feature/{configured_id.split(':', 1)[1]}.json")
            feature = configured.get("type", "").split(":")[-1]
            require(bool(feature) and f'"{feature}"' in registry, f"unregistered feature: {configured_id}")
    for block in ids:
        require(block not in all_ids, f"duplicate End registration: {block}")
        all_ids.add(block)
        require(len(rows[block]) == 1 and rows[block][0][0] == "decor", f"creative tab: {block}")
        for lang, translations in langs.items():
            require(bool(translations.get(f"block.slavicmyths.{block}")), f"{lang}: {block}")
        state = load(ASSETS / f"blockstates/{block}.json")
        refs = list(values(state, "model"))
        require(bool(refs), f"no blockstate model: {block}")
        for ref in refs:
            model(ref)
        model(f"slavicmyths:item/{block}")
        loot = load(DATA / f"loot_table/blocks/{block}.json")
        require(loot.get("type") == "minecraft:block" and bool(loot.get("pools")), f"invalid loot: {block}")
        if block.endswith(("_slab", "_stairs", "_wall")):
            recipe = load(DATA / f"recipe/{block}.json")
            require(recipe.get("result", {}).get("id") == f"slavicmyths:{block}", f"recipe output: {block}")
    print(f"{biome}: {len(ids)} blocks")
# #570: audit the complete new material and structure graph, not just the eight biome families.
lighthouse_source = (END / "LighthouseBlocks.java").read_text(encoding="utf-8")
lighthouse_ids = re.findall(r'\badd\("([a-z0-9_]+)"', lighthouse_source)
expected = {
    "lighthouse_luminous_stone", "lighthouse_runic_block", "lighthouse_luminous_glass",
    "lighthouse_lantern", "great_lighthouse_core", "end_crystal_block"
}
require(set(lighthouse_ids) == expected and len(lighthouse_ids) == 6, "lighthouse registry")
require("LighthouseBlocks.init();" in bootstrap, "lighthouse palette bootstrap")
require("GreatLighthouseStructure.init();" in bootstrap, "lighthouse structure bootstrap")
pickaxe = set(load(RES / "data/minecraft/tags/block/mineable/pickaxe.json").get("values", []))
diamond = set(load(RES / "data/minecraft/tags/block/needs_diamond_tool.json").get("values", []))
for block in lighthouse_ids:
    require(block not in all_ids, f"duplicate End registration: {block}")
    all_ids.add(block)
    require(f"slavicmyths:{block}" in pickaxe, f"pickaxe tag: {block}")
    require(rows[block] == [["decor", "great_lighthouse"]], f"creative tab: {block}")
    for lang, translations in langs.items():
        require(bool(translations.get(f"block.slavicmyths.{block}")), f"{lang}: {block}")
    state = load(ASSETS / f"blockstates/{block}.json")
    refs = list(values(state, "model"))
    require(bool(refs), f"no lighthouse blockstate model: {block}")
    for ref in refs:
        model(ref)
    model(f"slavicmyths:item/{block}")
    loot = load(DATA / f"loot_table/blocks/{block}.json")
    require(loot.get("type") == "minecraft:block" and bool(loot.get("pools")), f"invalid loot: {block}")
    recipe = load(DATA / f"recipe/{block}.json")
    require(recipe.get("result", {}).get("id") == f"slavicmyths:{block}", f"recipe output: {block}")
shard = "end_crystal_shard"
require(rows[shard] == [["resources", "great_lighthouse"]], "crystal shard creative tab")
for lang, translations in langs.items():
    require(bool(translations.get(f"item.slavicmyths.{shard}")), f"{lang}: {shard}")
model(f"slavicmyths:item/{shard}")
require("slavicmyths:end_crystal_block" in diamond, "crystal diamond tool tag")
cluster_state = load(ASSETS / "blockstates/end_crystal_block.json")
# Each of the 33 occupied stage/cell combinations must have exactly six mount variants.
cluster_variants = cluster_state.get("multipart", [])
counts = (1, 1, 4, 9, 18)
orientations = (("up", "up", 0, 0), ("down", "up", 180, 0), ("up", "north", 90, 0),
                ("up", "south", 90, 180), ("up", "east", 90, 90), ("up", "west", 90, 270))
expected_variants = {
    (str(stage), str(part), tip, mount, x, y,
     "slavicmyths:block/" + ("end_crystal_block" if stage == 1 else f"end_crystal_stage_{stage}_part_{part}"))
    for stage, count in enumerate(counts, 1) for part in range(count) for tip, mount, x, y in orientations
}
actual_variants = {
    (entry["when"]["stage"], entry["when"]["part"], entry["when"]["tip_direction"], entry["when"]["mount"],
     entry["apply"].get("x", 0), entry["apply"].get("y", 0), entry["apply"]["model"])
    for entry in cluster_variants
}
require(len(cluster_variants) == len(expected_variants) and actual_variants == expected_variants, "crystal growth state and orientation coverage")
for stage, count in enumerate(counts, 1):
    for part in range(count):
        name = "end_crystal_block" if stage == 1 else f"end_crystal_stage_{stage}_part_{part}"
        elements = load(ASSETS / f"models/block/{name}.json")["elements"]
        require(bool(elements) and all(all(0 <= a < b <= 16 for a, b in zip(e["from"], e["to"])) for e in elements), f"crystal cell geometry: {name}")

cluster_model = load(ASSETS / "models/block/end_crystal_block.json")
require(len(cluster_model.get("elements", [])) >= 3, "natural multi-crystal shape")
cluster_loot = load(DATA / "loot_table/blocks/end_crystal_block.json")
require("minecraft:silk_touch" in set(values(cluster_loot, "enchantments")), "Silk Touch preservation")
require("minecraft:fortune" in set(values(cluster_loot, "enchantment")), "Fortune applied")
require("minecraft:ore_drops" in set(values(cluster_loot, "formula")), "vanilla Fortune multiplier")
require("slavicmyths:end_crystal_shard" in set(values(cluster_loot, "name")), "shard drop")
cluster_recipe = load(DATA / "recipe/end_crystal_block.json")
require(cluster_recipe.get("pattern") == ["CCC", "CCC", "CCC"], "nine shards prevent Fortune duplication")
require(cluster_recipe.get("key", {}).get("C", {}).get("item") == "slavicmyths:end_crystal_shard", "cluster recipe ingredient")
heart_recipe = load(DATA / "recipe/great_lighthouse_core.json")
require(heart_recipe.get("pattern") == ["CGC", "GEG", "CGC"], "four clusters and four glass in heart")
require(heart_recipe.get("key", {}).get("C", {}).get("item") == "slavicmyths:end_crystal_block", "heart consumes crystal clusters")
modifier = load(DATA / "neoforge/biome_modifier/end_crystals.json")
require(modifier.get("biomes") == "#minecraft:is_end" and "slavicmyths:end_crystals" in modifier.get("features", []), "crystals in all End biomes")
configured = load(DATA / "worldgen/configured_feature/end_crystals.json")
placed = load(DATA / "worldgen/placed_feature/end_crystals.json")
require(configured.get("type") == "slavicmyths:end_crystals" and '"end_crystals"' in registry, "crystal feature registration")
require(placed.get("feature") == "slavicmyths:end_crystals", "crystal placed feature")
structure = load(DATA / "worldgen/structure/great_lighthouse.json")
structure_set = load(DATA / "worldgen/structure_set/great_lighthouse.json")
require(structure.get("type") == "slavicmyths:great_lighthouse" and structure.get("biomes") == "#minecraft:is_end", "native End lighthouse")
require(structure_set.get("structures") == [{"structure": "slavicmyths:great_lighthouse", "weight": 1}], "lighthouse structure set")
placement = structure_set.get("placement", {})
require(placement.get("type") == "minecraft:random_spread" and placement.get("spacing", 0) > placement.get("separation", 0) >= 64, "rare structure spacing")
require(set(load(ASSETS / "blockstates/great_lighthouse_core.json").get("variants", {})) == {f"monument={m},optical={n},satellite={a}" for m in ("false","true") for n in range(3) for a in ("false","true")}, "core visual state")
print(f"great_lighthouse: {len(lighthouse_ids)} blocks + 1 shard; recipes, loot, textures, all-End feature and structure graph")
# Exact approved guardian V2 rig; validate the real committed geometry and material graph.
import math
import itertools
guardian = load(ASSETS / "lighthouse_guardian/geometry.json")
nodes = guardian.get("nodes", {})
cuboids = guardian.get("cuboids", [])
clothes = guardian.get("cloth_nodes", [])
materials = guardian.get("materials", {})
require(guardian.get("units_per_block") == 16, "guardian model unit scale")
require(len(nodes) == 86 and len(cuboids) == 1906 and len(clothes) == 64, "approved V2 geometry count")
seen = set()
for name, (parent, pos) in nodes.items():
    require(parent is None or parent in seen, f"guardian parent order: {name}")
    require(len(pos) == 3 and all(math.isfinite(v) for v in pos), f"guardian pivot: {name}")
    seen.add(name)
require({f"ring{i}" for i in range(6)}.issubset(seen), "six independent halo segments")
require(len({row[0] for row in clothes}) == 64 and all(row[0] in seen for row in clothes), "64 distinct cloth nodes")
by_node = collections.defaultdict(list)
for box in cuboids:
    require(box["node"] in nodes and box["material"] in materials, "guardian model reference")
    require(all(math.isfinite(v) for key in ("center", "size", "rotation") for v in box[key]), "guardian finite vertices")
    require(all(v > 0 for v in box["size"]), "guardian positive cuboid dimensions")
    if not any(box["rotation"]):
        by_node[box["node"]].append(box)
conflicts = 0
for group in by_node.values():
    for a,b in itertools.combinations(group, 2):
        if a["material"] == b["material"]:
            continue
        lo = [[box["center"][i]-box["size"][i]/2 for i in range(3)] for box in (a,b)]
        hi = [[box["center"][i]+box["size"][i]/2 for i in range(3)] for box in (a,b)]
        for axis in range(3):
            if all(min(hi[0][i],hi[1][i])-max(lo[0][i],lo[1][i])>1e-5 for i in range(3) if i!=axis):
                if min(abs(lo[0][axis]-lo[1][axis]),abs(hi[0][axis]-hi[1][axis]))<1e-5:
                    conflicts += 1
require(conflicts == 0, f"guardian same-node axis-aligned coplanar material faces: {conflicts}")
texture("slavicmyths:entity/lighthouse_guardian")
model("slavicmyths:item/lighthouse_guardian_spawn_egg")
require(rows["lighthouse_guardian_spawn_egg"] == [["mobs", "great_lighthouse"]], "guardian creative category")
require("GuardianContent.init();" in bootstrap, "guardian registration")
for lang, translations in langs.items():
    for key in ["entity.slavicmyths.lighthouse_guardian", "item.slavicmyths.lighthouse_guardian_spawn_egg"]+[f"entity.slavicmyths.lighthouse_guardian.phase.{i}" for i in range(1,4)]:
        require(bool(translations.get(key)), f"{lang}: {key}")
print(f"guardian V2: {len(cuboids)} cuboids, {len(nodes)} nodes, {len(clothes)} cloth links, {conflicts} checked coplanar conflicts")
if errors:
    raise SystemExit("\n".join(errors))
print(f"PASS biomes={len(BIOMES)} blocks={len(all_ids)} models={len(models)} textures={len(textures)}")
