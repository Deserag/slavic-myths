# Восстановленные технические входы — 15.12.2026

Эти файлы, несмотря на исторические пути в `docs/implementation` и `docs/audit`, являются входами инструментов, а не произвольными сырыми отчётами. Сохранять до отдельного согласованного переноса всех потребителей. Они восстановлены точными Git blobs из снимка до прежней очистки [`9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8`](https://github.com/Deserag/slavic-myths/tree/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8). Не перегенерировать исторический эталон из текущей реализации для получения PASS; новые художественные изменения проверять отдельным актуальным контрактом.

| Путь | Git blob SHA | Потребитель / назначение |
|---|---|---|
| [docs/implementation/weapons87/before-crossbow-tp-grips.zip](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/before-crossbow-tp-grips.zip) | `1959a8b758d60e8247c706924b40f3ff12755569` | verify_weapons87_crossbows.py — frozen source geometry |
| [docs/implementation/weapons87/unique-source-review/source-manifest.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/unique-source-review/source-manifest.json) | `95ec1daa552677b61750c62ec0bb1eedce88a8d4` | verify_weapons87_unique_keeps.py — original art file list |
| [docs/implementation/weapons87/continuation53/source-manifest.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/continuation53/source-manifest.json) | `d510e9f5a7bd837eff58cdb642b8557461d07052` | verify_issue217.py — P53 comparison baseline |
| [docs/implementation/weapons87/thrown-native-inputs.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/thrown-native-inputs.json) | `760a012b642451a5499262b05736a9159d1bbfc7` | Weapons87Thrown — archived/current flight transforms |
| [docs/implementation/weapons87/bow-native-inputs.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/bow-native-inputs.json) | `7f214158a55cb61f6e146bb6ce3778650b7d9269` | Weapons87Bows — native transforms |
| [docs/implementation/weapons87/fp-inputs.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/fp-inputs.json) | `c0a21601bc7a856c00f2c377b0bb958454b1dddc` | Weapons87FirstPerson — native transforms |
| [docs/implementation/weapons87/spear-native-inputs.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/spear-native-inputs.json) | `8458cfc829f87c7620b4c6c9888b1af9784d32ab` | Weapons87Spears — native transforms |
| [docs/implementation/weapons87/whip-native-inputs.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/whip-native-inputs.json) | `bf58981e558ffc59edd7ffdbdcded797fcc300be` | Weapons87Whip — native transforms |
| [docs/implementation/nether-creature-balance/NEW_NETHER_ENTITIES.tsv](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/nether-creature-balance/NEW_NETHER_ENTITIES.tsv) | `5cea7336b3a73ec4a195272adfe158abab5349e3` | Nether328Offline — nature/trait classification ledger |
| [docs/audit/creatures-1.9.8.1/CREATURES.csv](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/audit/creatures-1.9.8.1/CREATURES.csv) | `87b265fec3c777956777aa4bd0f4104c4f1e281a` | nether328_inventory.py and other creature audit tools — historical inventory |

Восстановление файлов не утверждает совместимость всех старых тестов с изменившимися моделями, пакетами Java или текущими версиями. Не запускались генераторы, которые изменяют ресурсы, и не выполнялся игровой клиент. Новые сырые отчёты сохранять вне Git. Удаление входов возможно только после проверки всех потребителей и утверждения замены.

Уточнение прохода 20: `crossbow-string-source.json` создаётся `verify_issue222_strings.py`, подтверждённого читающего потребителя не найдено. Ошибочно восстановленный файл снова исключён из рабочего дерева, оригинал доступен по [архивной ссылке](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/issue217/crossbow-string-source.json). Скрипт создаёт родительский каталог самостоятельно; контракт проверок не изменён.

### Проход 25 — дополнительные защищённые входы

| Путь | Git blob SHA | Назначение |
|---|---|---|
| [docs/implementation/skim-77/after/authored-rig.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/skim-77/after/authored-rig.json) | `540bb37c7f1f4667cee6429a9f0083d700eecf9a` | Авторский rig для генератора TrophySkimMesh |
| [docs/implementation/loot276-20261026/template-loot-markers.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/loot276-20261026/template-loot-markers.json) | `848cecfa2365ba73cb9dba9d263d6a1078beb6dc` | Зафиксированные маркеры контейнеров для loot276_l1_model |

Четыре крупных исторических pose-эталона не дублируются в рабочем дереве: tools/historical_pose_fixtures.py читает их из архивного Git commit с проверкой исходного blob SHA. Это не разрешение пересоздавать ожидаемые позы и не утверждение прохождения старых тестов.

### Проход 27 — измерения брони и rig Добрыни

| Путь | Git blob SHA | Назначение |
|---|---|---|
| [docs/implementation/armor287-20261026/comparison.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/armor287-20261026/comparison.json) | `57bec9a17a719f86fdc076a64afa10f1dfb7cb75` | Шесть независимых серверных замеров для Armor287Offline |
| [docs/verification/marinka-1.7.2/dobrynya_nikitich-rig.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/verification/marinka-1.7.2/dobrynya_nikitich-rig.json) | `0f0cbf7a391816913f3ebbcff57ce1e767058df2` | Исторический авторский rig копья для MarinkaChecks |

Оригиналы восстановлены без изменения чисел/геометрии. Исторический тест не считать приёмкой современной брони/модели.

### Проход 30 — исходные модели оружия и трансформации арбалетов

| Путь | Git blob SHA | Назначение |
|---|---|---|
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/before-pool_spear.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/before-pool_spear.json) | `2b65672f01d1c9ac5a0f28c6cbf841d432cff9af` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/before-trophy_kalin_sabre.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/before-trophy_kalin_sabre.json) | `0dc8b416ac5fa23b22749a2de54ea3a25f9aa600` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/before-victor_spear.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/before-victor_spear.json) | `ade2492420b28d68d2a4e860b215ddbcce32a323` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-pool_spear.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-pool_spear.json) | `09a89e460f46cd86e5f1df7220dff057231f6e9a` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-trophy_kalin_sabre.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-trophy_kalin_sabre.json) | `481fbbf5263d97baf21c353207b30e5006227b0a` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-victor_spear.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/blueprints/uniques-p20-p25/draft-victor_spear.json) | `bd83a8a8294ab8dccb08ae148745a12727785a8b` | Исходный/проектный чертёж для weapons87_unique_art.py |
| [docs/implementation/weapons87/owner-qa-20261022/before-12-crossbow-transforms.json](https://github.com/Deserag/slavic-myths/blob/9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8/docs/implementation/weapons87/owner-qa-20261022/before-12-crossbow-transforms.json) | `85c96e2fde7238689e7abe886cfe1b0ebf55e99e` | Независимый снимок 12 исходных трансформаций арбалетов |

Суммарно 97 368 байт. Исторический генератор не запускался. Современная модель не обязана совпадать с историческим художественным снимком после согласованного редизайна. Проверка конкретного старого контракта и отдельная проверка современной реализации — разные задачи.
