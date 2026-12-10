# Кощей — проверка исходников и стартовый баланс (#569)
Дата 2026-12-10. Проверенная база main e3a5a72aaffd5ac9221fa56c482fe3c0e38fff59; ветка feature/koschei-castle @ a1b92db. Ветка отстаёт от main; автоматическое слияние не выполнялось. Владелец одобрил концепцию иглы, бессмертия и достижения; приступаем к проверкам. Все численные параметры ниже — предложение для согласования, не измерения и не production code.

## Проверка исходников
- MotherDragonRules: 3600 HP, капитуляция 150 HP, фазы 2700/1800/900. pressure +12% за фазу; magicDamage raw*0.52, caps 14/16/18/20. MotherDragon.hit применяет mobAttack/indirectMagic и логирует фатальные попадания; броня/сопротивление/защита и окна попаданий принципиальны. Не переносить множители давления/резонанса на Кощея без замеров.
- NineMorCombatRules: effective 3500 / internal 1024. PolozRules 3000, Stargazer 3000, GorynychRules 2800 logical (старое значение 3600 в исторической таблице), Sirin 2800, LighthouseGuardian 2700, MorovoyZmeyCombatRules effective 2600/internal 1024, OceanZmeyRules 1800, DeepSeaSerpentRules 1400. Не исчерпывающий runtime аудит всего реестра. CreatureHealthBalance.uncappedMaximum позволяет использовать здоровье выше 1024; проверять native, logical и сохранение.
- ModEffects.FRACTURE: I движение -20%, II также скорость атак -25%, III блокировка физической левой руки (FractureHooks, 600 ticks при штатном apply). Для Кощея ограничить степень/длительность и не вызывать накопительный apply в каждой атаке. ModEffects.RARE_BLEED и CutEffect имеют player/PvP контракты; WolfBleeding.apply(LivingEntity,ServerPlayer) уже имеет mob-origin путь и общий DoT cadence/cap. Переиспользовать или выделить общий mob-origin адаптер с корректной атрибуцией, без дублирующих кровотечений. Vanilla Darkness/Poison; проверить иммунитет/снятие. Не ломать систему рун.
- EncounterMilestoneCredit / AdvancementMilestones: существующие механизмы учёта участия и выдачи достижений, eligible excludes creative/spectator; специальная точка окончательной победы, не genericKill. Ветка может не содержать актуальных версий этих классов; согласовать интеграцию до реализации.
- Игла: serpent_fortress loot pool steel weight 5/8 (62.5% на один roll, 1–2), GorynychRewards claim даёт 4 чешуи за очищение и повторное получение через shed; MarineRewards даёт 5 чешуек глубин при смерти Морского змея; BossLootV25 имеет выдачу 2–3 костей Морового огненного змея при подходящем источнике урона. Проверить delayed death path MorovoyFireZmey (genericKill после 65 ticks) на сохранение атрибуции: возможен блокер выдачи. Minecraft dragon_breath — сбор дыхания ванильного дракона бутылкой. MotherDragon.dropAllDeathLoot пуст, капитуляция вместо смерти, end_family_dragon loot пуст. Новый компонент за победу над Матерью — обязательная зависимость, пока не реализована. Нельзя считать рецепт доступным целиком. Сталь расходуется в других рецептах; проверить повторную добываемость. Согласовать изменения item/advancement с владельцем подсистемы (ARCHITECTURE_WORK_SPLIT).

