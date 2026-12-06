# Знахарство — стартовая концепция 01.12.2026

Статус: DRAFT / согласование владельцем. Не является разрешением на реализацию конкретных предметов, рецептов, станков, чисел баланса и генерации.

## 1. Ветка и границы

По поручению владельца создана `feature/znakharstvo-20261201` от актуального накопительного Badlands `feature/badlands-biome-20261127` @ `9af60a7436ecc5d63baae0e705a1518fd08fea62`. Корабельные ветки не входят в базу. Не менять main/release, не переносить корабельный код. Последующее объединение — по отдельному решению. Minecraft 1.21.1 / NeoForge / Java 21.

Цель: расширить существующую систему переработки природных ресурсов; знахарство как общее название для травничества и игровой алхимии. Пивоварение остаётся отдельной существующей системой с возможным переиспользованием отдельных ингредиентов и технологических операций. Праздничные обряды, дополнительные достижения и эндгейм-боссы — будущие направления; пока вне реализации.

## 2. Проверенная существующая основа

- ModItems / ModBlocks: wormwood, ground_wormwood, nettle, herb_pouch, fern_flower, venom_gland, raspberry, blueberry.
- BuyanFlora: chamomile, pasque_flower, globeflower — зарегистрированные растения Буяна; не менять их доступность без отдельного согласования.
- Brewing: fruit_press, fermentation_vat, small_keg; honey_infusion, forest_herbal_infusion, thunder_crystal_powder, существующие напитки и NBT.
- VatRecipe: режимы MALTING, INFUSION, WORT, MUST; не ломать старый формат рецептов.
- Модели ресурсов cranberry, lingonberry, skarapeya_gland, mor_dust, living_root и ряда других материалов присутствуют. Регистрацию, источники добычи, редкость и текущие применения каждого проверить до включения в рецепты.
- ModEffects: cut, wolf_cut, rare_bleeding, fracture, morova_plague, auka_frost, auka_frost_blood, solar_burn, lamya_drought, skarapeya_stone, skarapeya_black_blood и др. Не считать каждый эффект автоматически снимаемым; изучить механику и контракт босса.

## 3. Порядок согласования (предложение)

1. Инвентаризация сырья: registry ID, способ получения, биом, редкость, текущая роль.
2. Утвердить конечные игровые продукты и их эффекты.
3. Определить минимальные операции и промежуточные продукты.
4. Выбрать минимальное число рабочих станций, переиспользовать существующие там, где это оправдано.
5. Согласовать рецепты, доступность, время, баланс, интерфейсы.
6. Реализация после согласования; JEI, RU/EN, модели, тесты, сохранения и мультиплеер.

## 4. Черновой каталог сырья

| Группа | Кандидаты | Статус |
|---|---|---|
| Обычные травы | крапива, полынь | уже зарегистрированы |
| Редкие цветы | ромашка, тысячелистник, прострел, вереск, купальница, пижма, цветок папоротника | уже зарегистрированы; проверить добычу |
| Ягоды | малина, черника; клюква, брусника | первые две зарегистрированы; оставшиеся проверить |
| Сырьё чудовищ | ядовитая железа; железа Скоропеи | первая зарегистрирована, вторую проверить |
| Минеральное/магическое сырьё | громовой порошок; пыль Мора, живой корень | первое зарегистрировано, остальные проверить |
| Ванильные ресурсы | мёд, вода, уголь, грибы, паучий глаз, слизь, редстоун, светокаменная пыль | кандидаты для игровых рецептов |
| Новые растения | подорожник, мята, зверобой, шалфей, валериана, белена, болиголов | предложения, не утверждены; сначала проверить отсутствие аналогов |
| Новые фантастические материалы | лунная роса, ледяной мох, пепел очищения | предложения, не утверждены |

Все свойства и рецепты исключительно игровые, не сведения о реальном лечении или изготовлении ядов. Не переносить реальные рецептуры.

## 5. Черновые группы конечной продукции

Лекарства (кровотечение, отравление, отдельные проклятия, холод/жар); восстанавливающие настои; яды и временные оружейные покрытия; защитные масла и эликсиры; ритуальные составы. Точные эффекты, длительность, рецепты и баланс не утверждены. Учитывать существующие иммунитеты, типы существ, классы, руны и способности оружия. Не создавать универсального средства, отменяющего все механики боссов.

## 6. Операции и оборудование — предложения, не обязательный список

- Измельчение: ступка.
- Сушка: сушилка, если нужен отдельный осмысленный этап.
- Отваривание/настой: знахарский котёл либо совместимая операция существующего оборудования.
- Смешивание и очистка: алхимический стол или комбинированная станция.
- Концентрирование: перегонный аппарат только если это требует утверждённая продукция.
- Розлив: существующие сосуды или новые специализированные флаконы.
- Не создавать отдельный станок для каждой категории предметов. Не добавлять много промежуточных предметов без игровой пользы.

