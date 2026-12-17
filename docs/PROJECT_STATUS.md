# Состояние Slavic Myths — подготовка альфы

**Обновление 17.12.2026:** наполнение новым контентом приостановлено; приоритет — документация, Книга сказаний, исправление дефектов и QA. Ветка `release` создана отдельно на исторической базе `9ec5cf7`; перенос принятой сборки ещё не выполнялся. [Руководство игрока](PLAYER_GUIDE.md), [аудит книги](TALE_BOOK_AUDIT.md).

Рабочая интеграционная ветка — `main` по последнему решению владельца. Ранее использованный исторический снимок: `e2d307b7508cd88bf449507521b260adee0d3025`. Актуальная навигация: [справочник игрока](player/README.md) и [реестр документации](DOCUMENTATION_MAP.md). Конфигурация [gradle.properties](../gradle.properties): Minecraft 1.21.1, NeoForge 21.1.255, Java 21, mod_version `2.6.1-ocean-accessories-20261121`. Номер в исходниках не означает публичный релиз или установку на ПК владельца.

## Текущие направления

| Направление | Подтверждённая основа / следующий контроль |
|---|---|
| Оружие, модели, HUD | [Актуальные группы и ID](player/ITEM_CATALOG.md), [исторический снимок вкладки](requirements/WEAPON_CATALOG_CURRENT.md), [группы HUD](refactoring/weapon-skill-icons/README.md), [визуальный аудит](technical-audit/full-weapon-visual). Сверять оставшиеся группы с последними коммитами и реальным вводом; не повторять принятые модели. |
| Броня, украшения, руны | [Визуальный стандарт](requirements/EQUIPMENT_VISUAL_STANDARD.md), [история архитектуры рун](refactoring/RUNE_ARCHITECTURE_COMPLETION.md), [броня и аксессуары](refactoring/EQUIPMENT_OWNERSHIP_COMPLETION.md). Проверять эффекты, бонусы сетов, совместимость, сохранения. |
| Край и Академия | [Код](../src/main/java/org/slavicmyths/entity), [интеграция референсов](design/END_BOSS_V4_INTEGRATION_20261214.md). Игровая приёмка по конкретным боссам и структурам; наличие исходника не означает приёмку. |
| Боссы и обычные существа | [Требования](requirements/03-MOBS-BOSSES.md), [исторический QA](qa/boss-audit-20261106/REPORT.md). Повторные проверки хитбоксов, движения, атак, смерти, эффектов и производительности. |
| Классы / RPG | [CLASS-REWORK-01 и зоны ответственности](../ARCHITECTURE_WORK_SPLIT.md), [архитектурный срез 07.12](refactoring/WEAPON_RPG_MAIN_20261207.md). Новый баланс согласовывается отдельно. |
| Мир, поселения и корабли | [Архитектурные требования](refactoring/ARCHITECTURE_STANDARD.md), [ограничения кораблей](SHIP_RESTART_LOCK_20261113.md), [проверки загрузки мира](WORLD_LOAD_QA_20261212.md). |
| Единый QA | Единый каталог и запускатор в [qa/](../qa/README.md), реестр исторических [результатов](../qa/results/verified.json) и [дефектов](../qa/results/defects.json). Текущий SHA проверять в Actions; наличие сценария не равно PASS. |
| Очистка документации | [ARCHIVE_INDEX.md](ARCHIVE_INDEX.md). Устаревшие пакеты вынесены; входы генераторов, лицензии и рабочие тесты сохраняются. |

## Подтверждённая техническая база

На коммите `9ec5cf7d26ba3a10ce951f580c76f52b6e9db27a` все пять опубликованных проверок завершились SUCCESS: [Production Java 21](https://github.com/Deserag/slavic-myths/actions/runs/49477850372), [Advancements](https://github.com/Deserag/slavic-myths/actions/runs/49477850391), [Unified classes](https://github.com/Deserag/slavic-myths/actions/runs/49477850477), [Academy rewards](https://github.com/Deserag/slavic-myths/actions/runs/49477850260), [End expansion](https://github.com/Deserag/slavic-myths/actions/runs/49477850313). Это результаты именно этого коммита, не сертификат текущего или будущего HEAD.

Для более новых коммитов проверять [GitHub Actions](https://github.com/Deserag/slavic-myths/actions). Локальную сборку, Minecraft и пользовательский профиль в ходе очистки не запускали; полная игровая приёмка не подтверждена. Не объявлять весь мод готовым по PASS CI.

## Где смотреть фактическое состояние

[GitHub Project №9](https://github.com/users/Deserag/projects/9), актуальные Issues/PR, текущий Git tree, конкретные проверенные артефакты и решения владельца. Старые статусы задач, ветки, номера версий и журналы не являются текущей очередью. [Предыдущая полная редакция](https://github.com/Deserag/slavic-myths/blob/e2d307b7508cd88bf449507521b260adee0d3025/docs/PROJECT_STATUS.md).
