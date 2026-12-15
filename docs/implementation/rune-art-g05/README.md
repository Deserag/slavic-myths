# #602 G05 — Земля и Велес

15.12.2026 владелец утвердил второй референс (более Minecraft-подобный) и поручил реализацию в main. Из утверждённого листа извлечены три спрайта: неровный камень с мхом и зелёным глифом; тёмный минерал с золотой короной, вставками и кристаллами; рогатый ритуальный камень с фиолетовым знаком, тканью и костяными подвесками. Это адаптация утверждённого листа, не новая генерация. SHA-256 полного исходного листа `46b257560483f8bf2a6c839554c88773f8adac7af421fe4e5b58b2dfb8781d4b`; исходный лист доступен в чате, не загружен целиком в Git. Мастера и [manifest](../../../tools/rune-art-g05/manifest.json) в Git.

| Руна | Старый PNG (baseline) | Новый фактический спрайт | Размер |
|---|---|---|---|
| Сердца Земли III | [before](https://github.com/Deserag/slavic-myths/blob/b2d7c856f0651046928b2439bb25dc027eb5e352/src/main/resources/assets/slavicmyths/textures/item/rune_earth_heart_iii.png) | ![rune_earth_heart_iii](../../../tools/rune-art-g05/rune_earth_heart_iii.png) | 64×64 |
| Земного Владыки IV | [before](https://github.com/Deserag/slavic-myths/blob/b2d7c856f0651046928b2439bb25dc027eb5e352/src/main/resources/assets/slavicmyths/textures/item/rune_earth_lord_iv.png) | ![rune_earth_lord_iv](../../../tools/rune-art-g05/rune_earth_lord_iv.png) | 32×32 |
| Велесовой клятвы IV | [before](https://github.com/Deserag/slavic-myths/blob/b2d7c856f0651046928b2439bb25dc027eb5e352/src/main/resources/assets/slavicmyths/textures/item/rune_veles_oath_iv.png) | ![rune_veles_oath_iv](../../../tools/rune-art-g05/rune_veles_oath_iv.png) | 64×64 |

- Локальная адаптация: выделение силуэта, удаление фона, сетка 32×32, ограниченная палитра, бинарная alpha; сохранены исходные размеры 64/32/64 (64 — nearest 2×). Три отличающиеся формы и глифа. SHA каждого PNG проверен при создании blob.
- Все три существующих item model JSON используют minecraft:item/generated и правильный layer0; не изменены.
- `boss_runes103.py` использует мастера G05 для двух земляных рун, включая вызовы из earth_resources.py и poloz_full_assets.py; `runes_patch_assets.py` использует мастер Велесовой клятвы. Генераторы не запускались целиком.
- Java, эффекты, рецепты, ID, локализация, G11 и другие игровые ресурсы не менялись. Gradle, реальный клиент, GUI/сокеты и личная приёмка — NOT_RUN / OWNER_PENDING. Полный оригинал отдельно в Git не сохранён; адаптации доступны.
