# Этап 3 — архитектура подземелий и испытаний

Рабочая ветка refactor/worldgen-architecture, baseline 174c21b1479cd77dd0b055eb90c58b9eaba863ea. Общая ветка refactor/architecture-audit. Перед продолжением прочитать AGENTS.md, ARCHITECTURE_STANDARD.md, WORLDGEN_CHECKLIST.md и этот журнал. Codex: оружие, броня, аксессуары, руны, предметы, HUD, creative, loot/rewards. Не трогать TrialCaskets, TrialGearLoot, TrialKeys, TrialRegionalLoot, TrialRewardRules, TrialRunes, ClassTrialService, item registries. В DungeonRecords менять только данные плана/геометрию, не награды или spawning.

## Объём
Четыре native испытания desert/badlands/winter/savanna используют общий DungeonPlan (v1/v2/v3), DungeonStructure, DungeonPiece, DungeonBuild и DungeonRecords; старые курганы имеют отдельный KurganPlan/KurganDungeonPiece, не объединять независимые форматы. Механики боссов и прочие классовые испытания вне этой генерационной задачи.

## Чек-лист
- [x] Инвентаризация планов, регионов, native registrars, генерации, строительства, сохранения и существующих smoke/loader tests; baseline указан.
- [x] D1: единый каталог DungeonRegion для существующих региональных roster policies (общая геометрия, прежний RNG, публичные списки DungeonPlan сохранены); общая точка чтения/записи NBT plan payload для DungeonPiece/DungeonRecords; terrain access shared StructureTerrain, без изменения выборки.
- [ ] D2: выделить общий порядок слоёв строительства и геометрию входа, разделить палитры и строительный исполнитель; проверить natural/manual paths, не менять материал/блок/порядок.
- [ ] D3: вынести повторяющуюся выборку рельефа и footprint policy в детерминированный helper; сохранение коротких отказов и порядка retry.
- [ ] D4: baseline offline parity всех четырёх регионов, 3 версий плана, 3–5 этажей, seed/rooms/edges/rosters/encounters, layers, terrain sample order; existing DungeonPlanSmoke; static NBT key/default/factory and native JSON parity.
- [ ] D5: clean Java 21 build, CI, сравнить пересечения Codex; записать карту архитектуры и оставшиеся runtime tests.
- [ ] D6-runtime: игровой запуск только с отдельным разрешением по AGENTS.md, изолированный GameTest сервер; native/manual generation, старые NBT fixtures, save/reload and boss gate parity. NOT_RUN.

## Журнал
D1 реализован; сохранены plan versions, IDs, Seed/Floors/TrialRegion/PlanVersion/BadlandsRoster, независимый BadlandsPalette и исходная геометрия. Изменения в DungeonRecords — только вызовы persistence helper (никакой логики предметов/наград). CI и regression NOT_RUN. Следующий D2.

D2: DungeonPalettes owns the exact material definitions; DungeonLayers owns shared construction order (shell, interior, fixture, shaft, pool liner/water, stair, entrance well). DungeonBuild retains rendering/queue/stateAt implementation, existing method signatures, block states and update flags. Desert legacy/v3 roster lists moved to DungeonRegion without changing RNG order; regional gate aliases preserved. No caching change. CI pending. Next D3 deterministic terrain helper + D4 executable parity gates.

D3/D4 implemented: DungeonTerrainPolicy owns the exact old dry-well short circuit, floor-zero roof sampling and 13 Badlands retry offsets, with raw/cached height adapter unchanged. Added static parity of palette/layer/builder source and NBT field/default contract, unchanged reward/guardian/commands files; CI compiles original DungeonPlan and original extracted layer algorithm at baseline, then separately compiles new source and compares SHA-256 of 4752 layouts (4 regions × 3 versions × 3 floor counts × 132 seeds), encounters, geometry, anchor and three well-layer plans each. Offline terrain trace and existing 3000-layout smoke test included. Code complete for planned four native trials, CI NOT_RUN at commit time. No gameplay or resource changes.

D4 follow-up: actual Minecraft CompoundTag regression for 180 plan fixtures (4 regions × 3 versions × 3 floor counts × 5 seeds), old vs new write/read, missing TrialRegion/PlanVersion/BadlandsRoster, contradictory legacy flag, and unrelated piece/site fields. CI init script attaches JavaExec to existing dungeonPlanCheck classes, avoids shared build.gradle edits, launches no game. KurganPlanNbt already owns literal persisted accepted geometry for both KurganInstance and KurganDungeonPiece, unlike seed-derived trial plans: retain this independent contract (no edits to kurgan loot or entity logic). CI pending.

D1 final review: desert final gate choices and all four desert/badlands final-ID validation checks now use the same DungeonRegion roster; removed the remaining duplicate final boss ID literals in DungeonPlan. No extra random draw. Exact reverse substitution on DungeonPiece and DungeonRecords proved all other source unchanged. Final CI will re-run full parity.
