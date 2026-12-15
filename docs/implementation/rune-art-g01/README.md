# #602 G01 — крафтовые руны I–IV

Владелец 15.12.2026 одобрил третий, принципиально новый референс: простые округлые рунические камни с угловатыми прорезанными глифами. Ранее отвергнутые декоративные плитки и пиктограммы не используются. Исходный чат-референс: SHA-256 `95559a0ad00344f4ddcefb47018ad53edc69373993ba5d34d29d98f0d62fec1d`, 1774×887; полный исходный лист не перенесён в GitHub, вместо него сохранены 28 непосредственно извлечённых и адаптированных мастеров с Git blob SHA в [manifest](../../../tools/rune-art-g01/manifest.json). Это не сгенерированные заново символы. Изоляция контура, 32px логическая сетка nearest, ограничение палитры, бинарная прозрачность; исходные размеры production 32/64 сохранены. 64px — nearest 2×, не более детализированный новый арт. Индексированный PNG декодируется в RGBA с бинарной alpha.

## Актуальные спрайты (слева заготовка каждого уровня)

### I

![blank_rune_1](../../../tools/rune-art-g01/blank_rune_1.png) ![rune_strength](../../../tools/rune-art-g01/rune_strength.png) ![rune_speed](../../../tools/rune-art-g01/rune_speed.png) ![rune_resilience](../../../tools/rune-art-g01/rune_resilience.png) ![rune_heat](../../../tools/rune-art-g01/rune_heat.png)

`blank_rune_1`, `rune_strength`, `rune_speed`, `rune_resilience`, `rune_heat`

### II

![blank_rune_2](../../../tools/rune-art-g01/blank_rune_2.png) ![rune_crushing](../../../tools/rune-art-g01/rune_crushing.png) ![rune_wind](../../../tools/rune-art-g01/rune_wind.png) ![rune_blood](../../../tools/rune-art-g01/rune_blood.png) ![rune_fortitude](../../../tools/rune-art-g01/rune_fortitude.png)

`blank_rune_2`, `rune_crushing`, `rune_wind`, `rune_blood`, `rune_fortitude`

### III

![blank_rune_3](../../../tools/rune-art-g01/blank_rune_3.png) ![rune_counterstrike_iii](../../../tools/rune-art-g01/rune_counterstrike_iii.png) ![rune_hunter_iii](../../../tools/rune-art-g01/rune_hunter_iii.png) ![rune_last_stand_iii](../../../tools/rune-art-g01/rune_last_stand_iii.png) ![rune_depths_iii](../../../tools/rune-art-g01/rune_depths_iii.png) ![rune_miner_iii](../../../tools/rune-art-g01/rune_miner_iii.png) ![rune_excavator_iii](../../../tools/rune-art-g01/rune_excavator_iii.png) ![rune_farmer_iii](../../../tools/rune-art-g01/rune_farmer_iii.png) ![rune_lumberjack_iii](../../../tools/rune-art-g01/rune_lumberjack_iii.png)

`blank_rune_3`, `rune_counterstrike_iii`, `rune_hunter_iii`, `rune_last_stand_iii`, `rune_depths_iii`, `rune_miner_iii`, `rune_excavator_iii`, `rune_farmer_iii`, `rune_lumberjack_iii`

### IV

![blank_rune_4](../../../tools/rune-art-g01/blank_rune_4.png) ![rune_unbreakable_iv](../../../tools/rune-art-g01/rune_unbreakable_iv.png) ![rune_perun_rage_iv](../../../tools/rune-art-g01/rune_perun_rage_iv.png) ![rune_forest_spirit_iv](../../../tools/rune-art-g01/rune_forest_spirit_iv.png) ![rune_mastery_iv](../../../tools/rune-art-g01/rune_mastery_iv.png) ![rune_miner_iv](../../../tools/rune-art-g01/rune_miner_iv.png) ![rune_excavator_iv](../../../tools/rune-art-g01/rune_excavator_iv.png) ![rune_farmer_iv](../../../tools/rune-art-g01/rune_farmer_iv.png) ![rune_lumberjack_iv](../../../tools/rune-art-g01/rune_lumberjack_iv.png)

`blank_rune_4`, `rune_unbreakable_iv`, `rune_perun_rage_iv`, `rune_forest_spirit_iv`, `rune_mastery_iv`, `rune_miner_iv`, `rune_excavator_iv`, `rune_farmer_iv`, `rune_lumberjack_iv`

## Границы и проверка
- 24 руны + 4 основы; все 28 item JSON на исходном main указывают на существующие идентификаторы текстур (minecraft:item/generated), не менялись.
- Локально проверено 28/28 PNG: исходные размеры, alpha {0,255}, уникальные байты, совпадение загруженных blob SHA с локально вычисленными. Сопоставление production и мастер-файлов задано одинаковым Git blob в дереве.
- Старые генераторы runes102_all / runes102_pilot направлены на текущие мастера; прежние прямые мастер-файлы инструментальных и IV рун синхронизированы. Исторические функции сохранены, но не используются apply/image.
- Не менялись Java, ID, рецепты, баланс, механики, модели, остальные руны и версия. Проверка полного Gradle и клиента не запускалась; OWNER_PENDING для игрового вида. Визуальный референс одобрен, не игровой кадр. Остальные группы #602 и новые руны Энда остаются открытыми.
