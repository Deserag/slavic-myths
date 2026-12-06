# Badlands entity architecture

Baseline: f831d39f1e683498e0aea9aa1f4bd1eada78cbba.
Desert structural scope verified (CI 47630787788); deeper native execution and
runtime acceptance remain explicit separate follow-ups. No Minecraft/GameTest launch.

## Initial ownership map (source review)

| Owner | Existing components / boundaries |
| --- | --- |
| entity/boss/badlands | Aspid, Basilisk, BasiliskGuard, ClayGolem, ClayGolemMinion, GoldLizard, GriffonBoss |
| entity/boss/badlands/kingdom | CopperMistress, CopperTrialGolem, CopperTrialVisual, MalachiteGuard |
| Remaining native entity | badlands/GriffonVulture (PathfinderMob; neutral flock, native spawn placement, boss-bound dungeon flock) |
| Family rules | AspidRules (Attack enum), BasiliskRules (Attack enum and Stone record), ClayGolemRules, GoldLizardRules, GriffonBossRules |
| Shared geometry | AspidCombatPose, BasiliskGeometry/Pose, ClayGolemGeometry/Pose, GriffonBossPose |
| Combat / state | BasiliskStone and BasiliskNetwork; ClayGolemBurialPlan, temporary block and tile (world/block boundary) |
| Structure-owned | AspidLairRecords, BasiliskTempleRecords, IvanWorkshopRecords, MalachitePopulation, StructureBossSpawn (classify shared site lifecycle) |
| Registration | ModEntities owns native factories, attributes; spawn-placement callbacks on GriffonBoss and GriffonVulture |
| Codex-owned | RegionalBadlandsAccessories, rewards/BadlandsWeapons, equipment internals; do not move or rewrite these |
| Client | Existing renderers, kingdom client adapters; update references only as required |

Known lexical cycles from previous entity report: GriffonBoss/GriffonVulture;
Aspid/AspidLairRecords; Basilisk/BasiliskTempleRecords. Do not equate lexical SCC
with runtime coupling. Preserve flock retaliation, boss order and release, natural
spawn filters and dungeon participation. Preserve Aspid monotone scaling and heat,
Basilisk separate Stone state and packet contract, Clay Golem part mask/cooldowns,
Gold Lizard absolute health thresholds, Griffon phase and wing/escape conditions.
Do not unify merely similar numerical values.

## Work checklist

- [x] Review current family layout and ownership.
- [x] Receive whole-branch reverse-consumer inventory: CI 47632172448 static job PASS, 27 symbols and 152 lexical references.
- [x] Move GriffonVulture into entity/boss/badlands and update all known consumers with historical migration gate.
- [x] Centralize five rules classes, preserving enum/record identity (single definitions).
- [x] Move six shared geometry classes; resource paths and standalone javac lists preserved.
- [x] Centralize eleven living default attribute builders and five boss attack selection loops; Copper-specific native selection remains a separately tracked follow-up.
- [x] Extract ten concrete save schemas, summon/flock components and Basilisk network/effect; review structure-owned site records and native sync boundaries.
- [x] Extract all 12 factories and 11 attribute callbacks, including independent guard initialization.
- [x] Update entity/geometry/packet client adapters; exact common-side source gate added.
- [x] Static gates, five standalone rule/geometry programs, 200000 AI assertions, 37 boss and 11 minion NBT assertions, clean Java 21 build and Badlands test-source compilation through 218d9c5 (CI 47634136398).
- [x] Registry, encounter and sync gates and clean Java 21 build through 778c018 (CI 47636073843).
- [ ] Final integrated build after remaining execution slices.
- [ ] Runtime acceptance NOT_RUN by owner instruction.

Added a lexical consumer inventory for 27 named components and the sequential
compileBadlandsCheckJava CI step to expose any pre-existing package-access errors.
Neither executes Minecraft. Read reports before moving enum/record classes and
GriffonVulture. Registry and structure classes have separate historical gates.

### Default attribute slice

Nine native default attribute builders extracted to rules/BadlandsEntityAttributes:
Aspid, Basilisk, BasiliskGuard, ClayGolem, ClayGolemMinion, GoldLizard, GriffonBoss,
CopperMistress and CopperTrialGolem. Original entity methods delegate; exact native
builder type, argument order, constants and values unchanged. MalachiteGuard uses
an inherited/different setup; GriffonVulture is still pending its own relocation.
No change to dynamic attributes, phase health, damage or scaling. Historical body
gate reconstructs only the counted explicit delegate. New CI pending.

