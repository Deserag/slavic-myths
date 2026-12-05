# Worldgen architecture — чек-лист и handoff

Рабочая ветка: refactor/worldgen-architecture. Интеграция: refactor/architecture-audit.
Исходный HEAD: 0e31bb992b6bfac2fccf86d9c9a939045a1f9469. Целевой стандарт: [ARCHITECTURE_STANDARD.md](ARCHITECTURE_STANDARD.md).
Перед продолжением прочитать AGENTS.md и этот файл. Не переходить в ветку Codex refactor/weapon-architecture, не менять оружие, броню, предметы, руны, HUD, творческие вкладки.
Не смешивать архитектуру с изменением баланса/генерации; ID, datapack paths, seeds, salts, spawn rules, save keys и параметры сохранять.
Общие файлы: минимальные изменения только в части worldgen; не переносить целиком классы, в которых Codex меняет предметы.

## Этап 1. Биомы и региональные особенности
- [x] Инвентаризация Git tree: четыре собственных biome JSON (navya_grove, black_cinder, lost_halls, burning_islands); отдельный зимний тестовый preset slavic_winter; теги и biome modifiers для регионов обычного мира.
- [x] Кодовый срез N1: единый NetherBiomeCatalog — четыре стабильных ResourceKey и климатические точки; общий appendToPreset. Сохранены четыре существующих подписчика ServerAboutToStartEvent и порядок их подключения; не менялся алгоритм выбора биома и идемпотентность NetherParametersMixin.
- [x] N1: clean build и regression gate (CI) PASS.
- [ ] N1-runtime: Nether climate/preset parity, missing holder, повторный запуск сервера, vanilla biome selection, одинаковые seed/chunks. До игровой проверки не считать этап полностью принятым.
- [x] N2: леса, тайга, равнины, болота, реки — проанализировать woodland/core/feature tags, modifiers, Java predicates и карту дублирования.
- [x] N3: зима — winter_land/forest/ocean/regions, геология, тестовый preset; исключить смешение обычного мира и тестового.
- [x] N4: пустыня — правила деревьев, пустынных колодцев, храмов и генерации.
- [x] N5: саванна/степь — теги растительности, ресурсов и региональных спавнов; не менять вероятности.
- [x] N6: каменистые пустоши — ограничения биомов и ресурсов.
- [x] N7: морские и водные биомы — океаны, реки, берег, водные структуры.
- [x] N8: нижний мир — карта tag/modifier, связь навигации и особых областей; не менять климат, геометрию, спавн.
- [x] N9: свести региональные определения к одному логическому каталогу: общий API, данные в существующих native tags/modifiers, раздельные политики (не объединять теги с одинаковым текущим составом, если у них независимая datapack-семантика).
- [x] N10-static: resource JSON parity и статические контракты всех регионов.
- [ ] N10-runtime: разрешение тегов в загруженной игре, biome selection, worldgen и dedicated; метрики до/после при отдельном разрешении игрового запуска.

## Последующие этапы
- [x] Единый каталог и архитектура native структур/сооружений — кодовый этап и CI PASS; [WORLDGEN_STRUCTURE_CHECKLIST.md](WORLDGEN_STRUCTURE_CHECKLIST.md).
- [ ] Игровая приёмка native структур (seed/locate/save/load/GameTests) — NOT_RUN.
- [x] Подземелья и испытания — код и final CI PASS; [WORLDGEN_DUNGEON_CHECKLIST.md](WORLDGEN_DUNGEON_CHECKLIST.md).
- [ ] СЛЕДУЮЩИЙ КОДОВЫЙ ЭТАП: геология/руды и природные ресурсы.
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
- [x] Получен отчёт CI; Java candidates классифицированы, явные дубли мигрированы в `world/biomes`.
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
- [x] CI нового среза PASS; оставшиеся прямые Biomes/ResourceLocation/Tag predicates классифицированы. AccessoryEvents оставлен Codex; разные native tags сохранены.
- [x] Карта регионов завершена, Java compilation / contract gate этого среза PASS. Runtime отдельно в N10-runtime.

