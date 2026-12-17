# Каталог мира, биомов и структур

Снимок источников: [6286444](https://github.com/Deserag/slavic-myths/commit/628644438db3547b7837d87726e1bf540eecd91f), 17.12.2026. Данные статические, не приёмка текущей игровой сборки. ID сохраняются; при изменении исходников сверять заново.

В дереве ресурсов: 13 biome JSON, 50 structure JSON, 47 structure_set JSON. Это разные множества; структура без одноимённого набора может иметь другой путь размещения. Не путать ресурсную регистрацию с естественной генерацией. Часть комплексов создаётся кодом, по событию или сохраняемому месту, поэтому отсутствие JSON структуры не означает отсутствия комплекса.

## Биомы

| ID | Название | Описание из Книги сказаний (при наличии) |
|---|---|---|
| [black_cinder](../../src/main/resources/data/slavicmyths/worldgen/biome/black_cinder.json) | Чёрная гарь | Чёрная гарь — биом Нижнего мира с собственной генерацией поверхности. В настройках биома встречаются искровик, углеполз, пепельный дух и пекельник. |
| [burning_islands](../../src/main/resources/data/slavicmyths/worldgen/biome/burning_islands.json) | Горючие острова | Горючие острова имеют отдельную генерацию рельефа. Здесь предусмотрено естественное появление жаровых саламандр, шлаковых крабов и жерловиков. |
| [celestial_grove](../../src/main/resources/data/slavicmyths/worldgen/biome/celestial_grove.json) | Небесная роща | Небесная роща. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [celestial_lakes](../../src/main/resources/data/slavicmyths/worldgen/biome/celestial_lakes.json) | Небесные озёра | Небесные озёра. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [crimson_archipelago](../../src/main/resources/data/slavicmyths/worldgen/biome/crimson_archipelago.json) | Багряный архипелаг | Багряный архипелаг. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [dead_bog](../../src/main/resources/data/slavicmyths/worldgen/biome/dead_bog.json) | Гиблая топь | Гиблая топь имеет отдельные генераторы пещер, поверхности и природы. Корневое святилище и разрушенные врата представлены отдельными записями. Отсутствие естественных спавнеров мода в определении биома не исключает встреч, создаваемых другими игровыми механизмами. |
| [deep_islands](../../src/main/resources/data/slavicmyths/worldgen/biome/deep_islands.json) | Глубинные острова | Глубинные острова. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [forgotten_lands](../../src/main/resources/data/slavicmyths/worldgen/biome/forgotten_lands.json) | Забытые земли | Забытые земли. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [lost_halls](../../src/main/resources/data/slavicmyths/worldgen/biome/lost_halls.json) | Заблудшие Чертоги | Заблудшие Чертоги имеют отдельную генерацию рельефа. В настройках биома предусмотрены шептун, оскольник, гулокрыл, эховик и грибошмыг. |
| [navya_grove](../../src/main/resources/data/slavicmyths/worldgen/biome/navya_grove.json) | Навья роща | Навья роща имеет особую генерацию грунта и природы. Здесь в настройках естественного появления предусмотрены навий огонёк, навка, корневик и костяной ползун. Ищите отдельные записи существ в бестиарии. |
| [obsidian_ridges](../../src/main/resources/data/slavicmyths/worldgen/biome/obsidian_ridges.json) | Обсидиановые кряжи | Обсидиановые кряжи. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [silent_islands](../../src/main/resources/data/slavicmyths/worldgen/biome/silent_islands.json) | Безмолвные острова | Безмолвные острова. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |
| [star_wasteland](../../src/main/resources/data/slavicmyths/worldgen/biome/star_wasteland.json) | Звёздная пустошь | Звёздная пустошь. Один из восьми новых биомов Края с собственной настроенной генерацией природы. В текущем определении биома нет отдельных правил естественного появления новых существ мода. Отметка открытия появляется при посещении биома, а не при чтении этой записи. |

## Native structure JSON

| ID | Название из книги (если есть) | Одноимённый structure_set |
|---|---|---|
| [abandoned_settlement](../../src/main/resources/data/slavicmyths/worldgen/structure/abandoned_settlement.json) | Топь помнит | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/abandoned_settlement.json) |
| [abode_pure_spring](../../src/main/resources/data/slavicmyths/worldgen/structure/abode_pure_spring.json) | Обитель чистого источника | нет; проверить общий набор/код |
| [ancestor_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure/ancestor_shrine.json) | Святилище предков | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/ancestor_shrine.json) |
| [badlands_mountain_mine](../../src/main/resources/data/slavicmyths/worldgen/structure/badlands_mountain_mine.json) | Горная шахта | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/badlands_mountain_mine.json) |
| [badlands_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure/badlands_trial_dungeon.json) | Испытательное подземелье пустошей | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/badlands_trial_dungeon.json) |
| [bandit_camp_large](../../src/main/resources/data/slavicmyths/worldgen/structure/bandit_camp_large.json) | Большой разбойничий стан | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_large.json) |
| [bandit_camp_medium](../../src/main/resources/data/slavicmyths/worldgen/structure/bandit_camp_medium.json) | Укреплённый лагерь шайки | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_medium.json) |
| [bandit_camp_small](../../src/main/resources/data/slavicmyths/worldgen/structure/bandit_camp_small.json) | Малая разбойничья стоянка | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_small.json) |
| [basilisk_temple](../../src/main/resources/data/slavicmyths/worldgen/structure/basilisk_temple.json) | Храм Василиска | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/basilisk_temple.json) |
| [bog_causeway](../../src/main/resources/data/slavicmyths/worldgen/structure/bog_causeway.json) | Старая гать | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bog_causeway.json) |
| [broken_nether_bridge](../../src/main/resources/data/slavicmyths/worldgen/structure/broken_nether_bridge.json) | Разрушенный адский мост | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/broken_nether_bridge.json) |
| [chernorizets_temple](../../src/main/resources/data/slavicmyths/worldgen/structure/chernorizets_temple.json) | Храм Черноризца | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chernorizets_temple.json) |
| [chud_abandoned](../../src/main/resources/data/slavicmyths/worldgen/structure/chud_abandoned.json) | Покинутые владения Чуди | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chud_abandoned.json) |
| [chud_city](../../src/main/resources/data/slavicmyths/worldgen/structure/chud_city.json) | Владения Чуди | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chud_city.json) |
| [deadbog_root_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure/deadbog_root_shrine.json) | Корневое святилище | нет; проверить общий набор/код |
| [deadbog_ruined_gate](../../src/main/resources/data/slavicmyths/worldgen/structure/deadbog_ruined_gate.json) | Разрушенные врата | нет; проверить общий набор/код |
| [desert_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure/desert_trial_dungeon.json) | Пустынное испытательное подземелье | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/desert_trial_dungeon.json) |
| [dragon_mother_island](../../src/main/resources/data/slavicmyths/worldgen/structure/dragon_mother_island.json) | Остров Матери драконов | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/dragon_mother_island.json) |
| [fishing_camp](../../src/main/resources/data/slavicmyths/worldgen/structure/fishing_camp.json) | Промысловый стан | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/fishing_camp.json) |
| [flooded_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure/flooded_shrine.json) | Под чёрной водой | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/flooded_shrine.json) |
| [forbidden_city](../../src/main/resources/data/slavicmyths/worldgen/structure/forbidden_city.json) | Запретный город | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/forbidden_city.json) |
| [forgotten_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure/forgotten_shrine.json) | Забытое святилище | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/forgotten_shrine.json) |
| [four_winds_palace](../../src/main/resources/data/slavicmyths/worldgen/structure/four_winds_palace.json) | Дворец четырёх ветров | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/four_winds_palace.json) |
| [gorodishche](../../src/main/resources/data/slavicmyths/worldgen/structure/gorodishche.json) | Городище | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/gorodishche.json) |
| [great_lighthouse](../../src/main/resources/data/slavicmyths/worldgen/structure/great_lighthouse.json) | Великий маяк | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/great_lighthouse.json) |
| [indrik_lair](../../src/main/resources/data/slavicmyths/worldgen/structure/indrik_lair.json) | Логово Индрика | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/indrik_lair.json) |
| [kurgan_great](../../src/main/resources/data/slavicmyths/worldgen/structure/kurgan_great.json) | Великий курган | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_great.json) |
| [kurgan_small](../../src/main/resources/data/slavicmyths/worldgen/structure/kurgan_small.json) | Малый курган | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_small.json) |
| [kurgan_warrior](../../src/main/resources/data/slavicmyths/worldgen/structure/kurgan_warrior.json) | Воинский курган | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_warrior.json) |
| [lost_oasis](../../src/main/resources/data/slavicmyths/worldgen/structure/lost_oasis.json) | Затерянный оазис | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/lost_oasis.json) |
| [malachite_kingdom](../../src/main/resources/data/slavicmyths/worldgen/structure/malachite_kingdom.json) | Малахитовое царство | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/malachite_kingdom.json) |
| [morovoy_fire_zmey_arena](../../src/main/resources/data/slavicmyths/worldgen/structure/morovoy_fire_zmey_arena.json) | Арена Морового огненного змея | нет; проверить общий набор/код |
| [morovoy_raven_arena](../../src/main/resources/data/slavicmyths/worldgen/structure/morovoy_raven_arena.json) | Арена Морового ворона | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/morovoy_raven_arena.json) |
| [navya_heart](../../src/main/resources/data/slavicmyths/worldgen/structure/navya_heart.json) | Сердце Нави | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/navya_heart.json) |
| [nether_posad](../../src/main/resources/data/slavicmyths/worldgen/structure/nether_posad.json) | Адский посад | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/nether_posad.json) |
| [nether_watchpost](../../src/main/resources/data/slavicmyths/worldgen/structure/nether_watchpost.json) | Адская сторожевая застава | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/nether_watchpost.json) |
| [sanctuary_unfading_fire](../../src/main/resources/data/slavicmyths/worldgen/structure/sanctuary_unfading_fire.json) | Святилище незатухающего огня | нет; проверить общий набор/код |
| [savanna_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure/savanna_trial_dungeon.json) | Испытательное подземелье саванны | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/savanna_trial_dungeon.json) |
| [serpent_hill](../../src/main/resources/data/slavicmyths/worldgen/structure/serpent_hill.json) | Змеиная гора | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/serpent_hill.json) |
| [sirin_palace](../../src/main/resources/data/slavicmyths/worldgen/structure/sirin_palace.json) | Дворец Сирин | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/sirin_palace.json) |
| [star_observatory](../../src/main/resources/data/slavicmyths/worldgen/structure/star_observatory.json) | Звёздная обсерватория | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/star_observatory.json) |
| [sun_temple](../../src/main/resources/data/slavicmyths/worldgen/structure/sun_temple.json) | Храм солнца | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/sun_temple.json) |
| [swamp_hut](../../src/main/resources/data/slavicmyths/worldgen/structure/swamp_hut.json) | Болотная изба | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_hut.json) |
| [swamp_remnants](../../src/main/resources/data/slavicmyths/worldgen/structure/swamp_remnants.json) | Болотные остатки | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_remnants.json) |
| [swamp_watchtower](../../src/main/resources/data/slavicmyths/worldgen/structure/swamp_watchtower.json) | Болотная дозорная башня | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_watchtower.json) |
| [trizna_pyre](../../src/main/resources/data/slavicmyths/worldgen/structure/trizna_pyre.json) | Кострище Тризны | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/trizna_pyre.json) |
| [underwater_ruins](../../src/main/resources/data/slavicmyths/worldgen/structure/underwater_ruins.json) | Что осталось на дне | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/underwater_ruins.json) |
| [wayfarer_camp](../../src/main/resources/data/slavicmyths/worldgen/structure/wayfarer_camp.json) | Стоянка путников | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/wayfarer_camp.json) |
| [winter_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure/winter_trial_dungeon.json) | Зимнее испытательное подземелье | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/winter_trial_dungeon.json) |
| [zharenitsa_arena](../../src/main/resources/data/slavicmyths/worldgen/structure/zharenitsa_arena.json) | Арена Жареницы | [есть](../../src/main/resources/data/slavicmyths/worldgen/structure_set/zharenitsa_arena.json) |

