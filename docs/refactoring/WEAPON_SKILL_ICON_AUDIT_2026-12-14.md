# Аудит внешнего вида иконок навыков оружия — 2026-12-14

База: `80de0c551d57085a5183dd7ec8c56b76181269af` (main). Проверены визуально PNG в `textures/gui/weapon_skills/` и пять атласов; сопоставлены с WeaponSkillHud, WeaponHudCatalog, региональными HUD/spec, AcademyRewardMode, EndWeaponSpec и LegendaryAbilityCatalog. Это аудит исходных ресурсов, не запуск Minecraft. Обычные перекраски базового оружия исключены из индивидуальной перерисовки. Число 172 логических ID взято из прежнего каталога; текущий Java-экспорт/Gradle не запускался. Не изменять механику, балансы, ввод, cooldown, сохранения, геометрию других предметов и броню.

## Итоги исходных ресурсов

- PNG: 104, из них 99 отдельных и 5 атласов.
- Отдельные: REDRAW 36, REFINE 11, KEEP 51, ROUTE_CHECK 1.
- Совпадающих Git blob SHA в папке: 0. Это не доказательство отсутствия одинаковых пикселей внутри атласов или общих HUD-привязок.
- REDRAW — слабая/схематичная иконка; REFINE — узнаваемый, но слишком простой или визуально похожий символ; KEEP — достаточно проработана при просмотре исходника, не игровая приёмка. BASE_DEFER — обычное базовое оружие, оставлять общую иконку; ARMOR_EXCLUDED — не трогать. ROUTE_CHECK — файл есть, использование требует отдельной проверки. Все оценки художественные, не изменения механик.

## P0. Каменистые пустоши: отсутствующие текстуры

В текущем дереве нет ни одной `textures/gui/weapon_skills/badlands_*.png`. BadlandsWeaponSpec строит ID как weapon_id + _ + index; WeaponSkillHud пытается blit этот PNG напрямую. Проверка конкретного файла badlands_clay_heart_0.png дала 404. Нужно добавить 24 уникальные иконки и обеспечить восемь базовых путей (общие рисунки для базовых навыков допустимы). Никаких изменений cooldown или атак.

| Оружие | Требуемые ID / сюжет |
|---|---|
| `badlands_wind_horn` | `badlands_wind_horn_0` — Глас ветра; `badlands_wind_horn_1` — Песнь небес |
| `badlands_gold_tongs` | `badlands_gold_tongs_0` — Золотой капкан; `badlands_gold_tongs_1` — Золотая жила |
| `badlands_clay_heart` | `badlands_clay_heart_0` — Кулак Иванушки; `badlands_clay_heart_1` — Глиняное погребение; `badlands_clay_heart_2` — Живая глина; `badlands_clay_heart_3` — Воплощение Иванушки |
| `badlands_great_bow` | `badlands_great_bow_0` — Каменное копьё; `badlands_great_bow_1` — Ядовитое жало; `badlands_great_bow_2` — Пронзающая смерть; `badlands_great_bow_3` — Проклятие Василиска |
| `badlands_aspid_furnace` | `badlands_aspid_furnace_0` — Раскалённый самородок; `badlands_aspid_furnace_1` — Дыхание Аспида; `badlands_aspid_furnace_2` — Медная картечь; `badlands_aspid_furnace_3` — Пробуждение горнила |
| `badlands_malachite_gauntlets` | `badlands_malachite_gauntlets_0` — Парящие молоты; `badlands_malachite_gauntlets_1` — Магическая кирка; `badlands_malachite_gauntlets_2` — Власть над водой; `badlands_malachite_gauntlets_3` — Власть над огнём |
| `badlands_copper_crown` | `badlands_copper_crown_0` — Рудный залп; `badlands_copper_crown_1` — Шипы недр; `badlands_copper_crown_2` — Магнитное притяжение; `badlands_copper_crown_3` — Призыв малахитовых големов |

