# Entity responsibilities — dependency map and continuation

Branch: refactor/worldgen-architecture. Baseline 198f40e2ae78eb06731ff81aca5370dd854ee30b (2026-12-06).
Ownership: ARCHITECTURE_WORK_SPLIT.md on refactor/weapon-architecture; read only, no merge.
Do not modify equipment, runes, ModItems, ModGear, equipment HUD or their assets. No game launches.

## Baseline and confirmed dependency map

The Git tree has 183 Java paths under entity/ including package-info.java. The previous
migration gate covers 180 moved bodies and 47 registration baselines; preserve that gate.
Remaining responsibilities have not moved simply because entity paths changed.

| Confirmed source edges (sample) | Responsibility and risk |
| --- | --- |
| HalaEntity -> SolarBurnEffect -> HalaEntity | Combat/effect cycle; keep damage application and effect order; eventually extract narrow effect contract. |
| LamyaEntity -> LamyaDroughtEffect -> LamyaEntity | Same class-level cycle, distinct effect semantics. |
| GreatPoloz -> PolozEvent -> GreatPoloz | SavedData/encounter lifecycle cycle; preserve finish/reload/credit ordering. |
| GreatPoloz -> PolozContent -> GreatPoloz | Entity factory/bootstrap cycle; PolozContent also owns entity registrations via ModEntities. |
| GreatPoloz -> PolozRewards -> ModItems | Cross-owner reward facade; leave equipment implementation untouched. |
| Hala/Indrik/Lamya/SandKing entities -> LivingThreatBoss, BossThreat, CreatureBossBar | Compatible targeting adapters, not identical damage or lifecycle. BossThreat includes special IceQueen participant and HigherMor paths. |
| BossThreat -> BossAttackState -> marine entities and LivingThreatBoss | Attack-lock dispatch and targeting tightly coupled; preserve special branches and event ordering. |
| SisterBoss -> SistersContent, SistersLedger, TryaseyaSounds, CreatureHealthBalance | Mixed encounter, persistence, sound and health responsibilities. |
| GreatPoloz -> PolozRules | Absolute HP thresholds 2100/900; phase monotonicity lives in entity, not pure rule. |
| AspidRules | Scaled maximum and monotonic phase with double cross multiplication; not equivalent to desert ratio policy. |
| ModEntities / regional registrars | Registry root plus subsystem-owned deferred holders; freeze IDs, factory/order/attributes/spawn placement before restructuring. |

Hala, Indrik, Lamya combine explicit tick AI, multipart hitboxes, sync and NBT in entities.
Sand King has synchronized phase; Lamya tracks seenPhase with persisted transition state;
Hala and Indrik derive phase directly. Do not merge those lifecycles. No direct client-package
imports identified in the four sampled desert entity files; absence is not a dedicated-server
proof. Client models may consume regional geometry/rules; leave their APIs intact.

Reproducible whole-tree candidate inventory: tools/refactoring/entity_dependency_inventory.py.
It records class-level import/FQN/same-package edges, wildcard candidates separately, SCCs
touching entity classes with and without client/registry/bootstrap/compat, client references
and responsibility candidates. It is lexical (false positives/negatives possible), not a
resolved Java graph. Full report and fixture self-test scheduled in branch CI; review
reflection, mixins, event subscriptions, side gates and every candidate before moving code.

## First contract: strict desert health-ratio phases

HalaRules, IndrikRules and LamyaRules all select 1 for fraction > 0.70F, 2 for
fraction > 0.35F, otherwise 3. Use DesertPhaseRules.phase(float) with unchanged
public regional facades. Exact float thresholds and NaN -> 3 preserved. SandKingRules
is deliberately excluded: descending <= comparisons yield NaN -> 1. Aspid and Poloz
are excluded (different thresholds/units/monotonicity). No health, damage, immunity,
targeting, spawn, registry, NBT, packet, resource or migrated entity body changes.
Historical standalone desert javac invocations include the new dependency.

## Continuation checklist

