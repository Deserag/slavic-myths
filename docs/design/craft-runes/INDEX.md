# Каталог крафтовых рун и индивидуальных чертежей (#102)

> 15.12.2026: актуальный визуальный источник для G01 — [одобренные рунические камни #602](../../implementation/rune-art-g01/README.md). Старые SVG и описания предметных пиктограмм ниже исторические; состав и ID сохранены.

> Исполнительное уточнение 20.10.2026: прямое поручение владельца «все нравится,
> приступай к реализации» и последующее замечание о полном охвате заменяют
> ограничение четырьмя пилотами. Внедрена вся серия 24+4 в .38; личная игровая
> приёмка ещё не выполнена. Редкие flight/death/berserker/rare_protection имеют
> рецепты восстановления из трёх фрагментов, без заготовок I–IV; это отдельная
> ветка вне настоящего каталога. Не считать их отсутствующими рецептами.


[Общие требования I–V](../CRAFT_RUNE_ART_STANDARD.md) · [I–II source refs](../../RUNES_REWORK_1.3.4.2.md) · [III–IV source refs](../../implementation/tool-runes-iii-iv/spec/docs/03_VISUAL_BLUEPRINTS.md)

**24 предмета с реальными рецептами** `slavicmyths:rune_crafting`. SVG — художественные pixel-grid схемы, НЕ текущие PNG и НЕ готовые игровые assets.

## Уровень I

| Название и item ID | Смысл рисунка | Чертёж | Рецепт | Реальные model / PNG |
|---|---|---|---|---|
| Сила `slavicmyths:rune_strength` | скрещённые клинки | [SVG](blueprints/strength.svg) | [`rune_rework_strength.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_strength.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_strength.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_strength.png) |
| Быстрота `slavicmyths:rune_speed` | пара стрел | [SVG](blueprints/speed.svg) | [`rune_rework_speed.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_speed.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_speed.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_speed.png) |
| Стойкость `slavicmyths:rune_resilience` | щит | [SVG](blueprints/resilience.svg) | [`rune_rework_resilience.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_resilience.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_resilience.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_resilience.png) |
| Огонь `slavicmyths:rune_heat` | пламя | [SVG](blueprints/heat.svg) | [`rune_rework_heat.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_heat.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_heat.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_heat.png) |

## Уровень II

| Название и item ID | Смысл рисунка | Чертёж | Рецепт | Реальные model / PNG |
|---|---|---|---|---|
| Сокрушение `slavicmyths:rune_crushing` | удар и трещина | [SVG](blueprints/crushing.svg) | [`rune_rework_crushing.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_crushing.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_crushing.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_crushing.png) |
| Ветер `slavicmyths:rune_wind` | спираль ветра | [SVG](blueprints/wind.svg) | [`rune_rework_wind.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_wind.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_wind.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_wind.png) |
| Кровь `slavicmyths:rune_blood` | капля | [SVG](blueprints/blood.svg) | [`rune_rework_blood.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_blood.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_blood.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_blood.png) |
| Крепость `slavicmyths:rune_fortitude` | башня | [SVG](blueprints/fortitude.svg) | [`rune_rework_fortitude.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_fortitude.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_fortitude.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_fortitude.png) |

## Уровень III

| Название и item ID | Смысл рисунка | Чертёж | Рецепт | Реальные model / PNG |
|---|---|---|---|---|
| Ответный удар III `slavicmyths:rune_counterstrike_iii` | щит и обратная стрела | [SVG](blueprints/counterstrike_iii.svg) | [`rune_rework_counterstrike_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_counterstrike_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_counterstrike_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_counterstrike_iii.png) |
| Охотник III `slavicmyths:rune_hunter_iii` | лук и цель | [SVG](blueprints/hunter_iii.svg) | [`rune_rework_hunter_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_hunter_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_hunter_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_hunter_iii.png) |
| Последний рубеж III `slavicmyths:rune_last_stand_iii` | сердце под защитой | [SVG](blueprints/last_stand_iii.svg) | [`rune_rework_last_stand_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_last_stand_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_last_stand_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_last_stand_iii.png) |
| Глубины III `slavicmyths:rune_depths_iii` | глубинные пласты | [SVG](blueprints/depths_iii.svg) | [`rune_rework_depths_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_depths_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_depths_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_depths_iii.png) |
| Шахтёр III `slavicmyths:rune_miner_iii` | кирка | [SVG](blueprints/miner_iii.svg) | [`tool_rune_miner_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_miner_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_miner_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_miner_iii.png) |
| Землекоп III `slavicmyths:rune_excavator_iii` | лопата | [SVG](blueprints/excavator_iii.svg) | [`tool_rune_excavator_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_excavator_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_excavator_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_excavator_iii.png) |
| Земледелец III `slavicmyths:rune_farmer_iii` | мотыга и росток | [SVG](blueprints/farmer_iii.svg) | [`tool_rune_farmer_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_farmer_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_farmer_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_farmer_iii.png) |
| Лесоруб III `slavicmyths:rune_lumberjack_iii` | топор и ель | [SVG](blueprints/lumberjack_iii.svg) | [`tool_rune_lumberjack_iii.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_lumberjack_iii.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_lumberjack_iii.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_lumberjack_iii.png) |

## Уровень IV

| Название и item ID | Смысл рисунка | Чертёж | Рецепт | Реальные model / PNG |
|---|---|---|---|---|
| Несокрушимость IV `slavicmyths:rune_unbreakable_iv` | двойной щит | [SVG](blueprints/unbreakable_iv.svg) | [`rune_rework_unbreakable_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_unbreakable_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_unbreakable_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_unbreakable_iv.png) |
| Перунова ярость IV `slavicmyths:rune_perun_rage_iv` | молния и молот | [SVG](blueprints/perun_rage_iv.svg) | [`rune_rework_perun_rage_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_perun_rage_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_perun_rage_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_perun_rage_iv.png) |
| Дух леса IV `slavicmyths:rune_forest_spirit_iv` | древо | [SVG](blueprints/forest_spirit_iv.svg) | [`rune_rework_forest_spirit_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_forest_spirit_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_forest_spirit_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_forest_spirit_iv.png) |
| Мастерство IV `slavicmyths:rune_mastery_iv` | наковальня | [SVG](blueprints/mastery_iv.svg) | [`rune_rework_mastery_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/rune_rework_mastery_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_mastery_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_mastery_iv.png) |
| Шахтёр IV `slavicmyths:rune_miner_iv` | усиленная кирка | [SVG](blueprints/miner_iv.svg) | [`tool_rune_miner_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_miner_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_miner_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_miner_iv.png) |
| Землекоп IV `slavicmyths:rune_excavator_iv` | усиленная лопата | [SVG](blueprints/excavator_iv.svg) | [`tool_rune_excavator_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_excavator_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_excavator_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_excavator_iv.png) |
| Земледелец IV `slavicmyths:rune_farmer_iv` | мотыга и колосья | [SVG](blueprints/farmer_iv.svg) | [`tool_rune_farmer_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_farmer_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_farmer_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_farmer_iv.png) |
| Лесоруб IV `slavicmyths:rune_lumberjack_iv` | топор и лес | [SVG](blueprints/lumberjack_iv.svg) | [`tool_rune_lumberjack_iv.json`](../../../src/main/resources/data/slavicmyths/recipe/tool_rune_lumberjack_iv.json) | [model](../../../src/main/resources/assets/slavicmyths/models/item/rune_lumberjack_iv.json) · [PNG](../../../src/main/resources/assets/slavicmyths/textures/item/rune_lumberjack_iv.png) |

## Эталон прогрессии I–V

[Диаграмма I–V](TIER_PROGRESS_I_V.svg) — единый знак, возрастающая сложность рамки; V пока не игровой предмет.

## Заготовки (ингредиенты, а не руны с эффектами)

`blank_rune_1..4`: [I](blueprints/blank_rune_1.svg) · [II](blueprints/blank_rune_2.svg) · [III](blueprints/blank_rune_3.svg) · [IV](blueprints/blank_rune_4.svg). Рисунок готовой руны и рисунок заготовки нельзя смешивать.

## За пределами этой подзадачи

Legacy `thunder/forest/midday/shadow/protection/life`; отдельно приобретаемые `mining_1/mining_2/fortune_1`; сюжетные, редкие и боссовые руны — не объявлять крафтовыми только потому, что они есть в `Runes.IDS` или Creative.

## Проверки перед изготовлением production PNG

**Уточнение владельца 20.10.2026:** пары `farmer_iii/iv` и `lumberjack_iii/iv`
первыми требуют доработки концепта: главный знак — соответственно **мотыга**
и **топор**, одинаково узнаваемые на III и IV. Колосья/дерево — вторичные детали.
Существующие SVG IV не считать принятыми; план пилота — эти четыре иконки,
только после отдельного исполнительного поручения, затем A/B и ручная приёмка.

Для каждой схемы: проверить фактические `item ID`, `recipe`, `RuneBase.tier/material`, текущие `textures/item`, `models/item` и генераторы; сделать production A/B 1× и 3× nearest, проверить инвентарь, вид в руке и наковальню. Уровень V — только художественный резерв, новые предметы в этой задаче не создаются.

Исходники: `src/main/java/org/slavicmyths/content/runes/Runes.java`, `RuneFoundation.java`, `AdvancedRuneRules.java`, `tools/ToolRuneRules.java`, `src/main/resources/data/slavicmyths/recipe/`.