Базовые отсутствующие пути: `badlands_sword_0`, `badlands_axe_0`, `badlands_spear_0`, `badlands_berdysh_0`, `badlands_mace_0`, `badlands_scythe_0`, `badlands_bow_0`, `badlands_crossbow_0`. Их можно закрыть существующими подходящими общими текстурами/привязками; не создавать отдельное уникальное оформление для каждой перекраски.

## P0. Заимствования и дубли привязок

| Оружие | Существующие чужие/общие маршруты, требующие индивидуального решения |
|---|---|
| polkan_spear | winter_captain_throw, winter_halberd_sweep, winter_bow_volley |
| polkan_bow | winter_bow_draw, mirage_trishot, mirage_pierce |
| div_claws | winter_claw_dash, winter_claw_flurry, winds_crush |
| div_staff | hala_beam, winter_bow_volley, hala_burst (метка/веер/четыре метки, не солнечные атаки) |
| div_bow | winter_bow_draw, mirage_trishot, mirage_pierce |
| polkan_axe | glass_dash, winter_halberd_sweep; собственная polkan_axe_command имеется |
| jackal_daggers | winter_claw_dash, winter_claw_flurry (critical_strike может быть общей пассивной иконкой) |
| hyena_knuckles | winds_punch, winds_barrage |
| skarapeya_blade | winter_blades_throw, winter_halberd_sweep, winter_claw_flurry; сохранить уже проработанные serpent_blade_wave и split_blade_mode |
| skarapeya_whip | whip_pull, whip_sweep, skarapeya_gusli_poison_mode |
| skarapeya_needle | mirage_trishot, skarapeya_gusli_poison_mode; сохранить skarapeya_needle_shot |
| academy_arsenal_ring | использует academy/armor_switch для смены формы; выделить кольцу собственный рисунок, не менять броню |
| three_breath_crossbow | один и тот же three_breath_crossbow_mode_switch для S+R и S+L; одинаковая функция может законно делить рисунок, если направления различны — отдельные стрелки/состояния после проверки механики |
| veles_staff, steppe_veles_staff | общий veles_staff_forest_guardian; если действие одно и то же, не дублировать без причины |

Точная одинаковая функция (базовый выстрел, пассивный крит, смена одного режима) может использовать общий значок. Уникальные разные навыки должны иметь самостоятельный силуэт и собственный ID. Никакого механического дублирования ради визуальной разницы. Tugarin: tugarin_fire_ring.png есть, но не найдено его выбора в просмотренных WeaponHudCatalog/LegendaryAbilityCatalog/WeaponSkillHud; не добавлять способность в рамках аудита. WeaponSkillHud содержит матричный fallback 8×8: наличие подтверждено кодом, фактическое использование конкретным уникальным навыком ещё не подтверждено. Новые уникальные маршруты должны явно разрешаться в текстуру, а не попадать в fallback.

## P1. Поимённый список отдельных иконок

