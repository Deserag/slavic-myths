# Ship architecture — main (2026-12-07)

Baseline 8cc939048c91f247f1ce6469d83b060b2e38a0ad. The current owner-assigned architecture work is strictly source separation; no ship design, motion, balance, geometry, controls or resource changes. No rejected historical code is imported; ship-release-20261111 and release branches remain untouched. Existing safeguards in SHIP_RESTART_LOCK_20261113.md and SHIP_MOTION_RELEASE_20261111.md remain applicable to behavior/visual changes.

## Ownership map from baseline FirstShipEntity (2,298 lines)

- Native SynchedEntityData (11 original fields) and entity lifecycle remain with FirstShipEntity; preserve allocation order and packet contract.
- Module index, legacy grid address and placement policy (tileId, tileAt, structuralCell) now belong to ShipModuleGrid; FirstShipHull remains the geometry owner. Module char buffer, validation, inventory and native state remain with the entity.
- Passenger attachment/dismount (positionRider, getDismountLocationForPassenger, removePassenger, confirmDismount) retain native callbacks and moving-deck separation; do not alter pose interpolation.
- Native block packing/loading and modular upgrades (storeModules, loadPacked, packed, upgradeModularInWorld, packWithKey) preserve validation, quarantine, rollback and old saves.
- Cargo interactions, slots and heat state (placeMovingCargo, openMovingCargo, movingDoubleChest, useMovingDoor, breakMovingBlock, movingCargoSlots, movingCargoHeat, syncMovingCargo) need separate boundary review. Inventory/crafting balance and furnace behavior are frozen.
- Motion/flight (beginContinuousMotion, tick, flightHelm, continuousHelm, helmStep) coordinate ShipMovingContraption, ShipRigidMotion, world-block transitions and client pose. Preserve native ordering, full hull collision and the previous-pose snapshot before movement.
- Persistence (addAdditionalSaveData, readAdditionalSaveData) remains on original native lifecycle pending exact key/default inventory.

## Checklist

- [x] Inventory principal FirstShipEntity responsibilities; read current acceptance and quarantine rules.
- [x] First narrow pilot: ShipModuleGrid owns the unchanged 3 grid methods and cell count. Existing FirstShipEntity.tileAt public signature and private callers retained. Exact source reconstructed before publication; hull, movement, collision and resource files untouched.
- [x] Review and separate cargo/persistence and state boundaries; native transaction commits remain on the owners.
- [x] Review passenger/motion and client dependencies; separate dismount policy, pose state, helm clocks and native tick phases.
- [x] Review principal remaining ship/raft implementations and cross-module boundaries; separate detached-body performance/persistence helpers and raft cargo codec; consolidate equivalent vessel furnace step.
- [ ] Deferred build, exact-source gates, old-save round trips, multiplayer/visual and performance acceptance. No manual build/tests or game launch.

Cargo slice: ShipCargoPersistence owns legacy module encode/validation and decoded maps, moving item NBT and heat fallback; original native load commit, pending cargo validation and quarantine remain ordered in FirstShipEntity. ShipCargoView owns public cargo types/properties/door projection, excludes inventory. No schema, smelting, movement or balance changes. Source delegate reversal matched original; manual tests/build deferred.

Moving cargo and passenger slice: ShipMovingCargoCache owns all three transient container/heat/loading collections; the current detached body is resolved at each former field access, preserving callbacks and cache clearing before mining-state clear. ShipDismountPolicy owns native safe-cell search and fallback; Boat super callback, dismount handoff, teleport and control reset stay on FirstShipEntity. Existing ship audit follows the extracted collision check and verifies delegate wiring (not run). No changes to geometry or motion. No build/test execution.

Client pose slice: ShipClientPose owns all client interpolation fields, accepted MotionPose target, throttle, prior client frame and the native bounded reconciliation calculations. FirstShipEntity retains xo/yo/zo/yRotO snapshot before baseTick, native lerp override, and public consumer accessors; no client-only Minecraft classes introduced in common code. Existing thresholds, arithmetic, update order and frame counter retained. Source-only review; no build, runtime or visual acceptance.

