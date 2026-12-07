# Актуальное решение владельца — 2026-12-07, работа в main

Обе ветки REPO-CLEANUP-01 объединены в main: PR #562 и #563, общий HEAD bc738434. Новые ветки не создавать. Оба исполнителя используют свежий origin/main, публикуют только свои файлы, без force-push и перезаписи чужой работы. Этот раздел заменяет прежние правила о независимых ветках.

- Codex: оставшиеся определения оружия (последняя документированная оценка 102/172), RPG/классы; после оружия — архитектура навыков и предложения CLASS-REWORK-01 без самовольной смены баланса. Прочие ранее назначенные предметные системы остаются его зоной. Не повторять закрытые этапы брони/аксессуаров/рун.
- ChatGPT: морские боссы (захват, удержание, движение), затем незакрытые сущности/AI, мир и поселения. Не менять предметные параметры и RPG.
- Временно отложены разработка/реорганизация тестов, ручные запуски сборок и проверок, Minecraft/GameTests. Существующие тесты и автоматический CI сохраняются; незакрытые source/resource gates и совместная приёмка явно отложены, не считать PASS.
- Общие файлы изменять только согласованными узкими срезами. ID, сохранения, сеть, поведение и баланс сохранять. Результаты фиксировать в тематических чек-листах.

---

# Распределение архитектурных задач — актуальный план 2026-12-07

**Этот раздел имеет приоритет над историческими записями ниже.** Единый актуальный источник зон ответственности — `ARCHITECTURE_WORK_SPLIT.md` в `origin/refactor/architecture-audit`. Перед продолжением оба исполнителя выполняют `git fetch origin` и читают `git show origin/refactor/architecture-audit:ARCHITECTURE_WORK_SPLIT.md` (либо читают этот файл через GitHub), даже если текущая рабочая ветка содержит старую версию.

Общая база интеграции: `refactor/architecture-audit` @ `04cd7626a591c612fa130e345bfbe8f1043993fe`, включает `refactor/weapon-architecture` @ `2595ddc10` и `refactor/worldgen-architecture` @ `ed393f7e4`. Сохранять независимые рабочие ветки. Синхронизация с общей базой после устранения ошибок интеграции и согласования с владельцем; никаких автоматических merge/rebase/reset/force-push, переключения веток или изменений main/default/release.

## Зоны ответственности

| Система | Владелец | Очередь / граница |
|---|---|---|
| Боссы, атаки, фазы, AI, призыв, встречи, механики наград на стороне сущности | ChatGPT | P0: закончить зимних, затем все остальные семьи; баланс боссов сохранять |
| Обычные мобы, духи, NPC, общий AI, спавн | ChatGPT | P1: после боссов |
| Worldgen, биомы, структуры, подземелья, геология, растительность | ChatGPT | Кодовый этап ранее закрыт; адресные проверки и дальнейшая ответственность, не повторять рефакторинг |
| ModEntities, entity-side bootstrap, entity persistence/network | ChatGPT | По мере миграции, сохранить native ID, ключи, порядок и клиентские контракты |
| Поселения, поведение жителей, встречи, структура мира | ChatGPT | После сущностей; торговые предметы и экономика — согласовать с Codex |
| Корабли, транспорт, движение, коллизии, пассажиры, состояние | ChatGPT | Отдельный этап; соблюдать действующие ограничения по моделям/движению кораблей |
| Модели, рендереры, анимации, звуки сущностей/транспорта | ChatGPT | Только принадлежащие сущностям; без самовольной смены ресурсов |
| WeaponDefinition/AbilityDefinition, оружие, input, cooldown, tooltip/HUD | Codex | P0: региональная реорганизация завершена; измерить и закрыть реальное оставшееся покрытие LEGACY, не повторять перенос |
| Броня, аксессуары, украшения, руны | Codex | Кодовые этапы завершены; только интеграционные исправления и будущая приёмка, не повторять аудит |
| ModItems, ModGear, Creative tabs, item-side bootstrap, equipment persistence/network | Codex | Проверить все категории, сохранить совместимые фасады и порядок регистрации |
| Хранилища/контейнеры, производство, промышленность, ремесло, рецепты, пивоварение/брожение | Codex | P1: после оружия; сохранения, UI и автоматизация этих систем также Codex |
| Знахарство | Codex | Предметы, рецепты, эффекты, производственные операции; entity AI и summons — ChatGPT |
| Классы персонажей и RPG | Codex | Отдельная задача переработки и балансировки CLASS-REWORK-01 ниже; не включать в обычное сохранение баланса архитектуры |
| Клиентские интерфейсы, общие регистраторы, сохранения и сеть | По принадлежности подсистемы | Не проводить параллельную глобальную миграцию одного файла/контракта |
| Циклы зависимостей, форматирование, общая документация и финальные gates | Совместный последовательный этап | Один ответственный за каждый общий файл; начать после основных модулей |
| Игровая приёмка и FPS/TPS/MSPT/RAM | Совместный последовательный этап | Только после отдельного разрешения владельца; не утверждать прирост без замеров |

