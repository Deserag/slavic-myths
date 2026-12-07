# Earth elemental entity architecture — main

Baseline e8f918faa7fa3e2ba96deda3d659a929189147fc. Primary EarthSpirit, EarthServant and temporary EarthActor. Existing EarthRules owns configurable stats, action timing and native hand/model pose math. EarthArena remains the persistent encounter/terrain journal, EarthSeal and rewards remain external owners.

- [x] Inventory main entities, existing rules and encounter owners.
- [x] Temporary actor combat: EarthActorCombat owns swept projectile collision, wave/spike hit admission, impact and one-hit journal. Native actor kind, spawn metadata, axis/origin, tick/lifetime and network accessors remain on EarthActor. No change to sample spacing, damage, collision or actor persistence.
- [ ] Native boss attack schedule, execution and pressure.
- [ ] Servant native combat and persistence.
- [ ] Registry/attributes and source-level ownership review.
- [ ] Deferred build, exact-source contracts and gameplay verification.

Main only; no manual build or tests; no intentional balance or gameplay changes.
