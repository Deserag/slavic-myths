# Savanna boss architecture — main

Baseline cd26bc23e541e965787135f566bd8c025f88aebc. Primary bosses Div, Polkan, Skarapeya. Animal herds, pack AI, missile, poison and curse consumers are separate native owners; reward/equipment and spawning owners remain untouched.

- [x] Inventory primary bosses and canonical default attributes.
- [x] Extract ordered Div and Skarapeya attack selection without changing readiness, phase or sequence ordering.
- [ ] Polkan attack selection, rules and encounter.
- [ ] Native execution, movement, projectile/hazard lifecycles, persistence and registry review.
- [ ] Deferred compile, contracts and runtime.

Existing IDs, phase constants, health, cooldowns and synced data unchanged. No new tests or manual build.