| PNG / icon ID | Статус |
|---|---|
| `abyss_staff_bubble` | KEEP |
| `abyss_staff_shot` | KEEP |
| `abyss_staff_vortex` | KEEP |
| `ashen_ash_arc` | KEEP |
| `ashen_coal_cut` | KEEP |
| `ashen_greatsword_blow` | KEEP |
| `critical_strike` | KEEP |
| `empowered_infernal_bow_ash_shot` | KEEP |
| `empowered_infernal_bow_chainfire` | KEEP |
| `finist_bow_homing_target` | REDRAW |
| `finist_bow_manual_aim` | REDRAW |
| `gneteya_bone_fracture_radial` | REFINE |
| `gneteya_crushing_blow` | KEEP |
| `gneteya_sentence` | REDRAW |
| `infernal_bow_ember_shot` | KEEP |
| `infernal_bow_flame_arrow` | KEEP |
| `kalin_summoned_blades` | REDRAW |
| `kalin_thrust` | REDRAW |
| `karachun_scythe_black_harvest` | KEEP |
| `karachun_scythe_last_breath` | KEEP |
| `karachun_scythe_swing` | KEEP |
| `karachun_shadow_step` | REDRAW |
| `likho_staff_morok_eye` | KEEP |
| `lomeya_cross_strike` | REDRAW |
| `lomeya_dual_fracture` | KEEP |
| `lomeya_dual_wave` | KEEP |
| `lomeya_single_wave` | KEEP |
| `morovoy_staff_area` | KEEP |
| `morovoy_staff_flock` | KEEP |
| `morovoy_staff_shot_fire` | KEEP |
| `morovoy_staff_shot_mor` | KEEP |
| `morovoy_staff_switch` | REFINE |
| `morozko_staff_bolt` | KEEP |
| `morozko_staff_icicles` | KEEP |
| `morozko_staff_stream` | KEEP |
| `morozko_staff_wave` | KEEP |
| `mytar_shackled_sickle_chain_break` | REDRAW |
| `mytar_shackled_sickle_throw` | REDRAW |
| `navya_ostroga_grave_seal` | KEEP |
| `navya_ostroga_lunge` | REDRAW |
| `navya_ostroga_spectral_sweep` | KEEP |
| `neveya_mark_rupture` | REDRAW |
| `neveya_scythe_reap` | KEEP |
| `neveya_scythe_slash` | KEEP |
| `nightingale_dagger_wind_gust` | REDRAW |
| `nine_mor_axe_bone_guard` | REDRAW |
| `nine_mor_axe_execution` | KEEP |
| `nine_mor_axe_rift` | KEEP |
| `nine_mor_shield_soul_dome` | REFINE |
| `nine_mor_spear_pierce` | REDRAW |
| `nine_mor_spear_spears` | REDRAW |
| `nine_mor_spear_sweep` | REFINE |
| `pharaohka_trident_throw` | KEEP |
| `pharaohka_trident_wave` | KEEP |
| `pharaohka_water_lance` | REDRAW |
| `polkan_axe_command` | KEEP |
| `poloz_serpent_grasp` | REDRAW |
| `poloz_whip_earth_rift` | REDRAW |
| `poloz_whip_spikes` | REDRAW |
| `pool_spear_underwater_dash` | REDRAW |
| `serpent_blade_wave` | KEEP |
| `serpent_crossbow_serpent_bolt` | REDRAW |
| `seven_seas_aura` | REFINE |
| `seven_seas_heal` | REFINE |
| `seven_seas_prison` | REFINE |
| `seven_seas_tide` | REFINE |
| `shadow_knife_throw` | KEEP |
| `shadow_knife_veil` | KEEP |
| `shadow_throwing_knife_curse` | KEEP |
| `skarapeya_gusli_melody` | REDRAW |
| `skarapeya_gusli_poison_mode` | REDRAW |
| `skarapeya_gusli_venom_zone` | REDRAW |
| `skarapeya_gusli_wave` | REDRAW |
| `skarapeya_needle_shot` | KEEP |
| `skarapeya_needle_venom_thread` | REDRAW |
| `sling_basic_shot` | KEEP |
| `split_blade_mode` | KEEP |
| `storm_anchor_brace` | REDRAW |
| `storm_anchor_cast` | REFINE |
| `storm_anchor_slam` | KEEP |
| `storm_harpoon_pierce` | REDRAW |
| `storm_harpoon_tether` | KEEP |
| `storm_harpoon_throw` | KEEP |
| `storm_staff_thunder_pulse` | REDRAW |
| `three_breath_crossbow_mode_switch` | REDRAW |
| `three_breath_crossbow_triple_volley` | REDRAW |
| `thunder_axe_passive_lightning` | REDRAW |
| `thunder_spear_passive_discharge` | REDRAW |
| `trophy_kalin_sabre_sweeping_strike` | REFINE |
| `tugarin_cross_slash` | REDRAW |
| `tugarin_fire_ring` | ROUTE_CHECK |
| `tugarin_serpent_thrust` | REDRAW |
| `veles_staff_forest_guardian` | KEEP |
| `veles_staff_steppe_guardians` | KEEP |
| `victor_spear_marked_followup` | REDRAW |
| `volcanic_flail_cast` | KEEP |
| `volcanic_heart_lash` | KEEP |
| `volcanic_heart_strike` | KEEP |
| `zhelva_shield_perfect_guard` | REFINE |

