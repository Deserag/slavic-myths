# #602 G06 — Богатырские руны

15.12.2026 владелец согласовал четыре исходных референса и последний исправленный Топот без обуви и следов. Перенос в main разрешён. Использованы именно исходные согласованные изображения: Топот — последний лист, остальные четыре — первый лист, без повторной генерации. Извлечённые мастер-спрайты и [manifest](../../../tools/rune-art-g06/manifest.json) в Git; полные листы остались в чате. SHA-256 исходных листов зафиксированы в manifest.

| Руна | Старый PNG | Новый фактический спрайт |
|---|---|---|
| Топота | [before](https://github.com/Deserag/slavic-myths/blob/64db5e924a12b815a558a76a8e5c78356d2f6c6a/src/main/resources/assets/slavicmyths/textures/item/rune_stomp.png) | ![rune_stomp](../../../tools/rune-art-g06/rune_stomp.png) |
| Рассеяния | [before](https://github.com/Deserag/slavic-myths/blob/64db5e924a12b815a558a76a8e5c78356d2f6c6a/src/main/resources/assets/slavicmyths/textures/item/rune_dispelling.png) | ![rune_dispelling](../../../tools/rune-art-g06/rune_dispelling.png) |
| Преследования | [before](https://github.com/Deserag/slavic-myths/blob/64db5e924a12b815a558a76a8e5c78356d2f6c6a/src/main/resources/assets/slavicmyths/textures/item/rune_pursuit.png) | ![rune_pursuit](../../../tools/rune-art-g06/rune_pursuit.png) |
| Подавления | [before](https://github.com/Deserag/slavic-myths/blob/64db5e924a12b815a558a76a8e5c78356d2f6c6a/src/main/resources/assets/slavicmyths/textures/item/rune_suppression.png) | ![rune_suppression](../../../tools/rune-art-g06/rune_suppression.png) |
| Воинского строя | [before](https://github.com/Deserag/slavic-myths/blob/64db5e924a12b815a558a76a8e5c78356d2f6c6a/src/main/resources/assets/slavicmyths/textures/item/rune_battle_line.png) | ![rune_battle_line](../../../tools/rune-art-g06/rune_battle_line.png) |

- Ручная маска силуэта, удаление фона, адаптация в сетку 32×32 и nearest 2× до исходного 64×64, ограниченная палитра, бинарная прозрачность. Все 5 PNG локально проверены на размер и alpha, маски и blob SHA различаются; визуально проверен контактный лист, включая масштаб 16×16. Топот — красные ударные глифы и трещины без отпечатка и ботинка; Рассеяние — голубой вихрь; Преследование — золотые стрелы; Подавление — красный знак и цепь; Воинский строй — золотой штандарт.
- Все пять существующих item model JSON используют minecraft:item/generated и правильный layer0; сохранены без изменений. `boss_runes103.py` читает мастера G06 и копирует их байты при регенерации, оставляя G05 и другие группы без изменений.
- Реальные ID, Java, характеристики, рецепты, локализация, эффекты и остальные игровые ресурсы не изменены. Gradle, полный запуск генераторов, клиент, GUI/сокеты и личная приёмка — NOT_RUN / OWNER_PENDING. Полные исходные листы не загружены в Git.
