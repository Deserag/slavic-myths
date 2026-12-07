# Архитектурный аудит — рабочий чек-лист и handoff
Актуальное продолжение предметного и RPG-направления на `main`: [WEAPON_RPG_MAIN_20261207.md](WEAPON_RPG_MAIN_20261207.md). В нём зафиксированы 163 типизированных оружейных ID, 9 неоружейных записей по ролям и проект CLASS-REWORK-01. Исторические показатели ниже сохранены как точки хода работ; сборки и игровые проверки этого нового среза не запускались по поручению владельца.
Ветка: refactor/architecture-audit. База: feature/accessory-audit @ 1d785cf9024e22f06d0a74c60ca8cd58c9a83ccc (2026-12-05). База содержит feature/boss-audit (79 коммитов впереди, 0 позади при проверке). Другие параллельные изменения не гарантированы. Не подтягивать их без согласования.
Целевой стандарт: [ARCHITECTURE_STANDARD.md](ARCHITECTURE_STANDARD.md). Прочитать AGENTS.md.
Актуальный статус после синхронизации: [CURRENT_REMAINING_WORK.md](CURRENT_REMAINING_WORK.md); исторические next-step записи ниже не заменяют его.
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
- [ ] Довести покрытие WeaponDefinition / AbilityDefinition: общий каталог уже существует (172 ID, 72 typed / 100 LEGACY). Сначала классифицировать реальное оружие, боеприпасы и служебные варианты в LEGACY, затем мигрировать оставшиеся семейства с сохранением input/cooldown/HUD/animation контрактов.
- [ ] Боссы: общие атрибуты, фазовые контракты, targeting, damage, здоровье и multiplayer scaling; начать с AspidRules как положительного образца, сравнить GreatPoloz.
- [x] Руны: полный кодовый этап каталогов, установки/состояния/операций, всех семейств эффектов и UI/server границ завершён; [карта и проверки](RUNE_ARCHITECTURE_COMPLETION.md). Чистая сборка и 111,491 native/existing + 453,993 differential checks PASS; CI 47661147489 SUCCESS на 0a2eec45f. Игровая приёмка NOT_RUN.
- [x] Броня/украшения: кодовый архитектурный этап завершён без ребаланса; [отчёт](EQUIPMENT_OWNERSHIP_COMPLETION.md), CI 47649740699 PASS. Игровая приёмка NOT_RUN.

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

- 2026-12-05 — Steppe code block: six commits, 20 weapon definitions, 47 HUD slots, 80 legacy cooldown keys, 123 parameter groups, 14 focused handlers, six shared mode/projectile keys and isolated delayed action queue. Full CI f47518a SUCCESS (47514782994); final 9098d53 run 47515104085 in progress; all pure steppe regressions, resource/architecture gate and inventory already PASS. Final source inventory 2044 files/1192 edges/SCC 104. See [STEPPE_WEAPON_ARCHITECTURE.md](STEPPE_WEAPON_ARCHITECTURE.md). Continue with winter family after final CI verification; in-game acceptance remains open.

- 2026-12-05 — Steppe final code 9098d53 CI 47515104085 SUCCESS. Owner requested localization audit before winter. Initial merged RU/EN missing 12/28; 229/1892 creative IDs lacked name keys. Added 307 RU / 323 EN keys, creative parity verified, captain boss bar/type name unified. Removed one identical duplicate crown key in each locale. New inventory/gate and docs/refactoring/LOCALIZATION_AUDIT.md. CI pending; inspect remaining registry/model/call candidates before closing localization.

- 2026-12-05 — Localization second pass: +160 RU / +160 EN keys, additional entity names and shipbuilding/znakharstvo items, all 30 fallback references, 6 blockstate names. Migrated five additional boss default labels and ship/raft display names to resources. Added strict literal-registry, fallback, blockstate and placeholder gates. Report 15931601624; new CI pending; actual minimap/client not launched.

- 2026-12-05 — Localization third pass: 9 command message keys each locale; retain machine-readable diagnostic field labels. Source/data model classification and empty-key usage report, literal GUI/translation gate. Second report 15930919364 confirmed no missing literal registration names, blockstates, creative names, fallback keys, placeholders or language parity gaps. CI pending.

