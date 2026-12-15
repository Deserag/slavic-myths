# #602 G09 — адские руны

Владелец 15.12.2026 утвердил последний лист с упрощёнными пиксельными глифами (лапа по примеру владельца, переработанные мор, жар, корни и ромб долга). Из утверждённого листа извлечены девять спрайтов, маски вручную заданы по силуэтам; адаптация 32×32 с ограниченной палитрой и бинарной прозрачностью. Полный лист остался в чате; его SHA-256 и мастер PNG сохранены в [manifest](../../../tools/rune-art-g09/manifest.json).

| Руна | Старый PNG | Новый спрайт |
|---|---|---|
| Пепельного покрова | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_ash_mantle.png) | ![rune_ash_mantle](../../../tools/rune-art-g09/rune_ash_mantle.png) |
| Магмы I | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_magma_1.png) | ![rune_magma_1](../../../tools/rune-art-g09/rune_magma_1.png) |
| Магмы II | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_magma_2.png) | ![rune_magma_2](../../../tools/rune-art-g09/rune_magma_2.png) |
| Теневого лика | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_shadow_face.png) | ![rune_shadow_face](../../../tools/rune-art-g09/rune_shadow_face.png) |
| Тлеющего мора | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_morova_lingering.png) | ![rune_morova_lingering](../../../tools/rune-art-g09/rune_morova_lingering.png) |
| Погребального жара | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_trizna_ember_ward.png) | ![rune_trizna_ember_ward](../../../tools/rune-art-g09/rune_trizna_ember_ward.png) |
| Навьих корней | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_navya_roots.png) | ![rune_navya_roots](../../../tools/rune-art-g09/rune_navya_roots.png) |
| Неоплаченного долга | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_unpaid_debt.png) | ![rune_unpaid_debt](../../../tools/rune-art-g09/rune_unpaid_debt.png) |
| Звериного голода | [before](https://github.com/Deserag/slavic-myths/blob/de1969d2cc9c5536115bf0289d6b7917099f1eff/src/main/resources/assets/slavicmyths/textures/item/rune_beast_hunger.png) | ![rune_beast_hunger](../../../tools/rune-art-g09/rune_beast_hunger.png) |

- Девять PNG 32×32 (шесть ранее 16×16, три ранее 32×32). Бинарная alpha и визуальный контактный лист проверены локально. Контрольные суммы мастеров совпали с созданными Git blobs.
- Все девять item model JSON используют существующие корректные layer0 и minecraft:item/generated; сохранены без изменений.
- Четыре найденных генератора cinder_assets, burning_islands_assets, halls_assets и netherboss-assets/generate переключены на мастера шести рун. Для трёх сюжетных рун источник — PNG, сохранены отдельно; прямых генераторов записи по этим ID не обнаружено. Полные генераторы и клиент не запускались.
- Java, registry ID, лут, рецепты, механики и локализация не изменены. Gradle, GUI/сокеты и игровая приёмка NOT_RUN / OWNER_PENDING.