- [x] Confirm baseline and ownership; review regional rules and first dependency cycles.
- [x] Add source-level dependency inventory and fixture for reproducibility.
- [ ] Obtain whole-tree CI report; review exact class SCCs, mixed packages and client candidates.
- [x] Extract strict desert phase policy and retain regional public APIs.
- [ ] Verify actual regional facades, baseline migration gate, Java 21 clean build and desert test compilation in CI.
- [ ] Inventory attribute/damage/scaling/phase matrix by family, including Aspid and Poloz; no global abstraction without equivalence.
- [ ] Separate threat scoring/clock from target selection; preserve two ledger policies, priorities, ties, cooldowns and participant checks.
- [ ] Separate AI and encounter lifecycle/summons in one family at a time; baseline persistence and network keys first.
- [ ] Map registry order/IDs/factories/attributes/spawn placement; split only entity-owned registrations.
- [ ] Check entity client adapters and side safety; retain resources.
- [ ] Review integration dependency with Codex; do not merge automatically.

## Verification ledger

Local Java 21 isolated pure helper differential run: PASS 100012 ratios (threshold
neighbors, signed zero, NaN, infinities and deterministic random raw float bits).
This run tested the helper, not the full checkout or actual regional facade classes.
Branch CI adds the five-rule differential check, inventory self-test/report, previous
migration/compiled-layout gates, sequential clean build and compileDesertCheckJava.
CI results are NOT_RUN until the actual run is observed; no local checkout (Git DNS blocked).
Minecraft client, dedicated server, GameTest runtime, multiplayer, old save reload,
visuals and performance: NOT_RUN by owner instruction. No performance claim.
Next: retrieve CI evidence, resolve any failures, then review map and attributes/targeting.

## 2026-12-06 — CI gate repair after c25365d

Run 47627108043: dependency self-test and whole-tree generation PASS (183 entity source
classes, 1920 incident lexical edges, one SCC touching entities); migration gate PASS
(180 bodies, 6 access widenings, 47 registrations). Full graph artifact generated;
review of detailed SCCs and client candidates is still open. Two gates failed
before the Java phase regression or build: biome_policy_contract.py referenced the old
GriffonBoss path; dungeon_architecture_contract.py compared relocated FQNs as raw source.
Verified against original dungeon baseline 174c21b that all seven protected source files
match exactly after only five explicit FQN substitutions in two files. No reward or guardian
implementation changed. Adjusted those precise assertions, not baseline SHA or expected
behavior; checked new GriffonBoss path still calls the same predicate. Move the pure phase
regression before dungeon checks so it reports independently of unrelated failures. Emit
SCC sizes and direct entity client candidates in CI logs for review.
New CI result: pending; clean build, desert source compilation and runtime not yet verified.
Do not start a further semantic slice until build and relevant checks are confirmed.

## 2026-12-06 — second CI review and threat scoring preparation

Run 47627443062: PASS desert phase differential Java 21, dungeon baseline/offline,
terrain, structure profile/family, vegetation RNG, geology, site requests, shared AI/HP
labels and settlement climate. Static biome policy, dependency and entity migration
checks PASS. Whole-tree lexical SCC: 789 classes; excluding client/registry/bootstrap/
compat: groups of 594, 4, 4, 4, 3, 2, 2, 2, 2. No direct entity client candidate printed;
this is not runtime or dedicated-server proof. Detailed SCC review remains open.
Structure inventory then failed its historical root equality assertion; checked exact
SlavicMyths source against d3eb916: only four relocated FQNs and the already-approved
SisterArtifactCommands listener removal differ. Updated the assertion with those four
specific renames; original baseline and registration order preserved. No root source edits.
Added ENTITY_COMBAT_CONTRACT_MAP.md for six bosses and the two threat paths.
Staged package-local BossThreatScoring with no gameplay callers; isolated Java 21
javac/java test PASS 801914 differential assertions (100000 random raw-bit cases plus
boundaries). CI added the same test. Previous full Gradle build still in progress at
inspection; no new gameplay calls until confirmed. Next: review CI, then wire exact
scoring formulas without changing state or callback order. Runtime tests NOT_RUN.

## 2026-12-06 — package standard and actual targeting responsibility split

