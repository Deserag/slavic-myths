# END-EXPANSION — воздушный океан Края
Дата: 2026-12-07. Minecraft 1.21.1 / NeoForge / Java 21.
Ветка: feature/end-expansion. Исходная база main @ ffb7186015adbff916a6a5a4d1417d3dea45ef42.
Статус: концепция, список восьми новых биомов и первый пилот согласованы владельцем 2026-12-07. Визуальная концепция первого биома согласована владельцем. Численные параметры являются пилотными и требуют проверки.

## Решения владельца
- Край — бескрайний воздушный океан: пустота вместо воды, острова и архипелаги вместо материков. Приключения от острова к острову (структурное вдохновение One Piece, не перенос персонажей или контента).
- Большинство островов парят; возможны обычные ванильные высоты, более высокие и более низкие острова.
- Разные регионы занимают раздельные территории X/Z; не размещать разные биомы вертикальными слоями в одной области. Один тематический архипелаг может иметь острова на разных высотах. Ванильные регионы сохраняются и соседствуют с новыми. Между островами/архипелагами остаётся пустота.
- Основная деятельность — исследование новых биомов и островов; новые сооружения в перспективе. Не делать Край очередной цепочкой боссов и экипировки.
- Сохранить дракона, центральный остров, ванильные биомы, структуры и обычную прогрессию. Развитие внешних островов; не перегенерировать существующие чанки.
- Сначала утвердить перечень биомов и их ландшафт/блоки, реализовать генерацию и природные материалы; только потом обсуждать и реализовывать новых существ и остальные механики. Не начинать разработку мобов, боссов, сооружений, экипировки, транспорта и событий до соответствующего этапа.
- Разрешено изучать другие Forge/NeoForge-моды для вдохновения; не копировать код, модели, текстуры или добавлять зависимости без отдельного согласования.
- Декабрь — проектирование, фундамент и первые элементы; дальнейшее развитие возможно в январе. Не сливать с main без разрешения. Учитывать актуальный ARCHITECTURE_WORK_SPLIT.md и стандарты рефакторинга; не менять чужие подсистемы.

## Утверждённый реестр восьми новых биомов
Порядок соответствует согласованному предложению. Ванильные биомы не входят в эти восемь. Палитры и высоты — проектные ориентиры, не финальные численные параметры.
| № | Биом | Ландшафт | Природные блоки | Палитра / высота |
| --- | --- | --- | --- | --- |
| 1 | Безмолвные острова | Бледные плато, пологие холмы, редкая растительность | Светлая порода, мелкозернистый грунт, низкие растения | Белый, серый, бледно-фиолетовый / средняя |
| 2 | Обсидиановые кряжи | Высокие горы, скальные арки, ущелья, пещеры | Обсидиановые породы, минеральные жилы, наросты | Чёрный, графит, тёмно-фиолетовый / средняя и высокая |
| 3 | Забытые земли | Огромные массивы, плато, внутренние полости | Выветренные породы, мох, древний камень | Серо-зелёный, бронзовый, песочный / средняя |
| 4 | Звёздная пустошь | Открытые кристаллические поля | Звёздный песок, кристаллы, светящиеся минералы | Синий, фиолетовый, серебристый / средняя и высокая |
| 5 | Небесная роща | Лесистые острова, крупные кроны, свисающие корни | Древесина и строительные формы, листва, лианы, цветы, корни | Бирюзовый, изумрудный, голубой / высокая |
| 6 | Небесные озёра | Озёра, природные бассейны и каскады в пустоту | Береговые породы, водная растительность, цветы, грунт | Голубой, белый, светло-зелёный / высокая |
| 7 | Багряный архипелаг | Округлые группы островов, кораллоподобная флора и гигантские цветы | Ветвистые растения, цветочные блоки, багряный грунт | Розовый, багряный, пурпурный / средняя |
| 8 | Глубинные острова | Низкие тёмные массивы с полостями и подвесными камнями | Глубинный камень, светящиеся минералы, подземная флора | Чёрно-синий, тёмно-бирюзовый / низкая |
Споровый архипелаг, Каменное кружево, Расколотые земли, Остров Великого древа оставлены в резерве для редких вариантов/уникальных островов или будущего расширения, не входят в восемь. Состав жидкости Небесных озёр не утверждён. Существа и сооружения отложены.

