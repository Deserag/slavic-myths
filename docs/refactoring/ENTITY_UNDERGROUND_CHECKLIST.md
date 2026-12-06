# Underground encounter entity architecture

Baseline 081be37be314a890040b5868825606b9447993cc. Seven native classes, five registered types, one shared attribute builder, four native sync slots. Preserve worldgen and EncounterPopulation, OminousAura and rune ownership, native action ordinal and recovery behavior, rewards and progression credit. No game launch.

- [x] Inventory EncounterMob, RoomBoss, Kladovik, Podzemnik, LargePodzemnik, StoneSpike, ThrownStone and mixed registrar.
- [x] Extract five entity factories at original registration sites and shared native attribute builder; preserve effect, egg and rune initialization.
- [x] Extract shared encounter NBT schema; original bind/rage callbacks, missing-field behavior and mandatory recovery retained.
- [ ] Extract common targeting/geometry and distinct combat selectors and attack execution.
- [ ] Review projectile, owner, terrain, variant and sync boundaries; compile scoped tests and add offline fixtures.
- [ ] Final Java 21 build and source contracts. Runtime NOT_RUN.

- Extracted shared native-hunt target predicate, melee/area target queries, ring/dust particles and safe-position tests; native virtual dispatch, lazy home/leash and setter timing retained. Added exact baseline source contract, four-slot synchronization guard and actual CompoundTag offline fixture. CI pending.

- Extracted independent miner, Kladovik and large Podzemnik attack priorities, retaining lazy variant/ready/safe/knockdown checks, exact range boundaries and native action execution. Kladovik's empty spike search still consumes the selected branch without fallback. Added exhaustive differential decision and callback-order fixture. CI pending.
