# #602 G10 — морские руны

Владелец утвердил второй, более проработанный референс с тонкой кромкой. Из листа извлечены три спрайта: волна на камне с водорослями и звездой, трезубец с кораллами, вихрь с канатом и якорем. Ручные маски, дискретизация 32×32, ограниченная палитра и бинарная alpha; внешние штрихи дождя не перенесены в отдельные пиксели. Полный лист остался в чате; SHA-256 и мастер PNG сохранены в [manifest](../../../tools/rune-art-g10/manifest.json).

| Руна | Старый PNG | Новый спрайт |
|---|---|---|
| Прилива | [before](https://github.com/Deserag/slavic-myths/blob/b86b61875b70245240328a31a02465f2ebec18fb/src/main/resources/assets/slavicmyths/textures/item/marine524/rune_tide.png) | ![rune_tide](../../../tools/rune-art-g10/rune_tide.png) |
| Глубин | [before](https://github.com/Deserag/slavic-myths/blob/b86b61875b70245240328a31a02465f2ebec18fb/src/main/resources/assets/slavicmyths/textures/item/marine524/rune_abyss.png) | ![rune_abyss](../../../tools/rune-art-g10/rune_abyss.png) |
| Бури | [before](https://github.com/Deserag/slavic-myths/blob/b86b61875b70245240328a31a02465f2ebec18fb/src/main/resources/assets/slavicmyths/textures/item/marine524/rune_storm.png) | ![rune_storm](../../../tools/rune-art-g10/rune_storm.png) |

- Все три PNG 32×32 вместо 16×16, бинарная прозрачность и визуальный контактный лист проверены локально. Существующие модели item/generated и пути item/marine524 сохранены.
- `marine_equipment_recolor.py` копирует мастер PNG вместо перекраски ванильного осколка; остальные ресурсы по-прежнему проверяются по исходным размерам и alpha. CI `marine-runes-524.yml` ожидает 32×32 только у трёх рун, оставляет 16×16 у остальных трёх предметов.
- Java, registry IDs, рецепты, эффекты, характеристики и локализация не изменены. Gradle, полный запуск генератора и игровой клиент — NOT_RUN / OWNER_PENDING.
