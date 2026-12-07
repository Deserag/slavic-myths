# Локальная интеграция архитектурных веток — 2026-12-07

Целевая ветка: `refactor/architecture-audit` через отдельную локальную `integration/architecture-20261207`. Основание: поручение владельца объединить локально, затем опубликовать в Git. `main` и релизные ветки не затрагиваются.

| Источник | SHA до объединения | Ответственность |
|---|---|---|
| Текущий архитектурный checkout | `af7030f96` | Исходный аудит и региональные контракты оружия |
| Локальная консолидация оружия | `a7f867b50` | Шесть региональных пакетов `content/weapons`, HUD и каталог определений |
| `origin/refactor/weapon-architecture` | `2595ddc10` | Оружие, броня, аксессуары, руны и их item bootstrap |
| `origin/refactor/worldgen-architecture` | `ed393f7e4` | Сущности, боссы, встречи и worldgen; два заключительных коммита по зимним NBT схемам подтянуты отдельным merge |

При разрешении пересечений сохранены предметные фасады из ветки оружия и региональная раскладка оружия из локального среза. `BaseWeaponSpec` подключён к каноническому каталогу; новые слоты `sling_basic_shot`, `volcanic_flail_cast` и `shadow_knife_throw` перенесены в региональные HUD. Сущности, их AI/registry и мирогенерация взяты из ветки ChatGPT с узкими исправлениями ссылок на перемещённое оборудование. `WitchRune` как entity атаки Маринки оставлен в `entity/boss/bogatyr/marinka`; дублирующий путь среди item рун удалён. Исполнительные ветки не переписывались.

Локальная проверка: `gradlew compileJava --no-daemon` PASS; `git diff --cached --check` PASS; неразрешённых Git конфликтов и маркеров конфликтов в Java нет. Это проверка компиляции объединённого исходного дерева, не приёмка поведения. GameTests, клиент/сервер, старые сохранения, мультиплеер и FPS/TPS — NOT_RUN по поручению владельца пока отложить игровые проверки.

Следующий этап после публикации: проверить актуальный список открытых архитектурных задач на общей базе. Владение по `ARCHITECTURE_WORK_SPLIT.md`: Codex — предметные границы и оставшееся покрытие оружия; ChatGPT — сущности/боссы/worldgen. Никаких новых изменений боссов в этом срезе не вводилось.

## Продолжение интеграции

Ветка ChatGPT подтянута до `68b92f703`: завершён зимний срез и добавлены морские native контракты. Два конфликта в `WinterOwl` и `IceQueen` разрешены в пользу актуального entity исполнения; ссылка из нового `QueenEncounter` на перенесённый `WinterAccessories` исправлена узко. `compileJava --no-daemon` PASS после объединения. Пустынный source regression восстановлен нормализацией перемещённого импорта; `desert_execution_check.py` PASS (четыре исходных server body и 22 значения). Для базового оружия введён отдельный fixture точной реконструкции относительно общего `04cd7626a`; исторический fixture сохранён. `base_weapon_contract.py` PASS. Это статические проверки исходников; игровые запуски не выполнялись.

## Проверка первого корабля — причина сбоя локализована

CI 47776070366 failed at a stale string assertion requiring `items.renderStatic(`. The port `f19fec3537e2e1c7d83cfd7ad9c8c5d3c78cbf7c` explicitly replaced the inventory chest rendering with native BedBlock/CHEST block-entity rendering, preserving actual block states; the helm already used block-textured eight-spoke geometry. Production renderer unchanged. The static audit now asserts moving-only palette, native bed/chest renderer dispatch, no inventory mesh fallback, geometry-version gate, exact eight-spoke wheel and stationary hull boundary, while retaining every hull/registry/asset check. CI pending. No game launch.

Confirmed exact-head [ship static audit 47786769100](https://github.com/Deserag/slavic-myths/actions/runs/47786769100) SUCCESS on 38ef1dd. Remaining integrated architecture workflow 47786769209 still fails the separate exact desert weapon execution regression (Codex ownership). No combined acceptance or runtime result claimed.
