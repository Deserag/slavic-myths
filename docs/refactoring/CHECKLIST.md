# Архитектурный аудит — рабочий чек-лист и handoff
Ветка: refactor/architecture-audit. База: feature/accessory-audit @ 1d785cf9024e22f06d0a74c60ca8cd58c9a83ccc (2026-12-05). База содержит feature/boss-audit (79 коммитов впереди, 0 позади при проверке). Другие параллельные изменения не гарантированы. Не подтягивать их без согласования.
Целевой стандарт: [ARCHITECTURE_STANDARD.md](ARCHITECTURE_STANDARD.md). Прочитать AGENTS.md.
[x] — выполнен указанный артефакт/проверка; [ ] — не завершено. Публикация кода не означает прохождение тестов.

## P0. Базовая инвентаризация и проверяемость
- [x] Создать отдельную ветку от проверенного snapshot.
- [x] Зафиксировать целевую архитектуру, правила и маршрут для следующего чата.
- [x] Первичная инвентаризация Git tree: 2033 Java-файла, 105 верхнеуровневых групп (включая корневой класс), 391 файл под client, 12 194 146 байт Java. Выборочно изучены storage, combat, runes, boss rules, registry и документы.
- [x] CI baseline a1aee65: clean build Java 21, inventory self-test, JSON report, verifyFermentationOffline PASS (run 47494600669).
- [ ] Локально проверить HEAD и baseline clean build/GameTests, записать реальные команды и результаты; проверить наличие/расположение тестовых source sets в build.gradle (не делать вывод по отсутствию src/test).
- [x] Добавить read-only генератор карты импортов/FQ references, SCC, wildcard imports, кандидатов common->client, длинных строк и event wiring; добавить self-test и branch-specific CI.
- [x] Получить и изучить реальный JSON-отчёт CI: [DEPENDENCY_BASELINE.md](DEPENDENCY_BASELINE.md). 1192 связи групп; SCC 104/105; 28 кандидатов common->client, 1299 файлов с wildcard imports.
- [ ] Уточнить граф без bootstrap/client/compat, проверить связи на уровне классов, reflection/mixin/event wiring/registry, классифицировать кандидатов. Найти дубли, длинные методы, magic values и публичное изменяемое состояние.
- [ ] Снять baseline производительности (MSPT/TPS/FPS/heap) в изолированных сценариях после разрешения запуска.
- [ ] Выбрать форматтер Java 21, закрепить версию и staged CI gate; пилот на небольших пакетах, затем отдельные коммиты форматирования.

## P0. Источник истины и combat
- [ ] Матрица всех источников параметров: ModItems, WeaponCatalog, WeaponDefaults, региональные specs, armor, rune definitions, boss attributes/rules, tooltips, loot, config. Для каждого — ID, значение, единицы, авторитетный источник и потребители.
- [ ] Спроектировать типизированный balance bootstrap/reload lifecycle; выбрать один небольшой boss/weapon pilot, сохранить поведение и старые сохранения; тесты равенства значений.
- [x] Закрытый кодовый срез: дополнительные легендарные навыки (19 действий, 16 оружий), общие action IDs, каталог метаданных и effective tuning, независимые cooldown keys, HUD/tooltip/input adapters, тесты и ресурсный gate. CI ecee0a5 PASS; [отчёт](LEGENDARY_ABILITY_CATALOG.md). Игровая приёмка остаётся отдельной задачей.
- [x] Начальная карта оставшихся ledger families / clocks: [WEAPON_COOLDOWN_LEDGER_MAP.md](WEAPON_COOLDOWN_LEDGER_MAP.md). Проверены ключевые writers/readers; полное покрытие всех игровых навыков ещё открыто.
- [ ] Единый WeaponDefinition / AbilityDefinition: покрыть 4 input, существующие обработчики, cooldown provenance, tooltips/HUD, sound/animation hooks; миграция по семействам.
- [ ] Боссы: общие атрибуты, фазовые контракты, targeting, damage, здоровье и multiplayer scaling; начать с AspidRules как положительного образца, сравнить GreatPoloz.
- [ ] Руны: RuneDefinition, RuneBalance, Runes и региональные реализации; единый источник данных с тестами совместимости и stacking.
- [ ] Броня/украшения: единая схема метаданных, правила эффектов, получение; не ребалансировать.

