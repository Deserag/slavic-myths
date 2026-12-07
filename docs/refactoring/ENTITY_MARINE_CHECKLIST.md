# Marine bosses — architecture checklist

Baseline ed6c9edc2c1b59b4f976587c8638e4f64259e444. Preserve balance, native IDs, multipart identity/order, dimensions, tracking, spawn rules, NBT, all rewards and equipment call sites. No game launch.

- [x] Inventory six native entity classes / seven registered variants.
- [x] Canonical native factories: MarineBossEntityRegistry. Original deferred holder and subscriber order unchanged; no item/trophy/bootstrap, loot or worldgen changes.
- [x] Canonical six attribute builders: MarineBossAttributes, distinct Pharaohka leader/ordinary values.
- [x] Per-family pure action/phase/attack-priority policy and differential tests (CI pending; detailed target admission remains next).
- [ ] Native movement, attack execution, grab/hold and encounter/summon state.
- [ ] Multipart geometry and native ID/sync review; preserve PartEntity hierarchy and setId allocation.
- [ ] Native persistence, legacy health migration and historical test review.
- [ ] Full Java 21 build and source/offline regression. Runtime NOT_RUN.

| Owner | Scope |
|---|---|
| DeepSeaSerpentEntity | Water movement, 16 multipart segments, bite/grab/hold/release/vortex, ship interactions |
| OceanZmeyEntity | 16 multipart segments, water/air transition and storm, grab/hold |
| StratimBirdEntity | Flight/chase/return, multipart hit sections, beak/talon/dive/gust/storm |
| TsarPikeEntity | Water movement, bite/grab/hold, targeting and cooldowns |
| ZhelvaEntity | Turtle multipart shell, damage-part admission, phase, sweep, underwater movement |
| PharaohkaEntity | Ordinary and leader variants, shield/guard, summoned allies, sea navigation |

Keep native placement/reward subscribers in existing Content classes; factory suppliers delegate only. Mixed equipment classes remain Codex-owned. Exact source restoration for this slice integrated into entity migration gate. CI pending.

Per-species pure rules now own action protocol IDs and ordered attack selection for all six classes. Original facade public constants remain compile-time aliases; attack callbacks and cooldown writes stay native, with lazy target admission/LOS/RNG predicates retained. Zhelva phase and selection/duration canonical. No balance change. Differential fixture still to add; CI pending.

Added independent pure Java 21 differential fixture: 100000 seeded cases, strict boundary/NaN/infinity values, signed selection overflow inputs, exact ordered predicate invocation traces, phase/recovery/duration and original damage/HP. No game launch.

Native NBT adapters now own original keys for five species; Stratim has no custom persisted encounter fields and stays unchanged. Exact existing signed Ocean Zmey cooldowns vs other clamped cooldowns, optional home semantics, Pharaohka summoner/lifetime, turtle selection and recovery clamp preserved. Legacy health conversion and native reset/cleanup calls stay on entity facades. Actual CompoundTag fixture added to CI. Native persistence code implemented; final compatibility gate pending.

Winter predecessor closure: CI 47787955152 both jobs SUCCESS, no pending winter structural code gate. Marine source and pure rule CI pending for latest NBT slice.

Multipart coordinate calculations and radius curves extracted into MarineMultipartGeometry for the two serpents, Stratim and Zhelva. Original arrays, native PartEntity subclasses, part allocation, dimensions, ordering and per-part position writes remain in entity facades. Geometry code review/source reconstruction pending CI; movement and encounter state still open.