## P1. Атласы: поимённый список ячеек

Оценка сделана по исходным изображениям. Порядок ячеек — строго по индексам списков WeaponSkillHud. При замене не менять порядок UV и не затрагивать соседние ячейки. 16 GUI-пикселей остаются текущим размером HUD; рекомендуемый исходник 32×32 с прозрачностью, проверка на 16×16. Для 16px атласов при повышении разрешения согласовать blit/размер всей текстуры.

### WINTER (30)

| Индекс | Icon ID | Статус |
|---:|---|---|
| 0 | `winter_captain_throw` | REDRAW |
| 1 | `winter_captain_crush` | REDRAW |
| 2 | `winter_captain_vortex` | REDRAW |
| 3 | `winter_hammer_wave` | REDRAW |
| 4 | `winter_hammer_crush` | REDRAW |
| 5 | `winter_silence_wave` | REDRAW |
| 6 | `winter_silence_seven` | REDRAW |
| 7 | `winter_silence_execution` | REDRAW |
| 8 | `winter_blades_throw` | REDRAW |
| 9 | `winter_blades_behind` | REDRAW |
| 10 | `winter_claw_dash` | REDRAW |
| 11 | `winter_claw_flurry` | REDRAW |
| 12 | `winter_sword_wave` | BASE_DEFER |
| 13 | `winter_axe_crush` | BASE_DEFER |
| 14 | `winter_mace_slam` | BASE_DEFER |
| 15 | `winter_halberd_sweep` | BASE_DEFER |
| 16 | `winter_halberd_projectile` | BASE_DEFER |
| 17 | `winter_scythe_harvest` | BASE_DEFER |
| 18 | `winter_bow_draw` | BASE_DEFER |
| 19 | `winter_bow_ice` | REDRAW |
| 20 | `winter_bow_volley` | REDRAW |
| 21 | `winter_crossbow_load` | BASE_DEFER |
| 22 | `winter_crossbow_ice` | REDRAW |
| 23 | `winter_crossbow_shot` | REDRAW |
| 24 | `winter_queen_switch` | REDRAW |
| 25 | `winter_queen_dash` | REDRAW |
| 26 | `winter_queen_sweep` | REDRAW |
| 27 | `winter_queen_bolt` | REDRAW |
| 28 | `winter_queen_spikes` | REDRAW |
| 29 | `winter_queen_golem` | REDRAW |

### DESERT (29)

| Индекс | Icon ID | Статус |
|---:|---|---|
| 0 | `scorpion_double_strike` | REDRAW |
| 1 | `dagger_throw` | REDRAW |
| 2 | `sling_shot` | REDRAW |
| 3 | `glass_dash` | REDRAW |
| 4 | `hala_beam` | REDRAW |
| 5 | `hala_burst` | REDRAW |
| 6 | `dune_wave` | REDRAW |
| 7 | `dune_smash` | REDRAW |
| 8 | `mirage_trishot` | REDRAW |
| 9 | `mirage_pierce` | REDRAW |
| 10 | `whip_pull` | REDRAW |
| 11 | `whip_sweep` | REDRAW |
| 12 | `colony_summon` | REDRAW |
| 13 | `colony_swarm` | REDRAW |
| 14 | `colony_command` | REDRAW |
| 15 | `winds_punch` | REDRAW |
| 16 | `winds_barrage` | REDRAW |
| 17 | `winds_crush` | REDRAW |
| 18 | `lamya_fire` | REDRAW |
| 19 | `lamya_solar` | REDRAW |
| 20 | `lamya_vortex` | REDRAW |
| 21 | `hammer_slam` | REDRAW |
| 22 | `hammer_quicksand` | REDRAW |
| 23 | `hammer_pillars` | REDRAW |
| 24 | `ice_heal_self` | REDRAW |
| 25 | `ice_heal_area` | REDRAW |
| 26 | `fire_heal_self` | REDRAW |
| 27 | `fire_heal_area` | REDRAW |
| 28 | `mirage_draw` | REDRAW |

