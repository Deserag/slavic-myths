# Sanctuary guardian entity architecture

Baseline 2a9ab1267799b9ecdfe1d4dc0aa8ab2c8c46077c. Five native classes, four registered entity types, three default attribute builders, twelve native sync allocation sites (verify). Preserve health migration, arena/ledger identity, ritual and purification ordering, relic fragments, valve/block state, native IDs, client renderer contracts, and reward ownership. No game launch.

- [x] Inventory GuardianEntity, FireGuardian, SpringKeeper, WaterEcho, WaterPrison and mixed GuardianContent/GuardianRules.
- [x] Separate four native factories, default attributes, and canonical entity-owned state/timing/combat rules with compatibility facade. Keep GuardianRules.migrateRecord in existing world-record owner.
- [x] Extract common guardian targeting, goals, arena geometry and encounter lifecycle boundaries.
- [x] Extract FireGuardian attacks and SpringKeeper attacks, hazards and owned subordinate lifecycle.
- [x] Review native NBT, sync and purification/ledger boundaries; add differential/offline fixtures (execution/compilation pending CI).
- [ ] Final Java 21 build and source contracts. Runtime NOT_RUN.

Initial registry/rules CI SUCCESS (47648040000). Pursuit, target eligibility, fire crack and spring flood/whip/prison geometry extracted; exact-source inverse entries extended. Fire and spring per-instance attack executors extracted, including spring-owned prison/echo/valve lifecycle; native synchronization stays on SpringKeeper. Shared encounter tick and distinct lazy attack selectors extracted; standalone setup, native age/scene sync, direct superclass health, purification/NBT hooks retained. Added Java 21 differential fixture. Entity-only NBT schema extracted; exact legacy health adapter, native syncLayout/state/cancel/purification order and world-record migration preserved. All 12 native sync allocations verified in their original owners (9 GuardianEntity, 2 SpringKeeper, 1 WaterPrison). Added actual CompoundTag fixture and explicit CI gate; full integrated CI remains open. No reward, equipment, block, worldgen or asset changes.
