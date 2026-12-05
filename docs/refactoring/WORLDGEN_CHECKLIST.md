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
