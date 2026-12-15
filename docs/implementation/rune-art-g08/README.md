# #602 G08 — драконьи и змеиные руны

15.12.2026 владелец отклонил два первоначальных листа и утвердил последний упрощённый Minecraft-подобный референс. Из него извлечены три спрайта: фиолетовый вихрь с костяными выступами, огненный драконий глиф, голубая молния на камне с перевязью. Полный лист остался в чате; его SHA-256 и мастер-спрайты сохранены в Git ([manifest](../../../tools/rune-art-g08/manifest.json)).

| Руна | Старый PNG | Новый фактический спрайт |
|---|---|---|
| Морового дыхания | [before](https://github.com/Deserag/slavic-myths/blob/4fe7d7127901e00dbc69a26a638f9016bbd0af57/src/main/resources/assets/slavicmyths/textures/item/rune_mor_breath.png) | ![rune_mor_breath](../../../tools/rune-art-g08/rune_mor_breath.png) |
| Драконьего пламени | [before](https://github.com/Deserag/slavic-myths/blob/4fe7d7127901e00dbc69a26a638f9016bbd0af57/src/main/resources/assets/slavicmyths/textures/item/rune_dragon_flame.png) | ![rune_dragon_flame](../../../tools/rune-art-g08/rune_dragon_flame.png) |
| Буревого удара | [before](https://github.com/Deserag/slavic-myths/blob/4fe7d7127901e00dbc69a26a638f9016bbd0af57/src/main/resources/assets/slavicmyths/textures/item/rune_storm_strike.png) | ![rune_storm_strike](../../../tools/rune-art-g08/rune_storm_strike.png) |

- Ручная маска силуэта, удаление фона, масштабирование до исходного 32×32, ограниченная палитра, индексированный PNG с бинарной alpha. Локально проверены размеры, прозрачность, контактный лист и SHA.
- Все три существующих item model JSON используют minecraft:item/generated и корректный layer0; сохранены. `boss_runes103.py` читает мастера G08 и копирует их байты; `gorynych_assets.py` уже вызывает этот генератор. Остальные группы сохранены.
- Реальные registry IDs, Java, характеристики, рецепты, локализация и эффекты не изменены. Условные ID и описания с референса не являются спецификацией механик.
- Gradle, полный запуск генераторов, игровой клиент, GUI/сокеты и личная приёмка — NOT_RUN / OWNER_PENDING. Полный исходный лист отдельно в Git не загружен.
