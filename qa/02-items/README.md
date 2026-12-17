# Предметы и инструменты

- Рецепты и ингредиенты
- Добыча
- Расходуемые предметы
- Прочность
- Мультиинструменты 3×3
- Хранение

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

## Серия ECO: рецепты, добыча, прогрессия, экономика

Workflow `qa-economy.yml`: четыре независимых статических аудита и пять нативных GameTests. Рецепты: JSON, схема, ключи, количества, регистрация в live RecipeManager, ссылки на предметы и теги, кухни и сетки кузнеца. Добыча: таблицы, ссылки, условия и функции; без фактических бросков Fortune/Silk Touch. Прогрессия: граф достижений, критерии, награды, ручные триггеры; без полного прохождения. Экономика: статические источники и кандидаты на прибыльную обратную конверсию; Java-награды, обмен, растения и worldgen требуют отдельного подтверждения. Артефакты: `qa/output/economy/`. PASS статического анализа не означает прохождение всех ECO-001..015.

## CIV: небоевые игровые механики

`qa-civil-systems.yml` — 10 нативных GameTests: лечебные рецепты, знахарский стол, катализатор, применение лечения/очищения и отваров, первый ритуал, гражданские торговые предложения и уровни, режимы инструментов Чуди и геометрия 3×3. Проверка 3×3 пока не включает полный цикл разрушения блоков и выпадения добычи; торговля проверяется на MerchantOffer, а не через TCP-клиент. Оружие, боевые сборки и модели вне scope.

## RES: native resource harvesting

`qa-resource-gameplay.yml` adds nine native tests: nine ores with normal/Fortune III/Silk Touch loot, silver conservation and crafting, and four actual 3x3 harvesting cases (pickaxe/shovel, wall/floor), checking drops, tool wear and untouched neighboring blocks. Initial run required; no release acceptance inferred.

## FARM-HOME: agriculture and household storage

`qa-homestead.yml` adds 10 native tests: 13 crop planting/seed consumption/maturation/sickle cycles, 3x3 fertilizer and watering, capped grain Fortune, raspberry and hops two-part harvests, sack quick move, barrel filtering and NBT, drying continuation from saved progress, and shelf/rack rotation/part destruction with exact drops. Native fixtures are not a full survival journey or real client GUI proof. Initial run: https://github.com/Deserag/slavic-myths/actions/runs/50034002112.

## FURNITURE: noncombat furniture and decorative crafting

`qa-furniture.yml` adds 8 native GameTests: noncombat furniture registry, orientation, shapes and fireproof materials; shelves and supports; table pairing; wardrobe halves and survival destruction; seat exclusivity and cleanup; table food persistence and drop conservation; crate inventory quick move and reload; 45 wood inputs × 16 carving patterns and actual menu consumption/full inventory/close. Weapon racks, training dummies and battle signals intentionally excluded. Not a visual audit or a real TCP client GUI test.
