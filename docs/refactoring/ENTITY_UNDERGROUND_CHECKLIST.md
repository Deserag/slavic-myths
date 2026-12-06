# Underground encounter entity architecture

Baseline 081be37be314a890040b5868825606b9447993cc. Seven native classes, five registered types, one shared attribute builder, four native sync slots. Preserve worldgen and EncounterPopulation, OminousAura and rune ownership, native action ordinal and recovery behavior, rewards and progression credit. No game launch.

- [x] Inventory EncounterMob, RoomBoss, Kladovik, Podzemnik, LargePodzemnik, StoneSpike, ThrownStone and mixed registrar.
- [x] Extract five entity factories at original registration sites and shared native attribute builder; preserve effect, egg and rune initialization.
- [x] Extract shared encounter NBT schema; original bind/rage callbacks, missing-field behavior and mandatory recovery retained.
- [x] Extract common targeting/geometry and distinct combat selectors.
- [ ] Extract native attack execution for Kladovik, Podzemnik and LargePodzemnik.
- [ ] Review projectile, owner, terrain, variant and sync boundaries; compile scoped tests and add offline fixtures.
- [ ] Final Java 21 build and source contracts. Runtime NOT_RUN.

- Extracted shared native-hunt target predicate, melee/area target queries, ring/dust particles and safe-position tests; native virtual dispatch, lazy home/leash and setter timing retained. Added exact baseline source contract, four-slot synchronization guard and actual CompoundTag offline fixture. CI pending.

- Extracted independent miner, Kladovik and large Podzemnik attack priorities, retaining lazy variant/ready/safe/knockdown checks, exact range boundaries and native action execution. Kladovik's empty spike search still consumes the selected branch without fallback. Added exhaustive differential decision and callback-order fixture. CI pending.

Checkpoint: static contracts PASS through `30d035eb` (47645568069). Integrated build and the new attack-selection differential fixture on `19305843` (47645717074) pending. No runtime launch.

- Extracted Kladovik attack-specific state, spike and burrow preparation, five attack branches and stone launch; native action clock, recovery, cancellation and death callbacks preserved. CI pending.

- Extracted LargePodzemnik heavy/tremor/charge and charge hit ledger, and Podzemnik mining melee/lunge. Unified typed native callback interfaces and preserved live elapsed/duration reads in all three executors even across native hit events. CI pending.

- Centralized original registered HP/speed/damage attributes and Podzemnik variant values; native sync, health reset, vanilla pickaxe setup and dimension refresh remain unchanged. Extracted variant/legacy health and spike owner NBT fields, including missing owner retention. Extended offline fixture. CI pending.

- Extracted native pursuit goal installation and priorities, neutral Kladovik proximity alert and lost-target return-home state, and co-located owned projectile cleanup with its combat owner. Added existing underground offline rule/SavedData/mesh regression to CI without game launch. CI pending.

- Separated canonical entity-owned heavy cone and stone damage rules from the mixed legacy EncounterRules; legacy constants and cone method forward, rune admission/exhaustion bodies unchanged. Added direct offline execution callback tests for native clock mutation and exact cone boundaries. CI pending.
