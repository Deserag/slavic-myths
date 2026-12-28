#!/usr/bin/env python3
"""Static compatibility guard for the canonical Java biome-tag access layer."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
TAGS = ROOT / "src/main/resources/data/slavicmyths/tags/worldgen/biome"
catalog = (JAVA / "world/biomes/BiomeTagCatalog.java").read_text(encoding="utf-8")
expected = {
    "CORE_FOREST": "worldgen/core_forest",
    "CORE_PLAINS": "worldgen/core_plains",
    "CORE_TAIGA": "worldgen/core_taiga",
    "CORE_SAVANNA": "worldgen/core_savanna",
    "CORE_BADLANDS": "worldgen/core_badlands",
    "DESERT_ENCOUNTERS": "worldgen/desert_encounters",
    "CORE_SWAMP": "worldgen/core_swamp",
    "CORE_RIVER": "worldgen/core_river",
    "WINTER_FOREST": "winter_forest",
    "WINTER_LAND": "winter_land",
    "WINTER_OCEAN": "winter_ocean",
    "WINTER_REGIONS": "winter_regions",
    "SPAWN_OPEN": "spawn_open",
    "MOROVOY_ARENA": "morovoy_raven_arena_biomes",
    "ANCESTOR_SHRINE": "ancestor_shrine_biomes",
    "NOCHNITSA_SURFACE": "nochnitsa_surface",
    "PESIGOLOVTSY_WILDERNESS": "pesigolovtsy_wilderness",
    "SIVKA_GRASSLANDS": "sivka_grasslands",
    "GREY_WOLF_FORESTS": "grey_wolf_forests",
}
actual = dict(re.findall(r"public static final TagKey<Biome>\s+(\w+)\s*=\s*key\(\"([^\"]+)\"\)", catalog))
assert actual == expected, actual
for path in actual.values():
    assert (TAGS / (path + ".json")).is_file(), path
groups = re.search(r"NAVIGATION_LAND_GROUPS\s*=\s*List\.of\(([^)]+)\)", catalog)
assert groups and [part.strip() for part in groups[1].split(",")] == [
    "CORE_FOREST", "CORE_PLAINS", "CORE_TAIGA", "CORE_SAVANNA", "CORE_SWAMP"]
assert 'return key("spawn_" + entityId.getPath());' in catalog
for path in ("tsar_pike", "deep_sea_serpent", "ocean_zmey", "zhelva", "stratim_bird"):
    assert (TAGS / ("spawn_" + path + ".json")).is_file(), path
consumers = {
    "hunt/HuntSpawns.java": ["SPAWN_OPEN"],
    "marine/MarineEncounterSpawns.java": ["marineSpawn("],
    "morovoy/MorovoyArenaWorldgen.java": ["MOROVOY_ARENA"],
    "navigation/NavigationManager.java": ["NAVIGATION_LAND_GROUPS"],
    "netherstructures/AncestorShrinePiece.java": ["ANCESTOR_SHRINE"],
    "hunt/BossAnchors.java": ["CORE_PLAINS", "CORE_SAVANNA"],
    "bandit/LargeCampStructure.java": ["CORE_PLAINS"],
    "nochnitsa/NochnitsaContent.java": ["NOCHNITSA_SURFACE"],
    "pesigolovtsy/DogheadContent.java": ["PESIGOLOVTSY_WILDERNESS"],
    "sivka/SivkaExploration.java": ["SIVKA_GRASSLANDS"],
    "wolf/WolfEncounter.java": ["GREY_WOLF_FORESTS"],
    "winter/WinterEncounterSpawns.java": ["WINTER_FOREST", "WINTER_LAND", "WINTER_OCEAN"],
    "winter/WinterPalace.java": ["WINTER_FOREST"],
}
raw_factory = re.compile(r"TagKey\.create\(\s*(?:net\.minecraft\.core\.registries\.)?Registries\.BIOME\b")
for path, fields in consumers.items():
    text = (JAVA / path).read_text(encoding="utf-8")
    assert not raw_factory.search(text), path
    for field in fields:
        assert "BiomeTagCatalog." + field in text, (path, field)
nether = (JAVA / "world/biomes/NetherBiomeCatalog.java").read_text(encoding="utf-8")
assert "org.slavicmyths.navya" not in nether
assert "NetherPresetAccess" in nether
assert "extends org.slavicmyths.world.biomes.NetherPresetAccess" in (
    JAVA / "navya/NavyaPresetAccess.java").read_text(encoding="utf-8")
print("PASS: 19 native tag IDs, 5 marine tag paths, 13 Java consumer adapters, navigation order and independent preset bridge")
