# Руны: установка, совместимость и каталог ID

Срез bc0a8d4e77046d26f187cfa285e37233dca10f7c. [Снаряжение](EQUIPMENT.md) · [Каталог предметов](ITEM_CATALOG.md). 135 уникальных допустимых ID установки из [RuneKey](../../src/main/java/org/slavicmyths/content/runes/RuneKey.java); это не количество всех заготовок, осколков и служебных записей вкладки runes.

## Использование наковальни

Рунная наковальня: 3 серебряных блока сверху, железный слиток в центре, 3 железных блока снизу. Вставить один предмет экипировки и нужный материал или руну. Сначала открыть доступное гнездо, затем установить совместимую руну. Предварительный просмотр не выдаёт предмет; операция проверяется на сервере.

| Действие | Обычная цена в уровнях опыта | Материалы |
|---|---:|---|
| Первое гнездо | 6 | 3 железных слитка |
| Второе гнездо | 15 | 2 серебряных слитка + древний знак в инвентаре |
| Третье и четвёртое (если разрешены) | 28 | 3 перунита + коготь овинника |
| Установка | 7 | 1 руна |
| Снятие | 2 | Руна возвращается в инвентарь, при нехватке места выпадает |

Исключение третьего гнезда: посох Мора, броня сестёр и усиленный адский лук требуют жареного рунника и душу IV вместо обычных материалов. Навык rune_knowledge уменьшает стоимость уровней на 15% с округлением вверх, минимум 1. Класс не обязателен. Сохраняются существующие компоненты, чары, имя и прочность. Источник: [RuneOperations](../../src/main/java/org/slavicmyths/content/runes/RuneOperations.java), [Runes](../../src/main/java/org/slavicmyths/content/runes/Runes.java).

## Повторы и совместимость

Повторять можно восемь базовых рун (при свободных гнёздах). Эффект копий ограничен: коэффициенты 1, 0,70, 0,45 и затем 0,45; отдельные штрафы используют другие коэффициенты. Лимиты итоговых характеристик не дают бесконечного роста. Остальные одинаковые руны в одном предмете запрещены; особые семьи также могут конфликтовать.

| ID | Совместимость базовой руны |
|---|---|
| strength, crushing, blood | Оружие ближнего боя по тегу |
| speed | Оружие ближнего боя или сапоги |
| resilience, fortitude | Броня или щит |
| heat | Оружие ближнего боя или броня |
| wind | Сапоги, лук или арбалет |

[Правила совместимости](../../src/main/java/org/slavicmyths/content/runes/RuneRework.java), [баланс](../../src/main/java/org/slavicmyths/content/runes/RuneBalance.java), [отказы установки](../../src/main/java/org/slavicmyths/content/runes/RuneSocketRules.java).

## Высшие руны

На одном предмете нельзя сочетать две руны V или руну V с руной, чей ID оканчивается на _iv. Отдельно проверяются конфликты инструментальных и особых рун IV. Большинство оружия Края, оружие Академии и четыре комплекта Края имеют максимум 4 гнезда; два предмета поддержки Края не поддерживают гнёзда. У прочих предметов число зависит от материала и конкретного ID. Существовавшие ранее открытые гнёзда сохраняются.

Руны V требуют совместимого снаряжения Края, ёмкости от 3 или незеритового инструмента/оружия подходящего типа; дополнительная проверка вида предмета обязательна. Фазовый след — сапоги, вечный свет/искажение — нагрудник, ясность — шлем, невесомость — поножи. Инструментальные V соответствуют кирке, лопате, мотыге и топору. [EndRunes](../../src/main/java/org/slavicmyths/content/runes/end/EndRunes.java), [EndRuneRules](../../src/main/java/org/slavicmyths/content/runes/end/EndRuneRules.java).

## Список ID установки

Столбец «повтор» описывает базовое правило, не гарантирует совместимость. Русские названия — в [каталоге предметов](ITEM_CATALOG.md) и подсказках игры.