Owner clarification: architecture and organization are the goal; retain the existing
180-class family hierarchy rather than redesigning it. ENTITY_PACKAGE_STANDARD.md
now defines family/local vs shared responsibilities and coherent migration order.
Run 47627875004: worldgen-contract SUCCESS, Java 21 clean build SUCCESS, threat
scoring differential SUCCESS. Desert source compilation failed on seven inaccessible
methods after the earlier relocation. Added a test-only package-local access bridge;
five original test classes retain their FQNs, methods, annotations and assertions.
No production visibility widening. New compilation not yet confirmed.
BossThreatLedger now owns WeakHashMap encounter storage and per-encounter UUID state.
BossThreat actually delegates five numerical expressions to BossThreatScoring and
three computeIfAbsent calls to the ledger. Exact original source restored in patch
construction; migration CI preserves original historical source with explicit inverse
edits, plus an offline state/identity regression. No gameplay events or callbacks moved.
New CI pending; no Minecraft or GameTest runtime. Next: review build and test-source
compilation, then migrate the complete desert family rules/definitions with all
consumers; continue family by family, not by isolated numerical formula.

## 2026-12-06 — desert family rules layout

Moved the authoritative implementations of AntRules, HalaRules, IndrikRules,
LamyaRules, SandKingRules and StormIdolRules to entity/boss/desert/rules.
All six canonical class bodies preserve exact previous source except package.
Regional public classes are now compatibility facades only: primitive constants,
array identity and methods delegate to the new owners. No independent balance
or duplicated mutable arrays. Temporary adapters protect uncoordinated item and
client consumers; do not remove until reverse-consumer review and Codex integration.
Updated Hala generation input and source reader to the canonical file; updated both
workflows' standalone javac source lists. Added exact baseline source/API-facade gate
and branch-specific consumer inventory. Build and gate pending; local repository
checkout still unavailable (DNS). No runtime launch. Next: use canonical imports
in all eight desert entity facades; then consume reverse-reference report and move
family-owned geometry/sounds/encounter components in coherent groups.

- All eight desert entity facades now directly import canonical rules: AntEntity,
  AntQueenEntity, AntMinionEntity, HalaEntity, IndrikEntity, LamyaEntity,
  SandKingEntity, StormIdolEntity. Exact reverse-import comparison PASS; no entity
  method body change. Remaining external consumers will be classified by the
  desert-rules-consumers report before further relocations.

## Desert family — entity registry and sound ownership

DesertEntityRegistry now owns eight exact entity factories and six attribute callbacks.
Lazy nested registrar groups initialize only when the corresponding original Content
class is initialized; do not aggregate eagerly. Old Content fields remain aliases;
item/egg fields, creative callbacks, sound init and global event listener order remain
unchanged. Five sound classes moved to entity/boss/desert/sound, with forwarding
facades preserving holders and the existing init trigger. Original exact source
and the registration baseline are checked by desert_registry_contract.py and the
existing entity_migration_contract.py via explicit reversal. Added full-branch
component consumer inventory for geometry, sounds, effects, quicksand and Content.
No ModItems/ModGear changes, no resource changes, no game launch. New CI pending.

- Seven desert entity classes now directly use canonical family sound classes.
  Existing Content.init remains the original lazy bootstrap entry point.
- Corrected the exact-source verifier to remove the inserted import without
  consuming the original blank line; no relaxation of the baseline.

- Geometry relocation batch A: AntGeometry and SandKingGeometry moved to
  entity/boss/desert/geometry, with entity, renderer and offline-tool consumers
  updated. No old implementation remains; no collision/pose algorithm or resource
  path changed. Exact historical body and compiled-layout contracts extended.

- Geometry relocation batch B: HalaGeometry, IndrikGeometry and LamyaGeometry
  moved with all known entity/render/test consumers and standalone javac lists.
  The five desert geometry implementations now live in a single server-safe
  family package, without legacy copies. Asset paths and algorithm bodies unchanged.

- Moved the Sand King damage type helper, both regional effects, and quicksand
  encounter lifecycle to canonical combat/effect/encounter packages. Updated
  entity, test, seasonal-element and ModEffects references. Existing event
  annotations, subscription order, damage IDs, SavedData filename, NBT fields and
  code bodies unchanged. The two ModEffects constructor references and the
  SandKingContent import are the only shared registration file edits in this batch.
  Exact body and layout contracts extended; final CI still required.

- DesertEntityAttributes is now the single owner of seven default attribute
  builders (ant minion worker/flying variants give eight registered entities).
  Entity attributes() APIs delegate. Exact original builder expressions, order,
  values, conditional variants and health constants preserved. Added explicit
  source reconstruction and independent builder-expression verification. New CI pending.

