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
