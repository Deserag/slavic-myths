# Sanctuary guardian entity architecture

Baseline 2a9ab1267799b9ecdfe1d4dc0aa8ab2c8c46077c. Five native classes, four registered entity types, three default attribute builders, twelve native sync allocation sites (verify). Preserve health migration, arena/ledger identity, ritual and purification ordering, relic fragments, valve/block state, native IDs, client renderer contracts, and reward ownership. No game launch.

- [x] Inventory GuardianEntity, FireGuardian, SpringKeeper, WaterEcho, WaterPrison and mixed GuardianContent/GuardianRules.
- [x] Separate four native factories, default attributes, and canonical entity-owned state/timing/combat rules with compatibility facade. Keep GuardianRules.migrateRecord in existing world-record owner.
- [x] Extract common guardian targeting, goals, arena geometry and encounter lifecycle boundaries.
- [x] Extract FireGuardian attacks and SpringKeeper attacks, hazards and owned subordinate lifecycle.
- [x] Review native NBT, sync and purification/ledger boundaries; add differential/offline fixtures (execution/compilation SUCCESS).
- [x] Final Java 21 build and source contracts. Runtime NOT_RUN.

Initial registry/rules CI SUCCESS (47648040000). Pursuit, target eligibility, fire crack and spring flood/whip/prison geometry extracted; exact-source inverse entries extended. Fire and spring per-instance attack executors extracted, including spring-owned prison/echo/valve lifecycle; native synchronization stays on SpringKeeper. Shared encounter tick and distinct lazy attack selectors extracted; standalone setup, native age/scene sync, direct superclass health, purification/NBT hooks retained. Added Java 21 differential fixture. Entity-only NBT schema extracted; exact legacy health adapter, native syncLayout/state/cancel/purification order and world-record migration preserved. All 12 native sync allocations verified in their original owners (9 GuardianEntity, 2 SpringKeeper, 1 WaterPrison). Added actual CompoundTag fixture and explicit CI gate; full integrated CI SUCCESS. No reward, equipment, block, worldgen or asset changes.

## Verification and next checkpoint

- Initial registry/rules run 47648040000 SUCCESS; pursuit/targeting/geometry run 47650630391 both jobs SUCCESS.
- Encounter/selection run 47651005535: static gate and new pure Java priority/rules fixture SUCCESS; clean build SUCCESS.
- NBT/sync checkpoint 726d496 (47651231390): final integrated CI SUCCESS. Exact inverse reconstruction verified against baseline for all seven affected original files before the NBT slice; the new NBT slice adds its exact inverse. Native synchronization owner/order inspected and scheduled in CI.
- Existing GuardianChecks from tools/guardian-tests used obsolete fire/water 500/450 maxima and 25/22.5 thresholds. Historical production baseline 2a9ab126 already has 1000/1000 maxima and 50/50 thresholds; update only the two stale test expectations and execute existing arena, ledger, mesh checks in CI. No production balance changes.
- Package-local native combat and encounter executors keep protected hooks encapsulated; pure decisions, geometry, goals, rules and persistence use their responsibility subpackages. Purification, reward/claims, registry bootstrap, block and worldgen owners retained. Runtime NOT_RUN.

Next group: [ENTITY_MOR_CHECKLIST.md](ENTITY_MOR_CHECKLIST.md), starting with higher forms of Likho and Ovinnik, then Morovoy and Nine Mor. Production changes follow the guardian integrated gate.

Final production run [47651231390](https://github.com/Deserag/slavic-myths/actions/runs/47651231390): both build and worldgen-contract SUCCESS. Final expanded run [47651548997](https://github.com/Deserag/slavic-myths/actions/runs/47651548997): both jobs SUCCESS, Java 21 clean build, 3438 priority/rules assertions, 212 actual CompoundTag and health migration assertions, historical GUARDIAN_OFFLINE_PASS checks=6439 nativeUvVertices=5064. Runtime NOT_RUN. Architecture checkpoint closed; no gameplay or asset changes.