## Первый биом — Безмолвные острова (END-01A)
Визуальная концепция утверждена владельцем. Образ: спокойный холодный архипелаг из молочно-серых каменных плато с мягкими ступенчатыми склонами, обрывами и сужающимися нижними частями. Редкие пятна пепельно-лилового грунта, низкие серебристые растения, небольшие каменные осыпи. Пустота между островами, отсутствие густого леса, гигантских кристаллов, озёр и лавы. Визуальный стиль Minecraft: кубический рельеф, 16x16 пиксельные текстуры, неброское свечение, без зависимости от шейдеров. Пилотный набор: безмолвный камень (и строительные формы), серебристая осыпь, безмолвный мох, серебротрав, лунный цветок, каменные обломки, каменные наросты. Острова: малые 20–50, средние 60–120, крупные 180–350 блоков диаметром, 3–9 островов в архипелаге. Числа и технические ID пока ориентиры. Референсы: Nullscape (формы островов) https://www.stardustlabs.net/nullscape ; More Moon-like Endstone (светлая порода) https://www.curseforge.com/minecraft/texture-packs/more-moon-like-endstone ; BetterEnd (локальная растительность) https://github.com/paulevsGitch/BetterEnd/wiki/Biomes . Только визуальные ориентиры, не импорт ассетов или кода.
На этапе пилота не добавлять существ, боссов, сооружения, транспорт, аномалии. Не менять ванильные центральный остров, дракона и ванильные структуры.

## Очередь
- [x] END-00: отдельная ветка; концепция воздушного океана зафиксирована.
- [x] END-01: согласовать реестр восьми биомов и первый пилот — Безмолвные острова.
- [x] END-01A: согласовать визуальный стиль и список природных блоков первого биома.
- [ ] END-02: спроектировать пространственное распределение X/Z и профиль высот Y; отдельный эндовый biome source/адаптер после проверки совместимости. Не переносить вслепую NetherPresetAccess. Определить защиту центрального острова, внешние ванильные регионы, границы и обработку существующих миров.
- [ ] END-03: реализовать пилотный биом: native biome JSON, генерация, породы, поверхность, природные блоки/растительность, модели/текстуры/локализация и необходимые строительные формы. Один завершённый вертикальный срез до тиражирования.
- [ ] END-04: реализовать остальные согласованные биомы и блоки по очереди, сохранить независимые политики/ID, seed-детерминизм, пустоту и границы.
- [ ] END-05: после завершения этапа мира и согласования — обычные/редкие существа и экология.
- [ ] END-06: сооружения, подземелья, тематические острова.
- [ ] END-07: экспедиции, транспорт, аномалии, навигация, ремесло и прогрессия.
- [ ] END-08: особые встречи, возможные боссы и события.
- [ ] END-09: интеграционная и игровая приёмка с разрешения владельца.
Порядок после END-04 предварительный; конкретные задачи требуют согласования. Ручные тесты/сборки и запуск игры — по актуальным правилам владельца; не объявлять PASS без фактического результата.

## Архитектурные ограничения
Переиспользовать DeterministicNoise, BiomeTagCatalog, StructureRegistry и существующие native datapack-контракты там, где семантика подходит. Один источник истины для регионов/параметров; не дублировать общие системы. Планируемая будущая интеграция с NavigationManager и кораблями — после согласования; их текущую реализацию не менять в этапе биомов. Использовать стабильное размещение по seed и координатам, bounded generation, не загружать удалённые чанки для поиска. Не менять глобальные высотные параметры Края до проверки влияния на ванильный контент и сохранения. Учитывать отложенные gates рефакторинга.