- DesertPersistence now owns save/read logic for all seven concrete desert
  entity classes. Preserved original key names, types, ordering, defaults,
  cooldown partial copies, legacy armor migration and ant ownership fields.
  Entity methods retain super calls, state assignment and original post-load
  action reset/side effects. Explicit source-parity contract compares extracted
  method bodies to the frozen original; actual CompoundTag offline fixture added
  to the existing Java 21 entity audit init script. Build/test results pending.

- Extracted seven family-specific attack selectors into entity/boss/desert/ai
  (six boss families plus minion). Native target acquisition, movement, attack
  start/execute and callbacks remain in entity facades. Preserved original
  branch order, strict comparisons, cooldown checks, phase queries, lazy sight/
  ground/stagger and Sand King RNG calls. Ant queen chooses colony before melee.
  Exact baseline delegate reconstruction added; offline differential fixture next.

- AntColonyEncounter owns colony query and spawn lifecycle (search, caps,
  positions, collision checks, binding and sound/particles). Original queen
  callback/death/pheromone order remains. Locked target is supplied lazily at
  each original spawn bind point, rather than captured once. No spawn IDs changed.

- Added real Java 21 offline differential test for all desert attack selectors,
  including lazy predicate order and RNG call sequence (20,000 seeded cases).
- Native synchronization reviewed: AntEntity, Hala, Indrik, Lamya, SandKing and
  StormIdol own their original 21 SynchedEntityData definitions. AntQueen/Minion
  inherit AntEntity's slots; multipart empty definitions unchanged. Keep defineId
  and defineSynchedData in the original native owner classes deliberately; no
  independent custom payload/PacketDistributor in these eight facades. Added
  exact owner/serializer/order/default and direct client-dependency checks.
  This is source-level validation, not a dedicated-server runtime result.

- Shared DesertTargeting owns five previously duplicated acquisition paths.
  Four bosses retain native getTarget refresh after target events, while the
  queen retains the original local candidate. Search radii 24/32/34, ten-tick
  cadence, LOS and nearest-distance ordering unchanged. Sand King retreating
  and owner-bound ant minion targeting deliberately retain their own policies.

## Desert architecture handoff

Dedicated per-family checklist: [ENTITY_DESERT_CHECKLIST.md](ENTITY_DESERT_CHECKLIST.md).
All listed structural components are implemented in code at f39d8de. Static,
Java 21 clean build and desert source compilation PASS through c071f5f;
280000 AI decision/callback assertions, 24 NBT assertions, 189 migration bodies,
47 registration bodies, 21 native sync slots. Final target-acquisition slice CI
47630787788 remains pending at this checkpoint. Stateful native combat execution
and runtime acceptance explicitly remain open; no false claim of complete
behavioral verification. Do not start the next family until final desert gate.

## Badlands stage started

Final desert targeting CI 47630787788 both jobs SUCCESS, including clean Java 21
build and compileDesertCheckJava. Desert structural checkpoint verified; native
execution deeper extraction and runtime acceptance remain explicit open tasks.
Badlands initial map and dedicated checklist: [ENTITY_BADLANDS_CHECKLIST.md](ENTITY_BADLANDS_CHECKLIST.md).
Added whole-branch consumer inventory and compileBadlandsCheckJava (no game launch).
Next use actual consumers to relocate GriffonVulture, rules and geometry while
preserving enum/record identity, native registration order and equipment ownership.

## Badlands structural checkpoint

Badlands checklist now records 12 native entity factories, 11 default living
attribute builders/callbacks, five canonical rules and six geometry classes,
five attack selectors, ten entity save schemas, seven summon/flock methods,
Basilisk effect and rescue network split, and native synchronization boundary.
All original production rule values retained. CI 47634136398 through boss NBT
fixtures PASS (200000 AI, 37 boss + 11 subordinate NBT, clean build and regional
source compilation); later registry/encounter/sync CI pending at this checkpoint.
Remaining Copper/neutral-flock/miner AI and deeper native execution, structure
encounter contracts and runtime explicitly open. Do not switch family before
checking latest CI. Equipment scope remains Codex-owned.

## Poloz structural stage started

