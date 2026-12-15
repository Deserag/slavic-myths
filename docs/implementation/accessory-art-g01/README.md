# G01 — базовые украшения

Утверждённый владельцем концепт от 15.12.2026: 14 украшений. Адаптация правых (новых) изображений: удаление фона и рамок, nearest-neighbor до 32×32, ограничение палитры; ручная коррекция тёмного обода перстня кровавой жертвы и оттенка серебра. Исходный лист остался в чате, SHA-256 указан в манифесте. Мастер-копии идентичны production PNG.

| ID | Новый спрайт | Старый спрайт |
|---|---|---|
| amber_beads | ![amber_beads](../../../src/main/resources/assets/slavicmyths/textures/item/amber_beads.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/amber_beads.png) |
| archer_ring | ![archer_ring](../../../src/main/resources/assets/slavicmyths/textures/item/archer_ring.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/archer_ring.png) |
| bandit_belt | ![bandit_belt](../../../src/main/resources/assets/slavicmyths/textures/item/bandit_belt.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/bandit_belt.png) |
| blood_sacrifice_ring | ![blood_sacrifice_ring](../../../src/main/resources/assets/slavicmyths/textures/item/blood_sacrifice_ring.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/blood_sacrifice_ring.png) |
| bronze_torc | ![bronze_torc](../../../src/main/resources/assets/slavicmyths/textures/item/bronze_torc.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/bronze_torc.png) |
| copper_headband | ![copper_headband](../../../src/main/resources/assets/slavicmyths/textures/item/copper_headband.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/copper_headband.png) |
| copper_ring | ![copper_ring](../../../src/main/resources/assets/slavicmyths/textures/item/copper_ring.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/copper_ring.png) |
| druzhinnik_belt | ![druzhinnik_belt](../../../src/main/resources/assets/slavicmyths/textures/item/druzhinnik_belt.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/druzhinnik_belt.png) |
| fortitude_charm | ![fortitude_charm](../../../src/main/resources/assets/slavicmyths/textures/item/fortitude_charm.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/fortitude_charm.png) |
| iron_ring | ![iron_ring](../../../src/main/resources/assets/slavicmyths/textures/item/iron_ring.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/iron_ring.png) |
| leather_headband | ![leather_headband](../../../src/main/resources/assets/slavicmyths/textures/item/leather_headband.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/leather_headband.png) |
| ratnik_belt | ![ratnik_belt](../../../src/main/resources/assets/slavicmyths/textures/item/ratnik_belt.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/ratnik_belt.png) |
| seer_headband | ![seer_headband](../../../src/main/resources/assets/slavicmyths/textures/item/seer_headband.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/seer_headband.png) |
| silver_ring | ![silver_ring](../../../src/main/resources/assets/slavicmyths/textures/item/silver_ring.png) | [до](https://github.com/Deserag/slavic-myths/blob/8339db23156958419729c98925dfa04929a1b0a4/src/main/resources/assets/slavicmyths/textures/item/silver_ring.png) |

- 14 уникальных 32×32 RGBA PNG, бинарная прозрачность, локальная проверка пикселей и Git blob SHA.
- 14 существующих item model JSON не изменены; ссылки layer0 сохранены. Java, баланс, рецепты, слоты Curios и механики не менялись.
- Восстановление утверждённых PNG и проверка: `python tools/accessory-art-g01/verify.py --apply` и `python tools/accessory-art-g01/verify.py` (Pillow). Старые генераторы не запускались; полный аудит их перезаписи не проведён.
- Gradle/CI/игра/носимые модели: NOT_RUN; финальная визуальная приёмка OWNER_PENDING.
