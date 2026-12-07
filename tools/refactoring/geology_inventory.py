#!/usr/bin/env python3
"""Read-only inventory of mineral and geological generation data; no Java balance copy."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data/slavicmyths"
PREFIX = "slavicmyths:"

def catalog(directory):
    base = DATA / directory
    return {PREFIX + p.relative_to(base).with_suffix("").as_posix(): json.loads(p.read_text(encoding="utf-8"))
            for p in sorted(base.rglob("*.json"))}

def values(value):
    return value if isinstance(value, list) else [value]

configured = catalog("worldgen/configured_feature")
placed = catalog("worldgen/placed_feature")
modifiers = catalog("neoforge/biome_modifier")
biomes = catalog("worldgen/biome")

native = {key for key, value in configured.items()
          if value["type"] in ("minecraft:ore", "minecraft:scattered_ore")}
custom = {PREFIX + name for name in ("bog_iron", "nether_minerals", "navya_geology")}
winter = {PREFIX + "frozen_" + material + "_deposit" for material in
          ("stone", "cobblestone", "granite", "diorite", "andesite", "deepslate", "cobbled_deepslate")}
overworld = {PREFIX + name for name in ("ore_perunite", "ore_silver", "agate_ore", "jasper_ore",
                                        "malachite_ore", "fire_coal_vein", "sulfur_vein")}
assert winter | overworld <= native, "Missing native ore/deposit configuration"
assert custom <= configured.keys(), "Missing procedural geology configuration"

selected = native | custom
report = {}
for key in sorted(selected):
    config = configured[key]
    placements = {}
    for placed_id, placement in placed.items():
        if placement.get("feature") != key:
            continue
        consumers = []
        for mod_id, modifier in modifiers.items():
            if placed_id in values(modifier.get("features", [])):
                consumers.append({"modifier": mod_id, "step": modifier.get("step"),
                                  "biomes": modifier.get("biomes"), "type": modifier.get("type")})
        for biome_id, biome in biomes.items():
            for stage, features in enumerate(biome.get("features", [])):
                if placed_id in features:
                    consumers.append({"biome": biome_id, "stage_index": stage})
        placements[placed_id] = {"placement": placement["placement"], "consumers": consumers}
    if key in winter | overworld | custom:
        assert placements, f"No placed feature for {key}"
    report[key] = {"type": config["type"], "config": config.get("config"), "placements": placements}

for key in winter:
    assert any(c.get("modifier") == PREFIX + "winter_geology"
               and c.get("step") == "underground_ores"
               and c.get("biomes") == "#slavicmyths:winter_regions"
               for p in report[key]["placements"].values() for c in p["consumers"]), key
for name, stage in (("bog_iron", "underground_ores"), ("nether_minerals", "top_layer_modification")):
    assert any(c.get("modifier") == PREFIX + name and c.get("step") == stage
               for p in report[PREFIX + name]["placements"].values() for c in p["consumers"]), name

out = ROOT / "build/reports/refactoring/worldgen-geology.json"
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(f"PASS geology inventory: {len(native)} native ore configs, {len(custom)} procedural configs, "
      f"{sum(len(v['placements']) for v in report.values())} placements; {len(winter)} winter deposits")