## Предварительный профиль Кощея
4800 HP (2400 сердец); пороги 3600/2400/1200; затем 1 HP/бессмертие. Четыре фазы, не регрессируют от лечения, переходы нельзя пропускать одним большим ударом (явный floor/gate). Высота 2.5 блока; follow range 64, границы арены, без разрушения блоков. Броня 14/8/16/18, toughness 4/2/6/8, attack damage 26/18/30/34, movement .32/.28/.40/.35, knockback resistance .9/.9/1/1. Никакого дополнительного скрытого общего множителя урона или blanket immunity. Параметры скорости — атрибуты, не измеренные blocks/s.
Числа ниже raw HP до брони/эффектов; CD в секундах, от начала действия, не означает непрерывного использования. При 20 TPS. Базовые удары являются частью общего AI scheduler, не дополнительный независимый поток. Предлагаемые отдельные skill budgets (не утверждены).
| Фаза | Навык | raw HP / эффект | CD с |
|---|---|---|---|
| I | Жатва душ / основной взмах | 26 physical, heal 30% фактического прямого урона, cap 12 HP за цель/взмах и 24 HP за взмах | 2.2 |
| I | Взмах жнеца | 30 physical + bleed | 5 |
| I | Кровавый полумесяц | 18 physical projectile | 5 |
| I | Восстание мёртвых | до 4 обычных скелетов | 22 |
| I | Кровавый залп | 3x10 magic; max 2 попадания на цель; 20 крови | 8 |
| I | Багряные шипы | 22 physical; 25 крови | 10 |
| I | Кровавый круг | 2x8 magic; 35 крови | 13 |
| I | Великая жатва | 38 physical + bleed; 50 крови | 18 |
| II | Восстание гигантов | 1–2 гиганта, общий лимит 2 | 28 |
| II | Сгусток тьмы | 14 magic + Darkness 3s | 3 |
| II | Тёмный обстрел | 3x8 magic; max 2 попадания/цель | 7 |
| II | Ядовитая скверна | 10 magic + Poison I 5s | 10 |
| II | Покров тьмы | Darkness 4s, без прямого урона | 14 |
| II | Луч некроманта | 18 magic, один принятый удар на цель | 9 |
| II | Врата тьмы | до 2x9 magic на цель | 12 |
| II | Воля повелителя | +20% урона гигантов 6s | 18 |
| III | Цепной захват | 20 physical, подтягивание только по accepted hit | 8 |
| III | Казнь палача | 3x14 physical, отдельные окна попаданий | 7 |
| III | Сокрушение костей | 34 physical + fracture I/II | 7 |
| III | Вихрь топоров | max 2x16 physical на цель | 9 |
| III | Разрез пространства | 24 physical | 6 |
| III | Раскол земли | 28 physical, max 1 за каст на цель | 10 |
| III | Пространственный рывок | 22 physical | 5 |
| III | Разрыв реальности | 2x12 magic, cap 24 | 14 |
| IV | Осквернённый удар | 34 physical + один из трёх эффектов | 2.4 |
| IV | Царская защита | фронтальный блок 2s, уязвимость сзади и 1.5s recovery | 9 |
| IV | Ответ бессмертного | 36 physical, только после блока | 8 |
| IV | Удар щитом | 18 physical + knockback | 6 |
| IV | Багряный разрез | 26 physical + bleed | 7 |
| IV | Разрез тьмы | 18 magic + Darkness 3s | 8 |
| IV | Раскол пространства | 32 physical + fracture I | 10 |
| IV | Приговор Кощея | 36 physical + bleed I, Darkness 3s, Poison I 4s, fracture I; телеграф 1.8s | 20 |

I: кровь 0..100, +2 за каждый фактически потерянный HP/absorption от прямой атаки Кощея (округление накопления, без призывов/DoT/blocked), расходы при старте каста, не за каждый снаряд. Лечение не выше порога уже пройденной фазы, cap общего лечения 240 за фазу как стартовый вариант. Bleed 8s, предложено 1–2 ступени, переиспользовать общий cadence; не давать два независимых DoT. II: 3–5 блоков над ареной, посадка на 5s после ~8s воздуха, неуязвимости в воздухе нет, anti-air по реальному 3D hit geometry. III: цепь от самого топора, бросок до 16 блоков, предупреждение ~1s, pull до 2.5 блока от босса, max 0.8s, исключить сброс в пустоту/через стену, окно уклонения перед серией, после pull 3s иммунитет к повторному захвату. Fracture I/II 8–12s; III только отдельный согласованный приём, не обычные удары. IV: чередование эффектов меча, ограниченный блок, без полного копирования всех активных навыков предыдущих фаз. Предлагается не возвращать ресурс крови/постоянное лечение и призывы в IV без отдельного согласования.
Призывы: обычный скелет 2 блока, 40 HP, armor 4, melee 8, max 6 одновременно, до 4 за cast; giant 5.5 блока, 220 HP, armor 10, melee 24, heavy stomp 30, max 2; независимые телеграфы, no loot/xp, cleanup на смене фазы/финале/abandon согласно encounter policy. Проверить arena clearance 5.5b and pathfinding. Предложенные числа, не runtime.
## Проверки баланса
- 4800 / effective DPS 12,18,25 = 400,267,192 s без дополнительного лечения; effective DPS включает armor, movement, shield, downtime, not tooltip. Это арифметика, не замер. Цель стартовой калибровки 3–6 минут для оснащённого одиночного игрока; 2–4 минуты для группы, не гарантия.
- Проверить реальный HP клиента/сервера и на reload, thresholds и terminal state. Реестр: определить максимум native/logical всех boss IDs с default variants; 4800 только после gate strongest.
- Реальные игроки/fixtures: ванильная алмазная, незеритовая и актуальные топовые модовые сборки; обычный hit, crit, shield, resistance, absorption, ranged, melee, moving, airborne, 1/2/4 участника. Измерять effective HP+absorption delta, наносимый DPS, time-to-kill, долю промахов, hit cadence, суммарный burst/DoT per 2s, время недоступности, лечение/кровь. Не применять несколько неограниченных overlapping damage packets, не сбрасывать hurt cooldown глобально. Отдельно проверять смерть игрока и сброс столкновения, не обещать отсутствие one-shot без runtime.
- Immortality: 1 HP, обычные атаки отклонены, needle только прямым player hit after IV; no early consume, one consumption/one finalization, persistent state and participants, no genericKill award, no duplicate achievement, reconnect/full inventory recovery for dragon component. Проверить group achievement и целостность состояния.
- Build Java 21, server/client tests and visuals после реализации. Сейчас только source audit + arithmetic; никаких запусков нового босса, изменения production или main.