### SEA_RELIC (26)

| Индекс | Icon ID | Статус |
|---:|---|---|
| 0 | `sea_relic_parry` | KEEP |
| 1 | `sea_relic_boarding` | KEEP |
| 2 | `sea_relic_last_order` | KEEP |
| 3 | `sea_relic_chain` | KEEP |
| 4 | `sea_relic_chain_sweep` | REFINE |
| 5 | `sea_relic_grapple` | KEEP |
| 6 | `sea_relic_harpoon_throw` | KEEP |
| 7 | `sea_relic_harpoon_volley` | REFINE |
| 8 | `sea_relic_harpoon_vortex` | KEEP |
| 9 | `sea_relic_soul_shot` | KEEP |
| 10 | `sea_relic_soul_volley` | REFINE |
| 11 | `sea_relic_soul_step` | KEEP |
| 12 | `sea_relic_lament` | KEEP |
| 13 | `sea_relic_cross_cut` | REFINE |
| 14 | `sea_relic_spectral_dash` | REFINE |
| 15 | `sea_relic_dead_sea_oath` | KEEP |
| 16 | `sea_relic_tentacle_grab` | KEEP |
| 17 | `sea_relic_tentacle_eruption` | KEEP |
| 18 | `sea_relic_abyss_heart` | KEEP |
| 19 | `sea_relic_mor_bolt` | REFINE |
| 20 | `sea_relic_abyss_beam` | REFINE |
| 21 | `sea_relic_mor_summon` | KEEP |
| 22 | `sea_relic_mor_storm` | KEEP |
| 23 | `sea_relic_floor_wave` | REFINE |
| 24 | `sea_relic_depth_execution` | KEEP |
| 25 | `sea_relic_abyss_uprising` | KEEP |

### END (43)

| Индекс | Icon ID | Статус |
|---:|---|---|
| 0 | `end_kladenets_skill_1` | REDRAW |
| 1 | `end_kladenets_skill_2` | REDRAW |
| 2 | `end_kladenets_skill_3` | REDRAW |
| 3 | `end_watcher_lantern_skill_0` | REDRAW |
| 4 | `end_watcher_lantern_skill_1` | REDRAW |
| 5 | `end_watcher_lantern_skill_2` | REDRAW |
| 6 | `end_watcher_lantern_skill_3` | REDRAW |
| 7 | `end_dream_grimoire_skill_0` | REDRAW |
| 8 | `end_dream_grimoire_skill_1` | REDRAW |
| 9 | `end_dream_grimoire_skill_2` | REDRAW |
| 10 | `end_dream_grimoire_skill_3` | REDRAW |
| 11 | `end_primordial_bone_skill_1` | REDRAW |
| 12 | `end_primordial_bone_skill_2` | REDRAW |
| 13 | `end_primordial_bone_skill_3` | REDRAW |
| 14 | `end_whale_resonator_skill_0` | REDRAW |
| 15 | `end_whale_resonator_skill_1` | REDRAW |
| 16 | `end_whale_resonator_skill_2` | REDRAW |
| 17 | `end_whale_resonator_skill_3` | REDRAW |
| 18 | `end_world_eye_skill_0` | REDRAW |
| 19 | `end_world_eye_skill_1` | REDRAW |
| 20 | `end_world_eye_skill_2` | REDRAW |
| 21 | `end_world_eye_skill_3` | REDRAW |
| 22 | `end_oblivion_chain_skill_1` | REDRAW |
| 23 | `end_oblivion_chain_skill_2` | REDRAW |
| 24 | `end_oblivion_chain_skill_3` | REDRAW |
| 25 | `end_living_star_chalice_skill_0` | REDRAW |
| 26 | `end_living_star_chalice_skill_1` | REDRAW |
| 27 | `end_living_star_chalice_skill_2` | REDRAW |
| 28 | `end_living_star_chalice_skill_3` | REDRAW |
| 29 | `end_sphere_choir_skill_0` | REDRAW |
| 30 | `end_sphere_choir_skill_1` | REDRAW |
| 31 | `end_sphere_choir_skill_2` | REDRAW |
| 32 | `end_sphere_choir_skill_3` | REDRAW |
| 33 | `end_rift_rings_skill_0` | REDRAW |
| 34 | `end_rift_rings_skill_1` | REDRAW |
| 35 | `end_rift_rings_skill_2` | REDRAW |
| 36 | `end_rift_rings_skill_3` | REDRAW |
| 37 | `end_void_gauntlet_skill_1` | REDRAW |
| 38 | `end_void_gauntlet_skill_2` | REDRAW |
| 39 | `end_void_gauntlet_skill_3` | REDRAW |
| 40 | `end_heaven_wing_skill_1` | REDRAW |
| 41 | `end_heaven_wing_skill_2` | REDRAW |
| 42 | `end_heaven_wing_skill_3` | REDRAW |