### Rule and geometry migration

All eleven former regional implementations relocated into rules/ and geometry/.
Exact class bodies are checked by the historical migration manifest; AspidRules.Attack,
BasiliskRules.Attack and BasiliskRules.Stone have one definition each, no facades or
parallel enum identities. Updated known entity, client, effect and offline/test consumers
from the branch-specific inventory; the newly added attributes class uses canonical types.
Existing five standalone rule/pose test programs are now included in the worldgen CI
without launching a game. No changes to equipment or resource content. CI pending.

### Griffon flock native entity

GriffonVulture relocated beside its boss because the neutral natural flock and
boss-bound dungeon flock share the same implementation. No movement, spawn,
retaliation, persistence or sync body edited. ModEntities and SlavicMyths edits
are FQN-only; historical migration, biome predicate and structure root gates
account for this exact relocation. The entity type ID remains griffon_vulture.
Client model/renderer and regional test import updated. No item code touched.

### Entity registration

BadlandsEntityRegistry owns eleven native factories and ten attribute callbacks
formerly in ModEntities. Calls stay at the exact original interleaved locations;
no grouped eager static initialization. Original holders remain public in ModEntities.
MalachiteGuard retains its independently initialized TYPE and attribute subscriber
until that local registration is reviewed. Added exact reconstruction and independent
factory-expression comparisons, preserving historical registration baselines.
No ModItems or ModGear changes. New CI pending.

### Historical rule test corrections

CI 47632727493 static job SUCCESS; standalone Java compiled but the first legacy
Aspid assertion failed on stale pre-balance HP expectations. Verified all five
canonical rules are byte-identical to f831d39 modulo package. Updated only test
expectations to that frozen source: Aspid 2200+200 per extra member (max 3200),
Basilisk 1400+240 per extra member (max 2600), Clay 1800/900 and phase-2 damage
36/36, Gold Lizard .35/.20/.10, Griffon 26/25/30 for the tested damage cases.
No production code, assertion category, threshold strictness or test coverage removed.
Baseline Badlands test-source compilation and nine-attribute extraction builds PASS
(47632172448 and 47632308389). Re-run new combined rule tests and final build.

### Basilisk effect and network boundary

BasiliskStone implementation is in effect/, with all NBT keys, stage and rescue
validation, modifiers and event bodies unchanged. The old class forwards all 13
public APIs without holding state, protecting Codex item consumers and existing
bootstrap listener references. The entity and server payload handler directly use
the canonical implementation. BasiliskNetwork relocated into network/ with the
original Rescue payload type ID, codec, handler and registrar version; root listener
and client adapter only change FQN. Existing source baseline and new exact effect
facade gate validate this split. No client class imported by common effect/network.

### AI selection ownership

Five attack-selection loops extracted into ai/ (Aspid, Basilisk, Clay Golem,
Gold Lizard, Griffon). Native target acquisition, movement, facing, attack starts
and execution stay with the entity. Original choice order, floorMod, phase checks,
range, readiness and lazy time/LOS/geometry predicates preserved. Sequence advances
returned explicitly; Copper Mistress and flock/minion policies remain separate.
Source reconstruction gate added; differential/offline and final build pending.

### Subordinate entity persistence

Four complete save/read schemas moved to persistence/BadlandsMinionPersistence
(BasiliskGuard, ClayGolemMinion, CopperTrialGolem, GriffonVulture). Existing missing
UUID behavior, lifetime clamps, flock/owner bindings and native motion reset
preserved. Added actual CompoundTag offline round-trip and legacy-default tests.
Boss persistence and worldgen-linked state remain next; CI pending.

### Offline AI differential

Added standalone BadlandsAttackSelectionOffline (20,000 seeded cases, five
selectors, 200,000 decision and callback-order assertions), with signed sequence
wraparound, exact/adjacent range boundaries, cooldown boundaries and lazy phase,
mask, time, LOS, airborne and geometry evaluation. It compiles only the pure
AI and rule classes, not Minecraft. Result pending.

### Boss persistence

