# Боевые механики

- Фазы боссов
- Навигация
- Урон
- Награды
- Повторные встречи
- Иммунитеты
- Смерть игрока
- Совместный бой

Реестр и критерии: [catalog.json](../catalog.json). Дополнительные проверки фиксируются в реестре до реализации.

## MOB: ordinary creatures

`qa-creature-contracts.yml` runs 10 native tests across 20 registered species, player-specific relations, homes, warning/pressure contracts, state persistence, family creation, deterministic family-plan sampling and spawn predicates. It does not certify full AI navigation or natural population balance. Verified 10/10: https://github.com/Deserag/slavic-myths/actions/runs/50029986660.
