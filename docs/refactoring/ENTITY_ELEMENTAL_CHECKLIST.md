# Earth elemental entity architecture — main

Baseline e8f918faa7fa3e2ba96deda3d659a929189147fc. Primary EarthSpirit, EarthServant and temporary EarthActor. Existing EarthRules owns configurable stats, action timing and native hand/model pose math. EarthArena remains the persistent encounter/terrain journal, EarthSeal and rewards remain external owners.

- [x] Inventory main entities, existing rules and encounter owners.
- [x] Temporary actor combat: EarthActorCombat owns swept projectile collision, wave/spike hit admission, impact and one-hit journal. Native actor kind, spawn metadata, axis/origin, tick/lifetime and network accessors remain on EarthActor. No change to sample spacing, damage, collision or actor persistence.
- [x] Native boss attack schedule, execution and pressure.
- [x] Servant native combat and persistence ownership (existing simple native NBT kept).
- [x] Registry/attributes and source-level ownership review.
- [ ] Deferred build, exact-source contracts and gameplay verification.

Main only; no manual build or tests; no intentional balance or gameplay changes.

EarthServantCombat owns attack recovery and idle sound timing; native collapse, home, owner/arena identity, target selection and original NBT state remain on EarthServant. EarthEntityRegistry and EarthAttributes centralize the three factory expressions and two attribute builders; existing holders/listeners and mutable EarthRules configuration retained. Remaining primary EarthSpirit combat and state boundaries. No build/test execution.

EarthSpiritCombat owns native attack schedule, selection, movement-independent aim, armor timing, pressure, hit tracking, summon planning and the original combat NBT fields. The native boss retains arena/participant/servant membership, native tracking fields, health transitions, death and existing journals. Original shared servant list is passed by reference; no duplicated membership. Original action start order and NBT keys retained; no build/test execution.

## Main structural closure

All three original native sync allocation declarations and defineSynchedData lines compared against baseline and unchanged (8 EarthSpirit, 3 EarthServant, 8 EarthActor). Factory holders and configurable EarthRules kept. EarthActor remains non-persistent; EarthServant retains owner, arena, collapse and variant NBT; EarthSpirit retains arena, participants, servants, absence, native lifecycle and sync, while EarthSpiritCombat owns attack state and its original NBT fields. The original shared list is not copied. EarthArena remains the persistent encounter/terrain journal. Native movement/goal hooks and simple arena/lifecycle checks are kept on their natural owners. Structural scope closed; compile, exact-source contracts and gameplay verification remain deferred.
