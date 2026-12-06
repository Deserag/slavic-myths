# Gorynych entity architecture

Baseline 4f4fce21617bc02425a4efb2637755da037e5e60. Preserve existing logical 2800 HP, 1500 transform threshold, 75 exhaustion floor, native 1024 attribute, one-time NBT migration and purification state machine. No reward, equipment, resource or world generation rebalance.

- [x] Inventory original entity, multipart heads, projectiles, rules, pose, ledger and mixed registry.
- [x] Canonical rules and authored pose; compatibility facades only.
- [x] Separate three entity factories and one native attribute builder without changing mixed bootstrap order.
- [x] Verify first-slice CI, including current balance/migration and geometry fixture (47640938927, both jobs PASS).
- [x] Separate head and body attack execution, grab state, targeting and movement.
- [x] Separate breath effect lifecycle, synchronization and entity/encounter persistence boundaries.
- [x] Final integrated CI for the new native sync and persistence checks (47641677999, both jobs PASS).
- [x] Final Java 21 clean build and static contracts through 3c0f968.
- [ ] Runtime acceptance NOT_RUN; no client or game server launched.

Existing tools/gorynych-tests/GorynychChecks.java expects historical 3600/1800/180 values; do not treat it as a valid current balance regression. Added current Java 21 fixture without changing that unrelated historical test or production values. Equipment and item-related hooks remain Codex-owned.

- Extracted native grab victim and resistance/release state, and per-root breath shot/cloud ownership, capacity and cleanup. Public cloud/grab APIs and original event order remain in the native facade. Exact inverse and canonical method checks added. CI pending.

- Extracted independent head attack execution and multipart track codec (original tag keys, sync cadence, interpolation consumers and native root arrays). No new allocations or change in head/target/attack order. CI pending.

- Extracted seven body attack channels, body attack age/rest/aim and telegraph mark ownership into a single component. Native BODY/FLY transitions remain explicit callbacks; head track reads a read-only marks view. Original effect, RNG, movement and cancellation order retained. CI pending.

- Extracted patrol, surface transition, flight cycle and loaded/bounded movement, plus candidate policy and transient target cache. Native node/flight state, original RNG and collision ordering preserved; air-age reset is explicit. CI pending.

- Extracted entity and world ledger NBT field access/writes. Kept native superclass calls, sync setter order, world ledger precedence, dirty flag and effect pruning in the root. Added actual CompoundTag fixture and static check of all 12 native sync allocations across three owners. CI pending.

## Verified checkpoint

CI 47640938927, 47641087288, 47641233003, 47641336864, 47641467201, 47641677999: both jobs PASS. Final 3c0f968 verified 3406 current-balance, NBT migration/schema and authored pose assertions, twelve native sync allocation sites, unchanged serializers/defaults and common-side dependencies. Existing entity, desert, Badlands and Poloz compilation gates also passed. Historical full GorynychChecks has obsolete balance assertions and was not executed; new targeted fixture is current. Native lifecycle transitions, reward/ritual callbacks, entity packet allocation and worldgen-owned GorynychPlaces remain at their appropriate boundaries. This is a structural/compile checkpoint, not a runtime acceptance result.