Native tick lifecycle separated into hull migration, moving hull, server motion and stationary hull methods. The migration and per-tick execution order, previous transform snapshot before baseTick, cargo fuel and movement callbacks, blocked restore and passenger positioning remain exactly ordered. ShipHelmInput owns the original continuous command decode including invalid-action rejection; native rider admission and game clocks retained. No model, collision algorithm or resource changes. No manual build/test execution.

Raft review: RaftBoatEntity serves all four sizes with independent original Raft2511Pack/Modules and seven synced fields. RaftCargoPersistence owns exact module encoding, native in-place decode and strict packed-item round-trip validation. Keep old world-load skip semantics distinct from strict packed-item admission; no shared first-ship schema. Entity retains inventory maps, rigging, commit, sync, Boat callbacks and native smelting. No manual build/test execution.

Detached body slice: ShipHullPerformance owns hull/rig/rudder integrity, original damage weights, stored item/block mass and flight sizing. Existing public ShipMovingContraption helpers remain delegating APIs. Identical accepted place/remove cargo commit sequence consolidated, preserving damage update, palette replacement, mass and open-door reapplication order. Authoritative detached/parked state, collision, flight fuel and save lifecycle remain with the body; no tuning changes. No manual build/test execution.

Cargo access and packed metadata slice: ShipCargoAccess owns native aboard/LOS/pose-lag checks, and ShipPackedMetadata owns original pack-version, geometry/configuration/wood/sails, rig and design validation before any cargo commit. The raw server configuration is passed rather than substituting the client accessor. Existing audit follows design validation to the extracted owner and verifies delegate wiring; not run. No gameplay, resource or data format changes.

Helm and detached-save slice: ShipHelmState owns transient command clocks, steering/lift and legacy cooldown, preserves distinct stop/reset/invalidate semantics. ShipMovingPersistence owns native version/header validation and open-door encoding/replay, preserving modular-only replay, size limit and order. The body retains constructors, saved flight state, durable detach/park transitions and native save callback; no new schema. No manual build/test execution.

Vessel-specific furnace closure: raft and FirstShip had equivalent three-slot smelting logic (same tested ordinary fuels, recipe matching, output admission, heat/progress and changed callbacks). VesselFurnaceRuntime now owns this shared step; native schedules, infernal fuel branch and original double infernal tick retained, no changes to world production/recipes or item values. Moving cargo registry lookup remains lazy until after copied item collection, matching original write order. No manual build/test execution.

## Principal transport structural closure

Published code checkpoint: 9ed124381d9e4038d09029afb95c611024e8f1f9. The principal ship/raft code-organization stage is complete; runtime acceptance and global cross-module dependency audit are distinct and remain open. No manual Gradle build, tests or Minecraft launch by owner instruction.

Source inspection of the baseline and published code across the three native owners and 14 extracted components: 67 distinct literal NBT/lookup keys on each side, no missing/added keys; 11 FirstShip and 7 raft SynchedEntityData accessor definitions plus builder defaults and order are identical. These lexical comparisons do not prove round-trip correctness. FirstShipEntity 2298 -> 1933 lines, RaftBoatEntity 511 -> 418, ShipMovingContraption 577 -> 470 (line counts from fetched sources, not a performance metric). The diff contains only ship Java sources, this checklist, and the precise existing audit adjustments; network registration, payload IDs/codecs, geometry, movement/air/collision algorithms, models, registry and resources are unchanged. Existing source audit adjustments were not executed.

Native world mutation and rollback, entity/Boat callbacks, synchronized data ownership, item transfer commit, quarantine and durable detached-body lifecycle remain intentionally on FirstShipEntity, RaftBoatEntity and ShipMovingContraption. Existing dedicated owners are ShipRigidMotion/ShipAirMotion (physics), ShipMovingClearance/ShipDynamicCollision (collision), ShipDeckContact/ShipBoarding and deck events (contact/carry), FirstShipNetwork (wire protocol), ShipyardUpgrades/ShipyardModular/ShipyardMenu (workshop transactions and UI). Do not merge these distinct responsibilities or revisit accepted/rejected geometry. No broad item-side changes. Next assigned stage: entity/transport client models, renderers, animations and sound ownership; then entity persistence/network and combined dependency review. Keep gameplay/visual/performance acceptance explicitly NOT_RUN.