## P1. Системы и организация
- [x] Storage pilot 1: централизовать предикат меню/контейнерного доступа и лимит стека в Household.Kind; выделить tickFermentation и tickDrying в StorageTile. Исходные Kind IDs, capacity и tag сверены; строки save/load/drop/interact не изменены. Это частичный срез, не полная миграция.
- [ ] Storage: выделить политики вместимости/доступа, сушку/брожение, persistence/overflow, визуальное состояние; сохранить household_storage и NBT.
- [ ] Ships: FirstShipEntity и связанные модули; отделить движение/коллизии/инвентарь/пассажиров/сохранение; не возвращать отклонённые корпуса.
- [ ] Settlements, worldgen, crafting, brewing, classes, znakharstvo, dungeon rewards: границы и единая регистрация без новых циклов.
- [ ] Client: упорядочить модели/рендеры/анимации/HUD/экраны/audio после карты ссылок; не ломать mixins и dedicated server.
- [ ] Registry bootstrap: дробить ModItems/ModEntities/SlavicMyths по ответственным модулям, сохранять порядок и ID.
- [ ] Persistence/network: инвентаризация ключей, schema versions, миграции, round-trip и multiplayer.
- [ ] Документация: короткая актуальная карта, архив исторических записей (не удалять без разрешения); индекс источников требований.
- [ ] Автоматические gates: форматирование, dependency boundaries, balance schema, registry/asset parity, сборка и GameTests.
- [ ] Финальный регрессионный проход и согласование интеграции с владельцем.

## Следующий чат
1. Проверить ветку, HEAD, отсутствие чужих изменений и прочитать этот файл и стандарт.
2. Начать с незакрытого P0; допустим маленький storage pilot параллельно с инвентаризацией только в рамках текущей задачи. Не начинать глобальное перемещение.
3. После каждого среза записать изменённые пути, проверки и их статус, ограничения и точный следующий шаг. Не отмечать весь пункт завершённым после частичного изменения.
4. При конфликте текущего поведения с ТЗ записать отдельно как возможный баг, не исправлять неявно в архитектурном коммите.

## Журнал
- 2026-12-05: базовая выборочная проверка и стандартизация документации. Сборка, GameTests, runtime profiling — NOT_RUN. Никаких утверждений о приросте FPS/TPS. Следующий шаг: воспроизводимая инвентаризация и локальная проверка первого среза storage.

- 2026-12-05 — storage pilot 1: Household.java, StorageTile.java, StorageBlock.java. Проверка при подготовке патча: 10 Kind ID/tag/capacity неизменны; предикат меню эквивалентен для всех Kind; строки save/load/drop/interact/derived/onLoad неизменны. Не менялись registry IDs и NBT. Сборка, GameTests, проверка меню/воронок/сушки/брожения/старого sack overflow и runtime — NOT_RUN (локальный checkout недоступен в текущей сессии). Перед следующим семантическим срезом выполнить локальную сборку и соответствующие тесты; при ошибке исправлять в этой ветке.

- 2026-12-05 — добавлены tools/refactoring/architecture_inventory.py и .github/workflows/architecture-refactor.yml. Инструмент статической эвристической инвентаризации, не компилятор; отдельные reflection/mixin/registry проверки ещё нужны. В build.gradle найден opt-in source set tools/barrel-offline и задача -PbarrelOfflineCheck verifyFermentationOffline; включена после clean build. Workflow запускается только на refactor/architecture-audit, игровые запуски не добавлены. Self-test/полный отчёт/Java build/offline regression до получения результатов CI: NOT_RUN. До подтверждения сборки не начинать новый семантический срез Java.

- 2026-12-05 — storage formatting slice: StorageTile fields, inventory methods, stage, save/load, update packet expanded manually (whitespace only). Whole-file token sequence comparison PASS (3815 tokens; strings/comments preserved by tokenizer). Maximum line 1486 -> 594 characters. This is not a full formatter migration; no semantic change or Java compile claimed. CI for previous commit observed in progress. Next: read workflow results and real architecture report, then plan next semantic slice.

- 2026-12-05 — storage/brewing pilot 2: общий Fermentation.advanceAge для StorageTile и BrewTile; единый лимит возраста BrewRules.MAX_AGE_TICKS; DryingRules для стадий и границ сохранения/codec. Сохранены NBT, registry IDs, порядок dirty marking перед completed и setChanged, границы 2400/8400/12000 и 40/80%. Добавлены exhaustive offline assertions в существующий FermentationOffline. Новая сборка и тесты — NOT_RUN до результата CI. Следующий шаг: проверить новый CI, затем отделять storage persistence/overflow либо начать пилот баланса. Не считать все storage или brewing завершёнными.

