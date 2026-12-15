# Разбор инвентаризации репозитория — 15.12.2026

Снимок `b2d7c856f0651046928b2439bb25dc027eb5e352`. [Production Java 21 run 49487694152](https://github.com/Deserag/slavic-myths/actions/runs/49487694152): обе инвентаризации, clean build, проверка JAR и Java-экспорт weapon presentation успешно выполнены; итоговый gate FAIL на проверке палитры PNG, см. ниже. Артефакты: repository-tools-inventory #16853124806 и repository-data-inventory #16854097101.

## Инструменты

| Метрика | Число |
|---|---:|
| Tools | 2324 |
| Workflow | 119 |
| Буквальная или каталожная ссылка | 1712 |
| Слабое совпадение имени | 85 |
| Нет статического свидетельства | 527 |
| Существующие docs-кандидаты | 186 |
| Отсутствующие docs-кандидаты | 398 |
| Защищённые входы PASS | 21 (11 frozen) |

Нет статического свидетельства ≠ неиспользуемый инструмент. В группе 527: 431 Python, 85 Gradle, 5 PowerShell, 4 Java, 1 Markdown, 1 JS. Ручная проверка каждого не выполнена.

## Все 17 отсутствующих docs-кандидатов с прямой ссылкой CI/Gradle

| Путь под docs/ | Классификация |
|---|---|
| implementation/2.3.1-morovoy-raven-391 | Исторический фильтр push workflow; не прямой вход. Связанный старый bbmodel отсутствует в истории main по этому пути, старый visual gate не подтверждён. |
| implementation/armor88-full/after-native.json | Выход Armor88FullMeshes, создаёт parent |
| implementation/armor88-linen/after-native.json | Выход Armor88LinenMeshes, создаёт parent |
| implementation/book237 | Каталог вывода book-client |
| implementation/lost-halls-2.0.4/offline-logic.json | Выход LostHallsOffline, создаёт parent |
| implementation/rune-glow-104/native-armor-source.json | Выход RuneGlow104Meshes, создаёт parent |
| implementation/staff-audit-20261024 | Каталог вывода staff-client |
| implementation/weapon-visual-repair/client-dragon-final | Каталог вывода weapon-visual-client |
| implementation/weapon-visual-repair/client-mor-fix | Каталог вывода weapon-mor-client |
| implementation/weapons87/blueprints/p31-crossbow-recoil | Артефакты upload-artifact |
| implementation/weapons87/blueprints/uniques-p20-p25/ci-source-views | Артефакты upload-artifact |
| implementation/weapons87/continuation53/native-attributes.json | Выход Weapons87Native; добавлено создание parent |
| implementation/weapons87/final191/primary-native.json | Выход isolated weaponChecks |
| implementation/weapons87/issue217 | Каталог вывода issue217-client |
| implementation/weapons87/issue217/client-regression-first | Каталог вывода issue217-runtime |
| implementation/weapons87/owner-qa-20261022/ci-source-views | Артефакты upload-artifact |
| verification/bayun-book-final/registry-after.json | Выход RegistryAudit, создаёт parent |

Оставшиеся 381 кандидатов содержат ссылки из инструментов/тестовых источников, а не напрямую из Gradle/CI. Они требуют разделения на входы, выходы, исторические пути и динамические префиксы; не считать их подтверждёнными поломками.

## Все 12 неразрешённых tools-токенов с прямой ссылкой CI/Gradle

- `tools/boss-audit/REQUEST_ATTACK_POSES`, `REQUEST_CLIENT_PERFORMANCE`, `REQUEST_FULL_VISUAL_CAPTURE`, `REQUEST_MODEL_METADATA` — фильтры запуска по изменению файлов, не входы сборки.
- `tools/buyan-final-`, `tools/unified-class`, `tools/verify_posad_` — префиксы glob, не отсутствующие файлы.
- `tools/pharaohka-tests/org/slavicmyths/marine/{OceanZmey,StratimBird,Zhelva}GameTests.java` — старые пути фильтров. Новые пути уже добавлены в d0d5407; старые сохранены для исторической ветки.
- `tools/pesigolovtsy-runtime-resources`, `tools/stabilization269-resources` — отсутствующие srcDir опциональных профилей; история main для этих путей пуста. Не создавать фиктивные данные и не считать профиль проверенным без выполнения.

## Art и datapack

| Метрика | Значение |
|---|---:|
| Файлы art | 583 |
| Размер art (байты) | 136138277 |
| Кандидаты ссылок на art | 3162 |
| Группы одинаковых Git blobs с art | 28 |
| Datapack-файлы | 5803 |
| Выявленные ошибки JSON, включая повторные ключи | 0 |

Разбор 28 групп: 1 архивная копия desert preview, 3 пары исходников glass-breaking, 3 preview Tugarin, 4 альтернативы Tugarin, 2 preview Skim, 1 пара blocked/deferred JSON, 1 пара gasp, 1 пара wood impact, 1 лицензия Rusalka, 11 review-текстур курганов. Ссылки на audio и review присутствуют в манифестах и прежнем реестре очистки; совпадение содержимого не заменяет происхождение и утверждение. Все группы сохраняются, включая историческую копию desert preview, которую art/README.md явно сохраняет как evidence. Не удалять лицензии, исходные записи или утверждённые референсы на основании совпадения. 22 runtime-совпадения art включают комментарии, локализацию, переменные и лицензионные указатели, а не доказательство 22 загрузок art из игры.

## Weapon presentation: реальный FAIL

В run 49487694152 экспортированы 199 логических записей и 16 HUD-режимов. Python остановился на Flat skill palette: poloz_serpent_grasp. Локально прочитаны PNG из production JAR артефакта #16854720060 [успешного run 49487030117](https://github.com/Deserag/slavic-myths/actions/runs/49487030117), SHA cee7ece0b635e19ab96852abeaa30c7b0731f689. Compare cee7ece...653eded не содержит изменений HUD PNG или tools/weapon_skill_art.py. Из 163 имён строгого манифеста шесть не достигают прежнего порога 16 уникальных RGBA-значений. Измерения включают прозрачные пиксели.

| ID | RGBA-значений | Непрозрачных/полупрозрачных пикселей | PNG SHA256 |
|---|---:|---:|---|
| poloz_serpent_grasp | 15 | 656 | f93639ace1a3d1f94f2d5ab1677f6df94147661fb7ab48747f741391c61f4ef4 |
| poloz_whip_earth_rift | 14 | 723 | c319d4a8eeb73face2f94b13a77422bb2d1cabdbe92ab3b4e82d23cc67a26131 |
| poloz_whip_spikes | 12 | 633 | 79688a5f8b8ea7278ca8113dd00f18d6f736c56c24c24285f778319f90568d2d |
| finist_bow_homing_target | 11 | 617 | 23db79a7ce60e1a85a109540916b97aa3c7fc7f969fe4a7849e73ee5742110a2 |
| finist_bow_manual_aim | 15 | 664 | b7fb9b529e0093a9d68f150749855fcb16ac72f31a3f8b94c72154de9899e6ac |
| serpent_crossbow_serpent_bolt | 13 | 554 | 34356d37ba4e3622d3d4e4db0f830ad9510aa1186a45dfda6482204afe21a3d4 |

Все шесть 32x32, alpha extrema 0/255; идентичных PNG в просмотренном каталоге weapon_skills не найдено. Это нарушение существующего числового контракта, а не доказательство плохой читаемости в игре. Не ослаблять проверку и не перекрашивать согласованные иконки ради формального PASS в рамках очистки. Отдельная визуальная корректировка/согласование контракта остаётся задачей. Диагностический gate сохраняет FAIL, но сообщает все нарушения строгого manifest в одном JSON.

## Изменения и границы

В Weapons87Native создаётся выходной каталог; в LostHallsOffline используется java.exe только на Windows, java на других ОС. Исторический тест Weapons87Native остаётся рассчитанным на 68 ID. В data inventory добавлены HEAD и отдельный счётчик JSON. Book regression выполняется перед оружейным gate, диагностический артефакт доступен при FAIL. Новые реализации требуют CI. Код игры, данные эталонов и условия проверок не изменены; параллельный коммит рун сохранён. Полная совместимость всех старых инструментов и игровой QA не подтверждены.

### Устранение противоречия контракта (проход 24)

История Git подтверждает, что все шесть PNG были реализованы именно по согласованному листу в [df8d4e8](https://github.com/Deserag/slavic-myths/commit/df8d4e8deeb7acc5a73a76f18fba5f7935148181). Раздел «Вторая группа — часть 3» [документации согласования](../refactoring/weapon-skill-icons/README.md) фиксирует эти шесть ID и ограниченную палитру. Проверены Git blob SHA каждого PNG на снимке согласования и b7fa5b7: все совпадают. Поэтому общий порог 16 RGBA остаётся для остальных ресурсов; для шести точных SHA256 и измеренных значений в tools/weapon_skill_art.py введено явно документированное исключение, которое не распространяется на изменённый низкопалитровый PNG. Размер, прозрачность, площадь силуэта, отсутствие дубликатов, привязки и остальные условия не ослаблены. В отчёте отдельно выводится approved_low_palette. Игровая графика не изменялась. Это исправление конфликта с ранее согласованным художественным контрактом, а не утверждение игровой приёмки. CI нового HEAD не подтверждён до фактического завершения.

## Проход 27 — полный статический отчёт по буквальным docs-кандидатам

Снимок `dd19b48d610a2590e53b944cc1d0fe18523737e9`. [CI run 49490163142](https://github.com/Deserag/slavic-myths/actions/runs/49490163142), артефакт repository-tools-inventory #16855551242. Самопроверка и инвентаризация PASS. Все 393 кандидата получили категорию с файлами, строками и контекстом:
 
| Категория | Количество |
|---|---:|
| read-evidence | 169 |
| write-evidence-no-read-signal | 127 |
| archive-read-evidence | 4 |
| probe-evidence-no-read-signal | 5 |
| unclassified-literal | 88 |

В read-категории выделены 53 явных файловых пути (.json/.log/.bbmodel/.md/.csv) и 116 каталожных/иных префиксов. Все 53 просмотрены по строкам отчёта; проверено наличие в архивном tree: 46 доступны, 7 отсутствуют. Классификация консервативна: Python alias propagation и лексические Java/PowerShell строки могут связывать разные операции с одним литералом. Не считать отчёт полным графом достижимости.

### Разбор 53 файловых путей

Пути ниже относительно docs/. Они не являются списком разрешённых удалений.

| Группа | Файлы | Решение |
|---|---|---|
| Независимые входы (2) | implementation/armor287-20261026/comparison.json; verification/marinka-1.7.2/dobrynya_nikitich-rig.json | Восстановлены точными blobs и защищены |
| Недоступный исходник (1) | implementation/2.3.1-morovoy-raven-391/MOROVOY_RAVEN_WIP.bbmodel | Отсутствует в снимке, история main по пути пуста; не создавать фиктивный rig, старый gate не подтверждён |
| Недоступные старые журналы (6) | implementation/crossbow-1.9.7.5/BUILD_RUNTIME.log; implementation/reward-polymc-update/FINAL_BUILD_RUNTIME.log; implementation/runes-craft-iii-iv/BUILD_FINAL_DELIVERY.log; implementation/tool-runes-iii-iv/BUILD_FINAL.log; implementation/weapon-feedback/BUILD.log; implementation/weapon-visual-repair/BUILD.log | Читаются историческими install PS1; не имитировать BUILD SUCCESSFUL, не запускать установку |
| Исторические контракты и исходные снимки (10) | implementation/accessories-148/baseline.json; implementation/advancements-redesign/SOURCE.json; implementation/advancements-redesign/TREE.json; implementation/hell-patch1/source-manifest.json; implementation/hero-hud-90-v3/build-source-sha256.json; implementation/polymc-19745/source-before.json; implementation/runes-patch/OWNED_HASHES.json; maintenance/issue-43/TRACKED_ARTIFACTS.json; verification/sanctuaries-1.9.3/spring-blocks.json; verification/village-1.2.4-mapping.json | Оригиналы доступны в архивном снимке; старые версии, сравнения или генераторы требуют отдельного исторического checkout. Не восстанавливать только один файл сложного старого контракта ради ложного PASS. Spring-blocks ~5.88 MB, хранить в истории |
| Генерируемые и смешанные I/O (8) | implementation/creatures-79/source-inventory.json; implementation/feedback-20261024/recipe-audit.json; implementation/navya-grove/asset-manifest.json; implementation/nether-ores-2.0.x/native-loot.json; implementation/rune-glow-104/native-armor-source.json; implementation/weapons87/flail-motion-native.json; verification/firebird-1.6.1/resource-gates.json; verification/yaga-0.9.3.json | Отчёты/экспорты и исторические сценарии; возможны одновременно чтение и запись, а также ложный alias/lexical read. Не запускать старые генераторы на актуальных ресурсах автоматически |
| Историческая редактура документации (4) | implementation/classes3/REPORT.md; maintenance/issue-43/CLEANUP_TOTALS.json; maintenance/issue-43/FINAL_GATES.json; maintenance/issue-43/LOCAL_SIZES_BEFORE_AFTER.csv | Отчёты прежней задачи, не текущие входы игры; оригиналы в архиве |
| Исторические квитанции и gates (22) | implementation/audio-60/POLYMC_INSTALLATION.json; implementation/polymc-19762/installed.json; implementation/stabilization269-205-20261026/installation-receipt.json; verification/ancient-depths-1.5.3/polymc-installation.json; verification/armor-runes-1.3.3.json; verification/boss-reimplementation/gates.json; verification/boss-stage1-1.3.4.5.2.json; verification/classes-1.3.1-acceptance.json; verification/classes-1.3.1-resources.json; verification/classes-ui-1.3.2.3.json; verification/combat-fixes-1.3.4.4.json; verification/feedback-1.7.7/resource-gates.json; verification/feedback-1.7.9/resource-gates.json; verification/polymc-1.2.5-installation.json; verification/polymc-1.3.1-installation.json; verification/polymc-1.3.2.1-installation.json; verification/rare-runes-1.3.4.3.json; verification/rare-weapons-1.3.2.2-resources.json; verification/tugarin-1.3.4.5.1.json; verification/ui-1.7.8/resource-gates.json; verification/update-1.8.1/resource-gates.json; verification/weapons-1.3.2.1-resources.json | Снимки прежних локальных сборок, проверок и установок. Архив доступен, но эти данные не подтверждают сегодняшнюю сборку; не восстанавливать для запуска установки |

Итого 2 + 1 + 6 + 10 + 8 + 4 + 22 = 53. Остальные 116 read-префиксов, 88 неопределённых кандидатов и 525 инструментов без статического свидетельства требуют дальнейшего ручного анализа. Для 127 write-сигналов отсутствие read-сигнала не доказывает возможность удаления. Автоматически ничего не удалено.

На коммите 9349d7b все четыре основных CI завершились SUCCESS, на dd19b48 самопроверка и инвентаризации SUCCESS. Последующий полный CI ещё не подтверждён.

## Проход 28 — восстановление сборки актуального main

На c5a8aee (28 коммитов после ffe54c3, без расхождения истории) Production Java 21 #49514021660, Advancements, Unified classes и native End build остановились на compileJava: MarineBossRewards.java:64, несовместимость DeferredHolder<Block,MarineTrophyBlock> и DeferredHolder<Block,Block>. Тип закрытой карты HEADS расширен до DeferredHolder<Block,? extends Block>; регистрация, ID, шансы выпадения и блоки не изменены. Ветка refactor/repo-cleanup-infrastructure больше не найдена, архивную ветку не сливать. Результат исправления требует нового CI.

### Проход 29 — синхронизация проверки творческих вкладок

Production run 49513379816 на 98ebdc7: compile/build завершился, но verify_current_resources.py отклонил rune_strength с tab=runes, потому что список категорий отстал от CreativeCatalog.TABS. Проверка теперь строго извлекает литеральный список TABS из Java-источника, проверяет синтаксис и уникальность, отдельно разрешает hidden. Все проверки переводов и моделей сохранены. Изменения творческих вкладок, ID и игровые ресурсы не вносились. Результат нового CI требует подтверждения.

## Проход 30 — каталожные кандидаты актуального main

Инвентаризация run [49514021660](https://github.com/Deserag/slavic-myths/actions/runs/49514021660), SHA c5a8aee2c4bc5e11007831f47d36faa56947751f, артефакт #16866710300: 2429 tools, 121 workflow, 389 отсутствующих литеральных кандидатов, 165 read (51 конкретный файловый путь, 114 прочих каталожных/префиксных). Сверка всех 114 с полным Git tree `9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8`:

| Группа | Кандидаты | Есть каталог в архиве |
|---|---:|---:|
| implementation | 74 | 73 |
| verification | 38 | 38 |
| maintenance | 2 | 2 |
| Итого | 114 | 113 |

Отсутствует `docs/implementation/hell-height-176`. report_hell.py ожидает реальные vanilla-columns.json и candidate-columns.json с 20 нативными измерениями; их нельзя заменять искусственными данными. Нужен прежний артефакт измерений или новый отдельный QA. Наличие архива подтверждает возможность восстановления исторического каталога, не подтверждает полноту каждого входа или прохождение старого сценария на современном HEAD.

### Каталоги с CI-потребителями

| Каталог | Проверка и решение |
|---|---|
| implementation/materials-81/N98-T99 | verify_materials81_n98_t99.py требует исходный baseline, старые PNG и точную область изменений. Это исторический контракт; архив доступен, восстановление всей папки не докажет актуальный PASS. |
| implementation/trophy140-rework | verify_trophy140_rework.py требует protected-source.json и 14 pinned production blobs. Сверка на a22a3dd: 9 совпадают, 5 изменены (WorldBossModel, CursedVolkolakModel, UndergroundClient, PolozTrophyRenderer, PolozTrophy). Исторические хеши не обновлялись, архивный манифест не подменялся. |
| implementation/weapons87/blueprints/uniques-p20-p25 | weapons87_unique_art.py читает шесть before/draft моделей. Восстановлены оригиналы и внесены в protected-inputs. |
| implementation/weapons87/issue217 | verify_issue217.py читает уже восстановленный continuation53/source-manifest.json; issue217 — каталог вывода verification.json с mkdir. Исторический тест требует точный delta от P53. |
| implementation/weapons87/owner-qa-20261022 | weapons87_owner_qa.py читает before-12-crossbow-transforms.json. Восстановлен точный оригинал, выходной каталог создаётся скриптом. |

Ветки старых оружейных workflow, включая PR-триггеры, не отключены. Наличие чертежей не доказывает совместимость фиксированных исторических утверждений с современными моделями. По остальным 109 каталогам подтверждена архивная доступность либо её отсутствие, но полный разбор внутренних чтений каждого скрипта ещё не завершён. 524 инструмента без статического свидетельства сохранены. Навья (native-rigs.json, ~13.63 MB), курган241 (native-layouts[-before].json) и прежние baseline JSON рун/брони доступны в архиве: генераторы и измерения не запускать на актуальном main ради формального восстановления старого PASS.

Восстановленные семь входов — 97 368 байт; 32 защищённых пути, из них 22 frozen. Игровые ресурсы, тестовые утверждения и триггеры не изменялись. Полная совместимость исторических PR workflow остаётся открытой задачей.
