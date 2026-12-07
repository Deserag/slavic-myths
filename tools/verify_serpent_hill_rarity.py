"""Static consistency check for new natural Serpent Hill rarity (not a Minecraft worldgen test)."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1]
data = json.loads((ROOT / "src/main/resources/data/slavicmyths/worldgen/structure_set/serpent_hill.json").read_text(encoding="utf-8"))
placement = data["placement"]
assert placement["type"] == "minecraft:random_spread"
assert (placement["spacing"], placement["separation"], placement["salt"]) == (80, 32, 1951013)
assert placement["spread_type"] == "linear"
assert placement["exclusion_zone"] == {"other_set": "minecraft:strongholds", "chunk_count": 12}
assert data["structures"] == [{"structure": "slavicmyths:serpent_hill", "weight": 1}]
source = (ROOT / "src/main/java/org/slavicmyths/serpenthill/SerpentHillStructure.java").read_text(encoding="utf-8")
assert "MIN_ORIGIN_DISTANCE_SQUARED=2500L*2500L" in source
assert "x*x+z*z<MIN_ORIGIN_DISTANCE_SQUARED" in source
assert "heights.getLast()-heights.getFirst()" not in source
assert "clearAccepted" in source
assert "Optional.empty()" in source and "new GenerationStub" in source
generator = (ROOT / "tools/hill_assets.py").read_text(encoding="utf-8")
assert "'spacing':80,'separation':32,'salt':1951013" in generator
assert (80 - (80 - 32 - 1)) * 16 >= 512  # candidate cells remain separated
biomes = json.loads((ROOT / "src/main/resources/data/slavicmyths/tags/worldgen/biome/has_structure/serpent_hill.json").read_text(encoding="utf-8"))
assert biomes["values"] == ["#minecraft:is_overworld"]
print("SERPENT_HILL_PLACEMENT_STATIC_PASS: 1280-block grid, all Overworld biomes, collision check")
