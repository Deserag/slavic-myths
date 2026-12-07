# Trial dungeon architecture map

Branch refactor/worldgen-architecture; baseline 174c21b1479cd77dd0b055eb90c58b9eaba863ea.

| Owner | Responsibility |
|---|---|
| DungeonRegion | immutable region roster definitions, optional/roaming and gate substitution; original desert RNG remains in plan |
| DungeonPlan | deterministic geometry, graph, version 1–3 compatibility, floors 3–5, room/edge/stair/pool/anchor formulas |
| DungeonLayers | ordered shell/carve/fixture/shaft/pool liner/water/stair/well passes, same algorithm for native and manual |
| DungeonPalettes | exact material palette per region; legacy badlands boolean remains independent |
| DungeonTerrainPolicy | ordered dry well check, floor-zero minimum, far edges only for Badlands, exact 13 retry offsets |
| DungeonStructure | native registry/codec, biome and terrain adapter, placement, candidate fallback |
| DungeonBuild | server-side block placement and budget/queue, shared layer/material consumers |
| DungeonPlanPersistence | common Seed/Floors/TrialRegion/PlanVersion/BadlandsRoster NBT fields and defaults |
| DungeonPiece | saved origin, well, legacy palette, per-chunk placement |
| DungeonRecords | level SavedData, existing fight/completion/reward state and shared plan persistence delegate |
| DungeonGuardians | existing spawn and encounter implementation, untouched |
| TrialCaskets / TrialGearLoot / TrialKeys / TrialRegionalLoot / TrialRewardRules | reward code, untouched, Codex territory |

## Four region families
- desert_trial_dungeon: legacy versions 1/2 roster and v3 regional list, ant_queen / sand_king final order and combined arena unchanged.
- badlands_trial_dungeon: four existing gate bosses, shared geometry, exact bounded candidate offsets/edge sampling/cached terrain access; preserve separate BadlandsPalette bit.
- winter_trial_dungeon: winter gate roster and optional northern_wolverine; exact winter materials.
- savanna_trial_dungeon: steppe roster and optional persian_leopard; exact acacia/stone materials.

Native placement parameters, biome tags, registry types and trial_dungeon piece ID remain in the native structure/structure_set JSON and shared StructureRegistry. No resource changes. Natural count retries 4 then 3; old manual command options remain unchanged. The separate KurganPlan / KurganLayout / KurganArchitecture / KurganPlanNbt / KurganDungeonPiece pipeline persists literal accepted geometry, including legacy v1; do not replace it with a seed-only trial plan. Other underground cities were covered in the structure stage, and class trial gameplay is not a dungeon generator.

## Checks and boundaries
CI compares two independently compiled versions, 4752 seeded layouts and layers, plus old terrain sampling reference, 3000 existing smoke cases, exact reconstructed builder and palette source, NBT field/default checks. Actual CompoundTag regression added in tools/dungeon-plan-tests and wired by tools/refactoring/dungeon_persistence.init.gradle (no shared build.gradle changes). Local/CI command: ./gradlew --no-daemon -I tools/refactoring/dungeon_persistence.init.gradle clean build --console=plain. Runtime GameTests and old-world integration require authorized isolated launch. See [checklist](WORLDGEN_DUNGEON_CHECKLIST.md) for precise CI state.
