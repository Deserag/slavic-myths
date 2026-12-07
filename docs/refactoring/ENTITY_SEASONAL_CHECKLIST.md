# Seasonal bosses — architecture continuation on main

Baseline 3df4663ef2018a4017a8c8b7af03117cb4ce8920. Owner deferred new tests, manual builds and game launch.
Three native primary bosses (Maslenitsa, Kupala, Dozhinnik), one root hazard and one preview.
Existing rule classes contain shared renderer timings and terrain/element contracts; keep public type identities and mixed consumers unchanged.

- [x] Inventory primary facades and existing rule ownership.
- [x] Canonical native attribute builders in seasonal/rules/SeasonalAttributes.
- [x] Separate ordered attack selection for all three bosses in their own ai packages; original phase reads, post-increment cursors, repeated ranged checks and lazy native RNG retained.
- [x] Native combat execution for all three primary bosses.
- [x] Kupala per-instance threat ledger.
- [x] Shared player admission and native save schema.
- [x] Remaining movement/encounter boundaries.
- [x] Native sync and registration review (source only).
- [ ] Deferred build, source-contract reconciliation and runtime acceptance.

No equipment, resource, balance, registry ID or tracked-data allocation changes intended. No new tests. The shared legacy rule classes, skill enums and native facade methods retain their original identities.

Kupala: per-entity threat ledger (decay, ranged history, score, prune and target ordering) and native blade execution (approach, air pursuit, telegraphs, strikes, elemental effects) extracted. Entity retains anchor/aim, phase/sync, native hurt and parry, cooldowns and transitions. Source review only; tests/build deferred.

Dozhinnik: full attack execution and terrain shapes moved to a per-entity component. Preserve lease placement order, failure handling, actual root placement/contact, wave journals, locked target/aim, temporary rotation for maze and native damage. Existing terrain SavedData and root effect stay their owners. No resource or balance changes intended; build/test deferred.

Maslenitsa: native ground/aerial attacks, 3D telegraphs, musical cues, hit volumes and effects moved into a dedicated per-boss executor. Existing target marks, beam aim, dedup journals, target eligibility, phase clocks and attack reset remain authoritative on the boss. The original effect acceptance and hit-journal mutation order are preserved. Source review only; compile/runtime deferred. All three primary seasonal attack executors now extracted. Remaining native navigation, save schema, registration and sync review.

Source review corrected the Maslenitsa player-query callback to DoubleFunction: native reach values are doubles, and fractional query radii must not be truncated. No build/test execution.

SeasonalSaveData centralizes all three native save schemas with unchanged key names, missing-anchor behavior, clamps and health-derived phase recovery. Native superclass calls and reset order preserved. SeasonalTargeting owns common player admission, UUID resolution and player queries, with individual arena/range policies retained. No build/test execution.

SeasonalMovement owns native pursuit, anchor return, Maslenitsa retreat, and Dozhinnik loaded full-size clearance and reachable relocation search. Species-specific distances, path ordering, speed, cadence and lazy phase checks preserved. Native encounter/phase/transition clocks remain on the entity. Source review only.

DozhinnikTransformation retains the original growth sequence, collision gates, cleanup, particle timings and callback order. SeasonalEntityRegistry owns four original deferred factory expressions; native holders, IDs, tracking, dimensions, sound/block bootstrap order unchanged. Three boss entities retain their 13 original synchronized data slots (5 Dozhinnik, 4 Kupala, 4 Maslenitsa), declarations/defaults and native superclass hooks. Preview/root lifecycle and terrain/element owners retained. Structural seasonal slice complete; build, exact source contracts and runtime remain deferred, not PASS.