- 2026-12-05 — Integrated accessory/trial and folk instrument branches after localization: PR 560, explicit two-parent merge 918d266 (newer four audio blobs + item/pose/docs), PR 561 at 1b362b85aefa294c4aaac78c8f319f87269d72c4. Both verified source snapshots 48db80a and a722978 are ancestors; no main/release changes. Localization third pass report 15931324034 confirmed parity 8367 each, 1892 creative IDs, 980 literal registrations, 622 blockstates, zero missing direct/fallback keys or placeholder differences. 320 model-only candidates; 112 explicitly referenced render variants, only two exact Java references (both render/HUD-only), zero datapack item references. One unused empty legacy key remains. Merged language gate passed at 480c646; final integration CI pending.
- 2026-12-05 — Winter slice 1: shared pure 14-item input/key/HUD contract, 35 baseline slot rows, exact legacy key and mode/state checks; server input/key methods and HUD use contract. Four game-language tooltip keys replace JVM locale selection. No gameplay values or clock semantics changed; CI pending. Next: winter numerical tuning/handler separation and runtime acceptance.

- 2026-12-05 — verified integration baseline 1b362b85 CI 47518274595 SUCCESS, locale parity 8381/8381, 1898 creative IDs and no registry/call/placeholder gaps. Winter slice 1 fd5ec6b: pure contract, localization and Java 21 production build PASS; remaining offline tests still running at review. Winter slice 2: immutable cache of 52 known deadline strings, precomputed input masks, independent WinterCooldownMirror with 10,000 mixed real CompoundTag differential cases (40,106 assertions expected), legacy prefix/zero/unknown/stale/malformed keys preserved. No server clock, filter, event order or separate Kalin mirror changes. CI pending. Next: winter numerical tuning; in-game acceptance remains open.

- 2026-12-07 — структурная консолидация оружия в `content/weapons`: определения, state, tuning, исполнение и предметы шести региональных семейств (badlands, desert, marine, nether, steppe, winter) собраны по региональным подпакетам; общие `WeaponCatalog`, `WeaponDefaults`, `RareWeapons` перенесены рядом с общими каталогами. Старые FQCN и исходные пути обновлены в Java-коде, инструментах и архитектурном CI; карта расположения — `src/main/java/org/slavicmyths/content/weapons/README.md`. `gradlew compileJava --no-daemon` PASS; `git diff --check` PASS. GameTests, клиент/сервер, сохранения и мультиплеер — NOT_RUN по поручению владельца отложить тесты и игровые запуски. Код оружия отдельных боссов остаётся у соответствующих доменов; дальше проверять границы и уменьшать прямые связи, не менять ID/поведение.

- 2026-12-07 — продолжение границ оружия: степной исполнитель больше не читает массив меток DivCurse напрямую, а использует `ownedActiveMarks` с проверкой владельца внутри подсистемы проклятия; внутренние методы `active`/`owned` снова package-private. HUD-слоты шести региональных семейств вынесены в `content/weapons/<region>/*WeaponHud`; общий `WeaponHudCatalog` собирает их по значениям региональных spec, устраняя повторные литералы ID пустыни, моря и Нижнего мира в центральной таблице. Числа, ключи cooldown, порядок региональных записей и слотов, условия режимов перенесены без изменения. `gradlew compileJava --no-daemon` PASS; `git diff --check` PASS. Игровые тесты и запуск — NOT_RUN по поручению владельца.

- 2026-12-07 — каталог определений: удалены 25 ID, которые одновременно находились в `LEGACY_IDS` и типизированных региональных `*WeaponSpec`. Итоговое множество объявленных ID статически сопоставлено до/после — одинаковое; сортировка `TreeMap` и последующее добавление региональных определений сохранены. `compileJava` PASS. Это уменьшает число мест, где надо вручную поддерживать один и тот же ID.

- 2026-12-07 — каталог определений после дополнительной дедупликации: 162 ID вкладки оружия берутся из `CreativeCatalog`, типизированные региональные ID — из `*WeaponSpec`, ручной список содержит лишь 9 вне-вкладочных исключений. Три отдельно перечисленных staff ID уже присутствовали в CreativeCatalog и удалены как дубли. Статическая сверка объединённого набора до/после — те же 172 ID; `compileJava` PASS. Игровые проверки не запускались.

- 2026-12-07 — граница пустынных миньонов: `DesertWeaponSkills` больше не создаёт и не перебирает `AntMinionEntity`/`AntContent` напрямую. Отбор своих муравьёв, замена при вызове и команда вынесены в `desert/DesertAntSummons`; дальность и число остаются параметрами оружия. Сохранены порядок удаления, проверки коллизии, bind/command/addFreshEntity и возврат `spawned > 0`. Frozen inverse-check обновлён отдельным fixture; статическое восстановление исходного `DesertWeaponSkills` из нового кода дало точное совпадение с HEAD до переноса. `compileJava` PASS; GameTests/игра NOT_RUN.

