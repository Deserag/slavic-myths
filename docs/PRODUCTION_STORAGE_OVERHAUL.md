# Production and storage overhaul

Source: owner attachment `Вставленный текст(20261212-092205).txt`, 2026-12-12.
Checkout: `main`, starting HEAD `d844a9cedd27832d46a7159af1820252fb4eaa16`.

## Acceptance checklist

- [ ] Stabilize production Java 21, resources, recipes and registration.
- [x] Implement five improved chest tiers and in-place tier upgrades (code; runtime acceptance pending).
- [x] Implement sorting, search, pinned slots, filters and bulk transfers (code; runtime acceptance pending).
- [ ] Implement storage modules with safe internal quantities and downgrade checks.
- [ ] Implement Yav network controller.
- [ ] Implement Peklo network controller.
- [ ] Implement Prav network controller and manual network crafting.
- [ ] Complete original models, textures, scalable interfaces and comparison images.
- [ ] Verify persistence, automation, concurrency, protection and unloaded chunks.
- [ ] Measure 16/64/128/256/512-container networks.
- [ ] Build, integrate and publish completed storage changes to main.
- [ ] Audit existing household storage.
- [ ] Audit industry and crafting chains.
- [ ] Catalog survival acquisition and audit recipes.
- [ ] Audit brewing, agriculture and folk medicine.
- [ ] Complete final regression checks.

## Current stabilization slice

Household storage did not override analog output methods and did not notify
comparators on inventory changes. Added vanilla container fullness calculation
and notifications at each existing multiblock part. Registry IDs, inventory
sizes, NBT keys and recipes are unchanged. This fix is pending compilation and
runtime verification; it is not acceptance of the storage overhaul.

## Improved chests: implemented code

`systems/storage` owns the new subsystem; existing household IDs and NBT remain
unchanged. Five new blocks have 54/81/108/135/162 slots, corresponding item models,
textures, loot tables, recipes, upgrade items, RU/EN names and furniture catalog
entries. No equipment, boss, entity, worldgen or ship implementation was changed.

The 232x226 menu presents 27 slots per page and the full player inventory. The
server owns all item operations, checks distance and container identity, validates
page clicks and honors the inherited lock. Search supports name, ID, @namespace
and #tag; it jumps to the first matching page and dims nonmatches. Sorting has
name/count/category/rarity modes; categories distinguish blocks, food, armor,
weapons, tools, potions and other items.
Shift-click, deposit-all, matching-only deposit and refill honor native stack
limits and Data Components. Hotbar inclusion is optional. Middle-click pins a
slot. Ghost filters hold up to nine exact component-aware samples, with whitelist
or blacklist; F adds/removes the cursor sample, and an empty cursor clears them.
Filter count/mode and pinned slots synchronize through menu data.

Autosort is deferred until the menu is closed, preventing automatic rearrangement
under another player's cursor. Native Container and NeoForge item-handler access
provide hopper and automation support. Comparator output follows fullness.
Custom name, lock, contents, pins, filter and sorting settings persist in NBT.
Breaking a chest drops native stacks and copies its custom name to the block item.

Upgrade items handle ordinary right-click before the container's open action.
Only the immediately previous tier (or a single vanilla chest / household chest
for iron) is eligible. Locked, unopened loot-table and open vanilla/improved
chests are rejected. The old inventory is snapshotted before replacement, so its
contents do not drop during upgrade. A failed replacement restores the saved data.

Original cuboid models have separate body/lid geometry. A client-only renderer
animates the lid from synchronized viewer counts; opening/closing sounds run on
the server. The comparison image at `docs/media/storage/chest_tiers.png` is an
offline projection of authored geometry, not an in-game screenshot or visual
acceptance. Capacity runes, other modules and network controllers are NOT
implemented by this slice.

## Actual checks and environment blockers

- PASS: `python tools/verify_advancements4.py` (resource, graph, legacy save,
  recipe and icon contracts; no game launch).
- PASS: `git diff --check`.
- INTERRUPTED: `python tools/verify_current_resources.py`; the only local JAR
  is dated 2026-12-09 and no current build can be produced. No integrity PASS
  is claimed for the current HEAD or the edited sources.
- BLOCKED: `git fetch origin`: cannot write `.git/FETCH_HEAD` (permission denied).
  The locally available `origin/refactor/architecture-audit` work split was read;
  freshness of origin/main has not been verified.
- BLOCKED: Gradle wrapper download: network socket permission denied.
- BLOCKED: installed Gradle 9.2.1, Java 21.0.12, `build --offline --no-daemon`:
  pinned `net.neoforged.moddev:2.0.148` is unavailable in the local plugin cache.
- PASS: full Java 21 compilation of all project sources with prepared local
  NeoForge 21.1.255 development artifacts and pinned compile dependencies, via
  `tools/check_storage_overhaul_offline.ps1` (2,877 production source files).
  This is not a Gradle build or JAR.
- PASS: 286,918 component-aware offline assertions for every tier and sort
  mode, transfer/filter limits, pinned slots, overfull legacy inventory handling
  and compaction into containers with reduced stack limits.
- PASS: `python tools/verify_storage_overhaul.py`: authored blockstates, models,
  body/lid splits, textures, material references, 10 recipes, loot, RU/EN names,
  creative catalog and mining tag.
- NOT_RUN: GameTests, isolated server, client, multiplayer, GUI and performance
  verification of the changes; upgrade/persistence/animation runtime acceptance.
- NOT_DONE: commits and publication; current permissions prohibit Git metadata
  writes, and the owner requires a passing build before publication.

## Continuation

Next code stage: storage modules, including safe internal enlarged quantities and
lossless downgrade checks, then Yav/Peklo/Prav network controllers. Do not treat
module slot metadata on tiers as an implemented module installation system.

For acceptance/publication restore Git metadata write access and access to the
pinned Gradle plugin. Fetch origin and review exact current main without
overwriting parallel work. Run the normal Gradle build and storage verification:
`gradlew -PstorageOverhaulOfflineCheck verifyStorageOperationsOffline verifyStorageOverhaulResources`.
Then verify upgrades, locks, persistence, hopper/comparator behavior and animated
rendering in an isolated runtime. No finished-system publication has occurred.

## Сеть сундуков

Сундук-распорядитель открывает вкладку «Склад» с содержимым доступных сундуков в радиусе 48 блоков. Поле поиска фильтрует список по названию. Наведение показывает полное количество, колесо прокручивает страницы, кнопка «Обновить» пересчитывает остатки. Левый клик переносит в инвентарь стопку, правый — половину. Заполненное поле количества задаёт точный объём выдачи. Вкладка «Вход» принимает предметы на сортировку после закрытия окна. Рецепт включает железный окованный сундук, знак Курганного воеводы, компаратор и две красные пыли.

Кнопка «Сеть» доступна в окне железного окованного, пекельного и небесного сундуков. Радиусы составляют соответственно 48, 75 и 100 блоков, включая разницу по высоте. Режим выключен по умолчанию и сохраняется для каждого сундука.

После закрытия окна сундук распределяет предметы небольшими партиями. Сначала он пополняет сундуки, где есть такие же предметы с теми же компонентами. Для неизвестных предметов предпочитает свободный пустой сундук, затем любой подходящий свободный слот. При нехватке места остаток остаётся на входе. Поддерживаются обычные и улучшенные сундуки, включая двойные обычные. Закреплённые слоты, закрытые на ключ сундуки, нетронутая добыча и другие активные входы сети исключаются. Поиск ограничен загруженными чанками текущего измерения.