## Все наборы генерации

- [abandoned_settlement](../../src/main/resources/data/slavicmyths/worldgen/structure_set/abandoned_settlement.json)
- [ancestor_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure_set/ancestor_shrine.json)
- [badlands_mountain_mine](../../src/main/resources/data/slavicmyths/worldgen/structure_set/badlands_mountain_mine.json)
- [badlands_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure_set/badlands_trial_dungeon.json)
- [bandit_camp_large](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_large.json)
- [bandit_camp_medium](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_medium.json)
- [bandit_camp_small](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bandit_camp_small.json)
- [basilisk_temple](../../src/main/resources/data/slavicmyths/worldgen/structure_set/basilisk_temple.json)
- [bog_causeway](../../src/main/resources/data/slavicmyths/worldgen/structure_set/bog_causeway.json)
- [broken_nether_bridge](../../src/main/resources/data/slavicmyths/worldgen/structure_set/broken_nether_bridge.json)
- [chernorizets_temple](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chernorizets_temple.json)
- [chud_abandoned](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chud_abandoned.json)
- [chud_city](../../src/main/resources/data/slavicmyths/worldgen/structure_set/chud_city.json)
- [deadbog_sites](../../src/main/resources/data/slavicmyths/worldgen/structure_set/deadbog_sites.json)
- [desert_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure_set/desert_trial_dungeon.json)
- [dragon_mother_island](../../src/main/resources/data/slavicmyths/worldgen/structure_set/dragon_mother_island.json)
- [fishing_camp](../../src/main/resources/data/slavicmyths/worldgen/structure_set/fishing_camp.json)
- [flooded_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure_set/flooded_shrine.json)
- [forbidden_city](../../src/main/resources/data/slavicmyths/worldgen/structure_set/forbidden_city.json)
- [forgotten_shrine](../../src/main/resources/data/slavicmyths/worldgen/structure_set/forgotten_shrine.json)
- [four_winds_palace](../../src/main/resources/data/slavicmyths/worldgen/structure_set/four_winds_palace.json)
- [gorodishche](../../src/main/resources/data/slavicmyths/worldgen/structure_set/gorodishche.json)
- [great_lighthouse](../../src/main/resources/data/slavicmyths/worldgen/structure_set/great_lighthouse.json)
- [indrik_lair](../../src/main/resources/data/slavicmyths/worldgen/structure_set/indrik_lair.json)
- [kurgan_great](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_great.json)
- [kurgan_small](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_small.json)
- [kurgan_warrior](../../src/main/resources/data/slavicmyths/worldgen/structure_set/kurgan_warrior.json)
- [lost_oasis](../../src/main/resources/data/slavicmyths/worldgen/structure_set/lost_oasis.json)
- [malachite_kingdom](../../src/main/resources/data/slavicmyths/worldgen/structure_set/malachite_kingdom.json)
- [morovoy_raven_arena](../../src/main/resources/data/slavicmyths/worldgen/structure_set/morovoy_raven_arena.json)
- [navya_heart](../../src/main/resources/data/slavicmyths/worldgen/structure_set/navya_heart.json)
- [nether_posad](../../src/main/resources/data/slavicmyths/worldgen/structure_set/nether_posad.json)
- [nether_watchpost](../../src/main/resources/data/slavicmyths/worldgen/structure_set/nether_watchpost.json)
- [savanna_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure_set/savanna_trial_dungeon.json)
- [serpent_hill](../../src/main/resources/data/slavicmyths/worldgen/structure_set/serpent_hill.json)
- [sirin_palace](../../src/main/resources/data/slavicmyths/worldgen/structure_set/sirin_palace.json)
- [star_observatory](../../src/main/resources/data/slavicmyths/worldgen/structure_set/star_observatory.json)
- [sun_temple](../../src/main/resources/data/slavicmyths/worldgen/structure_set/sun_temple.json)
- [swamp_hut](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_hut.json)
- [swamp_remnants](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_remnants.json)
- [swamp_watchtower](../../src/main/resources/data/slavicmyths/worldgen/structure_set/swamp_watchtower.json)
- [trizna_pyre](../../src/main/resources/data/slavicmyths/worldgen/structure_set/trizna_pyre.json)
- [two_sanctuaries](../../src/main/resources/data/slavicmyths/worldgen/structure_set/two_sanctuaries.json)
- [underwater_ruins](../../src/main/resources/data/slavicmyths/worldgen/structure_set/underwater_ruins.json)
- [wayfarer_camp](../../src/main/resources/data/slavicmyths/worldgen/structure_set/wayfarer_camp.json)
- [winter_trial_dungeon](../../src/main/resources/data/slavicmyths/worldgen/structure_set/winter_trial_dungeon.json)
- [zharenitsa_arena](../../src/main/resources/data/slavicmyths/worldgen/structure_set/zharenitsa_arena.json)

## Особые комплексы

- Замок Кощея, Затерянная академия и воздушные острова: [проверка прогрессии Края](../design/END_PROGRESSION_AUDIT_20261216.md). Проверять фактический способ размещения, маркеры и доступность боя, а не только наличие места.
- Избушка Яги, встречи Волка, древние глубины и features: [исторический каталог требований](../requirements/02-STRUCTURE-CATALOG.md) описывает отдельные способы создания. Не считать его текущим перечнем JSON.
- Поиск, частота появления, допустимые измерения, доступность входов и состояние сохранения — отдельные проверки [QA генерации](../../qa/05-worldgen/README.md).
