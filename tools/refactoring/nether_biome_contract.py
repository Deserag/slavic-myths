#!/usr/bin/env python3
"""Static guard of the four existing Nether biome IDs and their legacy climate points."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
DATA = ROOT / "src/main/resources/data/slavicmyths/worldgen/biome"
catalog = (JAVA / "world/biomes/NetherBiomeCatalog.java").read_text(encoding="utf-8")
expected = {
    "NAVYA_GROVE": ("navya_grove", (-.3, .4, 0, 0, 0, 0, .175)),
    "BLACK_CINDER": ("black_cinder", (.7, -.4, 0, 0, 0, 0, .175)),
    "LOST_HALLS": ("lost_halls", (-.7, -.55, 0, 0, 0, 0, .175)),
    "BURNING_ISLANDS": ("burning_islands", (.9, .9, 0, 0, 0, 0, 1)),
}
keys = dict(re.findall(r'public static final ResourceKey<Biome> (\w+) = key\("([^"]+)"\);', catalog))
assert keys == {name: v[0] for name, v in expected.items()}, keys
points = dict(re.findall(r'new Definition\(\s*(\w+),\s*Climate\.parameters\(([^)]+)\)\)', catalog))
assert set(points) == set(expected), points
for name, (identifier, point) in expected.items():
    values = tuple(float(v.strip().rstrip("Ff")) for v in points[name].split(","))
    assert values == point, (identifier, values)
    data = json.loads((DATA / (identifier + ".json")).read_text(encoding="utf-8"))
    assert isinstance(data, dict) and "effects" in data, identifier

aliases = {
    "navya/NavyaWorldgen.java": "NAVYA_GROVE",
    "blackcinder/CinderWorldgen.java": "BLACK_CINDER",
    "losthalls/HallsContent.java": "LOST_HALLS",
    "burningislands/IslandsContent.java": "BURNING_ISLANDS",
}
for path, key in aliases.items():
    assert "BIOME=NetherBiomeCatalog." + key in (JAVA / path).read_text(encoding="utf-8"), path
for path in ("navya/NavyaWorldgen.java", "blackcinder/CinderWorldgen.java",
             "losthalls/HallsWorldgen.java", "burningislands/IslandsWorldgen.java"):
    source = (JAVA / path).read_text(encoding="utf-8")
    assert source.count("NetherBiomeCatalog.appendToPreset(") == 1, path
    assert "ServerAboutToStartEvent" in source, path
    assert "MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST" not in source, path
mixin = (JAVA / "navya/mixin/NetherParametersMixin.java").read_text(encoding="utf-8")
assert "NetherBiomeCatalog.climatePoint(key)" in mixin
assert "anyMatch(pair->pair.getSecond().is(key))" in mixin
assert "return NAVYA.point();" in catalog
print("PASS: 4 biome IDs/resources/legacy points, 4 compatibility aliases, 4 lifecycle adapters")
