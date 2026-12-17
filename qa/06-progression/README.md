# Прогрессия

- Классы
- Навыки
- Достижения
- Книга сказаний
- Награды
- Тупики прохождения
- Миграция талантов

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

## SETTLEMENT: population and civilian economy

`qa-settlement-economy.yml` — 8 native GameTests. Roster 17/12 roles, rotation and cross-city identities; nine noncombat resident roles serialize; six civilian professions across five tiers; direct two-trade profit cycles; actual two-cost barter, farmer stock/tier/XP; restock limit/distance/day rollover; hostile customer isolation and active menu closure; actual building population retry after blocked placement and no replacement after entity discard. No natural full-city census, real TCP GUI, long-cycle arbitrage or actual resident death acceptance inferred. Weapon items, gear stats and combat mechanics outside scope. Run: https://github.com/Deserag/slavic-myths/actions/runs/50035195939.

## CLASS-PROGRESS: progression and reward integrity

`qa-class-progress.yml` — 8 native GameTests: exact XP thresholds through level 50, points and level caps; all final lineages with parent and level restrictions; skill purchase and foreign-class rejection; 2048-entry permanent reward ledger; partial window award and restored state; invalid award amounts; native advancement replay and no recursive class XP; creative path separation and shared one-time rewards. Class XP is driven through the production grant APIs, not a full survival playthrough. No weapon, damage, animation or combat equipment acceptance. Initial run: https://github.com/Deserag/slavic-myths/actions/runs/50037229586.

## SURVIVAL-CHAIN: linked survival transactions

`qa-survival-chain.yml` — 4 native GameTests: paid seed trade -> planting -> harvest -> flour -> bread -> meal, flax -> fiber -> thread -> cloth -> crafted herbal table -> healing extract -> bandage -> healing, bark -> scroll -> book/charm -> first ritual -> personal advancement and book state with no repeated class XP, blocked kitchen input and output conservation across NBT roundtrip. Finite supplied raw starter stock and existing station fixtures, manually advanced native ticks and collected drops, not a fresh-world natural playthrough, real client UI or disk restart. No weapons. Initial run: https://github.com/Deserag/slavic-myths/actions/runs/50039468714.
