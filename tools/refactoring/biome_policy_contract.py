#!/usr/bin/env python3
"""Guard the exact old predicates and their migration; no game launch."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "src/main/java/org/slavicmyths"
policy = (JAVA / "world/biomes/BiomePolicies.java").read_text(encoding="utf-8")
expected = {
    "isVanillaBadlands": ["Biomes.BADLANDS", "Biomes.WOODED_BADLANDS", "Biomes.ERODED_BADLANDS"],
    "isVanillaForestOrTaiga": ["BiomeTags.IS_FOREST", "BiomeTags.IS_TAIGA"],
    "isVanillaOceanOrRiver": ["BiomeTags.IS_OCEAN", "BiomeTags.IS_RIVER"],
}
for name, keys in expected.items():
    match = re.search(r"\b" + name + r"\(Holder<Biome> biome\)\s*\{\s*return\s+([^;]+);", policy)
    assert match, name
    parts = [part.strip() for part in match[1].split("||")]
    assert parts == ["biome.is(" + key + ")" for key in keys], (name, parts)
calls = {
    "entity/boss/badlands/GriffonBoss.java": ("isVanillaBadlands",),
    "entity/boss/badlands/GriffonVulture.java": ("isVanillaBadlands",),
    "badlands/kingdom/MalachiteStructure.java": ("isVanillaBadlands",),
    "badlands/mine/MountainMineStructure.java": ("isVanillaBadlands",),
    "kurgan/KurganSurface.java": ("isVanillaForestOrTaiga",),
    "volkolak/VolkolakStory.java": ("isVanillaForestOrTaiga",),
    "marine/MarineEncounterSpawns.java": ("isVanillaOceanOrRiver",),
    "worldgen/LargeSiteJobs.java": ("isVanillaForestOrTaiga", "isVanillaOceanOrRiver"),
}
for path, methods in calls.items():
    source = (JAVA / path).read_text(encoding="utf-8")
    for method in methods:
        assert "BiomePolicies." + method + "(" in source, (path, method)
for path in ("gorodishche/CityCommands.java", "gorodishche/GorodishcheStructure.java",
             "village/VillageShowcase.java", "worldgen/LargeSiteJobs.java"):
    assert "SettlementClimate.palette(" in (JAVA / path).read_text(encoding="utf-8"), path
nether = (JAVA / "netherboss/NetherEncounterSpawns.java").read_text(encoding="utf-8")
assert "Set<ResourceKey<Biome>> WILD_BIOMES" in nether
assert "unwrapKey().map(allowed::contains).orElse(false)" in nether
for key in ("NAVYA_GROVE", "BLACK_CINDER", "LOST_HALLS", "BURNING_ISLANDS"):
    assert "NetherBiomeCatalog." + key in nether
    assert "NetherBiomeCatalog." + key + ".location().getPath()" in (
        JAVA / "netherores/NetherMineral.java").read_text(encoding="utf-8")
print("PASS: 3 exact shared predicates, 8 consumers, 4 climate palette consumers, typed Nether biome matching")
