# Украшения и обереги: слоты и использование

Срез aba3aa84b71d58b26b1ce542baf47a54fc1158d4. [Снаряжение](EQUIPMENT.md) · [Каталог предметов](ITEM_CATALOG.md). Это сверка datapack-тегов Curios с creative_catalog.tsv, не проверка каждого эффекта в игре.

В чистой конфигурации мода игрок имеет 2 слота колец и по одному слоту ожерелья, головы, пояса и оберега. Другие моды могут менять размеры слотов. Предмет в сумке не равнозначен экипированному; активные навыки требуют предусмотренной кнопки или ПКМ, реактивные срабатывают сами при соблюдении условий. Некоторые пассивные обереги поддерживают вторую руку; это исключение, не правило для всех украшений. Проверять подсказку и фактическую совместимость.

Источники: [слоты](../../src/main/resources/data/slavicmyths/curios/slots), [теги Curios](../../src/main/resources/data/curios/tags/item), [AccessoryPresentation](../../src/main/java/org/slavicmyths/registry/AccessoryPresentation.java), [PassiveCharm](../../src/main/java/org/slavicmyths/content/accessories/PassiveCharm.java).

208 записей вкладки accessories: 205 имеют ровно один тег Curios, 3 — ручное использование без этих тегов. Метка «активный» берётся из AccessoryPresentation, а не утверждает, что предмет активен из любого слота.

| Слот | Мест | Предметов в теге |
|---|---:|---:|
| Кольцо (`ring`) | 2 | 44 |
| Ожерелье (`necklace`) | 1 | 49 |
| Голова (`head`) | 1 | 33 |
| Пояс (`belt`) | 1 | 36 |
| Оберег (`charm`) | 1 | 43 |

## Ручное использование (без тега Curios)

- `hunter_charm`: ПКМ — обнаружение, базовая перезарядка 400 тиков; также отдельный эффект второй руки. [SimpleCharmItem](../../src/main/java/org/slavicmyths/content/accessories/SimpleCharmItem.java).
- `obereg_ohotnika`: ручной детектор, ПКМ; [HuntItems](../../src/main/java/org/slavicmyths/hunt/HuntItems.java).
- `amulet_two_winters`: использование из основной руки; режимы и условия — в подсказке. [WintersItem](../../src/main/java/org/slavicmyths/content/accessories/winters/WintersItem.java).

## Поимённый список

Названия — в [каталоге предметов](ITEM_CATALOG.md) и подсказках игры.

