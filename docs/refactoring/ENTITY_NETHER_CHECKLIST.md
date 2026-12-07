# Nether entity architecture — main

Baseline 2a24357c9650c13da70f8eed52921b143dc04c05. Six subfamilies in entity/boss/nether: cinder (five kinds), halls (Posten and native decoy), islands (four kinds), navya (five kinds), posad (Mytar/Bauk), ritual (Morova/Trizna and retainer). Existing regional Config, Combat, Timing, Encounters, ledger, rewards and worldgen modules remain distinct. Mixed item/weapon and reward registration owners are outside the current slice.

- [x] Inventory six native primary facades and existing regional rule/encounter owners.
- [x] Centralize the six default native attribute builder expressions in NetherEntityAttributes, including Posten's original listener. Preserve original Kind types, CinderConfig.health lazy read, builder call order, exact values and holder/listener order.
- [x] Extract action selection/timing and native combat by subfamily.
- [x] Separate movement, targeting, encounter and transient state at the primary facade boundaries.
- [x] Review existing native NBT, health migration, registry, sync and helper lifecycles (source-level scope).
- [ ] Deferred compile, contract reconciliation, runtime acceptance.

Owner instruction: main only, no manual build or tests, no new gameplay, no balance changes intended. This is source-level architectural work, not a verified build.

Cinder slice: CinderActionRules now owns exact windup/duration and ordered per-kind action selection. Preserve strict distance checks, signed sequence modulo for Ash Spirit, floorMod for Zharenitsa, lazy floor/phase/sequence reads and selection before native rune-silence admission. Existing public windup facade and Action ordinals retained. Native combat, collision, NBT and encounter remain next. No build/test execution.

CinderAttackExecution owns transient action age, aim, smoke velocity and hit journal, plus native telegraph, impact, shifting, projectile/spike launch, ring and vortex. Entity retains synchronized action/start, phase, cooldown, targeting and original reset callbacks. CinderMovement owns loaded-chunk/border/fluid/collision checks, floor probe and path sampling. No intentional numerical or order changes; compile and runtime deferred.

CinderThreat owns native provoker UUID and anger lifetime (including both original zero-target clears and target restoration). CinderMovement now owns idle flight and arena-height correction. CinderSaveData retains all six existing keys, clamping, absent-home retention and lazy health phase fallback; health migration, sync allocation and reset order stay native. Cinder primary facade structural slice complete, journal/reward and projectile native lifecycles deliberately retained. Build and runtime remain unverified.

Islands slice: MagmaAttackExecution now owns cast age, hit UUID journal, aim/origin/reach, telegraphs, damage shape dispatch and safe pull. Native action, start, exposure, cooldown and participant/encounter state remain on IslandsMob. Preserved target-loss cancellation, heavy exposure after cancel, participant filtering and original chunk/collision checks. No balance changes intended; build/test deferred. Next Islands threat/alarm and save schema.

IslandsThreat owns provoker, anger, alarm cooldown and participant membership, including loaded sight, bounded alarm delivery and target restoration. IslandsSaveData preserves the nine original fields, clamps, nullable home and provoker-only participant restoration. Native health migration, rewards, encounter registration and four sync slots remain on IslandsMob. Main structural slice for Burning Islands complete; no build/test acceptance.

Navya slice: NavyaAttackExecution owns transient action age and aim, native melee/projectile/root/dash impacts and summon dispatch. Native phase, tracked action/start, recovery, timing API and summon reservation remain with NavyaMob. Original no-target aim retention, captured action during impact/duration, spawn order and damage admission retained. Source-only extraction; no build/test execution.

NavyaSummons owns the native parent UUID and two reserved helper UUID slots, spawn admission, death notification, owner presence check, and the original two persisted fields. Unloaded reservations, helper target assignment and loot/XP/despawn policies remain intact. Entity facade keeps native hooks and forwards to its single state owner. Build/test deferred.

NavyaCombatSchedule owns six native cooldowns, exact persisted array order/clamping, recovery after completion/reload and ordered ability selection/pursuit. NavyaMovement owns idle flight. Original goal look/arena checks, phase, home restriction, native tracking slots and health migration retained. Navya primary structural slice complete. No compile, source-contract or runtime acceptance claimed.

Halls: PostenAttackExecution owns native mask rotation, cast timing, poison zone, safe wall transit and hit execution. Controller/copy health and journal reconciliation stay native. Original passive tick before target validation, transit timeout, attack release and cooldown order retained. No build/test execution.

PostenEncounterExecution owns canonical natural/manual identity and loaded-only copy reconciliation. Native copy configuration preserves UUID, shared journal identity, mask, health and placement order; PostenEncounters remains the sole shared health ledger. PostenSaveData owns eight original NBT fields and defaults. Native damage callbacks, registration, rewards and stage transitions remain unchanged. Halls main structural slice complete, compile/runtime deferred.

PosadAttackExecution owns native selection, windup/impact, navigation cadence, charge, chain/grab, bell interrupt and coin-heal budget. Component writes/reads original persisted combat fields; native entity owns phase, synchronized remaining/action, health, participant/reward state and ledger settlement. NBT ordering grouped by owner, key values unchanged. No build/test execution.

RitualAttackSchedule owns Morova/Trizna persisted action ticks, cooldown, once-only impact guard, pursuit and aim. Existing NetherBossCombat remains authoritative for selection, effects, waves/zones and retainer reservations. Native phase, client telegraphs, sync slots, ledger end and reward callbacks retain ownership. Original save key order and clamps retained. No build/test execution.

## Main structural closure

NetherEntityRegistry now owns 14 deferred factory methods covering 25 registered primary/helper variants: 5 Cinder, 4 Islands, 5 Navya, 11 fixed types. Existing deferred holders, registry IDs, bootstrap and listener ownership remain at original call sites. Dimensions are pure kind-based switches moved into deferred factory bodies; original category, eye heights, immunity, tracking and update intervals retained. Native primary sync allocation counts remain 3/4/4/3/4/6 (24 total). The entity-native removal, damage, death, renderer access and health migrations remain their owners; existing world-level ledgers, reward settlement, projectile/hazard lifecycles, and ordinary regional fauna outside these primary facades are not duplicated or moved arbitrarily. Posad native NBT fields and component NBT fields are now grouped by owner; ordering of independent NBT keys changed, not names/types/values. Main primary Nether structural scope complete. This is not a compile or gameplay pass; deferred source-exact contracts, build, runtime and performance acceptance remain open. Next review the remaining boss families and ordinary mob/NPC owners.
