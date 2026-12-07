# Sisters and Viy entity architecture

Baseline aa0135bc5193a219ac15dfef5ce08a0f7177deae. Preserve native IDs, all current stats, paired death/rage semantics, spell and curse timing, held-player rules, saved data and all equipment/reward/worldgen boundaries. No game launch.

- [x] Inventory 13 native source classes, two legacy registrars, nine attribute builders (12 registered living variants), seventeen entity factories.
- [x] Separate attribute builders, entity factories and paired spawn transaction. Keep original registration and attribute callback order.
- [x] Extract sister pair targeting/attack selection, combat execution, summoned hazards and encounter persistence.
- [x] Extract Viy gaze ledger, hold, summons, attack execution and attack selection.
- [x] Review all individual sisters and their servants/projectiles; extract attack subsystems, per-action ledgers, NBT and native sync contract.
- [x] Verify remaining native hazard/owner lifecycle boundaries and final integrated CI.
- [x] Clean Java 21 build and source/offline regression. Runtime NOT_RUN.

CI PASS for first slice (47643234417). No item or asset changes.

- Extracted Viy gaze history, eye geometry, curse stages and held-player lifecycle into separate state owners; original thresholds, predicates and effect ordering retained. CI PASS (final integrated run 47644945338).

- Extracted nine Viy attack branches, duration table, facing/sweep/area geometry, servant creation and commanded focus. Native frame and eye synchronization stay in root. CI PASS (final integrated run 47644945338).

- Extracted paired attack selection and frame rules, ten native attack branches, sight/lantern/evade geometry, spirit and bone-wall spawning. Preserved original lazy partner queries, action counter and rage multiplier. CI PASS (final integrated run 47644945338).

- Extracted eight native save schemas (pair, Gluheya, spirits, barrier, zone, Viy servants and both bolts). All keys/defaults/clamps, missing-field behavior and native superclass/sync order preserved. Added actual CompoundTag fixture; CI PASS (final integrated run 47644945338).

- Extracted Gluheya dagger flight/lodged-hit history as one transient state owner, and canonical attack lengths/phase-one selection. Original iterator clear/break order, four-hit threshold and native pull transition maintained. CI PASS (final integrated run 47644945338).

- Extracted Ledeya arrow construction, aimed/rapid shots, clear-column geometry, rain telegraph/release and signal-arrow lifecycle. Retained native attack enum identity and exact RNG/arrow insertion order. CI PASS (final integrated run 47644945338).

- Extracted Lomeya and Neveya native attack execution with separate per-action fracture/victim ledgers, geometry and timing; native action and phase transitions retained. Original FractureHooks/DEATH_MARK APIs called without modifying weapon-owned code. CI PASS (final integrated run 47644945338).

- Extracted Gluheya bell wave/ring/storm, timed silence-field state and native safe teleport geometry. Attack scheduler and sync transitions remain in native entity. CI PASS (final integrated run 47644945338).

- Extracted Agneya native mace/shield impact and reach calculation; native swing clock, third-attack shield toggle, cooldown and navigation remain root-owned. CI PASS (final integrated run 47644945338).

- Separated Viy gaze accounting from world sensing and curse application. Added offline checks for continuous gaze, ten short glances, three-tick interruption, held-player lazy skip, independent UUIDs, expiry and pruning. CI PASS (final integrated run 47644945338).

- Extracted independent Viy, Lomeya and Neveya selectors, preserving original counter increments and phase checks. Added differential cases for those selectors, pair combinations and duration tables. CI PASS (final integrated run 47644945338).

- Extracted pair partner identity, target acquisition/closer choice and native ranged/melee positioning. Preserve root null-target reset, target setter order, distance calculation timing and partner validity. CI PASS (final integrated run 47644945338).

- Added exact sync guard for seven native owners and 23 allocation call sites across all 13 classes; preserved slot defaults and direct common-side dependency boundary. Added specifically scoped GameTest source compilation. Historical Gluheya/Viy test values (1600/2800 HP and 800 threshold) were corrected to actual current 1400/2400 and 700, not by changing production balance. Gluheya test calls the public canonical selector instead of the moved package-private method. No runtime tests executed. CI PASS (final integrated run 47644945338).

- Extracted bone-wall three-block placement transaction, rollback and loaded-only cleanup; extracted trembling zone damage/slow execution. Native timers, owner checks, save/remove hooks and projectile collision lifecycle deliberately remain with the native actors. CI PASS (final integrated run 47644945338).

## Verified checkpoint

Final implementation commit `081be37be314a890040b5868825606b9447993cc`, CI 47644945338: worldgen-contract and build SUCCESS. Prior CI 47644638635 confirms 7322 attack selection/callback assertions, ten actual CompoundTag assertions and 18 Viy gaze timing/history assertions. CI 47644849495 confirms the scoped Gluheya and Viy GameTest compilation and seven sync owners/23 allocation sites. All 13 native classes reviewed. Native action/sync owners, effect timers, collision hooks and death/recovery ordering remain at original native boundaries. No game, old-save runtime, dedicated server or performance acceptance executed. Equipment and resource owners unchanged.
