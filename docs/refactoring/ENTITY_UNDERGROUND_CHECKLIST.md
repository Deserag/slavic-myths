# Underground encounter entity architecture

Baseline 081be37be314a890040b5868825606b9447993cc. Seven native classes, five registered types, one shared attribute builder, four native sync slots. Preserve worldgen and EncounterPopulation, OminousAura and rune ownership, native action ordinal and recovery behavior, rewards and progression credit. No game launch.

- [x] Inventory EncounterMob, RoomBoss, Kladovik, Podzemnik, LargePodzemnik, StoneSpike, ThrownStone and mixed registrar.
- [x] Extract five entity factories at original registration sites and shared native attribute builder; preserve effect, egg and rune initialization.
- [x] Extract shared encounter NBT schema; original bind/rage callbacks, missing-field behavior and mandatory recovery retained.
- [x] Extract common targeting/geometry and distinct combat selectors.
- [x] Extract native attack execution for Kladovik, Podzemnik and LargePodzemnik.
- [x] Review projectile, owner, terrain, variant and sync boundaries; compile and execute scoped offline fixtures.
- [x] Java 21 build and source contracts verified on identical production source (runs 47647316043 and 47647423390). Runtime NOT_RUN.

- Extracted shared native-hunt target predicate, melee/area target queries, ring/dust particles and safe-position tests; native virtual dispatch, lazy home/leash and setter timing retained. Added exact baseline source contract, four-slot synchronization guard and actual CompoundTag offline fixture. See verified checkpoint below.

- Extracted independent miner, Kladovik and large Podzemnik attack priorities, retaining lazy variant/ready/safe/knockdown checks, exact range boundaries and native action execution. Kladovik's empty spike search still consumes the selected branch without fallback. Added exhaustive differential decision and callback-order fixture. See verified checkpoint below.

Checkpoint: static contracts PASS through `30d035eb` (47645568069). Integrated build and the new attack-selection differential fixture on `19305843` (47645717074) PASS. No runtime launch.

- Extracted Kladovik attack-specific state, spike and burrow preparation, five attack branches and stone launch; native action clock, recovery, cancellation and death callbacks preserved. See verified checkpoint below.

- Extracted LargePodzemnik heavy/tremor/charge and charge hit ledger, and Podzemnik mining melee/lunge. Unified typed native callback interfaces and preserved live elapsed/duration reads in all three executors even across native hit events. See verified checkpoint below.

- Centralized original registered HP/speed/damage attributes and Podzemnik variant values; native sync, health reset, vanilla pickaxe setup and dimension refresh remain unchanged. Extracted variant/legacy health and spike owner NBT fields, including missing owner retention. Extended offline fixture. See verified checkpoint below.

- Extracted native pursuit goal installation and priorities, neutral Kladovik proximity alert and lost-target return-home state, and co-located owned projectile cleanup with its combat owner. Added existing underground offline rule/SavedData/mesh regression to CI without game launch. See verified checkpoint below.

- Separated canonical entity-owned heavy cone and stone damage rules from the mixed legacy EncounterRules; legacy constants and cone method forward, rune admission/exhaustion bodies unchanged. Added direct offline execution callback tests for native clock mutation and exact cone boundaries. See verified checkpoint below.

## Final structural checkpoint

Production checkpoint `083dfc4978515685e7e7b666dcd719c1e9396a74`: Java 21 clean build and all offline regressions SUCCESS (CI 47647316043). A source contract omitted the inverse of the newly appended cleanup method; `c0ca109e66a138f678c91dab5ddccb8a14246e1a` fixes only that manifest, with exact recovered baseline verified and no production or test Java changes. Static job 47647423390 SUCCESS; its repeated build was in progress when recorded. Confirmed 909312 attack selection/callback assertions, 202 execution/cone assertions, 24 actual CompoundTag/stat assertions, 18 historical rule assertions, SavedData roundtrip and 2387 model geometry assertions. Four native sync sites preserved across two original owners.

| Owner | Boundary |
| --- | --- |
| EncounterMob / RoomBoss | Native action ordinal, synced clock, rage, recovery, boss bar, death/super calls and progression credit |
| Podzemnik / Kladovik / LargePodzemnik | Native variant or phase changes, root lifecycle and callbacks |
| ai/ | Target admission, attack selection, goal priorities, Kladovik alert and return-home state |
| combat/ | Shared damage/particles, typed callbacks, three attack executors, charge ledger, spike/burrow state, stone creation and cleanup |
| encounter/UndergroundPositioning | Loaded-only, leash-limited position checks |
| rules/ | Canonical registered attributes, miner variant values, heavy cone and stone damage |
| persistence/ | Native encounter, variant and spike-owner NBT schemas |
| entity/registry/UndergroundEntityRegistry | Five entity factories at original mixed-content initialization sites |
| StoneSpike / ThrownStone | Distinct native projectile expiry, collision hooks and nonpersistent status deliberately retained |
| EncounterPopulation | Existing worldgen/SavedData spawn ownership, untouched |
| UndergroundSounds | Shared Chud and underground sound registration, untouched |
| OminousAura / EncounterRules | Rune/control boundary; only heavy/stone entity rules relocated via legacy facade, rune policies unchanged |

No item or asset changes, game launch, multiplayer, old-save runtime, dedicated server or performance acceptance. Git compare confirms no unrelated paths modified. Next family: sanctuary guardians (FireGuardian, SpringKeeper, WaterEcho, WaterPrison and their shared GuardianEntity).