Badlands native execution work through a7bff58: six area policies, blade/venom/
clay projectiles and terrain traps, Copper hazards and Griffon grab, with static,
Java 21 build and Badlands test-source compilation PASS (CI 47637701319).
Natural flock retaliation/propagation and reused flight adapter static PASS
(CI 47637949991), latest full build pending when recorded. Native state transition
dispatch and worldgen-owned site records remain with their original owners;
runtime acceptance is separate, not claimed.
Started the next family with [ENTITY_POLOZ_CHECKLIST.md](ENTITY_POLOZ_CHECKLIST.md).
Canonical Poloz rules, exact native attributes and three factories now live with
the entity architecture. Original mixed content holder initialization order
preserved, equipment untouched. Branch CI includes pure rules and test-source
compilation, no game launch.

## Gorynych structural stage

Poloz prior encounter CI 47639117105 both jobs PASS. Movement, encounter goals, terrain relocation and native sync checks implemented; their final CI remains pending. Gorynych first slice separates canonical rules, pose, native attribute builder and three entity factories, with compatibility facades for older callers. See [ENTITY_GORYNYCH_CHECKLIST.md](ENTITY_GORYNYCH_CHECKLIST.md). Historical Gorynych test expects obsolete balance; new current-balance fixture checks existing 2800/1500/75 and migration without adjusting production.

## Verified serpent-family checkpoint

Poloz movement, native goals, terrain impact relocation and native sync: CI 47640509960, 47640569189, 47640756389 both jobs PASS. Pure attack selection 73728 cases and lazy callback traces, damage ledger boundary fixture PASS. Scalar/entity and event NBT extraction at 7ac40ba has new native CompoundTag fixture; CI 47642068460 pending at this checkpoint.

Gorynych: 3c0f968, CI 47641677999 both jobs PASS, including 3406 current balance/NBT/pose assertions. Canonical rules/geometry, registry, separate head/body attacks, grab, breath effects, movement, targeting, persistence and sync boundary implemented. See [ENTITY_GORYNYCH_CHECKLIST.md](ENTITY_GORYNYCH_CHECKLIST.md). Historical full offline test with obsolete balance values was not executed. Native lifecycle, equipment and worldgen boundaries deliberately retained. No gameplay or dedicated-server runtime acceptance.

Next selected family: sisters and Viy, whose existing dependency-map edge mixes encounter ledger, sound, health and combat. Source inspection identified 13 Java files under entity/boss/sisters; SisterBoss and ViyBoss are the largest roots (341/350 lines). Audit their registry, attributes, twin encounter, gaze/hold and summon boundaries first; preserve existing owner-defined stats and equipment. Do not mark the entire boss direction complete. Finish latest Poloz CI before making changes to the next family.

## Sisters and Viy verified structural checkpoint

Final Poloz NBT verification PASS (47643103158), after correcting only the test's LongSupplier argument. [ENTITY_SISTERS_CHECKLIST.md](ENTITY_SISTERS_CHECKLIST.md): 13 native classes, 17 entity factories, nine attribute builders for 12 living variants, pair spawn/targeting/attack selection/combat and summons, Viy gaze/hold/summon/attack systems, individual sisters' combat/effects, eight NBT schemas, 23 native sync allocations and bone-wall/zone hazards. Final implementation `081be37`, CI 47644945338 both jobs SUCCESS including clean Java 21 build and scoped GameTest source compilation. CI 47644638635 confirms 7322 decision/callback, 10 NBT and 18 gaze assertions. Historical test expectations aligned to existing Gluheya 1400 and Viy 2400 HP; production balance unchanged. Runtime NOT_RUN.

## Underground stage started

[ENTITY_UNDERGROUND_CHECKLIST.md](ENTITY_UNDERGROUND_CHECKLIST.md): five native factories, one shared attribute builder, encounter NBT schema, common target admission, damage queries/particles/loaded-only positioning, four-slot synchronization guard and three distinct attack selectors now extracted through `19305843`. Original action ordinals, native transition/damage hooks, per-room worldgen/population and item/rune ownership retained. Static contracts PASS through `30d035eb` (47645568069); latest integrated Java build and selector fixture pending. Next extract Kladovik burrow/spikes/stone and LargePodzemnik heavy/tremor/charge mechanics; then remaining family boundaries. Whole boss direction is not complete.