- 2026-12-05 — уточнение baseline: без root/client/compat/registry крупнейшая SCC 93 из 101 группы (836 связей); при дополнительном исключении commands — 91 из 100 (754 связи). Также сохранено исходное короткое замыкание StorageTile.stage: для пустого слота возвращать 0 до чтения массивов сушки. CI нового HEAD не подтверждён на момент записи.

- 2026-12-05 — CI 47502231214 (094c9a2): clean Java 21 build, architecture inventory/self-test, extended verifyFermentationOffline PASS. Storage pilot 3: вынесены NBT-кодек сушки и миграция переполнения мешков в package-private StoragePersistence; tile сохраняет lifecycle, inventory, dirty marking, выдачу overflow при onLoad. Сверены NBT keys, сохранены DataVersion, порядок операций и item-specific stack limit через this::getMaxStackSize. Новая сборка и реальные round-trip fixtures с ItemStack/старым мешком — NOT_RUN. Не считать persistence завершённым до проверок.

- 2026-12-05 — boss balance pilot 1: GreatPoloz + PolozRules, HP/base damage/movement/attributes and phase thresholds named in one rules file; cooldown lookup uses private static tables instead of per-call arrays. Added docs/refactoring/BALANCE_POLOZ_PILOT.md and independent Java 21 PolozBalanceOffline test in CI; checks for equality of all migrated values and phase/skill behavior. Production compilation/test result NOT_RUN pending CI; no runtime/performance gain claimed. Next: read latest CI and add storage ItemStack round-trip regression before next storage changes; expand balance matrix and migrate next boss/weapon family.

- 2026-12-05 — CI 47505854199 (59f2488): architecture inventory, Java 21 clean build, PolozBalanceOffline (6067 assertions), FermentationOffline (319729 assertions) PASS. Добавлен отдельный StoragePersistenceOffline для реальных vanilla ItemStack/NBT: legacy stack splitting, component-sensitive stacking, overflow conservation and repeated loads, drying NBT round-trip and invalid array bounds. Задача -PbarrelOfflineCheck verifyStoragePersistenceOffline включена в CI. Новый тест пока NOT_RUN; игровой onLoad/drop и modded registries остаются вне покрытия.

- 2026-12-05 — desert weapon contract pilot: canonical ID index and cached legacy cooldown keys in DesertWeaponSpec; DesertWeaponItem wrappers preserve API; HUD uses pure catalog instead of item executor (22 call sites); MirageBow uses existing base/volley/pierce damage and named legacy cooldowns (160/300). Hala independent protocol and all registry IDs unchanged. Added pure-Java DesertWeaponContractOffline, CI and BALANCE_DESERT_PILOT.md. New build/test NOT_RUN until CI completion. Full weapon architecture, tooltip parity and all action handlers still open.

- 2026-12-05 — CI 47507477821 (2f217ec): architecture inventory, Java 21 clean build, PolozBalanceOffline 6067, DesertWeaponContractOffline 182, FermentationOffline 319729, StoragePersistenceOffline 19 assertions PASS. New slice: combat/cooldowns/IndependentCooldownState read-only protocol; 33 HUD class references changed from server executor to shared state; exact SlavicSkillReady_* keys, alternate separation and aliases preserved. Server keeps authorization, accessory/rune modifiers, clocks and sync; public API delegates retained. Removed transient boolean array in sync and cached known key strings. Added verifyIndependentCooldownStateOffline to CI. New build/test pending. No runtime FPS/TPS or multiplayer claims; next: check CI and separate LegendaryExtraSkills catalog from execution without breaking public Skill enum API.

- 2026-12-05 — completed code slice (verification pending): moved all 19 existing additional legendary skill definitions (16 weapon paths) into pure LegendaryAbilityCatalog. Server public Skill compatibility facade retained; execution body unchanged byte-for-byte. HUD and WeaponTooltips read catalog directly. Updated old asset checker (stale >=20 check vs 19 explicit baseline actions), added asset/localization and offline baseline/legacy API gates. Snapshot exact pre-refactor metadata in tools/refactoring/fixtures/legendary-extra-baseline.tsv. See LEGENDARY_ABILITY_CATALOG.md. Compilation/CI for this HEAD pending; game/multiplayer not run.