## N2–N10: завершение кодовых региональных политик
- CI `c2b88c1` [47544498342](https://github.com/Deserag/slavic-myths/actions/runs/47544498342) и `f85fcda` [47544886835](https://github.com/Deserag/slavic-myths/actions/runs/47544886835): clean build и static gates PASS.
- Полный артефакт worldgen-biomes из первого inventory прочитан: 134 candidate lines в 81 Java-файле, 16 групп равных tag payload, 0 unresolved local biome references. 13 Java tag adapters уже мигрированы. Остальные прямые проверки классифицированы: exact vanilla IDs, vanilla/NeoForge tags, native structure.biomes(), custom keys и специальные локальные encounter policies.
- [x] Объединены повторяющиеся compound predicates: 3 точных vanilla badlands в 4 consumers, vanilla forest/taiga в KurganSurface (2 места), VolkolakStory, LargeSiteJobs; ocean/river в MarineEncounterSpawns и LargeSiteJobs. Не заменять их NeoForge tags.
- [x] SettlementClimate: четыре одинаковых климатических порога для естественной и ручной генерации/QA поселений, строго < .25F и > 1F, старые строковые palette IDs сохранены. Offline numerical regression сравнивает старые float/double выражения.
- [x] NetherEncounterSpawns: типизированные ResourceKey<Biome> вместо повторяющихся строк (9 wilderness, два набора по 3 для posad). Нет holder key — false как ранее; не подменять exact set расширяемым tag. NetherOreFeature использует общие custom biome paths, при этом сохранён прежний path-only comparison и multiplier.
- [x] Расширен parity gate на configured/placed features, structure sets, world presets, noise settings и dimensions; native data не изменялись.
- [x] CI этого среза: worldgen-contract и Settlement climate numerical regression PASS.
- [x] Финальный clean build этого среза: PASS (47545489819); runtime acceptance NOT_RUN.
- [x] Не тронуты AccessoryEvents, RuneEffects, экипировка/предметы, HUD, creative inventory. Никаких изменений в баланс, веса спавна, шансы/seed/salt, геометрию, правила конкретных боссов. Два content alias изменения ранее отмечены для координации с Codex.
- Следующий шаг: проверить финальный clean build `7f3ab2e`; при PASS кодовый этап биомов закрыт, runtime N1/N10 остаётся NOT_RUN до отдельного разрешения. Далее — архитектура структур по заданию владельца. Подробная карта: [WORLDGEN_BIOME_MAP.md](WORLDGEN_BIOME_MAP.md).

## Handoff: состояние на 2026-12-05
- Кодовый HEAD: `7f3ab2e7b434004b63dbd3eaa6ad0c1548c9315f`; четыре кодовых коммита относительно исходного HEAD, 48 файлов (40 production Java), 0 изменений src/main/resources.
- [CI финального кода 47545489819](https://github.com/Deserag/slavic-myths/actions/runs/47545489819): три статических контракта, inventory self-test, parity PASS; numerical regression PASS (200026 сравнений); clean build IN_PROGRESS на момент записи.
- Расширенный inventory: 465 native JSON (91 tag, 88 modifier, 4 custom biome, 98 configured feature, 95 placed feature, 42 structure, 40 structure_set, 3 flat preset, 1 world preset, 2 noise settings, 1 dimension_type); 154 Java candidate lines; исходные JSON идентичны baseline. Candidate count не является метрикой производительности.
- Общие Content-файлы IslandsContent, HallsContent, NochnitsaContent, DogheadContent: изменения только biome/tag aliases и imports. При объединении с Codex сохранить его предметные изменения и наши алиасы. Интеграционную ветку не меняли.
- Кодовый рефакторинг N1–N9 реализован; не заявлять runtime parity, FPS/TPS или полную игровую приёмку без фактических проверок.

- 2026-12-05: финальный clean Java 21 build `7f3ab2e` PASS ([47545489819](https://github.com/Deserag/slavic-myths/actions/runs/47545489819)). Кодовый этап биомов закрыт, runtime N1/N10 отдельно. Начат этап структур.

- 2026-12-05: кодовый этап архитектуры native structures завершён, final `f34b366` CI [47547036536](https://github.com/Deserag/slavic-myths/actions/runs/47547036536) clean build и gates PASS. 42 type IDs, 31 saved piece IDs, 40 sets, 14 profiles, 540000 terrain comparisons. Игровая приёмка NOT_RUN. Далее — подземелья/испытания (генерация), см. structure checklist и map.

- 2026-12-05: dungeon refactor code HEAD `850bc60`; 4752 baseline plans, 444017 ordered terrain calls and 3000 smoke layouts PASS on earlier clean build. Final static/offline PASS; actual CompoundTag and final clean build pending. See dungeon checklist and map. Runtime NOT_RUN.

- 2026-12-05: dungeon code stage D1–D5 closed; final `850bc60` [47548634660](https://github.com/Deserag/slavic-myths/actions/runs/47548634660) clean build PASS, 4752 baseline plans, 444017 terrain calls, 3000 smoke layouts, 180 NBT fixtures/12060 assertions PASS. Runtime D6 NOT_RUN. Next geology/resources. 

- 2026-12-05: mineral catalog `a1a1728` clean build PASS; [CI 47557697587](https://github.com/Deserag/slavic-myths/actions/runs/47557697587) static gate FAIL because biome predicate moved to NetherMineral; gate now reads the actual owner. No native resource or generation algorithm changes. Next: verify corrected CI, then BogIron/Navya and native ore inventory. Runtime NOT_RUN.

- 2026-12-05: corrected mineral contract CI 47558070541 static job PASS; prior Java build PASS. G2: BogIronRules isolates sampling/geometry without changing random call order or replacement checks; NavyaProfile owns shared terrain bounds and exact biome-boundary blend (both geology and nature consume bounds). New GeologyRulesOffline and existing NavyaProfileCheck wired into CI. New build/offline status NOT_RUN until result; native ore and frozen deposits remain JSON-authoritative. Next: verify CI, map native features and remaining regional procedural generation. Runtime NOT_RUN.

- 2026-12-05: G3 native resource inventory includes seven frozen deposits (not just stone/cobblestone), seven named ordinary-world ore configurations and procedural geology. Native resources remain authoritative. Added read-only geology_inventory.py and CI report, [WORLDGEN_GEOLOGY_MAP.md](WORLDGEN_GEOLOGY_MAP.md). New inventory verification pending; d685a74 static PASS, final build pending. Next: classify regional procedural terrain and vegetation, then placement/search/templates; runtime NOT_RUN.

- 2026-12-05: G2 d685a74 [CI 47558302265](https://github.com/Deserag/slavic-myths/actions/runs/47558302265) clean build, numerical geology and Navya profile checks PASS; G3 native inventory static job 47558491805 PASS. G4: common deterministic noise extracted, original NavyaProfile.noise/CinderTerrain.height/path public facades retained. Cinder independent terrain profile and strict structure-reference guard (Halls/Islands/Nether minerals); special regional exception guards unchanged. Added exact numerical baseline test. New CI pending. Next: isolate vegetation planning/placement contracts, then structure placement/search/template lifecycle. Runtime NOT_RUN.

- 2026-12-05: G3 native resource inventory/clean build PASS (47558491805). G4 numerical and static gates PASS; final clean build 47558795800 pending. Prepared vegetation regression against actual pre-migration sources fa5f393: 2432 ordered plans across ten woodland species, giant pine, four swamp types, three Navya sizes and Cinder, including leaf distance/hanging/axis data and external woodland RNG. No vegetation production change in this test commit. Next: use baseline gate for shared leaf connectivity after G4 clean build.

- 2026-12-05: G4 a8b55cc final [CI 47558795800](https://github.com/Deserag/slavic-myths/actions/runs/47558795800) clean build, exact regional numerical and static gates PASS. G1–G4 geology code changes verified; runtime still NOT_RUN. V1 vegetation: baseline parity 47559055231 PASS (2432 ordered plans). Shared LeafConnectivity used in TreeShape and SwampTreeShape; retains existing cell equality, input directions, map order, six-face distance limit and per-species random calls. Navya tree roll selected by one pure method in both features. Updated direct javac scripts. New parity/clean build pending. Next: classify remaining vegetation placement, then structure placement/search/template jobs.

- 2026-12-05: V1 e0ffe4d ordered tree/RNG and Navya roll parity PASS (47559369723); clean build pending. P1 preparation: added actual ManualStructureRecords index/NBT fixture (negative chunk boundaries, replace/remove, stable snapshot and entry order, legacy bounds migration, invalid record filtering), wired to CI via existing offline Gradle init. No production changes in fixture commit. Next: verify V1 build and fixture, extract ordered footprint/slice grid and explicit template site catalog, retain lookup validation order.

- 2026-12-05: V1 final [CI 47559369723](https://github.com/Deserag/slavic-myths/actions/runs/47559369723) ordered 2432 tree plans, Navya 12-roll parity, resource static gate and clean build PASS. P1: shared ordered SiteFootprint for manual/large/template jobs, record indexing and Chud full-chunk clips; no changes to sorted preparation, specialized Chud section footprint, slice thickness or starting Y. TemplateSiteCatalog owns eight manual template paths and direct/swamp/underwater policy, all assets present in Git. Added actual MC footprint/template fixture; previous record NBT fixture included. New CI pending. Next: consolidate loaded-record search and explicit priority policy, preserving distinct native/manual search contracts; runtime NOT_RUN.
