# #602 G07 — зимние руны Морозко и Карачуна

15.12.2026 владелец согласовал референс и поручил перенос в main. Из утверждённого листа извлечены три спрайта: снежинка на камне с синей перевязью и мехом; голубой вихрь с ледяными кристаллами и цепью; фиолетовый знак угасания на заснеженном камне с ветвями, ягодами и колокольчиком. Полный исходный лист остался в чате; SHA-256 и мастер-спрайты сохранены в Git ([manifest](../../../tools/rune-art-g07/manifest.json)).

| Руна | Старый PNG | Новый фактический спрайт |
|---|---|---|
| Морозостойкости | [before](https://github.com/Deserag/slavic-myths/blob/ffe54c3a82f3e442a5232f75f1ed483c6c288fdd/src/main/resources/assets/slavicmyths/textures/item/frost_resistance_rune.png) | ![frost_resistance_rune](../../../tools/rune-art-g07/frost_resistance_rune.png) |
| Мороза | [before](https://github.com/Deserag/slavic-myths/blob/ffe54c3a82f3e442a5232f75f1ed483c6c288fdd/src/main/resources/assets/slavicmyths/textures/item/frost_rune.png) | ![frost_rune](../../../tools/rune-art-g07/frost_rune.png) |
| Угасания | [before](https://github.com/Deserag/slavic-myths/blob/ffe54c3a82f3e442a5232f75f1ed483c6c288fdd/src/main/resources/assets/slavicmyths/textures/item/rune_of_waning.png) | ![rune_of_waning](../../../tools/rune-art-g07/rune_of_waning.png) |

- Извлечение силуэта из крупных изображений, удаление фона, масштабирование до исходного 32×32, ограниченная палитра, индексированный PNG с бинарной прозрачностью. Локально проверены размеры, alpha, визуальный контактный лист, разные силуэты и Git SHA.
- Существующие item model JSON используют minecraft:item/generated и корректный layer0; сохранены. `morozko_assets.py` и `karachun_assets.py` копируют мастера G07 для трёх указанных рун; генераторы целиком не запускались.
- Сохранены реальные registry IDs, Java, характеристики, рецепты, локализация, эффекты, иные игровые ресурсы. Описания и условные ID с референса не являются спецификацией механик.
- Gradle, реальный клиент, GUI/сокеты, запуск генераторов целиком и личная приёмка — NOT_RUN / OWNER_PENDING. Полный оригинал отдельно в Git не загружен.
