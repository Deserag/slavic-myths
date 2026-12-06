# Gorynych entity architecture

Baseline 4f4fce21617bc02425a4efb2637755da037e5e60. Preserve existing logical 2800 HP, 1500 transform threshold, 75 exhaustion floor, native 1024 attribute, one-time NBT migration and purification state machine. No reward, equipment, resource or world generation rebalance.

- [x] Inventory original entity, multipart heads, projectiles, rules, pose, ledger and mixed registry.
- [x] Canonical rules and authored pose; compatibility facades only.
- [x] Separate three entity factories and one native attribute builder without changing mixed bootstrap order.
- [ ] Verify first-slice CI, including current balance/migration and geometry fixture.
- [ ] Separate head and body attack execution, grab state, targeting and movement.
- [ ] Separate breath effect lifecycle, synchronization and encounter persistence boundaries.
- [ ] Final clean build and static contracts; runtime not claimed.

Existing tools/gorynych-tests/GorynychChecks.java expects historical 3600/1800/180 values; do not treat it as a valid current balance regression. Added current Java 21 fixture without changing that unrelated historical test or production values. Equipment and item-related hooks remain Codex-owned.

- Extracted native grab victim and resistance/release state, and per-root breath shot/cloud ownership, capacity and cleanup. Public cloud/grab APIs and original event order remain in the native facade. Exact inverse and canonical method checks added. CI pending.

- Extracted independent head attack execution and multipart track codec (original tag keys, sync cadence, interpolation consumers and native root arrays). No new allocations or change in head/target/attack order. CI pending.

- Extracted seven body attack channels, body attack age/rest/aim and telegraph mark ownership into a single component. Native BODY/FLY transitions remain explicit callbacks; head track reads a read-only marks view. Original effect, RNG, movement and cancellation order retained. CI pending.

- Extracted patrol, surface transition, flight cycle and loaded/bounded movement, plus candidate policy and transient target cache. Native node/flight state, original RNG and collision ordering preserved; air-age reset is explicit. CI pending.