## Underground verified structural checkpoint

[ENTITY_UNDERGROUND_CHECKLIST.md](ENTITY_UNDERGROUND_CHECKLIST.md): all seven native classes reviewed, five entity factories, canonical registered/variant attributes, common targeting/geometry, distinct selectors and execution, typed native callbacks, Kladovik alert and cleanup, native NBT and sync boundaries. Production `083dfc4`: clean Java 21 build and offline suite SUCCESS (47647316043). `c0ca109` fixes only the exact-source inverse manifest; final integrated run 47647423390 both jobs SUCCESS. Confirmed 909312 decisions/callback traces, 202 execution/cone checks, 24 NBT/stat checks, 18 historical rule checks, SavedData roundtrip, 2387 model checks. No worldgen, equipment, rune or asset edits; runtime NOT_RUN. Next sanctuary guardians, with ledger/worldgen and equipment/reward boundaries preserved.

## Sanctuary guardians stage started

[ENTITY_GUARDIANS_CHECKLIST.md](ENTITY_GUARDIANS_CHECKLIST.md): five native classes; four factories and three default attribute builders extracted; entity state IDs, timings, balance and pure combat rules moved to a canonical owner, with legacy public constants/methods forwarding and world-record migration unchanged. First implementation `60ae154`, CI 47648040000 pending. No reward, equipment, block or worldgen changes. Next common goal/targeting, arena geometry, FireGuardian and SpringKeeper execution and hazard state, NBT/sync and purification boundaries.


## Sanctuary guardians structural checkpoint

[ENTITY_GUARDIANS_CHECKLIST.md](ENTITY_GUARDIANS_CHECKLIST.md): four native factories, three attribute builders, canonical rules, native pursuit/targeting/geometry, distinct fire and spring attack selection/execution, spring-owned hazards, common encounter tick, entity NBT and all twelve original sync slots reviewed. Initial registry CI 47648040000 and geometry CI 47650630391 SUCCESS. Static and pure Java selection/rules fixture 47651005535 SUCCESS, build pending at recording. Final actual NBT and historical guardian arena/ledger/mesh suite scheduled. No worldgen/reward/equipment/assets or runtime changes; do not mark integrated stage verified until CI completes. Next [ENTITY_MOR_CHECKLIST.md](ENTITY_MOR_CHECKLIST.md).

- Guardian architecture final verified checkpoint: production run 47651231390 and expanded run 47651548997 both SUCCESS; 3438 priority/rules, 212 actual NBT, 6439 historical checks. Runtime NOT_RUN. Next Mor architecture first rule/priority slice recorded in [ENTITY_MOR_CHECKLIST.md](ENTITY_MOR_CHECKLIST.md).

## Mor structural checkpoint

[ENTITY_MOR_CHECKLIST.md](ENTITY_MOR_CHECKLIST.md): Higher Likho/Ovinnik and Morovoy Raven/Fire Zmey structural gates SUCCESS (47656771272, 47657400340), including full Java 21 build, native NBT and historical scoped offline fixtures. Nine Mor separated registry/attributes/rules, independent head/tail controllers, native attacks/flight and persistence; 43 native tracked slots retained, latest integrated gate pending. Shared equipment, projectile, reward, ordinary-spirit and worldgen owners left unchanged. Historical ordinary-form MorChecks intentionally not run: obsolete balance/spawn expectations and old release jar. Runtime NOT_RUN. Do not mark entire boss direction complete.

## Mor final structural checkpoint and winter start

CI 47772612247 both jobs SUCCESS. Nine Mor target/observer admission separated, higher zone factory and NBT schema canonical; original registration and sync preserved. Mor boss structural scope complete; runtime NOT_RUN. Winter registry, attributes and pure attack rules started; see ENTITY_WINTER_CHECKLIST.md. No merge or equipment changes.

## Winter final checkpoint; marine start

Winter code architecture complete at ed6c9ed, exact-head CI 47787955152 both jobs SUCCESS, including native persistence, 37-slot protocol and full Java 21 build. Six primary boss controllers now extracted within scoped mixed ownership boundaries. Marine factories, rules and native NBT started; see ENTITY_MARINE_CHECKLIST.md. Runtime NOT_RUN.
