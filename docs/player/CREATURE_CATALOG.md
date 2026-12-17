# Существа и боссы: указатель по исходным тегам

Снимок источников: [6286444](https://github.com/Deserag/slavic-myths/commit/628644438db3547b7837d87726e1bf540eecd91f), 17.12.2026. Данные статические, не приёмка текущей игровой сборки. ID сохраняются; при изменении исходников сверять заново.

Список охватывает прямые slavicmyths ID восьми тегов nature (112 уникальных) и trait_boss (44 прямых ID). Это не runtime EntityType registry; динамические фазы, отдельные призывы и технические сущности могут не входить в эти теги. Не считать все типы самостоятельными природными мобами. Статическое определение природы не определяет агрессию, иммунитет или допустимость урона в любой фазе.

## Боссы

| ID | Название | Справочный текст (снимок Книги сказаний, не повторная проверка чисел) |
|---|---|---|
| `slavicmyths:academy_archalchemist` | Архалхимик | Начинает с колб яда, Мора, замедления и взрывов; способен лечиться и усиливаться. Позднее использует когти, укусы и захваты. Три формы сменяются при 80% и 50% здоровья. Победа в штатном испытании засчитывает печать ALCHEMIST. |
| `slavicmyths:academy_bookworm` | Книжный червь — Пожиратель рукописей | Сегментированное тело перемещается по поверхностям; ожившие книги участвуют в атаках, в том числе в клетке и рое. Уничтожение книг разрушает клетку. Победа в штатном испытании засчитывает печать LIBRARIAN. |
| `slavicmyths:academy_dream_eater` | Пожирательница сновидений | Использует песню, страх, темноту, зеркала кошмаров и нити; в третьей фазе — кошмар и резонанс. Победа в штатном испытании засчитывает печать DREAM_EATER. |
| `slavicmyths:academy_magister` | Верховный магистр | Применяет магические снаряды, ожившие книги, ловушки, отражения и разломы. В последней фазе добавляются лучи и ореол. Победа в штатном испытании засчитывает печать MAGISTER для этого экземпляра Академии. |
| `slavicmyths:academy_mentor` | Великий наставник | Сочетает выпады, парирование, броски оружия, цепи, учеников, моровые корни и ядро. Победа в штатном испытании засчитывает печать MENTOR; следите за заряженными атаками. |
| `slavicmyths:academy_primordial_mor` | Первородное порождение мора | Штатное финальное испытание открывается после шести печатей одного экземпляра Академии. Порождение атакует лапами, хвостом, укусами и дыханием, призывает духов и зомби. Учитывайте заражение и разделение при накоплении заряда. Печати хранятся как прогресс места, а не предметы инвентаря. |
| `slavicmyths:academy_void_architect` | Архитектор пустоты | Шесть боевых стоек: кинжалы, меч, молот, топор, копьё и посох. Также использует щупальца, крылья и моровые атаки. Подстраивайте дистанцию под текущее оружие. Победа в штатном испытании засчитывает печать VOID_ARCHITECT. |
| `slavicmyths:ant_queen` | Королева муравьёв | Королева муравьёв сражается вместе с наземными и летающими муравьями. Следите за численностью прислужников и освобождайте пространство для манёвра. |
| `slavicmyths:basilisk` | Василиск | Базовое здоровье 1400, увеличивается в групповом бою. Накапливает окаменение, использует дыхание и стражников; вторая фаза начинается при половине здоровья. |
| `slavicmyths:copper_mistress` | Хозяйка Медной горы | Испытание с базовым здоровьем 1600; использует молоты, кирку, водные, огненные и рудные атаки. При 159 здоровья признаёт победу, а не погибает. |
| `slavicmyths:cursed_volkolak` | Проклятый Оборотень | Проклятый волколак чередует укусы, серии когтей, прыжки и обход. Его вой и захват требуют внимания к подготовке и выходу из ближнего боя.  Изучение отмечается отдельным взаимодействием или связанным игровым событием.  Проклятый волколак требует следить за сменой действий, а не отвечать одинаково на любой рывок. Укус, когти и прыжок отличаются по видимой подготовке; обход меняет направление следующей угрозы. Вой и захват делают тесное место особенно неудобным. Оставьте себе выход до начала серии и наблюдайте за восстановлением после движения. Проклятый вариант выделен отдельно от обычного волколака, поэтому знакомство с первым зверем ещё не объясняет все действия этой встречи. |
| `slavicmyths:deadbog_master` | Хозяин Гиблой топи | Базовое здоровье 1300. Три фазы с ударами, корнями и пробуждением рощи. При низком здоровье постепенно ломаются ветви. |
| `slavicmyths:defiled_spring_keeper` | Осквернённая хранительница источника | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:div` | Див | Базовое здоровье 1600. Когти, крылья, хвост, захват, перья, крик и проклятый взгляд; три фазы и накопление заряда судьбы. |
| `slavicmyths:dozhinnik` | Дожинник — Хранитель последнего снопа | В обычном мире подготовьте поле 7×7. В центре положите блок сена, остальные 48 клеток заполните зрелой пшеницей, рожью, овсом или ячменём на пашне. Нужен открытый доступ к небу. На закате (12000–13500 тиков игрового дня) нажмите серпом по центральному сену. При успешном вызове сноп исчезнет, а растения вернутся к первой стадии роста. |
| `slavicmyths:extinguished_flame_guardian` | Страж погасшего пламени | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:great_griffon_vulture` | Великий белоголовый сип | Базовое здоровье 1000. Первая фаза — пикирование, захват и зов стаи; вторая — пыль и рывки. Голова получает повышенный урон. |
| `slavicmyths:great_poloz` | Великий Полоз | Полоз получает урон по любой части тела с первой фазы. Сражение проходит в три фазы; руины и порча остаются после победы. Ядро и чешуя — трофеи. Образ вдохновлён уральскими сказами; порча и бой — игровая интерпретация. |
| `slavicmyths:grove_guardian` | Сторож чащи | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:hala` | Хала | Базовое здоровье 800. Луч, залп, сфера, столпы и пикирование. Накапливаемый жар снижает эффективность лечения и усиливает уязвимость; вода ускоряет охлаждение. |
| `slavicmyths:ice_queen` | Ледяная королева | Ледяная королева окружена ледяными зверями, големами и копиями бойцов. В книге отдельно отмечаются встречи с её прислужниками. |
| `slavicmyths:idolishche_poganoe` | Идолище Поганое | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:indrik_zmey` | Индрик-змей | Расчётное здоровье 1100. Использует когти, хвост, подкоп, таран, минеральные атаки и землетрясение; число рывков зависит от фазы. |
| `slavicmyths:kalin_tsar` | Калин-царь | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:karachun` | Карачун | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:kartaus` | Картаус Рыжий Ус | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:kupala` | Иван Купала — Владыка купальской ночи | В обычном мире ночью сделайте четыре блока воды-источника квадратом 2×2. Вокруг — 12 цветов по периметру квадрата 4×4, на один блок выше воды. Над водой должно быть открытое небо и свободное место для появления босса. Щёлкните по одному из цветов огнивом. При сохранении условий обряд длится 10 секунд. |
| `slavicmyths:lamya` | Ламя | Расчётное здоровье 2000. Сочетает стихии, засуху, когти и жало хвоста; в комбинированных атаках объединяет несколько стихий. |
| `slavicmyths:lighthouse_guardian` | Хранитель Великого маяка | Три фазы: лучи и сферы, цепи тьмы и световые столпы, затем затмение и смена полярности маяка. Следите за подготовкой лучей и зон маяка; не стойте на месте во время затмения. |
| `slavicmyths:magma_lord` | Повелитель магмы | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:marinka` | Маринка | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:maslenitsa` | Владычица Пепельного Чучела | На открытом месте соберите чучело в одной вертикальной плоскости. Снизу одно горючее бревно; на следующем уровне три снопа сена в ряд; ещё выше бревно, сено, бревно; наверху резная тыква. Под нижним бревном можно поставить зажжённый костёр либо подвести огонь к чучелу. Оставьте свободное пространство до 7 блоков над основанием. Обряд длится 30 секунд; рядом не должно быть другого живого босса Масленицы. |
| `slavicmyths:morova_deva` | Морова дева | Относится к обрядовым боссам Нижнего мира; переходит между боевыми фазами. В актуальном сохранении базовое здоровье обновляется до 1600. |
| `slavicmyths:morozko` | Морозко | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:posten` | Постень — Хозяин Чертогов | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:sand_king` | Царь песков | Три фазы: жало, клешни и прыжки; со второй добавляется серия ударов, с третьей — мощный удар о землю. Последняя фаза начинается при 35% здоровья. |
| `slavicmyths:ship_captain` | ship_captain | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:skim_beast` | Ским-зверь | Индивидуальный аудит встречи и награды необходим |
| `slavicmyths:storm_idol` | Проклятый идол | Проклятый идол использует четыре кулака и вихревые атаки. Опасны удары по площади, подбрасывание и шторм; держите возможность отойти из зоны удара. |
| `slavicmyths:trizna_prince` | Князь Последней Тризны | Базовое здоровье 2200 в актуальном балансе. Следите за сменой фаз; связан с кострищем Тризны. |
| `slavicmyths:tugarin_zmey` | Тугарин Змей | Тугарин имеет две боевые фазы с переходом. Каменные снаряды и змеиный образ принадлежат его встрече, а не новым отдельным боссам.  В настоящей таблице добычи указаны: Набойка Тугарина, Руна берсерка, Осколок руна берсерка, Парные клинки Тугарина, Тугаринова кожа, Ус Тугарина, Змеиная пряжка. Выпадение зависит от её условий и случайности, а не гарантируется чтением книги.  Встреча с Тугарином продолжается после перехода между боевыми фазами. Изменение образа означает развитие одного боя, поэтому нельзя оценивать его только по первому спокойному положению. Следите за камнями и расположением самого противника. Змеиная проекция относится к хозяину встречи: её вид не доказывает появление ещё одного самостоятельного босса. Подготовьте возможность сменить позицию и сохраняйте внимание после перехода, пока реальное игровое событие не подтвердит завершение боя с Тугарином. |
| `slavicmyths:winter_owl` | Зимний филин | Две стадии боя: пикирование, перья, сосульки, руны и захват; позднее метель, вихри и призыв духов. Базовое здоровье 1100. |
| `slavicmyths:zharenitsa` | Жареница — Хозяйка гари | Летающий противник; вторая фаза начинается при половине здоровья. В бою используются огненные кольца, шипы и вихри. |
| `slavicmyths:zmey_gorynych` | Змея Горыныча | Игровая интерпретация: три головы заражены Мором. Очищение сохраняет древнему змею жизнь. |

## Природа существ

| ID | Название | Nature tag | Статический boss tag |
|---|---|---|---|
| `slavicmyths:alyosha_popovich` | Алёша Попович | humanoid | — |
| `slavicmyths:ant_queen` | Королева муравьёв | animal | да |
| `slavicmyths:ash_spirit` | Пепельный дух | spirit | — |
| `slavicmyths:ataman` | Атаман | humanoid | — |
| `slavicmyths:awakened_willow` | Пробуждённая ива | plant | — |
| `slavicmyths:baba_yaga` | Баба-яга | humanoid | — |
| `slavicmyths:bandit_archer` | Разбойник-лучник | humanoid | — |
| `slavicmyths:bandit_fighter` | Разбойник-боец | humanoid | — |
| `slavicmyths:bandit_heavy` | Тяжёлый разбойник | humanoid | — |
| `slavicmyths:bandit_senior` | Старший разбойник | humanoid | — |
| `slavicmyths:bannik` | Банник | spirit | — |
| `slavicmyths:bear_cub` | Медвежонок | animal | — |
| `slavicmyths:boar` | Кабан | animal | — |
| `slavicmyths:bolotnik` | Болотник | spirit | — |
| `slavicmyths:bone_crawler` | Костяной ползун | undead | — |
| `slavicmyths:brown_bear` | Бурый медведь | animal | — |
| `slavicmyths:buried_volkhv` | Погребённый волхв | undead | — |
| `slavicmyths:carp` | Карп | animal | — |
| `slavicmyths:chud_artisan` | Ремесленник Чуди | humanoid | — |
| `slavicmyths:chud_guard` | Страж Чуди | humanoid | — |
| `slavicmyths:chud_resident` | Житель Чуди | humanoid | — |
| `slavicmyths:coal_crawler` | Углеполз | elemental | — |
| `slavicmyths:crayfish` | Речной рак | animal | — |
| `slavicmyths:cursed_tree` | Проклятое древо | plant | — |
| `slavicmyths:cursed_volkolak` | Проклятый Оборотень | mythical_beast | да |
| `slavicmyths:deadbog_master` | Хозяин Гиблой топи | plant | да |
| `slavicmyths:deadbog_wisp` | Блуждающий огонёк | spirit | — |
| `slavicmyths:defiled_spring_keeper` | Осквернённая хранительница источника | spirit | да |
| `slavicmyths:desert_ant` | Пустынный муравей | animal | — |
| `slavicmyths:div` | div | mythical_beast | да |
| `slavicmyths:dobrynya_nikitich` | Добрыня Никитич | humanoid | — |
| `slavicmyths:doe` | Олениха | animal | — |
| `slavicmyths:domovoy` | Домовой | spirit | — |
| `slavicmyths:earth_servant` | Слуга земли | construct | — |
| `slavicmyths:earth_spirit` | Дух земли | spirit | — |
| `slavicmyths:ekhovik` | Эховик | mythical_beast | — |
| `slavicmyths:elder_vodyanoy` | Старший Водяной | spirit | — |
| `slavicmyths:extinguished_flame_guardian` | Страж погасшего пламени | elemental | да |
| `slavicmyths:finist` | Финист Ясный Сокол | humanoid | — |
| `slavicmyths:fire_serpent` | Огненный змей | elemental | — |
| `slavicmyths:firebird` | Жар-птица | mythical_beast | — |
| `slavicmyths:flying_desert_ant` | Летающий пустынный муравей | animal | — |
| `slavicmyths:forest_wolf` | Лесной волк | animal | — |
| `slavicmyths:great_poloz` | Великий Полоз | mythical_beast | да |
| `slavicmyths:grey_wolf` | Серый Волк | mythical_beast | — |
| `slavicmyths:grey_wolf_support` | Серый Волк — поддержка | mythical_beast | — |
| `slavicmyths:griboshmyg` | Грибошмыг | plant | — |
| `slavicmyths:grove_guardian` | Сторож чащи | spirit | да |
| `slavicmyths:guardian_water_echo` | Водное воплощение | elemental | — |
| `slavicmyths:guardian_water_prison` | Водяная темница | elemental | — |
| `slavicmyths:gulokryl` | Гулокрыл | mythical_beast | — |
| `slavicmyths:heat_salamander` | Жаровая саламандра | animal | — |
| `slavicmyths:idolishche_poganoe` | Идолище Поганое | mythical_beast | да |
| `slavicmyths:igosha` | Игоша | spirit | — |
| `slavicmyths:ilya_muromets` | Илья Муромец | humanoid | — |
| `slavicmyths:kalin_common_soldier` | Воин Калина | humanoid | — |
| `slavicmyths:kalin_elite_soldier` | Дружинник Калина | humanoid | — |
| `slavicmyths:kalin_tsar` | Калин-царь | humanoid | да |
| `slavicmyths:kalin_war_horse` | Боевой конь Калина | animal | — |
| `slavicmyths:karachun` | Карачун | spirit | да |
| `slavicmyths:karachun_raven` | Ворон Карачуна | animal | — |
| `slavicmyths:kartaus` | Картаус Рыжий Ус | humanoid | да |
| `slavicmyths:kartaus_banner` | Чёрное знамя | construct | — |
| `slavicmyths:kartaus_curse_anchor` | Печать оков | construct | — |
| `slavicmyths:kikimora` | Кикимора | spirit | — |
| `slavicmyths:kladovik` | Кладовик | humanoid | — |
| `slavicmyths:kot_bayun` | Кот Баюн | mythical_beast | — |
| `slavicmyths:kurgan_druzhinnik` | Курганный дружинник | undead | — |
| `slavicmyths:kurgan_voevoda` | Курганный воевода | undead | — |
| `slavicmyths:kuzya` | Домовёнок Кузя | spirit | — |
| `slavicmyths:large_podzemnik` | Крупный Подземник | humanoid | — |
| `slavicmyths:leshy` | Леший | spirit | — |
| `slavicmyths:likho_one_eyed` | Лихо Одноглазое | spirit | — |
| `slavicmyths:magma_lord` | Повелитель магмы | elemental | да |
| `slavicmyths:marinka` | Маринка | humanoid | да |
| `slavicmyths:marinka_hex_focus` | Сердце заклятия | construct | — |
| `slavicmyths:marinka_tur_minion` | Заколдованный тур | mythical_beast | — |
| `slavicmyths:morozko` | Морозко | spirit | да |
| `slavicmyths:morozko_ice_double` | Ледяной двойник Морозко | elemental | — |
| `slavicmyths:nav` | Навь | undead | — |
| `slavicmyths:navka` | Навка | spirit | — |
| `slavicmyths:navya_wisp` | Навий огонёк | spirit | — |
| `slavicmyths:nightingale` | Соловей-разбойник | humanoid | — |
| `slavicmyths:nochnitsa` | Ночница | spirit | — |
| `slavicmyths:oskolnik` | Оскольник | construct | — |
| `slavicmyths:ovinnik` | Овинник | spirit | — |
| `slavicmyths:pekelnik` | Пекельник | elemental | — |
| `slavicmyths:pesigolovets` | Песиголовец | humanoid | — |
| `slavicmyths:pike` | Щука | animal | — |
| `slavicmyths:player_ice_double` | Ледяная копия %s | elemental | — |
| `slavicmyths:podvey` | Подвей | spirit | — |
| `slavicmyths:podzemnik` | Подземник | humanoid | — |
| `slavicmyths:polevik` | Полевик | spirit | — |
| `slavicmyths:poludnitsa` | Полудница | spirit | — |
| `slavicmyths:posten` | Постень — Хозяин Чертогов | spirit | да |
| `slavicmyths:rootling` | Корневик | plant | — |
| `slavicmyths:rusalka` | Русалка | spirit | — |
| `slavicmyths:sheptun` | Шептун | spirit | — |
| `slavicmyths:ship_captain` | ship_captain | undead | да |
| `slavicmyths:sivka_burka` | Сивка-Бурка | animal | — |
| `slavicmyths:skim_beast` | Ским-зверь | mythical_beast | да |
| `slavicmyths:slag_crab` | Шлаковый краб | animal | — |
| `slavicmyths:sparkling` | Искровик | elemental | — |
| `slavicmyths:stag` | Олень | animal | — |
| `slavicmyths:tugarin_zmey` | Тугарин Змей | mythical_beast | да |
| `slavicmyths:unresting_prince` | Неупокоенный князь | undead | — |
| `slavicmyths:upyr` | Упырь | undead | — |
| `slavicmyths:vent_golem` | Жерловик | construct | — |
| `slavicmyths:vodyanoy` | Водяной | spirit | — |
| `slavicmyths:volkolak` | Волколак | mythical_beast | — |
| `slavicmyths:zharenitsa` | Жареница — Хозяйка гари | elemental | да |
| `slavicmyths:zmey_gorynych` | Змея Горыныча | mythical_beast | да |

## Как проверять описание встречи

Сверять естественный спавн/структуру/ритуал, состояние NPC, фазы, способ завершения, награду и повторяемость. В книге запись может открываться без победы. Источники: [теги сущностей](../../src/main/resources/data/slavicmyths/tags/entity_type), [код боссов](../../src/main/java/org/slavicmyths/entity/boss), [система сказаний](../../src/main/java/org/slavicmyths/tales), [требования к мобам](../requirements/03-MOBS-BOSSES.md). [Руководство по встречам](ENCOUNTERS.md).