## 7. Открытые решения

Сколько новых растений и где растут; перенос/выращивание редких растений; сколько уровней мастерства и нужны ли они; фиксированные рецепты либо ограниченные варианты; использование травником и другими классами; применение мазей к себе/союзникам, ядов к оружию; число станций, интерфейсы, получение схем, длительность и стоимость.

На данном этапе изменена только документация. Код, registry ID, ресурсы, достижения, боссы и корабли не изменены. Build/GameTests/игровые тесты NOT_RUN (нет изменений реализации).

## 8. Инвентаризация существующего сырья (01.12.2026)

Владелец разрешил использовать ингредиенты ванильного Minecraft и Slavic Myths. Приоритет — переиспользование, а не новые растения. Все ID ниже из namespace slavicmyths, кроме явно ванильной группы. Это каталог кандидатов, не утверждённые рецепты.

| Источник кода/данных | Существующие ингредиенты |
|---|---|
| registry/ModItems.java | nettle, wormwood, ground_wormwood, flax, flax_stalk, birch_bark, fern_flower, water_grass, garlic, horseradish, black_radish, onion, mustard_seeds, ground_mustard, grated_horseradish, black_pepper, ground_black_pepper, crimson_pepper, ground_hot_pepper, sernica, coal_plum, venom_gland, desert_chitin, upyr_fang, klyk_volkolaka, nav_essence, solar_crystal, wolverine_frost_fang, gold_lizard_scale, pearl_fragment, ovinnaya_zola |
| buyan/BuyanFlora.java | chamomile, yarrow, pasque_flower, heather, globeflower, tansy; повторно не регистрировать; доступность Буяна проверить |
| garden/Gardens.java | raspberry, blueberry, blackcurrant, lingonberry, cranberry; существующие кусты и саженцы |
| brewing/Brewing.java | hops, malted_barley, fruit_pomace, berry_mash, honey_infusion, forest_herbal_infusion, thunder_crystal_powder |
| navya/NavyaBlocks.java | navya_roots, navya_hanging_roots, ghost_fungus |
| losthalls/HallsContent.java | spore_pouch, echo_vial, lightvein_shard |
| netherores/NetherOres.java | sulfur, raw_livingstone, raw_alatyrite, raw_runnik, raw_infernal_shard |
| savanna/SteppeWeapons.java + SteppeBossRewards.java | skarapeya_gland, skarapeya_scale, skarapeya_fang, div_eye, div_feather; трофеи, не расходовать в массовых базовых рецептах |
| marine/MarineRewards.java | pharaohka_tide_pearl, deep_sea_serpent_scale, ocean_zmey_storm_heart, stratim_bird_feather, tsar_pike_fang; редкие трофеи |
| sanctuary/SanctuaryContent.java | purifying_ash, pure_spring_drop, purified_water_bottle, spring_tear, sacred_ember; уже обладают собственной ролью, не заменять её |
| существующие loot_table/recipe | heat_berries (добыча с куста), cleansing_powder (существующие рецепты), mor_crystal (добыча блока), salt_crust (строительный блок, не считать пищевой солью автоматически) |

Ванильные кандидаты: dandelion, poppy, blue_orchid, allium, azure_bluet, oxeye_daisy, cornflower, lily_of_the_valley, wither_rose, fern, vine, lily_pad, glow_lichen, moss_block, kelp, seagrass, brown_mushroom, red_mushroom, nether_wart, crimson_fungus, warped_fungus, sweet_berries, glow_berries, apple, carrot, beetroot, pumpkin_seeds, wheat, honey_bottle, honeycomb, milk_bucket, sugar, water potion (minecraft:potion с компонентом воды), glass_bottle, bone_meal, charcoal, clay_ball, amethyst_shard, glowstone_dust, redstone, quartz, spider_eye, fermented_spider_eye, pufferfish, slime_ball, rabbit_foot, phantom_membrane, magma_cream, blaze_powder, ghast_tear, turtle_scute, breeze_rod, dragon_breath, echo_shard. Точные роли только после согласования продукции, с учётом ванильного зельеварения.

Отдельно перепроверить регистрацию и добычу animal_fat, dried_mushrooms, mor_dust, living_root, navya_ash и прочих модельных ресурсов; наличие модели не равно доступному предмету. Все указанные кандидаты должны пройти проверку survival-источников, действующего баланса, локализации и существующих рецептов до реализации. Не изменять трофеи/эффекты или генерацию без согласования. Никаких новых registry ID на этапе инвентаризации.
