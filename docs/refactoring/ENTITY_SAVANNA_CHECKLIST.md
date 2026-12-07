# Savanna boss architecture — main

Baseline cd26bc23e541e965787135f566bd8c025f88aebc. Primary bosses Div, Polkan, Skarapeya. Animal herds, pack AI, missile, poison and curse consumers are separate native owners; reward/equipment and spawning owners remain untouched.

- [x] Inventory primary bosses and canonical default attributes.
- [x] Extract ordered Div and Skarapeya attack selection without changing readiness, phase or sequence ordering.
- [x] Polkan ordered attack selection.
- [x] Polkan herd creation, hostility and guard execution.
- [x] Remaining boss rules and encounter review (source only).
- [x] Div and Skarapeya native projectile/hazard lifecycle.
- [x] Shared native target admission and lookup.
- [x] Native attack execution and Polkan threat/herd integration.
- [x] Native boss save schema and five boss-related entity factories.
- [x] Residual pursuit/roam and native poison-cycle ownership.
- [ ] Deferred compile, contracts and runtime.

Existing IDs, phase constants, health, cooldowns and synced data unchanged. No new tests or manual build.

Polkan selector preserves branch priority, lazy cooldown/LOS/random/herd-loss reads and exact action/cooldown pairs. Entity retains start side effects and movement. Source review only.

DivHazards now owns the transient shot/zone/doom lists, including nearest collision, curse scheduling, delayed strike, charge display and death cleanup. Original tick order, hit callbacks, loaded-chunk check, target filters and accepted curse order retained. No persistence or balance changes intended; build/test deferred.

SkarapeyaHazards owns zones, waves, bolts and shared poison exposure admission. Preserved original caps, time windows, per-wave hit UUIDs, chunk gates, collision/impact order and cleanup semantics (exposed history deliberately not cleared). Native poison, hit and particle callbacks retain their original order. Source inspection only.

SavannaTargeting centralizes ordinary and poison admission separately (different native alive checks), shared 64-block candidate query and UUID resolution. Polkan's hostile threat and species/guard exclusions are retained. No target selection semantics intentionally changed. Build/test deferred.

PolkanHerdEncounter owns the all-or-nothing native eight-guard spawn transaction, dungeon metadata, placement order and rollback. Existing SavedData registration and success callback retained. PolkanThreat owns per-instance transient deadlines, provocation and deterministic distance/UUID candidate ordering. No spawn or hostility behavior changes intended; build/test deferred.

PolkanGuardExecution owns guard membership, release, formation, target assignment, cooldown and charge/strike tick. The original guardStep entry point remains the compatibility facade used by SavannaAnimal. Package-only read access to candidate selection and command deadline; no independent guard or command clock introduced. No build/test execution.

SavannaMovement canonicalizes forward, flat and yaw calculation and owns Div loaded collision flight, Skarapeya arena-limited retreat, Polkan loaded ground roaming. Native yaw write sequence and flight sync callback order preserved; no intentional numerical edits. Remaining boss attack timelines, residual pursuit/roam, NBT and registry review. No manual build/tests.

DivAttackExecution owns original action dispatch and transient aim, flight origin and capture state. Native action/age synchronization, lock and cooldown ownership stay in Div. Original hit, flight, gaze clipping and hazard callbacks preserve order; finish and death clear capture at the original call sites. Narrow package-local native methods; no new public APIs. Source review only.

SkarapeyaAttackExecution owns native timeline, transient aim, captive UUID and rescue damage. Original phase/poison sync slots remain on Skarapeya, with narrow package-only calls. Native random consumption, guard conditions, poison writes, melody order and hazard admission unchanged by extraction; death, finish and damage rescue use the same capture owner. No manual build or tests.

PolkanAttackExecution now owns native attack sequence, charge journal, projectile launch and return, command deadline and transient throw state. Existing missile and guard callbacks delegate through unchanged method signatures. Sync owner and action clocks remain Polkan; reset order, cooldown, launch rejection and spear return retained. All three native attack timelines now extracted. No manual build or tests.

SavannaBossSaveData owns existing boss cooldown arrays, herd flag and Skarapeya home/phase/poison fields; original partial array copying, missing keys, clamps and native health migrations retained. SavannaBossEntityRegistry owns five original factory expressions (Div, Polkan, Skarapeya, Polkan guard and missile). Deferred holders, registration order, attributes and native sync allocation sites stay unchanged. No ordinary savanna animal factory or reward change. Source review only; compile/runtime deferred.

SavannaBossRules centralizes Div's authoritative cooldown/duration tables and phase threshold, plus Polkan's health/herd phase and cooldown policy. Lazy health/herd/phase reads retained, no changes to thresholds. SavannaMovement owns remaining Div and Skarapeya pursuit. Polkan yaw read order restored to target then owner. Build/test deferred.

DivPatrol owns idle roaming and aerial patrol state with original deadlines, RNG ordering, loaded chunk checks and native flight flag writes. SkarapeyaPoisonCycle owns mode rotation, melody steps and passive trail; original random calls, ordering and transient cleanup preserved. Native entities retain superclass hooks, phase transitions, action clocks, boss bars and sync. All 15 original boss sync accessors remain native (five per boss); ordinary animals, missile collision callbacks, PolkanHerd SavedData, and poison/curse effect consumers retain their own lifecycle. Structural scope complete; no compile, contract reconciliation, runtime or performance acceptance claimed.
