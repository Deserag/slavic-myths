# Биомы и региональные политики — карта архитектуры

Ветка refactor/worldgen-architecture. Scope: архитектура биомов; не переписывать генерацию структур, руды, лут или AI под видом классификации.

## Канонические владельцы
| Что | Источник истины |
|---|---|
| Регистрация 4 custom biome IDs, climate points и preset adapter | `world/biomes/NetherBiomeCatalog.java`, `NetherPresetAccess.java` |
| Состав custom biomes и их эффекты, spawns/features | `data/slavicmyths/worldgen/biome/*.json` |
| Членство региональных тегов (включая override semantics) | `data/*/tags/worldgen/biome/**.json` |
| Java-доступ к используемым native тегам | `world/biomes/BiomeTagCatalog.java` |
| Повторяющиеся compound vanilla predicates | `world/biomes/BiomePolicies.java` |
| Климатический выбор palette поселений | `world/biomes/SettlementClimate.java` |
| Модификаторы, weights, feature order, structure placement | Нативные JSON в `data/*/neoforge/biome_modifier`, `worldgen` |
| Уникальная геометрия, правила размещения и поведения | Владельцы регионального контента, на следующих этапах |
| Аудит | `tools/refactoring/biome_inventory.py` + три статических contract gates + offline climate regression |

## Региональная матрица
| Регион | Native data / Java policy | Сохранённая особенность |
|---|---|---|
| Леса, равнины, тайга | woodland_*, worldgen/core_*, feature_*; BiomeTagCatalog; BiomePolicies | woodland_forest и core_forest различаются; NeoForge forest/taiga не равны vanilla |
| Болота, реки | woodland_swamp/river, core_swamp/river, feature_water, has_bog_iron | SwampNatureFeature, WaterSpawns, WaterSpirit используют точный SWAMP, SwampCommands — NeoForge IS_SWAMP; frozen_river только в соответствующих тегах |
| Зима | winter_forest/land/ocean/regions; winter_trial_dungeon; winter_geology; slavic_winter preset | Encounter priority OCEAN → FOREST → LAND; FrozenShip exact FROZEN_OCEAN / DEEP_FROZEN_OCEAN, не расширяемый тег; отдельный opt-in тестовый preset |
| Пустыня | date_palm/tamarisk, replace_desert_wells, desert structures; vanilla Biomes.DESERT | Точный vanilla key уже канонический, не расширять до новых сухих биомов |
| Саванна | core_savanna, savanna_trial_dungeon, savanna_* rare/secondary, vegetation/ores modifiers | Специфичные habitat lists, weights и placement checks; совпавшие теги независимы |
| Каменистые пустоши | has_structure/badlands_*, malachite_kingdom, basilisk_temple; BiomePolicies | Три exact vanilla IDs в четырёх consumers, не расширять до NeoForge tag |
| Морские биомы | spawn_* five boss tags, vanilla ocean/river/deep ocean; BiomeTagCatalog | Dynamic tag convention сохранён; океан, глубокий океан, река — разные политики |
| Нижний мир | 4 custom biome JSON, nether_mineral_biomes, nether_structure_biomes, nether_posad_biomes, ancestor_shrine_biomes; NetherBiomeCatalog | Exact wilderness/posad sets, path-only ore comparison, climate masks and lifecycle без изменения |
| Поселения | SettlementClimate | cold при <0.25, warm при >1, иначе temperate; те же имена palette |

## Что не следует объединять
- Равные payloads (16 групп в baseline) не означают равные контракты: datapacks могут отдельно менять каждый тег. Не использовать один старый policy tag как alias другого.
- Native structure.biomes() — authoritative structure-specific policy; не заменять глобальным Java-списком.
- Vanilla exact key / vanilla tag / NeoForge tag — разные API и множества.
- Особые likelihood/precipitation, высота, рельеф, spawn difficulty и random sequence принадлежат конкретным механикам, не глобальному менеджеру биомов.
- AccessoryEvents и RuneEffects принадлежат Codex; не менять здесь.

## Проверка
Исходный snapshot 0e31bb992b6bfac2fccf86d9c9a939045a1f9469. CI inventory первого прогона: 91 тег, 88 модификаторов, 4 custom biome JSON, 42 structure JSON, 134 строки в 81 Java-файле, 0 unresolved local biome refs, 16 equal-payload groups. JSON parity охватывает исходные файлы и расширенный набор features/presets/dimensions. Финальные результаты CI и runtime статус фиксируются в WORLDGEN_CHECKLIST.md.