### ACADEMY (53)

| Индекс | Icon ID | Статус |
|---:|---|---|
| 0 | `alchemy_acid` | REDRAW |
| 1 | `alchemy_cloud` | REDRAW |
| 2 | `alchemy_flask` | REDRAW |
| 3 | `alchemy_mix` | REDRAW |
| 4 | `archive_books` | REDRAW |
| 5 | `archive_cage` | REDRAW |
| 6 | `archive_pages` | REDRAW |
| 7 | `archive_quill` | REDRAW |
| 8 | `armor_creator_breath` | ARMOR_EXCLUDED |
| 9 | `armor_creator_orb` | ARMOR_EXCLUDED |
| 10 | `armor_creator_summon` | ARMOR_EXCLUDED |
| 11 | `armor_creator_swarm` | ARMOR_EXCLUDED |
| 12 | `armor_devourer_claws` | ARMOR_EXCLUDED |
| 13 | `armor_devourer_infection` | ARMOR_EXCLUDED |
| 14 | `armor_devourer_maw` | ARMOR_EXCLUDED |
| 15 | `armor_devourer_tentacles` | ARMOR_EXCLUDED |
| 16 | `armor_switch` | SHARED_RING_SWITCH |
| 17 | `dream_lullaby` | REDRAW |
| 18 | `dream_mirror` | REDRAW |
| 19 | `dream_moon_bolt` | REDRAW |
| 20 | `dream_nightmare` | REDRAW |
| 21 | `mentor_counter` | REDRAW |
| 22 | `mentor_fist` | REDRAW |
| 23 | `mentor_rage` | REDRAW |
| 24 | `mentor_shock` | REDRAW |
| 25 | `reality_elements` | REDRAW |
| 26 | `reality_rift` | REDRAW |
| 27 | `reality_rune_bolt` | REDRAW |
| 28 | `reality_rune_ring` | REDRAW |
| 29 | `ring_axe_axe` | REDRAW |
| 30 | `ring_axe_axe_break` | REDRAW |
| 31 | `ring_axe_axe_spin` | REDRAW |
| 32 | `ring_axe_axe_throw` | REDRAW |
| 33 | `ring_dagger_backstab` | REDRAW |
| 34 | `ring_dagger_dagger_combo` | REDRAW |
| 35 | `ring_dagger_dagger_throw` | REDRAW |
| 36 | `ring_dagger_daggers` | REDRAW |
| 37 | `ring_hammer_hammer` | REDRAW |
| 38 | `ring_hammer_hammer_crush` | REDRAW |
| 39 | `ring_hammer_hammer_lift` | REDRAW |
| 40 | `ring_hammer_hammer_wave` | REDRAW |
| 41 | `ring_spear_spear` | REDRAW |
| 42 | `ring_spear_spear_rush` | REDRAW |
| 43 | `ring_spear_spear_throw` | REDRAW |
| 44 | `ring_spear_spear_thrust` | REDRAW |
| 45 | `ring_staff_staff` | REDRAW |
| 46 | `ring_staff_staff_beam` | REDRAW |
| 47 | `ring_staff_staff_rift` | REDRAW |
| 48 | `ring_staff_staff_trap` | REDRAW |
| 49 | `ring_sword_parry` | REDRAW |
| 50 | `ring_sword_sword` | REDRAW |
| 51 | `ring_sword_sword_sweep` | REDRAW |
| 52 | `ring_sword_sword_wave` | REDRAW |

