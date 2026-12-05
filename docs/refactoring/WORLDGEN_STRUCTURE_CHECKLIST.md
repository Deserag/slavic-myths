# Этап 2 — структуры и сооружения

Ветка refactor/worldgen-architecture; база этапа d3eb9163ce6f4027a1a8c2a376fa76525b53a19c.
Прочитать AGENTS.md, ARCHITECTURE_STANDARD.md, WORLDGEN_CHECKLIST.md.
Codex работает с предметами/экипировкой: не менять item/loot/reward/creative/HUD код. Общие Content-файлы — только точечные регистрационные ссылки.

## Цель
Единый владелец native StructureType и StructurePieceType, единый логический каталог, разделение native datapack placement metadata и Java geometry, shared terrain/lookup helpers. Не менять registry ID, piece save ID, NBT, codec, registration order, seed/salt, placement, геометрию, лут и игровое поведение.

## Чек-лист
- [x] Git tree: 42 native structure JSON, 40 structure_set JSON; weighted sets не равны one-to-one structures.
- [x] S1a: перенести владельца DeferredRegister из swamp в world/structures/StructureRegistry, сохранив первые 8 swamp registrations, land_foundation и swamp_piece; старые SwampStructures поля — совместимые aliases. Перенести 13 registrars: camps, kurgans, chud, city, desert, badlands, trial structure registration (не dungeon mechanics).
- [x] S1b: остальные registrars (Nether, Navya, Cinder, Morovoy, Posad, sanctuary, serpent hill); общий registry lookup, native registration inventory. Не трогать порядок init в SlavicMyths.java и предметные регистраторы.
- [x] S2: единый каталог native structures, piece IDs, sets, biomes, placement metadata из authoritative datapack; сравнить с baseline, включая weighted sets и legacy piece IDs.
- [x] S3: изучить повторяющиеся terrain/height/biome/footprint helpers и устранить эквивалентное дублирование без изменения sample cache или алгоритмов размещения.
- [x] S4: согласовать каталоги семейств и уровней курганов/лагерей/болотных структур с существующими командами, профилями и public APIs; сохранить order, unknown-ID fallback.
- [x] S5: пройти по всем семействам — swamp/river, kurgan/camp, city/chud, desert, badlands, Nether, sanctuaries, serpent hill, regional dungeons (только registry), arena; зафиксировать границы общего и уникального.
- [x] S6-static: clean Java 21 build and static/offline regression PASS for final code HEAD.
- [ ] S6-runtime: GameTests, seed parity, save/load and locate checks в разрешённом изолированном мире отдельно. NOT_RUN.

## Журнал
- S1a code prepared: new StructureRegistry owns the same deferred registries; SwampStructures preserves existing facade and occupied() logic. Original bus registration through facade unchanged, suppliers remain lazy. No resources modified. CI NOT_RUN, S1b next. Do not mark the entire stage done.

- S1b: migrated remaining 12 registrars (Nether, Navya, Cinder, Morovoy, Posad, sanctuary, serpent hill) to common StructureRegistry. In SanctuaryContent and HillContent only structure registrations/import changed; all item/block/sound code retained. ExistingSiteSearch and TemplateSiteJobs resolve through shared registry; LandFoundationPiece reads canonical holder. No change to root event bus wiring. Next: registration parity and catalogue audit; CI pending.

- S2/S4 code: StructureFamilies centralizes stable kurgan/camp IDs, large-site command list and legacy family/tier parsing; registrations and coverage IDs use the same constants. Native placement authoritative in JSON; legacy Profile numeric values not silently synchronized (kurgan native weighted set currently differs). Added structure_inventory.py for exact type/piece factory and ID parity, native catalog report, weighted sets and legacy reference diagnostics; offline family test. CI pending. No changes to native JSON or root bus.

- S3 code: extracted StructureTerrain raw/cached access and pure TerrainGrid 5x5 median. Migrated LostOasis/SunTemple (exact original 25 samples, x-major order, 24x26 and 16x20 spacing), Malachite/MountainMine/IndrikLair/FourWinds cached wrappers, BasiliskTemple/City and SerpentHill. No change to native geometry, seed, heightmaps, budget checks or cache implementation. Added source reverse-substitution parity gate (9 planners), randomized offline grid test. CI pending. Dungeon terrain untouched except registry; will be separate stage.