Exact-head CI [47790609912](https://github.com/Deserag/slavic-myths/actions/runs/47790609912) SUCCESS at 6f779a19c2ead6f504eaf2e222fc18f041a5a2c9: Java 21 clean build, ordered rule differential, native NBT and exact source contracts passed. Geometry extraction validated at that HEAD; multipart native sync ownership review remains open.

Zhelva: attack timeline now owned by combat/ZhelvaAttackExecution; entity retains warning/impact/wave/swim callbacks, hit journal and native lock position. Exposed-head windows, wave admission and effective damage policy moved into ZhelvaRules. All original numbers, condition order, callback argument order and native IDs unchanged; exact source reconstruction locally checked. New HEAD CI pending. Remaining: other marine attack/movement/encounter slices and final native sync review. Runtime NOT_RUN.

Stratim: BEAK/TALONS/DIVE/GUST/STORM execution timeline is in combat/StratimBirdAttackExecution. Native phase decrement/transition and journal remain in entity; callbacks and tick order preserved. Added exhaustive native Vec3 offline trace checks for Stratim and Zhelva, including damage geometry arguments, null target/lock, head exposure, wave edges and lazy defense evaluation. CI pending. No game launch.

Area execution: MarineAreaAttacks owns native serpent vortex, Ocean Zmey directional arc and five-funnel storm, and Tsar Pike tail sweep. Entity-owned targeting predicates, hit journals, native clocks, geometry callbacks and original damage/particle/knockback order retained. Exact source restoration PASS for all three entities; CI pending. Remaining capture/hold, movement and Pharaohka encounter state; no game launch.

Pharaohka: native summon search, capped spawn attempts and current-pulse execution extracted into encounter/PharaohkaEncounter. Entity retains summoner and minion lifetime keys, countdowns, leader detection and animation state. Original RNG call order, cap, collision and loaded-chunk checks retained. Exact source restoration PASS; CI pending. Remaining marine capture/hold and native movement/sync ownership; no game launch.

## Continuation in main (owner instruction 2026-12-07)
Shared MarineCaptureExecution now owns native serpent/pike captive positioning, species-specific collision checks, release impulses and reacquisition journals, and Ocean Zmey victim resolution/selection/teleport/release. Entity facades retain capture timers, damage, rescue thresholds, target eligibility, animation and transitions. No numerical changes intended; source review only, compilation/fixture updates/runtime verification deferred at owner request. Existing exact-source contract will need reconciliation before resuming the tests. Remaining: native movement and final AI/ownership review.

Marine movement slice on main: ai/MarineMovement owns serpent water clearance/steering, pike rush/surface and common first-wet-block recovery scan (distinct radii, thresholds, inertia and speed), Ocean Zmey yaw and loaded flight clearance, Stratim flight steering and native wing-clearance callback, Zhelva horizontal seafloor patrol and loaded bounds. Existing entity clocks, target selection, home position, animation state and phase transitions retained. Species-specific collision policies remain separate. No numeric balance edits intended. Source inspection only; compile, source-contract reconciliation and runtime acceptance deferred by owner. Remaining: Pharaohka pursuit, targeting and final ownership review.

Pharaohka shoreline pursuit and water admission now delegate to MarineMovement, preserving leader-specific lazy speed selection, navigation stop, bounded steering and melee/LOS gates. MarineTargeting owns the identical serpent/pike prey predicate plus native target-selection routines for serpent, Ocean Zmey, Stratim and Zhelva. Original retaliation priority, player preference, existing target retention (including Ocean Zmey's previous-player behavior), ranges and LOS ordering remain separate. No target policy changes intended. Source inspection only, no tests/build launched. Next: pike target lifecycle, remaining native attack execution, multipart sync ownership review and other entity families.

Completed pike native acquisition/pursuit and Pharaohka target admission delegation. All six species now use MarineTargeting; all six use MarineMovement. Original wet/shore thresholds, line-of-sight checks, retaliation and nearest-target ordering remain distinct; no target or speed rebalance intended. Remaining combat timelines, entity-owned multipart lifecycle and final source/compatibility review. Build and test execution deferred by owner; no acceptance claimed.

Marine melee slice in main: MarineMeleeExecution owns serpent and pike bite/grab windows, jaw interpolation, steering, contact, hit execution and pike leap. Native entities retain capture initialization, action hit flags, clocks, animation transitions and rescue state. Damage constants reference existing species rules. Leap uses live phase clock for post-hit recovery. No intended gameplay/balance changes; source review only, compilation and contract update deferred.

Pharaohka dash and shield bash execution now live in PharaohkaAttackExecution, preserving live timer decrements, hit marking after damage/push, leader speed and water/LOS checks. OceanZmeyAttackExecution owns jaw, bite/tail/grab/hold/storm event order; live captive state read after grab, native movement and transition clocks remain on the entity. Code only, no build or test run. Remaining ownership review and residual area effects.

Residual area effects: MarineAreaAttacks now owns Stratim damage/knockback and storm particles, Zhelva directional impacts and wave hits; existing journals, lazy species predicates and wave-band callback preserved. MarinePartIdentity centralizes identical parent+index+1 native ID assignment for four multipart bosses, preserving super.setId before part assignment, null guards and native array order. Part construction, dimensions, tracking, data accessors and damage forwarding remain on native owners intentionally; no new packet or generic multipart entity. Marine structural code slice complete for movement/targeting/attack/capture/geometry/persistence/attributes; verification and exact-source contract reconciliation deferred. No compiled or runtime acceptance claimed.
