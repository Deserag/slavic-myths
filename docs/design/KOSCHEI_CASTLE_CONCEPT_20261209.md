# Замок Кощея Бессмертного — аудит и концепции (#569)
Дата: 2026-12-09. База: main @ 546ed7bb75984a106485b1e29ae852c561ec7110. Ветка: feature/koschei-castle.
Статус: предварительный аудит исходников и архитектурные варианты; НЕ разрешение на строительство, регистрацию генерации, босса или награды. Игровых и Gradle-проверок не было, production-код не изменён.

## Проверенные контракты
- AGENTS.md и ARCHITECTURE_WORK_SPLIT.md из refactor/architecture-audit прочитаны: worldgen и сущности в зоне ChatGPT. Не интегрировать параллельные ветки автоматически.
- world/structures/StructureRegistry, NativeStructureCatalog: единые native registries, datapack structure sets.
- worldgen/StructureCandidates и StructureNeighborPolicy: bounded candidate/accepted checks; RandomSpread only, специальные exclusions, не гарантируют универсальную защиту всех территорий.
- StructureCoverageService: diagnostics, bounded terrain/cache, referencesFit +/-8 chunks от owner; полная зона работ включая переходы должна укладываться в это ограничение либо нужен иной согласованный способ.
- StructureTerrain, LandTerrain: высоты, растительность; LandFoundationPiece жёстко использует grass/dirt/stone и прямоугольный footprint, не подходит как готовая универсальная адаптация.
- WorldgenStructureGuard: непустые native references защищают chunk; это лишь часть проверки.
- ManualStructureRecords: per-level SavedData, UUID/family/arrival/bounds, chunk index, overlap, construction reservation. LighthouseGenerationJobs демонстрирует preflight, резервирование, clips, budgets и native references; ManualStructureJobs содержит status/cancel, но обычный start ограничен Overworld. Отмена может оставлять грунт, для Кощея нужны безопасный preflight и явная стратегия восстановления.
- BossSiteJobs проверяет существующие записи HuntRecords, регионы и ManualStructureRecords; необходимо составить полную карту boss footprints/зон, включая ещё не созданные deterministic sites и специальные территории. Не путать временные combat zones MorZone с постоянной территорией.
- EndRegionLayout: protected central radius 768, entry ring и custom cells; SirinPalaceStructure показывает native end placement и проверку referencesFit, но его запрет всех custom regions нельзя просто копировать.
- ModBlocks: первоначальная проверка регистратора; детальная инвентаризация всех строительных палитр остаётся на этапе 3. Все концепции могут использовать ванильные материалы, новые блоки не запрашиваются.

## Инварианты
4 периферийные башни по сторонам света, 4 проходимые восходящие лестницы, верхний общий узел, 5-я центральная башня с ареной Кощея. Опоры под центральной площадкой не являются дополнительными башнями. Полноценные интерьеры, входы, лестничные пролёты, запас высоты и ширины для игрока. Размеры предварительные, округлены, не являются финальным блоковым планом.

## Варианты на согласование
| № | Внешний вид | Примерный габарит (Ш×Д×В, блоки, без терраформа) | Арена (полезное ядро, ориентир) | Палитра |
|---|---|---|---|---|
| 1 | Чёрная корона: восьмигранные башни, высокие стрельчатые кровли, контрфорсы | 155×155×140 | 35×35 | deepslate bricks/tiles, polished blackstone, amethyst, tinted glass |
| 2 | Железная твердыня: квадратные бастионы, зубцы, широкие укреплённые лестницы, массивные опоры | 175×175×120 | 43×43 | stone bricks, deepslate, iron bars, chains, lanterns |
| 3 | Костяные чертоги: погребальный славянский дворец, ступенчатые шатровые кровли, золото, резные фасады | 165×165×136 | 39×39 | bone block, calcite, smooth sandstone, dark oak, nether bricks, gold accents |
| 4 | Престол пустоты: тёмные многогранные монолиты, магические кольца, короны кристаллов, облегчённые мосты | 175×175×142 | 39×39 | obsidian, blackstone, purpur, amethyst, purple glass |

Изометрические воксельные эскизы с планом сверху и разрезом предоставлены в чате (не игровые кадры, не NBT templates). Размеры, декоративная детализация и габариты арены подлежат утверждению; предложение — единый верхний вестибюль под ареной, открытый нижний ярус опор и независимые маршруты из четырёх башен. Помещения: входные залы/лестничные ядра, крипта, библиотека, арсенал, караульный зал; назначение комнат не устанавливает будущих обитателей и боевые механики.

## Предлагаемая схема реализации после утверждения
1. Pure CastlePlan: геометрия, границы, четыре маршрута, высота, arena anchor, детерминированные параметры. Один план для native и dev generation.
2. PlacementPolicy: разрешённые измерения пока открытый вопрос; map boss reservations/structures, native accepted candidates with acyclic precedence, manual reservations, old/generated chunks protection, world border/build bounds, water/lava/void, budget. Отказ без записи блоков.
3. TerrainPlan: выбор устойчивого ground, местных surface/subsurface blocks, bounded cut/fill под фактическими опорами и переходами, исключить gravity blocks без опоры. Проверка полного объёма заранее; не строить без устойчивой опоры на пустоте/глубокой воде. Отдельно согласовать условия допустимости островов и воды. Никакого прямоугольного универсального плато.
4. Native Structure + persisted pieces, chunk-clipped deterministic writes. Не пытаться загружать соседние FULL chunks из worldgen. Старые освоенные чанки не терраформировать автоматически. Учитывать порядок foundation / structure, state и повторный вход.
5. Dev: предложена команда /slavicmyths dev generate koschei_castle [center]; reuse bounded jobs/preflight/reservations; no force by default. Защита от перезаписи и согласованная стратегия interrupted build.
6. Тесты: native placement и manual, 4 маршрута, границы чанков, разные seeds/рельефы, конфликты, повторное размещение, save/reload, operation budgets, Java 21/Gradle; реальные серверные/клиентские запуски по разрешению.

## Открыто
- Выбор архитектурного варианта и габаритов.
- Разрешённые измерения (Overworld, End, Nether, дополнительные): не закреплять до выбора владельца.
- Разрешённое количество замков на мир/измерение и частота, отличие повторного размещения от глобальной уникальности.
- Полная карта зон влияния всех боссов и защита освоенных чанков.
- Виды обитателей, босс, бессмертие, награды — отдельные последующие этапы; никаких HP/фаз/наград сейчас.