## P0: оружие и интеграция — актуальные статусы

- [x] Региональная реорганизация оружия Codex: шесть семейств `content/weapons/{badlands,desert,marine,nether,steppe,winter}`, HUD рядом с определениями, единый WeaponDefinitionCatalog без повторных списков creative/региональных ID, карта расположения weapon README. Локальный срез `a7f867b50` включён в опубликованную интеграцию `04cd762`; это подтверждено [отчётом](docs/refactoring/ARCHITECTURE_INTEGRATION_20261207.md) и фактическими [README](src/main/java/org/slavicmyths/content/weapons/README.md), [каталогом](src/main/java/org/slavicmyths/content/weapons/WeaponDefinitionCatalog.java). По отчёту Codex узкие вызовы заменили прямой доступ к проклятиям и пустынным миньонам; не повторять этот перенос. compileJava и diff check PASS по отчёту, не игровая приёмка.
- [ ] Codex: повторно измерить типизацию оружия на общей базе. 172 логических ID; 93 typed / 79 LEGACY — последний проверенный показатель до объединения, не новый замер. Разделить реальные оружия, боеприпасы, щиты, парные и служебные варианты. Завершить только незакрытое покрытие; проверить input/cooldown/HUD/creative.
- [ ] Codex: разобраться с exact desert weapon execution regression (`tools/refactoring/desert_execution_check.py`, CI [47776070432](https://github.com/Deserag/slavic-myths/actions/runs/47776070432)); доказать совместимость, не ослаблять проверку ради PASS.
- [x] ChatGPT: проверен контракт рендера первого корабля (`FirstShipRenderer.java`, ожидаемый `items.renderStatic(`, CI [47776070366](https://github.com/Deserag/slavic-myths/actions/runs/47776070366)); Установлено: устаревший тест после f19fec3 (native bed/chest block-entity rendering); production renderer сохранён. Усиленный статический аудит [CI 47786769100](https://github.com/Deserag/slavic-myths/actions/runs/47786769100) SUCCESS на 38ef1dd. Игровая приёмка NOT_RUN.
- [ ] После исправления обоих блокеров согласовать интеграцию и выполнить полную сборку Java 21, исходные/ресурсные и offline регрессии на точном общем HEAD. До этого не считать объединённую базу принятой.

## CLASS-REWORK-01 — повторная переработка классов персонажей (отдельный этап)

**Решение владельца от 2026-12-07:** текущие классы слишком слабы на фоне боссов; требуется повторная переработка классов. Это изменение игрового дизайна и баланса, а не только перестановка исходников. В рамках распределения RPG владельцем задачи назначается Codex; ChatGPT предоставляет существующие boss/encounter контракты и не меняет классы параллельно. Проектирование — после ближайших оружейных и интеграционных задач; реализация отдельным согласованным срезом. Численные характеристики и дизайн навыков пока не утверждены.

- [ ] Инвентаризировать все существующие классы, их уровни, роли, пассивные/активные навыки, масштабирование, стоимость, cooldown, ограничения, сохранения, HUD и ввод; найти дубли и несовместимости с предметными способностями.
- [ ] Составить матрицу классов против фактических семейств и этапов прогрессии боссов: урон/DPS, выживаемость, мобильность, контроль, поддержка, окно применения навыков, ресурсы и время восстановления. Разделять raw/effective HP боссов, броню, фазы, иммунитеты и мультиплеер.
- [ ] Предложить индивидуальную переработку слабых классов, а не одинаковое увеличение всех чисел: сохранить различимые роли, полезность на боссах и обычных противниках, нормальную прогрессию, solo/party сценарии. Согласовать с владельцем целевые значения и перечень изменяемых навыков до реализации.
- [ ] После согласования — единые типизированные определения/правила классов, разделение исполнения, состояния, UI и сети; проверка старых персонажей и совместимости существующих идентификаторов/клавиш. Не смешивать с навыками оружия и аксессуаров.
- [ ] Отдельная ветка или последовательный коммит-срез по согласованию владельца, сравнительные offline тесты и clean build; затем игровая приёмка только с разрешения владельца.

Ограничение: задача не разрешает автоматически ослаблять боссов, повторно балансировать оружие/броню/руны или менять их параметры для компенсации слабых классов. Сохранить текущие игровые механики классов до утверждения нового дизайна.

## Правила взаимодействия

Общие файлы (`SlavicMyths.java`, `build.gradle`, CI, общие боевые контракты, mixed Content) — только узкие изменения в пределах своей зоны; согласовывать владельца каждого пересечения до правок. При конфликте работ не принимать целый файл одной стороны: сохранить обе реализации и проверить исходные контракты. Фиксировать commit SHA, CI и незакрытые задачи в тематических чек-листах. Никаких игровых запусков. Не вводить универсальный reload/balance engine без отдельного согласованного проекта.

## Точка продолжения

ChatGPT: семейство Мора закрыто на уровне кода (CI 47772612247); зимние фабрики, характеристики, чистые правила, Captain/Wolverine execution и native NBT реализованы, отдельная ветка CI [47774678825](https://github.com/Deserag/slavic-myths/actions/runs/47774678825) PASS. Остались WinterOwl, IceQueen, Morozko, Karachun — исполнение/AI/encounter, final sync/ownership review. Далее другие семьи. Codex: проверить оставшееся покрытие оружия и интеграционный контракт; затем CLASS-REWORK-01 и новые системы согласно таблице. Проверенные результаты независимых веток не равны совместной приёмке.

---

# История распределения (2026-12-06; ниже сохранены прежние этапы)

# Architecture work ownership — owner decision, 2026-12-06

Read this file at the start of every architecture chat. Last direct owner instructions
still take precedence. No agent spawning or cross-chat messaging is implied.

## Codex: equipment and item boundaries

Checkout: D:/Модификации славянского мода/slavic-myths.
Branch: refactor/weapon-architecture; starting HEAD bbdd9b3ea.
Completed previous stage: weapon contracts and 105 equipment class relocations.

1. COMPLETED for armor/jewelry/accessories: canonical immutable equipment definitions. Start with the seven base
   accessories: preserve registration order, Curios slots and public facade. Then
   inventory regional armor/accessory/rune metadata and migrate coherent families.
2. COMPLETED for this armor/accessory stage: separate server effect execution, immutable metadata, persistent state and client
   presentation. Preserve event priority, clocks, stacking and existing callback order.
3. COMPLETED for this armor/accessory stage: split item-side bootstrap by ownership: ModItems and mixed ModGear only after
   dependency/init-order mapping. Registry IDs and registration timing remain stable.
4. COMPLETED for this armor/accessory stage: persistence/network keys, component codecs, legacy migration and compatibility
   guards for equipment; no new balance or reload lifecycle without a separate plan.

Owned: content/{weapons,armor,accessories,runes}, equipment-facing combat contracts,
item-side registry adapters and client equipment consumers. Existing definitions in
regional packages may move only as part of this ownership. Do not edit entity/boss
implementation, AI, worldgen or ModEntities except minimal necessary imports.

## ChatGPT: entities and encounter boundaries

Branch: refactor/worldgen-architecture; starting HEAD 198f40e2a.
Completed previous stage: relocation of 141 boss/encounter classes.

1. Re-inventory the current entity tree after relocation. Identify shared mechanics,
   remaining mixed packages, class-level cycles and server-to-client candidates.
   Distinguish shared entity infrastructure from encounter-specific behavior.
2. Unify existing attributes/rules/phase and targeting contracts by coherent family;
   retain all current values, damage ordering, immunity, difficulty and scaling.
   Do not assume one implementation fits all bosses.
3. Separate AI, encounter lifecycle/summons, persistence and network responsibilities
   from entity facades in small verified slices. Preserve save keys and packet IDs.
4. Organize entity-side registration: ModEntities and entity-owned registrars. Preserve
   order/IDs/factories/attributes/spawn placement. ModItems/ModGear belong to Codex.
5. Update entity client renderer/model/animation adapters and their wiring only where
   required by the entity contracts. Preserve resources and dedicated-server safety.

Do not change weapons, armor, accessories, runes, item registrars, equipment HUD,
creative item catalog, equipment assets or their balance. Consumer imports may be
updated narrowly; shared gameplay changes require explicit coordination.

## Shared files and integration

- SlavicMyths: only minimal bootstrap calls/imports within owned subsystem.
- build.gradle/CI: append or update owned source sets/checks; do not overwrite files.
- Entity loot/reward calls use existing equipment facades. If a changed FQN is needed,
  record the dependency and apply the narrow import fix during integration.
- Each owner keeps a separate detailed checklist/report; this file is the common
  ownership index. Do not rewrite the other owner's history or copy entire snapshots.
- No automatic merge/cherry-pick into integration/main/release/default branch. Record
  tested source/target HEADs and integration requirements for the owner.
- The docs relocation is on fix/ships-post-flight-interactions. Do not duplicate its
  reorganization or silently undo it in architecture integration.

## Checks and reporting

No Minecraft client, GameTest server or other game launch for this stage. Sequential
Java 21 builds, static checks, offline value/codec/differential tests and compilation
of game-test sources are allowed. Preserve worlds and local changes. No performance
claim without measurements. Record exact PASS/FAIL/NOT_RUN per stage.

Codex current point (2026-12-06): latest assigned armor/jewelry/accessory code stage
completed with offline validation. 125 accessory definitions across nine families,
remaining armor/material metadata, jewelry/industry/Sisters definitions; 22 verified
effect/state separation steps, 12 bootstrap boundaries, 36 core item registrations
and 26 additional owned relocations. Public compatibility adapters, IDs, acquisition,
state/packet schemas and initialization order retained. The Two Winters artifact
remains inventory/use-based. One unchanged mixed Badlands weapon/Curios type is an
explicit frozen exception. No boss/AI implementation or other branch merged.
Java 21 clean/final builds PASS; 96,128 existing offline checks + 4,853 Two Winters
checks PASS; five fixture source-set compilations and resource/source gates PASS.
Minecraft/GameTest execution/multiplayer/visual/performance acceptance NOT_RUN.
Published code: 9f25c9459; equipment CI 47649740699 SUCCESS. No game launch.
Report: docs/refactoring/EQUIPMENT_OWNERSHIP_COMPLETION.md.
Checklist: docs/refactoring/EQUIPMENT_DEFINITIONS_CHECKLIST.md.
The earlier rune relocation/regressions remain; no new rune mechanics project is
implicitly included in the owner's final armor/accessory assignment.
ChatGPT next slice: entity dependency map, then the first justified shared contract.

## Codex full rune assignment — 2026-12-06

Owner explicitly extended the task from the marine pilot to ALL socket/item runes.
Same checkout/branch, baseline 58f2f9b83. Full code architecture and local validation
are now completed: canonical 105 identities, immutable family/legacy/bootstrap
metadata, native admission/state/inventory-operation boundaries, all regional and
external rune execution ownership, UI/executor separation and stable public adapters.
31 verified boundary steps / 271 preserved member-adapter records; source/resource
and common/client gates PASS. Independent metadata/admission differential: 453,993.
Clean Java 21 build and 111,491 existing/native offline assertions, six fixture
compilations PASS. Native crafting checks cover actual registry parity, late extension
contributors and live public ID adapter behavior. No game launch or branch integration.
Published full code 0a2eec45f; CI 47661147489 SUCCESS. The authorized code stage is
CLOSED; no extra unimplemented rune family or mining slice is left. Detailed every-family/state/verification map:
docs/refactoring/RUNE_ARCHITECTURE_COMPLETION.md.
Checklist: docs/refactoring/RUNE_ARCHITECTURE_CHECKLIST.md.
Only separately authorized GameTest/client/multiplayer/visual/performance acceptance
remains outside this no-launch code stage. ChatGPT entity/boss scope is unchanged.

## Latest synchronization and remaining work — 2026-12-06

See docs/refactoring/CURRENT_REMAINING_WORK.md before choosing a new slice.
Current weapon upstream was already synchronized at 9e568d09b; entity updates fetched
at 0130a4727 (exact-head CI SUCCESS) remain on their separate branch. No merge implied.
Armor/accessory and full rune code stages remain closed. The weapon catalog exists:
172 logical IDs, 72 typed definitions and 100 LEGACY fallback entries requiring role
classification (including ammunition/service variants) before further migration.
Recommended next Codex coding slice: classify that remaining coverage, then one native
weapon family. Global dependency/system audit and combined-branch/runtime acceptance
remain distinct open work; no game launch or performance claim in this synchronization.

Legacy weapon continuation started: complete 100-ID reference inventory recorded in
tools/refactoring/fixtures/legacy-weapon-inventory.json. Current checkpoint and next
implementation: docs/refactoring/LEGACY_WEAPON_CONTINUATION.md.


## Latest weapon continuation

21 base spear/sulitsa/throwing-knife definitions are implemented; current canonical
coverage is 93 typed / 79 fallback out of 172. Owner requested a parallel full weapon
icon audit and ordinary-LMB cooldown corrections (Shift-LMB explicitly excluded).
See docs/refactoring/WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md for the four
50-tick primary corrections, 172-weapon packaged model/icon audit, checks and limits.
Next Codex family: base flails and field bows. Armor/accessory/rune code stages remain
closed; ChatGPT entity/boss ownership is unchanged. No Minecraft launch was performed.

Latest weapon code HEAD 4e8ada036 passed CI 47685586004 (clean build and complete
weapon/equipment/rune offline gates). Publication/checkpoint documentation may be
newer than that code SHA. Runtime acceptance remains NOT_RUN.
