# Worldgen architecture — чек-лист и handoff

Рабочая ветка: refactor/worldgen-architecture. Интеграция: refactor/architecture-audit.
Исходный HEAD: 0e31bb992b6bfac2fccf86d9c9a939045a1f9469. Целевой стандарт: [ARCHITECTURE_STANDARD.md](ARCHITECTURE_STANDARD.md).
Перед продолжением прочитать AGENTS.md и этот файл. Не переходить в ветку Codex refactor/weapon-architecture, не менять оружие, броню, предметы, руны, HUD, творческие вкладки.
Не смешивать архитектуру с изменением баланса/генерации; ID, datapack paths, seeds, salts, spawn rules, save keys и параметры сохранять.
Общие файлы: минимальные изменения только в части worldgen; не переносить целиком классы, в которых Codex меняет предметы.

## Этап 1. Биомы и региональные особенности
- [x] Инвентаризация Git tree: четыре собственных biome JSON (navya_grove, black_cinder, lost_halls, burning_islands); отдельный зимний тестовый preset slavic_winter; теги и biome modifiers для регионов обычного мира.
- [x] Кодовый срез N1: единый NetherBiomeCatalog — четыре стабильных ResourceKey и климатические точки; общий appendToPreset. Сохранены четыре существующих подписчика ServerAboutToStartEvent и порядок их подключения; не менялся алгоритм выбора биома и идемпотентность NetherParametersMixin.
- [ ] N1: clean build и regression gate (CI); runtime Nether climate/preset parity, missing holder, повторный запуск сервера, vanilla biome selection, одинаковые seed/chunks. До проверки не считать этап принятым.
- [ ] N2: леса, тайга, равнины, болота, реки — проанализировать woodland/core/feature tags, modifiers, Java predicates и карту дублирования.
- [ ] N3: зима — winter_land/forest/ocean/regions, геология, тестовый preset; исключить смешение обычного мира и тестового.
- [ ] N4: пустыня — правила деревьев, пустынных колодцев, храмов и генерации.
- [ ] N5: саванна/степь — теги растительности, ресурсов и региональных спавнов; не менять вероятности.
- [ ] N6: каменистые пустоши — ограничения биомов и ресурсов.
- [ ] N7: морские и водные биомы — океаны, реки, берег, водные структуры.
- [ ] N8: нижний мир — карта tag/modifier, связь навигации и особых областей; не менять климат, геометрию, спавн.
- [ ] N9: свести региональные определения к одному логическому каталогу: общий API, данные в существующих native tags/modifiers, раздельные политики (не объединять теги с одинаковым текущим составом, если у них независимая datapack-семантика).
- [ ] N10: все регионы — регрессия ресурсных ID, разрешение тегов, biome selection, worldgen и dedicated; метрики до/после при отдельном разрешении игрового запуска.

## Последующие этапы (не начаты)
- [ ] Единый каталог и архитектура структур/сооружений.
- [ ] Подземелья и испытания (только генерация, не предметы/награды).
- [ ] Геология/руды и природные ресурсы.
- [ ] Размещение и поиск структур, загрузка шаблонов.
- [ ] Профилирование и проверка нагрузки на генерацию.
- [ ] Отдельный этап архитектуры сущностей и боссов.

## N1: карта изменений
- world/biomes/NetherBiomeCatalog.java: ключи, climate points, append lifecycle helper.
- navya/NavyaWorldgen.java, blackcinder/CinderWorldgen.java, burningislands/IslandsWorldgen.java, losthalls/HallsWorldgen.java: делегирование существующих подписчиков; генерация terrain, spawn, arena и события не менялись.
- burningislands/IslandsContent.java, losthalls/HallsContent.java: только import и alias BIOME; предметные регистраторы не изменены (общие файлы, предупредить Codex при интеграции).
- losthalls/HallsClimate.java: POINT alias; выбор Halls не менялся.
- navya/mixin/NetherParametersMixin.java, HallsBiomeSourceMixin.java: единые biome keys/points, без ссылок на статические регистраторы предметов из climate lookup.
- Native biome JSON, tag/modifier JSON, mixin configs, resources, registry IDs не изменены.

### Baseline climate (temperature, humidity, continentalness, erosion, depth, weirdness, offset)
| ID | Values |
|---|---|
| navya_grove | -.3, .4, 0, 0, 0, 0, .175 |
| black_cinder | .7, -.4, 0, 0, 0, 0, .175 |
| lost_halls | -.7, -.55, 0, 0, 0, 0, .175 |
| burning_islands | .9, .9, 0, 0, 0, 0, 1 |

### Проверки / точка продолжения
- Точные исходные выражения и параметры сверены при построении патча. Java compile, CI и runtime пока NOT_RUN.
- Локальный checkout недоступен: окружение не видит D:\\ и DNS github.com; GitHub connector доступен. Для сборки использовать CI, не объявлять PASS без результата.
- Следующий шаг: получить CI N1; если не проходит — исправить N1, затем инвентаризация N2. Не менять существующие миры; игровой запуск только по AGENTS.md.

