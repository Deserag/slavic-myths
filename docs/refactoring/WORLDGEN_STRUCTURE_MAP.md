# Structure architecture map

Scope: native structures and shared construction policies. Source baseline: d3eb9163ce6f4027a1a8c2a376fa76525b53a19c.
Integration branch: refactor/architecture-audit; work branch: refactor/worldgen-architecture.

## Canonical sources

| Responsibility | Canonical owner |
|---|---|
| StructureType, StructurePieceType bootstrap and legacy swamp registration order | `world/structures/StructureRegistry.java` |
| Stable common family IDs | `world/structures/StructureFamilies.java` |
| Runtime structure and weighted set access | `world/structures/NativeStructureCatalog.java` |
| Actual biome, step, terrain adaptation, spawn overrides | `data/slavicmyths/worldgen/structure/*.json` (42 definitions) |
| Actual natural spacing, separation, salt, frequency, weights, custom placement | `data/slavicmyths/worldgen/structure_set/*.json` (40 sets) |
| Legacy coverage policy numeric defaults (14 definitions) | `world/structures/StructureProfileCatalog.java` |
| Cached/raw terrain access and 5×5 median | `world/structures/StructureTerrain.java`, `TerrainGrid.java` |
| Existing sampling/footprint cache, placement diagnostics, candidate planning | `worldgen/StructureCoverageService.java`, `StructureCandidates.java` (separate later placement/search stage) |
| Per-site geometry, codecs and piece serialization | Regional implementation packages below; lazy factories register through StructureRegistry |
| Auditable index of every native structure and saved piece type | `tools/refactoring/structure_inventory.py`; CI artifact `worldgen-biomes/worldgen-structures.json` |

## All 42 native structures by owner

| Family | Native structure paths | Architecture boundary |
|---|---|---|
| Swamp/river | swamp_hut, abandoned_settlement, bog_causeway, flooded_shrine, fishing_camp, underwater_ruins, swamp_remnants, swamp_watchtower | shared SwampStructure / SwampPiece with distinct site plans; common registry |
| Bandit | bandit_camp_small, bandit_camp_medium, bandit_camp_large | CampStructure/CampPiece; LargeCampStructure/LargeCampPiece; shared family IDs |
| Kurgan | kurgan_small, kurgan_warrior, kurgan_great | KurganStructure/Plan/Piece/DungeonPiece, shared family IDs; weighted native sets |
| Settlements and underground cities | gorodishche, chud_city, chud_abandoned | separate geometry/planning and native ChudRegionPlacement; shared terrain and catalog access |
| Desert | lost_oasis, sun_temple, indrik_lair, four_winds_palace | unique Plan/Build/Piece, common raw median or cached height where previously used |
| Badlands | malachite_kingdom, badlands_mountain_mine, basilisk_temple | unique Plan/Build/Piece, shared cached terrain access |
| Regional trial structures | desert_trial_dungeon, badlands_trial_dungeon, winter_trial_dungeon, savanna_trial_dungeon | DungeonStructure and DungeonPiece; registry only in this stage. Dungeon internals next stage |
| Nether structures | ancestor_shrine, forgotten_shrine, broken_nether_bridge, nether_watchpost, trizna_pyre, wayfarer_camp, nether_posad | own codecs, pieces and geometry; common registry, no changed placement |
| Custom Nether biome structures | navya_heart, zharenitsa_arena | own geometry and native biome rules; common registry |
| Morovoy arenas | morovoy_raven_arena, morovoy_fire_zmey_arena | distinct types, shared piece; weighted native set |
| Sanctuaries | sanctuary_unfading_fire, abode_pure_spring | SanctuaryStructure/codec and shared piece, weighted native set |
| Serpent hill | serpent_hill | SerpentHillStructure/Piece and native terrain access |

Some structures (e.g. FrozenShip, WinterPalace, woodland features and custom biome terrain) use non-native runtime construction or feature systems. They remain in their corresponding later worldgen/feature/placement stage, not miscounted as native StructureType. No ship gameplay changes.

## Native placement versus legacy coverage

All actual natural placement is sourced from the active native sets, including the three weighted sets:
- kurgan_small: small 41, warrior 4, great 1; spacing 50 / separation 30.
- morovoy_raven_arena: two distinct arenas (weights in native JSON).
- two_sanctuaries: two sanctuary types (weights in native JSON).

Four historic Java coverage projections differ from native sets (spacing/separation):
| ID | Legacy | Native same-name set |
|---|---:|---:|
| kurgan_small | 20 / 15 | 50 / 30 |
| kurgan_warrior | 64 / 55 | 160 / 110 (also weighted small set) |
| kurgan_great | 128 / 119 | 320 / 238 (also weighted small set) |
| bandit_camp_small | 20 / 15 | 32 / 24 |

`StructureProfileCatalog` keeps those exact historical values for compatibility with the public `Profile.placement()` method; no production call to that legacy method was observed in the initial inventory. Do not copy the legacy triples into native sets. Actual terrain-policy thresholds (water, slope, budget, depth, tier) remain authoritative in the Java profile catalog. Do not change these parameters as part of architectural work.

## Compatibility and next stages

- 42 registered type IDs, 31 saved piece IDs and their lazy factory expressions are checked against the baseline. Root event bus wiring is unchanged.
- Common registration references in SanctuaryContent/HillContent/CinderWorldgen/NavyaWorldgen touch only structure-related fields. Keep concurrent Codex item changes at integration.
- Native JSON, NBT fields, piece constructors, seed/salt, geometry, structure-specific collision margins, random draws, commands and existing public aliases stay intact.
- Runtime seed/locate, old-save piece load, GameTests, multiplayer and profiling are not proven by a static or compile gate. Game launch only under AGENTS.md.
- Next: dungeon architecture, then natural resources, then placement/search/cache and procedural/non-native construction. Avoid moving all geometry into a single universal class.