| ID | Слот | Ручная активация в метаданных |
|---|---|---|
| `invisibility_cap` | Голова | — |
| `miners_goggles` | Голова | — |
| `black_wing_amulet` | Ожерелье | — |
| `depth_amulet` | Ожерелье | — |
| `frost_mirror` | Ожерелье | — |
| `gift_finist_amulet` | Ожерелье | — |
| `grivna` | Ожерелье | — |
| `leshy_necklace` | Ожерелье | — |
| `lunula` | Ожерелье | — |
| `obereg_padayuschey_zvezdy` | Ожерелье | — |
| `odnoglazyy_obereg` | Ожерелье | — |
| `stone_path_amulet` | Ожерелье | — |
| `trophy_skim_necklace` | Ожерелье | — |
| `veles_amulet` | Ожерелье | — |
| `zolny_obereg` | Ожерелье | — |
| `gift_dobrynya_ring` | Кольцо | — |
| `harvest_ring` | Кольцо | — |
| `perun_ring` | Кольцо | — |
| `pool_ring` | Кольцо | — |
| `prospectors_ring` | Кольцо | — |
| `resin_ring` | Кольцо | — |
| `ring_of_grey_pack` | Кольцо | Да |
| `spark_ring` | Кольцо | — |
| `finist_quiver` | Пояс | — |
| `gift_alyosha_belt` | Пояс | — |
| `hunter_belt` | Пояс | — |
| `podvey_belt` | Пояс | — |
| `poyas_tugarina` | Пояс | — |
| `underground_guard_belt` | Пояс | — |
| `volchiy_poyas` | Пояс | — |
| `bath_ward` | Оберег | — |
| `grave_ward` | Оберег | — |
| `retribution_charm` | Оберег | — |
| `amber_charm` | Оберег | — |
| `forest_charm` | Оберег | — |
| `perun_charm` | Оберег | — |
| `traveler_charm` | Оберег | — |
| `hunter_charm` | В руке | Да |
| `obereg_ohotnika` | В руке | Да |
| `amulet_two_winters` | В руке | Да |
| `nether_aura_amulet` | Ожерелье | — |
| `morova_silence_pendant` | Ожерелье | — |
| `fallen_druzhina_horn` | Пояс | — |
| `bauk_cloak` | Оберег | — |
| `viy_eye` | Голова | — |
| `viy_ring` | Кольцо | Да |
| `sisters_ring` | Кольцо | — |
| `sisters_necklace` | Ожерелье | — |
| `sisters_belt` | Пояс | — |
| `sisters_crown` | Голова | — |
| `sisters_brooch` | Оберег | — |
| `nine_mor_amulet` | Ожерелье | — |
| `tide_ring` | Кольцо | — |
| `abyss_necklace` | Ожерелье | — |
| `storm_bracelet` | Оберег | — |
| `tailwind_feather` | Оберег | Да |
| `tsar_pike_belt` | Пояс | — |
| `zhelva_amulet` | Оберег | — |
| `frost_permafrost_ring` | Кольцо | — |
| `winter_owl_feather` | Оберег | — |
| `northern_wolverine_fang` | Ожерелье | — |
| `ice_captain_belt` | Пояс | — |
| `snow_queen_heart` | Ожерелье | — |
| `silence_ring` | Кольцо | — |
| `ice_crown` | Голова | — |
| `steppe_prince_cloak` | Оберег | — |
| `badlands_copper_crown` | Оберег | Да |
| `copper_ring` | Кольцо | — |
| `iron_ring` | Кольцо | — |
| `silver_ring` | Кольцо | — |
| `archer_ring` | Кольцо | — |
| `bronze_torc` | Ожерелье | — |
| `amber_beads` | Ожерелье | — |
| `druzhinnik_belt` | Пояс | — |
| `bandit_belt` | Пояс | — |
| `fortitude_charm` | Оберег | — |
| `copper_headband` | Голова | — |
| `leather_headband` | Голова | — |
| `blood_sacrifice_ring` | Кольцо | — |
| `seer_headband` | Голова | — |
| `ratnik_belt` | Пояс | — |
| `gneteya_amulet` | Ожерелье | — |
| `wisdom_ring` | Кольцо | — |
| `worker_ring` | Кольцо | — |
| `craftsman_belt` | Пояс | — |
| `builder_belt` | Пояс | — |
| `fisher_necklace` | Ожерелье | — |
| `herder_necklace` | Ожерелье | — |
| `butcher_amulet` | Ожерелье | — |
| `merchant_charm` | Оберег | — |
| `cook_charm` | Оберег | — |
| `defender_amulet` | Кольцо | — |
| `alchemist_headband` | Голова | — |
| `loyal_companion_belt` | Пояс | — |
| `voivode_belt` | Пояс | — |
| `crusher_ring` | Кольцо | — |
| `suppression_charm` | Оберег | — |
| `commander_belt` | Пояс | — |
| `beast_essence_ring` | Кольцо | — |
| `swamp_guard_necklace` | Ожерелье | — |
| `mor_blood_ring` | Кольцо | — |
| `corruption_necklace` | Ожерелье | — |
| `morok_cloak` | Оберег | — |
| `firebird_amulet` | Ожерелье | — |
| `three_elements_headband` | Голова | — |
| `great_poloz_belt` | Пояс | — |
| `spellcaster_headband` | Голова | — |
| `exhaustion_ring` | Кольцо | — |
| `reflection_necklace` | Ожерелье | — |
| `second_wind_charm` | Оберег | — |
| `lucky_ring` | Кольцо | — |
| `dream_necklace` | Ожерелье | — |
| `catstep_belt` | Пояс | — |
| `timeless_ring` | Кольцо | — |
| `longevity_necklace` | Ожерелье | — |
| `healer_charm` | Оберег | — |
| `pure_blood_headband` | Голова | — |
| `vital_regen_ring` | Кольцо | — |
| `vitality_belt` | Пояс | — |
| `heavyweight_belt` | Пояс | — |
| `weapon_master_ring` | Кольцо | — |
| `guardian_headband` | Голова | — |
| `bone_spike_necklace` | Ожерелье | — |
| `ash_headband` | Голова | — |
| `pekelnik_headband` | Голова | — |
| `salamander_belt` | Пояс | — |
| `whisper_necklace` | Ожерелье | — |
| `spore_charm` | Оберег | — |
| `living_roots_belt` | Пояс | — |
| `absorbed_flame_necklace` | Ожерелье | — |
| `volcanic_heart_ring` | Кольцо | — |
| `four_faces_accessory_crown` | Голова | — |
| `soul_eater_ring` | Кольцо | — |
| `devastation_charm` | Оберег | — |
| `unyielding_crown` | Голова | — |
| `northern_traveler_headband` | Голова | — |
| `snow_tracker_belt` | Пояс | — |
| `winter_hunter_charm` | Оберег | — |
| `ice_crystal_necklace` | Ожерелье | — |
| `auka_crown` | Голова | — |
| `gluheya_charm` | Оберег | — |
| `northern_beast_ring` | Кольцо | — |
| `polar_vision_headband` | Голова | — |
| `ice_captain_charm` | Оберег | — |
| `absolute_zero_belt` | Пояс | — |
| `ice_shatter_ring` | Кольцо | — |
| `eternal_winter_necklace` | Ожерелье | — |
| `desert_traveler_headband` | Голова | — |
| `dune_belt` | Пояс | — |
| `chitin_necklace` | Ожерелье | — |
| `scorching_sand_charm` | Оберег | — |
| `venom_blood_ring` | Кольцо | — |
| `scorpion_sting_ring` | Кольцо | — |
| `serpent_venom_necklace` | Ожерелье | — |
| `solar_eye_headband` | Голова | — |
| `ant_queen_charm` | Оберег | — |
| `sandstorm_belt` | Пояс | — |
| `solar_burn_necklace` | Ожерелье | — |
| `venom_lord_crown` | Голова | — |
| `infected_wound_ring` | Кольцо | — |
| `scorching_sun_necklace` | Ожерелье | — |
| `sand_king_diadem` | Голова | — |
| `royal_swarm_charm` | Оберег | — |
| `steppe_wind_headband` | Голова | — |
| `saiga_belt` | Пояс | — |
| `swift_strike_ring` | Кольцо | — |
| `steppe_eagle_feather` | Оберег | — |
| `predator_necklace` | Ожерелье | — |
| `persian_leopard_ring` | Кольцо | — |
| `polkan_belt` | Пояс | — |
| `black_hyena_necklace` | Ожерелье | — |
| `recklessness_headband` | Голова | — |
| `broken_chains_charm` | Оберег | — |
| `reckless_warrior_crown` | Голова | — |
| `thousand_strikes_ring` | Кольцо | — |
| `fragile_might_necklace` | Ожерелье | — |
| `elusive_shadow_charm` | Оберег | Да |
| `malachite_signet` | Кольцо | — |
| `jasper_necklace` | Ожерелье | — |
| `stone_step_belt` | Пояс | — |
| `agate_headband` | Голова | — |
| `mountain_wanderer_charm` | Оберег | — |
| `great_griffon_feather` | Оберег | — |
| `golden_scale_necklace` | Ожерелье | — |
| `living_clay_charm` | Оберег | — |
| `basilisk_signet` | Кольцо | — |
| `mountain_giant_belt` | Пояс | — |
| `jasper_crusher_headband` | Голова | — |
| `aspid_heart_signet` | Кольцо | — |
| `malachite_mistress_necklace` | Ожерелье | — |
| `unbreakable_titan_belt` | Пояс | — |
| `petrification_crown` | Голова | — |
| `unbreakable_mountain_heart` | Оберег | Да |
| `sea_lord_crown` | Голова | — |
| `captain_signet` | Кольцо | — |
| `boarding_belt` | Пояс | — |
| `fallen_crew_medallion` | Оберег | — |
| `lost_souls_necklace` | Ожерелье | — |
| `dead_sea_earrings` | Оберег | — |
| `navigator_compass` | Оберег | — |
| `kindred_souls_amulet` | Ожерелье | — |
| `mor_depths_heart` | Оберег | — |
| `drowned_king_crown` | Голова | — |
| `bottomless_pool_ring` | Кольцо | — |
| `sunken_kingdom_eye` | Голова | — |
| `depth_pressure_ward` | Оберег | — |
| `bauk_hide_charm` | Оберег | — |
| `mytar_purse` | Пояс | — |