- 2026-12-07 — после объединения предметной и entity-веток (`04cd7626a`) продолжен только предметный срез: семь базовых цепов и два полевых лука описаны в `content/weapons/base`, подключены к каталогу и прежним местам регистрации. Оценка по исходникам: 102 типизированных / 70 fallback из 172 ID. Нативные ID, конструктор железного цепа, значения луков и порядок регистрации сохранены; [подробности](LEGACY_WEAPON_CONTINUATION.md). `compileJava` PASS; GameTests/игра NOT_RUN по поручению владельца.
- 2026-12-06 — owner-authorized ship fixes port from d86bbaa44 onto weapon architecture baseline af7030f96. Three-way application retains the target ship type localization and all unrelated RU/EN values. 17 ship classes, 60 pattern resources, server-authoritative editor/payment and post-flight/deck/render fixes plus regression probes. Production build PASS; 57/57 ship GameTests PASS; language audit PASS (8725 each). Clean Java 21 build and client probe/safety compilation PASS; development-only code excluded from production JAR. Client visual and real two-client acceptance NOT_RUN. See [port record](../verification/ships/ARCHITECTURE_PORT_20261206.md). The previously pending equipment/refactoring work is unchanged.

- 2026-12-06 — owner equipment slice: 105 armor/accessory/rune and armor-client classes relocated by ownership, consumers/mixin configuration/source-reading tools updated; original class bodies and 13054 resources verified. See [current architecture and remaining work](EQUIPMENT_ARCHITECTURE_20261206.md). Boss work stays separate. Java compile and clean build PASS; four offline suites PASS (96128 checks). Marine/armor287/accessories278 test source-set compilation PASS (no server launch). No Minecraft launch. Shared metadata/bootstrap consolidation remains open.

- 2026-12-06 — owner redistributed next stages: root [ownership index](../../ARCHITECTURE_WORK_SPLIT.md), Codex equipment definitions/effects/item bootstrap, ChatGPT entity contracts/AI/entity bootstrap. Codex started immutable seven-item base accessory catalog with preserved facade/order/slots and independent Java 21 contract PASS. Detailed continuation: [equipment definitions checklist](EQUIPMENT_DEFINITIONS_CHECKLIST.md). Java 21 build, original-body/resource gate PASS; no Minecraft launch.

- 2026-12-06 — Codex regional armor definition slice: static equipment metadata map; pure immutable definitions for 5 RegionalArmor sets/20 pieces, existing SetKind and registration facade retained. Independent 106-value/immutability checks and exact source-reconstruction/resource gate PASS. Java 21 build, armor287 compilation, armor offline 173 checks and recipe/progression gate PASS. Next family: marine armor metadata; bosses/entities untouched. See EQUIPMENT_DEFINITIONS_CHECKLIST.md.

- 2026-12-06 — Codex marine definitions: four marine armor pieces and six accessory identities/Curios slots extracted into pure definitions; original registration facades/suppliers/effects/state unchanged. 22 armor checks, independent accessory contract, original source/resource gate and existing static asset gate PASS. Final Java 21 build/marine test compilation PASS (1m45s), no game launch. Next assigned work: winter/nether/Sisters armor metadata, then remaining equipment definitions.

- 2026-12-06 — Codex completed the latest armor/jewelry/accessory code architecture
  assignment: 125 accessory definitions, remaining armor/material catalogs, jewelry,
  industry and Sisters definitions; 22 effect/state separation steps, 12 bootstrap
  boundaries, 36 core item registrations and 26 additional relocations. Public adapters,
  initialization order, state/network contracts and resources retained. Java 21 clean
  and final build PASS; four existing offline suites 96,128 checks + Two Winters
  4,853 checks PASS; five fixture source-set compilations, independent metadata,
  source/resource, progression and static asset gates PASS. No Minecraft/GameTest
  server launched. [Completion report](EQUIPMENT_OWNERSHIP_COMPLETION.md) and root
  ownership index supersede earlier equipment next-step notes. Entity/boss branch
  remains separate; in-game acceptance/performance are NOT_RUN.