Морской atlas — более наполненные иконки, базовый ориентир; точечное усиление REFINE. End — плоские пиктограммы/линии, отдельная перерисовка всех 12 уникальных предметов. Academy — отдельная перерисовка 5 уникальных предметов и 6 форм кольца (44 навыка); броню не трогать. Winter/Desert — индивидуальные сюжеты уникальных навыков, базовые общие иконки можно сохранить. Для каждого нового значка проверить эффект по реализации, а не только по имени.

## Книги-оружие

| Registry ID | Исходное состояние | Решение |
|---|---|---|
| academy_dream_grimoire | book, закрытая, 168 элементов | сохранить отличимую обложку; 4 навыка DREAM |
| academy_reality_tome | book, закрытая, 193 элемента | сохранить отличимую обложку; 4 навыка REALITY |
| end_dream_grimoire | open_book, раскрытая, 211 элементов | закрытая обложка, серебряная застёжка и знак пустоты; 4 отдельных навыка Края |

У трёх книг разные registry ID, PNG blob SHA, held JSON и наборы маршрутов навыков. Academy DREAM: снаряд, призыв зеркала, зона, воздействие на спящую цель; REALITY: рунический снаряд, зона, импульс стихий, разлом; End GRIMOIRE: два разных снаряда и две волны с ослаблением/замедлением. Тематическое пересечение есть, полного дублирования по проверенному коду нет. Не объединять и не менять баланс. lore_book — книга сказаний; academy_book_stack — блок, не оружие.

Закрытая версия end_dream_grimoire обновляет только PNG, held JSON, source sprite и его запись в генераторе/manifest. Оригинальные display-трансформации сохранены. Статическая проверка нового ресурса: 32×32, 16 цветов с прозрачным индексом, 683 непрозрачных пикселей, 157 элементов; каждый непрозрачный пиксель покрыт ровно одной передней гранью, UV и bounds корректны, точка хвата 8/8/8 находится в геометрии. Полный QA Python/Gradle и визуальная проверка клиента не запускались.

## Критерии перерисовки и порядок

1. Missing Badlands (24 уникальных + 8 общих путей) и неправильные/чужие привязки степных навыков.
2. End и Academy: отдельные осмысленные сцены для атак, защит, призывов, эффектов контроля, усилений, смены формы. Не изображать всё одним мечом/палочкой.
3. Winter и Desert: индивидуальные визуальные сюжеты по механике.
4. Отдельные REDRAW/REFINE из таблиц, по группам оружия; затем только точечная проверка морского атласа.

Стиль: Minecraft pixel art, прозрачный фон, контрастный центральный силуэт, несколько тонов с тенями и светом, читаемый эффект и направление. Обычные и пассивные действия могут иметь общие рисунки. Ориентиры: lomeya_dual_wave, lomeya_dual_fracture, morozko_staff_wave, critical_strike, serpent_blade_wave, skarapeya_needle_shot, морские abyss_staff_* и sea_relic_atlas. Сохранять утверждённые удачные PNG. Проверять 32×32 и фактические 16×16 с HUD фоном/затемнением; не использовать линии/палки как единственный объект. Не менять клавиши и cooldown. Перед финальной приёмкой запустить экспорт WeaponPresentation и проверку всех реально выбираемых текстур, включая alternate forms и дополнительные LegendaryAbilityCatalog маршруты; затем игровая визуальная проверка по разрешению владельца.