## N2–N10: инвентаризация и native resource parity
- [x] Добавлен read-only `tools/refactoring/biome_inventory.py`: единый отчёт всех biome JSON, tag IDs, biome modifiers, structures, Java candidates и их потребителей. Равные JSON payloads диагностируются, но не сливаются автоматически.
- [ ] Получить отчёт CI и классифицировать все Java key declarations по региону, затем мигрировать явные дубли в `world/biomes`.
- Проверка baseline JSON: native biome/tag/modifier/structure resources сравниваются с 0e31bb992b6bfac2fccf86d9c9a939045a1f9469 без изменения порядка списков. Gate охватывает как новые/удалённые файлы, так и изменения содержимого.
- Первый CI N1: [47544178252](https://github.com/Deserag/slavic-myths/actions/runs/47544178252) — статический contract PASS, Java clean build ещё не завершён на момент записи. Никаких новых Java изменений до его проверки.

### Проверенные различия семантики
- `woodland_forest` включает crimson_forest, warped_forest, windswept_forest; `worldgen/core_forest` включает grove и не включает эти три. Не объединять.
- `woodland_river` только river; `worldgen/core_river` также frozen_river. Не объединять.
- `woodland_plains` и `worldgen/core_plains`, `woodland_taiga` и `worldgen/core_taiga`, `woodland_swamp` и `worldgen/core_swamp`: текущие JSON равны, но разные точки расширения datapack. Не заменять один старый тег ссылкой на другой без отдельного контракта.
- `feature_fields` включает саванну, `feature_bathhouse` — равнины и тайгу, `feature_water` — леса/реки/болота. Сохранять независимые политики.
- Зимний кандидат N3: `WinterEncounterSpawns` и `WinterPalace` несколько раз создают одинаковый `winter_forest` TagKey. `FrozenShip` отдельно проверяет точные vanilla frozen_ocean/deep_frozen_ocean; не подменять его расширяемым тегом, пока не доказана эквивалентность.

## N2/N3/N7/N8: единый доступ Java к нативным тегам
- N1 CI [47544178252](https://github.com/Deserag/slavic-myths/actions/runs/47544178252): contract и clean Java 21 build PASS.
- N2 inventory CI [47544498342](https://github.com/Deserag/slavic-myths/actions/runs/47544498342): self-test, native parity PASS; 91 biome tags, 88 biome modifiers, 4 custom biomes, 42 structures (225 resource JSON), 134 Java candidate lines; 16 sets of equal tag payloads, no unresolved local references printed. Full build of that run was in progress.
- [x] Кодовый срез: `world/biomes/BiomeTagCatalog.java` — 17 именованных native tag keys, неизменный порядок 5 групп навигации и общий convention `spawn_<entity path>` для 5 морских боссов.
- [x] Мигрированы 13 Java-файлов: HuntSpawns, BossAnchors, LargeCampStructure, NavigationManager, MarineEncounterSpawns, MorovoyArenaWorldgen, AncestorShrinePiece, NochnitsaContent, DogheadContent, SivkaExploration, WolfEncounter, WinterEncounterSpawns, WinterPalace. Публичные BIOMES/FORESTS aliases сохранены. Зимняя habitat priority OCEAN → FOREST → LAND не менялась.
- [x] Устранена зависимость нового world/biomes модуля от navya: NetherPresetAccess в world/biomes, старый NavyaPresetAccess оставлен как совместимый дочерний интерфейс; mixin class и его callback неизменны.
- [ ] Проверить CI нового среза, затем пройти оставшиеся прямые Biomes/ResourceLocation/Tag predicates из inventory и классифицировать: точные vanilla правила, независимые native tags, специфичные encounter rules. Не переносить AccessoryEvents: зона ответственности Codex. Не объединять отличающиеся или независимо переопределяемые JSON.
- [ ] Завершить карту регионов (N2–N10) и runtime проверку. Java compilation / new contract gate NOT_RUN на момент этого коммита.

## N2–N10: завершение кодовых региональных политик
- CI `c2b88c1` [47544498342](https://github.com/Deserag/slavic-myths/actions/runs/47544498342) и `f85fcda` [47544886835](https://github.com/Deserag/slavic-myths/actions/runs/47544886835): clean build и static gates PASS.
- Полный артефакт worldgen-biomes из первого inventory прочитан: 134 candidate lines в 81 Java-файле, 16 групп равных tag payload, 0 unresolved local biome references. 13 Java tag adapters уже мигрированы. Остальные прямые проверки классифицированы: exact vanilla IDs, vanilla/NeoForge tags, native structure.biomes(), custom keys и специальные локальные encounter policies.
- [x] Объединены повторяющиеся compound predicates: 3 точных vanilla badlands в 4 consumers, vanilla forest/taiga в KurganSurface (2 места), VolkolakStory, LargeSiteJobs; ocean/river в MarineEncounterSpawns и LargeSiteJobs. Не заменять их NeoForge tags.
- [x] SettlementClimate: четыре одинаковых климатических порога для естественной и ручной генерации/QA поселений, строго < .25F и > 1F, старые строковые palette IDs сохранены. Offline numerical regression сравнивает старые float/double выражения.
- [x] NetherEncounterSpawns: типизированные ResourceKey<Biome> вместо повторяющихся строк (9 wilderness, два набора по 3 для posad). Нет holder key — false как ранее; не подменять exact set расширяемым tag. NetherOreFeature использует общие custom biome paths, при этом сохранён прежний path-only comparison и multiplier.
- [x] Расширен parity gate на configured/placed features, structure sets, world presets, noise settings и dimensions; native data не изменялись.
- [ ] CI этого среза и отдельная runtime acceptance. Не объявлять весь этап завершённым до получения результата и записи.
- [x] Не тронуты AccessoryEvents, RuneEffects, экипировка/предметы, HUD, creative inventory. Никаких изменений в баланс, веса спавна, шансы/seed/salt, геометрию, правила конкретных боссов. Два content alias изменения ранее отмечены для координации с Codex.
- Следующий шаг: проверить CI, закрыть кодовые N2–N9 и оставить runtime N10 как NOT_RUN до отдельного разрешения, затем перейти к архитектуре структур по заданию владельца. Подробная карта: [WORLDGEN_BIOME_MAP.md](WORLDGEN_BIOME_MAP.md).