- S2/S4 follow-up: extracted 14 numerical profiles into pure StructureProfileCatalog and centralized 8 swamp IDs in StructureFamilies alongside camps/kurgans. CoverageService keeps public Profile/Tier/TerrainDecision API; all 14 parameter rows/order and 1000/2000/4000 hard distances unchanged. Actual placement still native structure sets; four legacy triples intentionally preserved for compatibility (kurgan small 20/15 vs native 50/30, warrior 64/55 vs 160/110 plus weighted set, great 128/119 vs 320/238 plus weighted set, small camp 20/15 vs 32/24). No production calls to legacy Profile.placement found in structure inventory; retain public API until offline/tool consumers migrated. Camp/Swamp command membership checks use common registry. CI pending.

- S2 native access: NativeStructureCatalog separates active datapack structure and set lookup from bootstrap registration, with no global registry cache. Migrated lookup adapters for ExistingSiteSearch, TemplateSiteJobs, LargeSiteJobs, StructureCandidates, StructureCoverageService, ChudRegionPlanner/Archive/Placement; same registry keys and generator-state placement selection. Old StructureRegistry.get and SwampStructures.get remain compatible delegates. No search algorithm, order, cache, or geometry changed. CI pending.

## Итог и handoff — 2026-12-05
Кодовый этап S1–S6-static завершён. Финальный кодовый HEAD: `f34b36654a281ed4efadccb047dabc3201f1cb08`. 6 коммитов, 57 изменённых файлов (48 production Java), 0 изменений src/main/resources. [Карта архитектуры](WORLDGEN_STRUCTURE_MAP.md).

CI results:
- [47546156824](https://github.com/Deserag/slavic-myths/actions/runs/47546156824) — registry migration S1a clean build/static PASS.
- [47546209518](https://github.com/Deserag/slavic-myths/actions/runs/47546209518) — S1b PASS.
- [47546448997](https://github.com/Deserag/slavic-myths/actions/runs/47546448997) — S2/S4 PASS, 42 type IDs, 31 saved piece IDs and all 40 native sets; exact lazy factory equivalence.
- [47546612095](https://github.com/Deserag/slavic-myths/actions/runs/47546612095) — S3 PASS; 540000 terrain comparisons, 46 family assertions, 200026 climate assertions; 9 source-equivalent planners.
- [47546850319](https://github.com/Deserag/slavic-myths/actions/runs/47546850319) — profile catalog PASS: 14 exact parameter rows, 91 invariants, clean build.
- [47547036536](https://github.com/Deserag/slavic-myths/actions/runs/47547036536) — final code: all static gates PASS, all four pure Java regression steps PASS, clean build Java 21 PASS (all build job steps successful). 465 native worldgen JSON unchanged relative to initial architecture baseline. Eight native catalog consumers reverse-substitution checked against preceding source, all match ignoring only whitespace/import changes.
- Parallel branch comparison: 11 files changed in refactor/weapon-architecture relative to integration at review time; intersection with all 95 worldgen changed paths = 0. No merge performed; recheck intersection before future merge.

Runtime NOT_RUN: no access to user's Windows checkout; AGENTS.md requires separately authorized isolated game launch. On approval use existing build.gradle opt-in runs: runtimeChecks with -PportRuntimeCheck -PnaturalCoverageCheck (coverage), chudChecks with -PchudCheck, villageChecks with -PvillageRuntimeCheck -PgorodishcheCheck, posadChecks with -PposadCheck, desertTests with -PdesertCheck, badlandsTests with -PbadlandsCheck. Verify actual generated task names using gradle tasks before execution; do not run all simultaneously, do not use user worlds. Check seed/structure start/weighted set parity, old saved piece deserialization, manual commands and locate, dedicated server. No FPS/TPS claims.

Next code stage: architecture of dungeons and trials; only generation, plans, piece persistence and room/route layout. Reward/item/rune/armor logic is Codex territory. Before editing, verify branch HEAD and read both checklists + ARCHITECTURE_STANDARD.md. After each slice update journal; avoid changing shared item files or global bootstrap. Non-native procedural construction (WinterPalace/FrozenShip/features), search/caching/placement and resource geology remain separate subsequent points, not marked complete here.