All six boss save schemas (Aspid, Basilisk, Clay Golem, Gold Lizard, Griffon,
Copper Mistress) now delegate to persistence/BadlandsBossPersistence. Load
sections for participant sets, cooldown arrays, home, puddles, trap/temporary
block lists, flock/threat state and reward claims extracted. Private record types
remain entity-local through typed factories/accessors. Native health migration,
phase/accessor writes, motion and action reset stay in the original order in the
facades. No NBT key, list cap, missing-field default or save filename changed.
Exact reconstruction and save schema parity added; actual NBT fixtures next.

- Added real CompoundTag fixture for all six boss schemas, including cap/ordering
  of participant IDs, partial cooldown arrays, optional homes, missing old keys,
  expired clay blocks/traps, NaN part damage, puddle cap, flock threat map and
  Copper reward claims versus participants. New build pending; runtime not run.

### Remaining registry and attribute ownership

GriffonVulture default builder moved to the canonical attributes catalog. The
MalachiteGuard TYPE and init remain at their original independent bootstrap
location but delegate factory and attribute callback to the same entity registrar.
Its IronGolem builder uses unchanged SPEED/DAMAGE constants. Thus the family
registrar owns 12 factories and 11 attribute callbacks; CopperTrialVisual has
no living attributes. Catalog covers ten native attributes() builders plus guard.
Existing ModEntities registration order and independent guard init are preserved.

### Summon and flock encounter ownership

BadlandsSummons owns Basilisk guard, clay minion and Copper trial golem spawning.
GriffonFlockEncounter owns member search, orders, all-or-nothing creation and
release (discard in dungeon, otherwise release natural flock). Separate caps,
placement and collision predicates, binding order, RNG order and rollback retained.
Copper phase evaluated after pruning; particle callback stays at successful add.
Existing structure reservation/overlap/plan and worldgen-owned records remain in
site packages. Seven explicit original-source reconstruction slices added.

### Native sync and acceptance boundary

All 12 native classes audited against f831d39: eight owner classes, 50 syntactic
SynchedEntityData.defineId call sites (some loop-allocated arrays; not a runtime
slot count), exact default bodies and original owners. No independent custom
payload inside entity facades; Basilisk rescue protocol remains its own common
network module, and the client adapter stays client-only. Added a source gate.

CI 47634136398 both jobs SUCCESS: five rule/pose programs, 200000 decisions and
callback trace assertions, 37 actual boss NBT and 11 minion NBT assertions,
compiled class layout 3691 classes/571 classified/0 unresolved superclasses,
Java 21 clean build and test-source compilation. CI 47634231157 registry static
job SUCCESS; encounter and final sync builds pending when written.

Remaining explicit work: final CI for registry/encounter/sync; deeper native
stateful execution, Copper-specific Skill selection, neutral-flock/miner native AI
and shared structure encounter boundaries. Do not mark the entire family or
runtime accepted until these are reviewed. Keep native accessor ownership and
structure reservation with their original owners. No game launch.

### Kingdom AI follow-up

CopperMistressAttackAI now owns skill selection and queued-combo eligibility,
retaining the original Skill enum ordinal identity, native phase/cooldown lookup,
target count, range predicates and single RNG call after option collection.
MalachiteMineGoal is now an independent native Goal; original priority 3, flags,
authored mineral face traversal, griefing/target checks, movement and destruction
order preserved. No production visibility widening. Exact call-site reconstruction
added. Latest clean build still pending; runtime not run.

### Vulture AI and CI repair

CI 47634890553 failed before Java 21 build: the pure selector javac glob also
selected the new Minecraft-dependent MalachiteMineGoal; the guard registry
source reconstruction compared against a pre-mining-extraction baseline without
restoring that independent slice. Explicit pure source list and composition of
the two existing restoration contracts fix those causes; no checks removed.
GriffonVultureFlightAI now owns target validation and collision-aware velocity
steering. The entity retains aggression expiry, synchronized motion, yaw writes
and the native lifecycle. Close-range damping still skips rotation. Added exact
source reconstruction and helper-body parity. Flock formation, propagation,
patrol/strike lifecycle and remaining native attacks are not yet complete.
Latest CI pending; runtime not run.

### Natural flock encounter