- Equipment closure publication: code `9f25c9459` pushed without force; GitHub Actions
  [47649740699](https://github.com/Deserag/slavic-myths/actions/runs/47649740699) SUCCESS
  on that exact code. Production JAR relocation/fixture exclusion check PASS.
  Automatically triggered ship workflow 47649740812 cancelled; headless server step
  SKIPPED, preserving the no-game-launch scope. No other branch integrated.

- 2026-12-06 — owner continuation after armor/accessory closure: Codex started the
  existing open P0 rune architecture item. Added reproducible lexical ownership map
  (40 original sources, 42 after this slice), pure MarineRuneDefinition and a package
  private MarineRuneEffects executor behind unchanged public/subscriber facade.
  17 execution/state members moved with token-preservation proof; actual item eligibility,
  persisted keys, clocks, vision provenance and chain ordering retained. Central
  RuneDefinition marine IDs/categories read the same pure bootstrap catalog.
  Independent 35 baseline checks, source/resource gates PASS. Clean Java 21 build
  6m43s, four existing offline suites 96,128 checks and three fixture source-set
  compilations PASS. Final build/CI publication recorded in the
  [active rune checklist](RUNE_ARCHITECTURE_CHECKLIST.md). Whole rune stage remains
  OPEN; next small slice is mining bootstrap metadata. No game launch.

- Marine rune slice publication: `d85052f3a`, CI
  [47651808903](https://github.com/Deserag/slavic-myths/actions/runs/47651808903)
  SUCCESS; production JAR class/fixture exclusion check PASS. Marine slice closed,
  overall P0 runes remains OPEN; continue mining metadata per the active checklist.

- 2026-12-06 — owner required completion of ALL rune architecture, not another partial
  family. Full implementation: canonical 105 compile-time/typed IDs; immutable family,
  legacy/mining/trial/Nether/foundation metadata; pure admission, native socket state,
  inventory transaction and presentation boundaries. Regional and external rune procs
  (dragon, Poloz, winter, cinder, shadow, ominous and trophy reward runes) moved behind
  original callbacks. UI no longer references rune server executors. 31 verified source
  boundaries / 271 member-adapter records; six fixture compilations; clean Java 21
  build 5m35s, 111,491 existing/native assertions and 453,993 independent differential
  assertions PASS. JAR 80 rune source owners present, offline fixtures excluded;
  historical 105-body/13,054-resource, asset/progression and equipment gates PASS.
  [Full record](RUNE_ARCHITECTURE_COMPLETION.md). No game launch, rebalance, codec/ID
  migration or other-branch integration. Publication/CI remains the final step.

- Full rune assignment closed after verification: code `0a2eec45f`, GitHub Actions
  [47661147489](https://github.com/Deserag/slavic-myths/actions/runs/47661147489)
  SUCCESS. All allocated rune code families and core boundaries completed; no further
  mining/regional code slice pending. Current owner index and full completion record
  supersede historical pilot next-step notes. Game acceptance remains NOT_RUN.

- 2026-12-06 — owner requested Git synchronization and remaining-work report. Fetch/pull
  current upstream: already up to date at 9e568d09b; no incoming code or local edits.
  Entity branch fetched at 0130a4727 with exact-head CI SUCCESS, not merged. Fresh
  inventory/source-boundary checks PASS; compiled catalog query confirms 172 IDs /
  72 typed / 100 LEGACY (not 100 broken weapons). Current remaining work recorded in
  CURRENT_REMAINING_WORK.md and the ownership index. Documentation-only update;
  no new Java build, game launch, branch integration or performance claim.


- 2026-12-06 — remaining native weapon continuation: 100-ID reference inventory and
  spear/throwing dependency map recorded in [LEGACY_WEAPON_CONTINUATION.md](LEGACY_WEAPON_CONTINUATION.md).
  ThrowingWeaponRules isolates six existing calculations; unchanged item lifecycle
  verified by frozen source reconstruction. 173,405 independent numerical checks PASS;
  Java 21 incremental build, catalog 3,076, abilities 613, HUD 307,200 checks and weapon
  fixture compilation PASS. Game not started. Typed coverage remains 72/172; next step
  is base-family immutable definitions and native registry/tier/attribute parity.


- 2026-12-06 — base spear/throwing definitions implemented: +21 typed entries,
  coverage 93/172, 79 fallbacks remain. Owner additionally authorized icon correction
  and ordinary LMB at most 50 ticks, explicitly excluding Shift-LMB. Four 100-tick
  primary attacks now 50 ticks; ten generic HUD slots corrected, two missing primary
  slots added. Eight new sprites; existing art preserved. All 172 model roots and 184
  skill icons verified in JAR, Java 21 build and offline checks PASS; game NOT_RUN.
  Full evidence, limitations and next family: [WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md](WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md).


- 2026-12-06 — weapon continuation accepted by automated checks: exact code HEAD
  4e8ada036, [CI 47685586004 SUCCESS](https://github.com/Deserag/slavic-myths/actions/runs/47685586004).
  Clean Java 21 build, six fixture compilations, complete weapon/JAR audit and
  armor/accessory/rune gates PASS. Initial Python package-import issue fixed and
  verified in both invocation modes. No game launch. Architectural remainder is
  79 fallback definitions; next family remains base flails and field bows.