| ID установки | ID предмета | Повтор |
|---|---|---|
| `thunder` | `rune_thunder` | Нет |
| `heat` | `rune_heat` | Да |
| `forest` | `rune_forest` | Нет |
| `midday` | `rune_midday` | Нет |
| `shadow` | `rune_shadow` | Нет |
| `protection` | `rune_protection` | Нет |
| `life` | `rune_life` | Нет |
| `wind` | `rune_wind` | Да |
| `strength` | `rune_strength` | Да |
| `speed` | `rune_speed` | Да |
| `resilience` | `rune_resilience` | Да |
| `crushing` | `rune_crushing` | Да |
| `blood` | `rune_blood` | Да |
| `fortitude` | `rune_fortitude` | Да |
| `floating_weapon` | `rune_floating_weapon` | Нет |
| `flight` | `rune_flight` | Нет |
| `rare_protection` | `rune_rare_protection` | Нет |
| `death` | `rune_death` | Нет |
| `berserker` | `rune_berserker` | Нет |
| `sacrifice` | `rune_sacrifice` | Нет |
| `mining_1` | `mining_rune_1` | Нет |
| `mining_2` | `mining_rune_2` | Нет |
| `fortune_1` | `fortune_rune_1` | Нет |
| `ominous_aura` | `rune_ominous_aura` | Нет |
| `earth_heart_iii` | `rune_earth_heart_iii` | Нет |
| `stomp` | `rune_stomp` | Нет |
| `dispelling` | `rune_dispelling` | Нет |
| `pursuit` | `rune_pursuit` | Нет |
| `suppression` | `rune_suppression` | Нет |
| `battle_line` | `rune_battle_line` | Нет |
| `earth_lord_iv` | `rune_earth_lord_iv` | Нет |
| `frost_resistance` | `frost_resistance_rune` | Нет |
| `frost` | `frost_rune` | Нет |
| `waning` | `rune_of_waning` | Нет |
| `mor_breath` | `rune_mor_breath` | Нет |
| `dragon_flame` | `rune_dragon_flame` | Нет |
| `storm_strike` | `rune_storm_strike` | Нет |
| `counterstrike_iii` | `rune_counterstrike_iii` | Нет |
| `hunter_iii` | `rune_hunter_iii` | Нет |
| `last_stand_iii` | `rune_last_stand_iii` | Нет |
| `depths_iii` | `rune_depths_iii` | Нет |
| `veles_oath_iv` | `rune_veles_oath_iv` | Нет |
| `unbreakable_iv` | `rune_unbreakable_iv` | Нет |
| `perun_rage_iv` | `rune_perun_rage_iv` | Нет |
| `forest_spirit_iv` | `rune_forest_spirit_iv` | Нет |
| `mastery_iv` | `rune_mastery_iv` | Нет |
| `miner_iii` | `rune_miner_iii` | Нет |
| `excavator_iii` | `rune_excavator_iii` | Нет |
| `farmer_iii` | `rune_farmer_iii` | Нет |
| `lumberjack_iii` | `rune_lumberjack_iii` | Нет |
| `miner_iv` | `rune_miner_iv` | Нет |
| `excavator_iv` | `rune_excavator_iv` | Нет |
| `farmer_iv` | `rune_farmer_iv` | Нет |
| `lumberjack_iv` | `rune_lumberjack_iv` | Нет |
| `ash_mantle` | `rune_ash_mantle` | Нет |
| `magma_1` | `rune_magma_1` | Нет |
| `magma_2` | `rune_magma_2` | Нет |
| `shadow_face` | `rune_shadow_face` | Нет |
| `morova_lingering` | `rune_morova_lingering` | Нет |
| `trizna_ember_ward` | `rune_trizna_ember_ward` | Нет |
| `tremor_iii` | `rune_tremor_iii` | Нет |
| `tide` | `rune_tide` | Нет |
| `abyss` | `rune_abyss` | Нет |
| `storm` | `rune_storm` | Нет |
| `navya_roots` | `rune_navya_roots` | Нет |
| `unpaid_debt` | `rune_unpaid_debt` | Нет |
| `beast_hunger` | `rune_beast_hunger` | Нет |
| `crushing_pressure` | `rune_crushing_pressure` | Нет |
| `icy_fever` | `rune_icy_fever` | Нет |
| `fiery_retribution` | `rune_fiery_retribution` | Нет |
| `silence` | `rune_silence` | Нет |
| `fracture` | `rune_fracture` | Нет |
| `deadly_harvest` | `rune_deadly_harvest` | Нет |
| `cursed_gaze` | `rune_cursed_gaze` | Нет |
| `eternal_flame` | `rune_eternal_flame` | Нет |
| `elemental_union` | `rune_elemental_union` | Нет |
| `unyielding` | `rune_unyielding` | Нет |
| `trial_health` | `rune_trial_health` | Нет |
| `trial_guard` | `rune_trial_guard` | Нет |
| `trial_might` | `rune_trial_might` | Нет |
| `trial_recovery` | `rune_trial_recovery` | Нет |
| `trial_tempering` | `rune_trial_tempering` | Нет |
| `trial_vitality` | `rune_trial_vitality` | Нет |
| `trial_blood` | `rune_trial_blood` | Нет |
| `trial_fire` | `rune_trial_fire` | Нет |
| `trial_ice` | `rune_trial_ice` | Нет |
| `trial_toxin` | `rune_trial_toxin` | Нет |
| `trial_mor` | `rune_trial_mor` | Нет |
| `trial_focus` | `rune_trial_focus` | Нет |
| `trial_laceration` | `rune_trial_laceration` | Нет |
| `trial_frostbite` | `rune_trial_frostbite` | Нет |
| `trial_poison` | `rune_trial_poison` | Нет |
| `trial_stagger` | `rune_trial_stagger` | Нет |
| `trial_thunder` | `rune_trial_thunder` | Нет |
| `trial_ignition` | `rune_trial_ignition` | Нет |
| `trial_mastery` | `rune_trial_mastery` | Нет |
| `trial_fortress` | `rune_trial_fortress` | Нет |
| `trial_steel` | `rune_trial_steel` | Нет |
| `trial_echo` | `rune_trial_echo` | Нет |
| `trial_titan` | `rune_trial_titan` | Нет |
| `trial_bastion` | `rune_trial_bastion` | Нет |
| `trial_elements` | `rune_trial_elements` | Нет |
| `trial_time` | `rune_trial_time` | Нет |
| `trial_doom` | `rune_trial_doom` | Нет |
| `trial_immortal` | `rune_trial_immortal` | Нет |
| `boarding_iii` | `rune_boarding_iii` | Нет |
| `captain_resolve_iii` | `rune_captain_resolve_iii` | Нет |
| `last_order_iv` | `rune_last_order_iv` | Нет |
| `drowned_iii` | `rune_drowned_iii` | Нет |
| `ghost_trail_iii` | `rune_ghost_trail_iii` | Нет |
| `wandering_soul_iv` | `rune_wandering_soul_iv` | Нет |
| `infected_waters_iii` | `rune_infected_waters_iii` | Нет |
| `depth_pressure_iv` | `rune_depth_pressure_iv` | Нет |
| `abyss_absorption_iv` | `rune_abyss_absorption_iv` | Нет |
| `sunken_kingdom_iv` | `rune_sunken_kingdom_iv` | Нет |
| `abyss_shell_iv` | `rune_abyss_shell_iv` | Нет |
| `rift_v` | `rune_rift_v` | Нет |
| `displacement_v` | `rune_displacement_v` | Нет |
| `phase_trail_v` | `rune_phase_trail_v` | Нет |
| `stolen_soul_v` | `rune_stolen_soul_v` | Нет |
| `eternal_light_v` | `rune_eternal_light_v` | Нет |
| `sky_resonance_v` | `rune_sky_resonance_v` | Нет |
| `dragon_heritage_v` | `rune_dragon_heritage_v` | Нет |
| `eternal_sleep_v` | `rune_eternal_sleep_v` | Нет |
| `constellations_v` | `rune_constellations_v` | Нет |
| `oblivion_v` | `rune_oblivion_v` | Нет |
| `primordial_mor_v` | `rune_primordial_mor_v` | Нет |
| `pursuing_star_v` | `rune_pursuing_star_v` | Нет |
| `clarity_v` | `rune_clarity_v` | Нет |
| `distortion_v` | `rune_distortion_v` | Нет |
| `weightlessness_v` | `rune_weightlessness_v` | Нет |
| `miner_v` | `rune_miner_v` | Нет |
| `excavator_v` | `rune_excavator_v` | Нет |
| `farmer_v` | `rune_farmer_v` | Нет |
| `lumberjack_v` | `rune_lumberjack_v` | Нет |

Реальные эффекты, сочетания и старые сохранения требуют игровых тестов. Не считать статический каталог проверкой каждого эффекта.
