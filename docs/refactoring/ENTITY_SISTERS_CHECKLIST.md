# Sisters and Viy entity architecture

Baseline aa0135bc5193a219ac15dfef5ce08a0f7177deae. Preserve native IDs, all current stats, paired death/rage semantics, spell and curse timing, held-player rules, saved data and all equipment/reward/worldgen boundaries. No game launch.

- [x] Inventory 13 native source classes, two legacy registrars, nine attribute builders (12 registered living variants), seventeen entity factories.
- [x] Separate attribute builders, entity factories and paired spawn transaction. Keep original registration and attribute callback order.
- [x] Extract sister pair targeting/attack selection, combat execution, summoned hazards and encounter persistence.
- [x] Extract Viy gaze ledger, hold, summons, attack execution and attack selection.
- [x] Review all individual sisters and their servants/projectiles; extract attack subsystems, per-action ledgers, NBT and native sync contract.
- [ ] Verify remaining native hazard/owner lifecycle boundaries and final integrated CI.
- [ ] Clean Java 21 build and source/offline regression. Runtime NOT_RUN.

CI pending for first slice. No item or asset changes.

- Extracted Viy gaze history, eye geometry, curse stages and held-player lifecycle into separate state owners; original thresholds, predicates and effect ordering retained. CI pending.

- Extracted nine Viy attack branches, duration table, facing/sweep/area geometry, servant creation and commanded focus. Native frame and eye synchronization stay in root. CI pending.

- Extracted paired attack selection and frame rules, ten native attack branches, sight/lantern/evade geometry, spirit and bone-wall spawning. Preserved original lazy partner queries, action counter and rage multiplier. CI pending.

- Extracted eight native save schemas (pair, Gluheya, spirits, barrier, zone, Viy servants and both bolts). All keys/defaults/clamps, missing-field behavior and native superclass/sync order preserved. Added actual CompoundTag fixture; CI pending.

- Extracted Gluheya dagger flight/lodged-hit history as one transient state owner, and canonical attack lengths/phase-one selection. Original iterator clear/break order, four-hit threshold and native pull transition maintained. CI pending.

- Extracted Ledeya arrow construction, aimed/rapid shots, clear-column geometry, rain telegraph/release and signal-arrow lifecycle. Retained native attack enum identity and exact RNG/arrow insertion order. CI pending.

- Extracted Lomeya and Neveya native attack execution with separate per-action fracture/victim ledgers, geometry and timing; native action and phase transitions retained. Original FractureHooks/DEATH_MARK APIs called without modifying weapon-owned code. CI pending.

- Extracted Gluheya bell wave/ring/storm, timed silence-field state and native safe teleport geometry. Attack scheduler and sync transitions remain in native entity. CI pending.

- Extracted Agneya native mace/shield impact and reach calculation; native swing clock, third-attack shield toggle, cooldown and navigation remain root-owned. CI pending.

- Separated Viy gaze accounting from world sensing and curse application. Added offline checks for continuous gaze, ten short glances, three-tick interruption, held-player lazy skip, independent UUIDs, expiry and pruning. CI pending.

- Extracted independent Viy, Lomeya and Neveya selectors, preserving original counter increments and phase checks. Added differential cases for those selectors, pair combinations and duration tables. CI pending.

- Extracted pair partner identity, target acquisition/closer choice and native ranged/melee positioning. Preserve root null-target reset, target setter order, distance calculation timing and partner validity. CI pending.

- Added exact sync guard for seven native owners and 23 allocation call sites across all 13 classes; preserved slot defaults and direct common-side dependency boundary. Added specifically scoped GameTest source compilation. Historical Gluheya/Viy test values (1600/2800 HP and 800 threshold) were corrected to actual current 1400/2400 and 700, not by changing production balance. Gluheya test calls the public canonical selector instead of the moved package-private method. No runtime tests executed. CI pending.

- Extracted bone-wall three-block placement transaction, rollback and loaded-only cleanup; extracted trembling zone damage/slow execution. Native timers, owner checks, save/remove hooks and projectile collision lifecycle deliberately remain with the native actors. CI pending.
