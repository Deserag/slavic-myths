# Карта документации и правила актуализации

Инвентаризация всех Markdown под docs на [095d138](https://github.com/Deserag/slavic-myths/commit/095d138ffe210894e6cc96d9fc204d68e4074136), 17.12.2026: **977 Markdown**, 2101 файлов всех форматов. [Машинный индекс](documentation_inventory.tsv) перечисляет каждый найденный Markdown. Это инвентаризация путей и ролей, а не построчная проверка всех исторических текстов. Новые документы карты не входят в базовый снимок.

## Приоритеты чтения

| Кто | Основной источник |
|---|---|
| Игрок | [PLAYER_GUIDE.md](PLAYER_GUIDE.md), [справочник игрока](player/README.md), Книга сказаний |
| Разработчик | [AGENTS.md](../AGENTS.md), [архитектура](ARCHITECTURE.md), [требования](requirements/README.md), текущий код |
| QA | [qa/README.md](../qa/README.md), [план](../qa/roadmap.md), [реестр](../qa/catalog.json), [результаты](../qa/results/verified.json), [дефекты](../qa/results/defects.json) |
| Релиз | [ALPHA_ACCEPTANCE.md](release/ALPHA_ACCEPTANCE.md), [VERSIONING.md](VERSIONING.md), [BRANCH_POLICY.md](BRANCH_POLICY.md) |
| История | [ARCHIVE_INDEX.md](ARCHIVE_INDEX.md), Git history, versioned specs and reports |

## Роли файлов

| Роль (индекс) | Количество | Как пользоваться |
|---|---:|---|
| WORKING_ENTRY | 28 | Входной рабочий документ или новый справочник; сверять конкретные факты с исходниками. |
| REFERENCE_REVIEW_BEFORE_USE | 338 | Тематические справки и рабочие материалы; перед использованием требуется сверка. |
| HISTORICAL_OR_VERSIONED | 108 | Историческая или явно версионная запись; не использовать как текущее руководство. |
| EVIDENCE_CHECK_SHA | 40 | Доказательства, баланс и отчёты; читать вместе с SHA, условиями и ограничениями. |
| DESIGN_OR_SPEC_CHECK_CURRENT | 434 | Спецификация или дизайн; не считать утверждение реализованной возможностью. |
| REQUIREMENT_CHECK_CURRENT | 29 | Требования; сохранять согласованные условия, но проверять дату и последнее поручение. |

## Папки

| Папка | Markdown |
|---|---:|
| Корневые файлы docs | 83 |
| [archive](archive/) | 1 |
| [armor-revision](armor-revision/) | 4 |
| [audio-review](audio-review/) | 17 |
| [badlands](badlands/) | 10 |
| [balance](balance/) | 14 |
| [basilisk](basilisk/) | 3 |
| [bayun](bayun/) | 23 |
| [bogatyr](bogatyr/) | 1 |
| [concepts](concepts/) | 85 |
| [design-review](design-review/) | 3 |
| [design](design/) | 137 |
| [earth-spirit](earth-spirit/) | 1 |
| [equipment](equipment/) | 1 |
| [firebird](firebird/) | 1 |
| [implementation](implementation/) | 51 |
| [integration](integration/) | 1 |
| [kurgan](kurgan/) | 7 |
| [kuzya](kuzya/) | 29 |
| [marine-rewards](marine-rewards/) | 1 |
| [marine](marine/) | 1 |
| [media](media/) | 3 |
| [mobs](mobs/) | 4 |
| [nochnitsa](nochnitsa/) | 1 |
| [ocean](ocean/) | 5 |
| [pesigolovtsy](pesigolovtsy/) | 2 |
| [plans](plans/) | 1 |
| [player](player/) | 11 |
| [port](port/) | 8 |
| [qa](qa/) | 3 |
| [quality](quality/) | 1 |
| [refactoring](refactoring/) | 69 |
| [release](release/) | 3 |
| [releases](releases/) | 14 |
| [requirements](requirements/) | 29 |
| [sivka](sivka/) | 2 |
| [spec-1.8.3](spec-1.8.3/) | 25 |
| [spec-1.8.5-final](spec-1.8.5-final/) | 1 |
| [spec-poloz-full-1.8.3.2](spec-poloz-full-1.8.3.2/) | 25 |
| [specs](specs/) | 209 |
| [swamp](swamp/) | 6 |
| [tasks](tasks/) | 50 |
| [technical-audit](technical-audit/) | 12 |
| [verification](verification/) | 11 |
| [weapon-tooltips](weapon-tooltips/) | 3 |
| [worldgen](worldgen/) | 4 |
| [znakharstvo](znakharstvo/) | 1 |

## Что обновлено, а что ещё нужно проверять

| Направление | Актуальный вход | Граница проверки |
|---|---|---|
| Предметы и экипировка | [каталог](player/ITEM_CATALOG.md), [руководство](player/EQUIPMENT.md) | Все группы и ID из TSV, не полный аудит механик каждого ID |
| Существа и боссы | [каталог](player/CREATURE_CATALOG.md), [встречи](player/ENCOUNTERS.md) | Nature/boss tags и справочные описания, не весь runtime registry или все тактики |
| Мир | [каталог](player/WORLD_CATALOG.md) | JSON биомов, структур и наборов, не измерение частоты и доступности |
| Классы | [деревья](player/CLASSES.md) | 93 исходных узла и 372 привязки, не боевой баланс |
| Ремесло и транспорт | [ремесло](player/CRAFTING.md), [транспорт](player/TRANSPORT.md) | Системные руководства, не каждый из рецептов и не все взаимодействия |
| Сюжет и книга | [прогрессия](player/PROGRESSION.md), [аудит](TALE_BOOK_AUDIT.md) | Наличие текста, выбранные цепочки и правила; сквозной survival и полнота фактов требуют проверки |
| Установка и выпуск | [установка](player/INSTALLATION.md), [приёмка](release/ALPHA_ACCEPTANCE.md) | Инструкции, не опубликованный кандидат |

## Регламент поддержания

1. При правке механики обновлять текущий справочник, Книгу сказаний и соответствующее требование, не переписывая историческую квитанцию.
2. Документировать точный ID, условия получения, управление, ограничения, сохранение и источник. Числа брать из текущей реализации, не из старой концепции.
3. Для статической инвентаризации сохранять SHA. Runtime подтверждать только конкретным тестом или ручной приёмкой.
4. Старые файлы не удалять: часть является входом сборки и проверок. См. [архив](ARCHIVE_INDEX.md), [проверки](TESTING.md).
5. При подготовке кандидата проверить внутренние ссылки, полноту RU/EN, отсутствие конфликтов и актуальность сведений. Новые предметы и системы пока не планируются; Энд остаётся авторским направлением.

## Проверка актуальных входов

17.12.2026 на `1c6bbde128fe9a0210940fb6bffe463991a83c7d` просмотрены 19 входных руководств (8 основных и 11 player). Извлечено 419 относительных ссылок на файлы/каталоги; для целей внутри docs и в корне репозитория отсутствующих путей не обнаружено. Пути вне docs проверялись адресно по каталогам исходников и QA; якоря, внешние URL и содержательная актуальность всех исторических файлов не проверялись. Два рецепта гуслей сверены с JSON; в управлении выявлено смешение исторического и текущего контракта, устранено в рабочем руководстве без изменения механики.

Автоматическая проверка текущих входных руководств (только относительные ссылки на существующие пути Git; без якорей, внешних URL, HTML и ссылок Markdown по идентификаторам):

```bash
python tools/audit_alpha_documentation.py --self-test
python tools/audit_alpha_documentation.py
python tools/audit_tale_localization.py --strict
```

[Alpha documentation checks](../.github/workflows/alpha-documentation.yml) запускает обе независимые статические проверки при изменении документов или языковых данных. Успех не заменяет проверку Книги сказаний и прогрессии в игре. Результат сверять по SHA в Actions; не считать добавление workflow доказательством PASS.
