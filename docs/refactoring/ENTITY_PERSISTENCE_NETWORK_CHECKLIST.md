# Entity and transport persistence/network — main

Baseline da8e5aa911fb0d6631a849c33a33f1f5d23558d8. Preserve native registry IDs, NBT keys/defaults/version semantics, SynchedEntityData allocation and serialization order, payload IDs/codecs/direction, server authority and game-thread scheduling. No new tests or manual build/game launches. Item/equipment/RPG/production owners stay with Codex.

## Ownership and prior work
- Regional boss checklists already cover native persistence and synchronization (desert, badlands, Poloz, Gorynych, sisters/Viy, underground, guardians, Mor, winter, marine); do not duplicate native codec migrations or relocate defineId/defineSynchedData.
- Ship structural checklist covers the separate cargo, raft and detached-body codecs, native 11+7 sync definitions and original lifecycle/rollback. Wire handlers remain a distinct slice.
- SavedData ownership differs: BayunHomes is dimension-local and synchronized; WolfRecords and TaleData are overworld records; TaleData preserves unknown future versions; BuyanState is a resumable worldgen record. Preserve each storage ID, lifetime, mutation and dirty-marking semantics.
- Network dispatch review starts with FirstShipNetwork and BayunNetwork; payload records stay on public facade, no protocol changes.

## Checklist
- [x] Inventory existing native entity/transport contracts and select remaining mixed dispatch/persistence slices.
- [x] ShipCommandHandler owns original command admission and dispatch; FirstShipNetwork retains all six packet records, codecs, registrar and original enqueueWork callback. Exact command body preserved except context.player() passed at its original evaluation point. Existing audits follow handler and forbidden rigging route; not executed.
- [ ] Review remaining ship payload handlers, story session persistence and SavedData codecs.
- [ ] Review other native entity network/persistence boundaries and scoped source compatibility.
- [ ] Deferred build/CI, actual round-trip, dedicated server and multiplayer acceptance.

Bayun dialogue session: original five player-persistent keys, UUID token, sequence/replay bounds, 1200-tick expiry and 10-tick choice cooldown extracted to BayunDialogueSession. UUID generation, lazy entity/clock reads, rejection ordering and advancement/quest/guide/offer callbacks stay native. All three BayunNetwork payloads and registration unchanged, including existing dispatch scheduling. Session close still removes only token. No reward or item-side changes; no manual build/tests.

Hunt record persistence: separated four original map/list read/write operations into HuntRecordPersistence. Native public Hunt/Boss/Status identities, world storage ID, save/load order, owner index rebuilding, legacy HuntTarget.read, status bounds, absent target handling and active/ready clocks preserved. HuntRecords retains all lifecycle and setDirty ownership. Source delegates reversed exactly during preparation; no build/test execution.

ShipCargoPacketHandler separates the three moving-cargo payload execution paths (place, door, break). Distinct spectator/alive/moving/removed/hand checks retained exactly; no new common admission rule. All context.player calls remain inside the original enqueueWork callbacks, native mutation stays with FirstShipEntity. SailRefit menu and client MotionPose callbacks stay in FirstShipNetwork as direct owner calls. No payload schema or direction changed. No build/test execution.

Settlement/camp persistence: PosadGrievancePersistence owns city guilt and spawned roster tags, with duplicate city merge via original lazy city lookup; synchronized load/save remain on PosadGrievances. BanditRaidPersistence reads raw settlement compounds and reconstructs the active-key index in original order, copies on save only. CampRecordPersistence retains original three-mask array shape and total 3..12 validation; weak world cache, initialization thread check, locking, dirty marking and rewards remain on CampRecords. All three native SavedData IDs and existing public interfaces retained. No build/test execution.

StrongholdPersistence owns large-camp masks, five bell/zone fields and original state bounds; load retains native record() callback including original dirty marking and duplicate UUID semantics. BuyanStatePersistence owns schema 4 progress and completed sites, original defaults, clamps and legacy radius allowance; native incompatible-resume warnings and dirty marking remain in BuyanState. SivkaBondPersistence owns the 15 per-bond fields, native constructor/UUID generation, optional entity UUID and health/stage bounds; public Bond save/load API, overworld storage, whistle component and ownership lifecycle remain unchanged. No manual build/tests.

NavigationRecordPersistence separates all four server-only record lists from SavedData lifecycle. Unknown future-version snapshot copying stays on NavigationRecords; per-entry exception isolation, load order, lazy player creation and revision bounds retained. NavigationNetwork and public player-only snapshot remain untouched. WolfDialogueSessions owns the existing transient player-keyed wolf/nonce/expiry map; admission, expiry checks, callbacks and native packet records remain in WolfStoryNetwork. Session lifetime and logout behavior unchanged. Historical TaleData/YagaData/BayunHomes exact-source or scope checks identified; those compact native codecs are deliberately retained rather than breaking pinned historical contracts. No manual build/tests.

SivkaInputHandler owns the native mount admission, finite axis/yaw and range checks; entity input sequencing remains native. BogatyrCallHandler owns the original call/struggle admission, shared persisted cooldown key and callback order; neither new handler changes the registrar or packet codec. Both remain invoked within the original callbacks without adding scheduling. No manual build/tests.

BogatyrLedgerPersistence separates the native hero/victory lists and schemaVersion 1 from hero summoning, victory credit, rewards and dirty marking; original compound copying and UUID admission preserved. MilitaryRequestHandler owns native active menu ID, stillValid and loaded-chunk admission, original quest mutation then snapshot order. No packet changes or new event subscriptions. No manual build/tests.