## Внешние референсы — обзор публичной документации 2026-12-07
- Nullscape — https://www.curseforge.com/minecraft/mc-mods/nullscape — вертикальное разнообразие, формы рельефа и сохранение пустоты. Заявленные 384 блока высоты не являются утверждённым параметром нашего мода.
- BetterEnd: New Dawn — https://modrinth.com/mod/betterend-neoforge — NeoForge 1.21.1, природные палитры, растения, озёра, блоки.
- End's Phantasm — https://www.curseforge.com/minecraft/mc-mods/phantasm — NeoForge 1.21.1, интеграция биомов и вертикальная вариативность.
- The Endergetic Expansion — https://modrinth.com/mod/endergetic — Forge/NeoForge до 1.20.1 по странице проекта, самостоятельная визуальная идентичность биома.
Только обзор описаний, не аудит исходного кода или игровые тесты сторонних модов. Собственная концепция: отдельные островные территории, путешествия и новые земли.

## Точка продолжения
END-02/03: добавлены native biome JSON и серверное подключение biome source/noise fill с согласованным расчётом высот; семь будущих региональных слотов зарезервированы, но пока ванильные. В END-03 подключены семь природных блоков и три строительные формы, оригинальные 16x16 текстуры, поверхность и декорации. Игровая приёмка ещё не выполнена. Native compile/runtime NOT_RUN. См. SILENT_ISLANDS_IMPLEMENTATION.md.

## Current biome 2 slice
Owner approved Obsidian Ridges visual direction and reuse of existing blocks. See [OBSIDIAN_RIDGES_IMPLEMENTATION.md](OBSIDIAN_RIDGES_IMPLEMENTATION.md). Both approved profiles now active in the shared End generator on source level; six other slots remain native. No main merge; native game verification remains open.

## Biome 2 natural blocks
Obsidian Ridges terrain, five natural blocks, four construction forms, textures and decorations are implemented at source/resource level; native compile and visual acceptance remain open. Next biome after this slice: Forgotten Lands. Creatures and structures remain deferred.

## Biome 3 — Forgotten Lands
Owner approved revised palette, no columns. Terrain, ten natural blocks, three building forms, original textures and decorations implemented at source/resource level; standalone geometry and material checks PASS, native build/game acceptance NOT_RUN. See [FORGOTTEN_LANDS_IMPLEMENTATION.md](FORGOTTEN_LANDS_IMPLEMENTATION.md). Next biome: Star Wasteland. No mobs or structures yet.

## Biome 4 — Star Wasteland
Owner approved concept and material reuse. Terrain, eight natural blocks, three building forms and decorations implemented at source/resource level; native build/game acceptance remains open. See [STAR_WASTELAND_IMPLEMENTATION.md](STAR_WASTELAND_IMPLEMENTATION.md). Next: Celestial Grove visual concept. No new creatures or structures.

## Biome 5 — Celestial Grove
Approved turquoise forest and multiple tree species. Initial terrain and three tree silhouettes with common wood, distinct leaves, new surface blocks and plant assets implemented. Saplings, remaining wood forms, root bridges and native validation remain open. See [CELESTIAL_GROVE_IMPLEMENTATION.md](CELESTIAL_GROVE_IMPLEMENTATION.md).

## Biome 5 follow-up
Three native saplings, eight additional wood forms, hanging roots and region-local root bridges implemented in source/resources. Signs and boats deferred; native game verification remains open. See CELESTIAL_GROVE_IMPLEMENTATION.md. No new mobs or registered structures.

## Biomes 6–8 — source implementation
Celestial Lakes (waterfalls into the void explicitly approved), Crimson Archipelago and Deep Islands are now registered and routed through the shared End generator. See CELESTIAL_LAKES_IMPLEMENTATION.md, CRIMSON_ARCHIPELAGO_IMPLEMENTATION.md and DEEP_ISLANDS_IMPLEMENTATION.md. All eight biome slots active in source; native regions and central protection retained. END-04 source slice implemented, but do not mark full acceptance complete before integrated build and game testing, including resource/creative tabs, liquid behavior, structure compatibility, light, chunk boundaries and outstanding vegetation/wood-form follow-ups. No new mobs, bosses, structures or transport before owner approval of the next phase. No main merge.