- 2026-12-05 — shared input/lookup slice: WeaponActionSpec extracted as single four-action wire/label/shift contract; WeaponInputHandler.Action retains names/IDs/API (delegates). LegendaryAbilityLookup is common ItemStack adapter; client router and common vanilla guards no longer depend on server executor. Network validation still uses actual held stack and existing request throttle, packet ID/codec unchanged. Asset checker updated to assert correct routes, baseline offline test expanded. CI 47509166246 already passed icon/localization and architecture inventory at time of review; full previous build still in progress. This new HEAD requires CI verification.

- 2026-12-05 — completed code slice: centralized effective values for all 19 extra legendary actions in LegendaryAbilityTuning, including native infernal quick-shot damage, with 35 pure offline value group assertions. Server effects/targeting/dispatch/sounds/keys preserved; no change to ordinary/special bow calculations. Added architecture guard preventing HUD/tooltip/router/common guard dependency on server executor and pure definitions on registry/world/client. WeaponActionSpec decoding indexed from declared wire IDs. Pending CI, actual GameTests/dedicated/multiplayer NOT_RUN. Next: verify current CI and document exact result; review native family migration separately, not declare all legendary weapons completed.

- 2026-12-05 — завершён и проверен единый срез дополнительных легендарных навыков. CI [47509631237](https://github.com/Deserag/slavic-myths/actions/runs/47509631237) @ ecee0a54b543cc7ff044cb8d3f0856ce8e6ce077 — SUCCESS. 326877 assertions (6067 Poloz, 182 desert, 35 legendary tuning, 319729 fermentation/drying, 19 storage, 232 independent cooldown, 613 legendary catalog/API); 19 actions/30 individual PNGs/RU+EN localization, clean Java 21 build, architecture inventory and self-test PASS. Verified source equivalence of apply(): 1406/1406 tokens after reversing typed-value extraction; cast (shift predicate expanded), targeting, sync and entire InfernalBow after reversing quick values also match. See docs. All top-level graph metrics unchanged: 1192 edges, 104/105 SCC, 28 common->client candidates; class-level separation not claimed as global graph improvement. Next major slice: migrate Steppe HUD/ledger metadata with overworld clock and direct persistent-data storage intact; then winter families, carefully preserving mode/paired slots and native draw. Dedicated server, game tests, multiplayer, FPS/TPS remain NOT_RUN; only owner-authorized launches.

- 2026-12-05 — Steppe slice 1: all 20 registered SteppeWeapons.Kind definitions (base values/rank/flags), exact tooltips, input masks, 47 HUD slots and 80 persisted cooldown keys moved to shared immutable SteppeWeaponSpec; registry facade retains API. HUD reads catalog (native draw, passive, split-blade modes preserved); steppe_veles_staff remains external. Existing server clock and direct persistent data unchanged. Added pure offline baseline and CI, docs/refactoring/STEPPE_WEAPON_ARCHITECTURE.md. Full compile/test pending. Next: effective combat numbers and task lifecycle review; do not claim game acceptance.

- 2026-12-05 — Steppe slice 2: 97 effective active ability parameter groups in SteppeAbilityTuning (Cost/Wave/Area/Effect, named scalars), offline literal baseline. Reverse substitution of 93 changed fragments reconstructed use() byte-for-byte. No server state, damage provenance, action branches, clocks, delay order or tooltip text changes. Shared helper/passive tuning still separate. CI pending.

- 2026-12-05 — Steppe slice 3: split use() into 14 named private action handlers; unchanged validation/dispatch order. Reconstructed old method from extracted bodies and original conditions, Java token comparison PASS. Scoped max line 1155 -> 367. CI pending.

- 2026-12-05 — Steppe slice 4: delayed action lifecycle isolated in package-private SteppeActionQueue; same WeakHashMap, cap 64, serverLevel clock, world/held identity, death/logout clearing, due-batch order and null-held semantics. Added pure queue lifecycle regression and CI. New build pending; no actual game launch.

- 2026-12-05 — Steppe slice 5: pure SteppeWeaponState owns legacy split/poison/projectile keys and seven poison modes; item tooltip no longer calls server skill executor for mode label. 26 additional native/attribute/passive/projectile value groups in SteppeAbilityTuning, with tests. No changes to boss-specific poison/curse, NBT layout, draw/release, modifier preservation or damage source. CI pending.

- 2026-12-05 — Steppe slice 6: common WeaponProjectile now reads shared SteppeNeedle/poison keys (six legacy state keys total); added architecture/icon/localization gate, scoped formatting checked via exact token sequence. CI pending. No new gameplay or art.