Natural flock creation now delegates to the existing GriffonFlockEncounter.
Boss and natural flocks share one all-or-discard insertion transaction, but
retain separate candidate layouts, collision/chunk checks and initialization.
The natural leader still owns pending count, retry state, FlockData and motion;
the live count and native finalizeSpawn callback preserve evaluation order.
Historical encounter and migration gates compose the new exact parity check.
Aggression propagation and patrol/strike lifecycle remain open. CI pending.

### Subordinate combat AI

BadlandsMinionAI owns shared boss-target follow/melee behavior for BasiliskGuard
and ClayGolemMinion, player-owned follow/strike behavior for ClayGolemMinion and
CopperTrialGolem, and Copper trial native nearest-target combat. Separate damage,
attack intervals, navigation cadence, look/LOS, swing and broadcast order remain
explicit. The entities retain native lifetime checks, owner checks, clay repair,
NBT counter ownership and exact effect callbacks. No reward/equipment code changed.
Five original call sites and canonical combat policies covered by source parity.
CI pending; runtime not run.

### Basilisk venom hazard execution

BasiliskVenomHazards owns runtime projectile and puddle lists and the native
trajectory/collision/expiry loop. The original owner supplies target, damage,
poison, petrification, visual and LOS callbacks; ordering, collision tie-breaking,
particle effects, gravity, caps and timers remain unchanged. The typed NBT
reader/writer receives the canonical puddle list with unchanged schema and
constructor. Entity death clears both lists in the original order. Exact
reconstruction and hazard-body parity compose the existing persistence gate.
CI pending; runtime not run.

### Vulture attack and patrol lifecycle

Strike, pursuit, patrol and landing now live in GriffonVultureFlightAI. Native entity retains synchronized accessors and original mutable counters through a typed state adapter. No duplicated counters or changed timer/flight constants. Prior CI 47635800443 and 47636073843 fully PASS. New CI pending.

### Aspid blade hazard

AspidBladeHazard owns the blade list, spawn, reverse iteration, nearest-hit traversal and expiry. Original damage cap/phase/target callbacks remain entity-owned; attack reset clears canonical hazard state. Original source restoration and exact canonical body gate added. No balance changes. CI pending.

### Clay Golem projectile hazard

ClayGolemProjectileHazard owns native projectile state, trajectory, collision, area impact and expiry. Boss retains persisted temporary block/trap state, valid player and dust callbacks. No change to damage-at-launch, gravity, expiry, collision selection or cleanup order. Exact extraction gate added. CI pending.

### Copper trial hazard lifecycle

CopperTrialHazards owns delayed strikes, ore projectiles and visual cleanup. Arena validation, target cache, damage and particle callbacks retain native ownership. Existing skill enum, marker delays, cap, first-hit ordering and reset semantics retained. Exact source restoration and canonical body gate added. CI pending.

### Clay terrain and trap lifecycle

ClayGolemTerrainHazards owns temporary block and trap lists, collision-safe placement, ownership-checked removal, burial shell rollback, periodic trap damage and NBT list handoff. Entity retains native attack clock and projectile ordering. Save keys, original world/block subsystem, placement flags and timers unchanged. Exact source and canonical body gates compose with projectile and persistence gates. CI pending.

### Griffon grab execution

GriffonGrabAttack owns grab victim, accumulated escape damage, carry origin and collision-checked teleport/release. Dive origin remains on the boss; original grab origin is assigned at successful contact and used only during this attack. Native damage, targeting, flight and transition callbacks retained; reset and death release are explicit. CI pending.

### Native area combat boundary

BadlandsAreaCombat owns the six boss area/hit execution policies. Shared flat-vector operation is canonical inside this component, but validity, strict inequalities, lazy aim/phase/LOS reads, dedup and cap mutation order, control permission and secondary effects remain distinct. All six entity facades delegate. No stat, damage, resource or native attack dispatch changes. Exact historical reconstruction composes the prior hazard gates. CI pending.

### Natural flock behavior completion

GriffonFlockEncounter now owns natural membership search, retaliation and live anger propagation as well as both spawn transactions. Native owner loss/release, private persistence state and synchronized motion remain entity-owned deliberately. The existing typed flight adapter is allocated once per entity rather than once per tick. No scan radius, expiration, retaliation or release rules changed. Exact historical gate added. CI pending.
