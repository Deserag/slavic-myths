# Mor boss family — inventory and continuation

Read-only inventory at 726d4961f06ac65cd9fd33ebd3ee1bd43e6ec17c. Preserve existing normal-spirit MorController path, LandSpiritEntity sync and native callbacks, reward/equipment and worldgen boundaries. No game launch.

- [x] Inventory all 13 Java files under entity/boss/mor (three existing subfamilies); identify higher form cross-owner interfaces and test tooling.
- [x] Higher forms (Likho / Ovinnik): canonical pure rules and persistence, distinct priority selector, target admission and refresh, attack/zone/presence execution, native sync and compatibility.
- [x] Morovoy Raven and Morovoy Fire Zmey: registry/attributes, attack clocks and geometry, projectiles/fields, owner/target/cancellation, native NBT and network order.
- [x] NineMorSerpent: canonical phase and attacks, native execution, multipart/model contracts, persistence and reward boundary.
- [x] Confirm remaining Mor registry/zone ownership; never move item/projectile registrations belonging to equipment or ordinary transformation as a side effect.
- [x] Java 21 full build, scoped historical Likho fixtures and exact original source contracts; full stale ordinary Mor fixture excluded; runtime NOT_RUN.

| Existing owner | Confirmed responsibility |
| --- | --- |
| higher/HigherMor | Local arena scheduler, phase2 transition, three release delays and ember burst, ordered target refresh, close sweep/cloud/beam choices, bounded ground/cloud spawn and native clock/heading. Mob is existing LandSpiritEntity, not a separately registered entity. |
| higher/HigherRules | Pure arena limits, HP threshold, timing and zone predicates; compatibility consumer in MorZone. |
| higher/HigherSnapshot | Exact slavicmyths:higher_* NBT fields, clamps, valid skill IDs and finite heading; load order in HigherMor must remain. |
| higher/MorPresence and MorPresenceRules | Local exposure, shared accepted-hit weak ledger with Likho zones; passive timing and distance rules. Retain weak-key semantics and do not merge Ovinnik damage. |
| MorController / LandSpiritEntity | Native form transformation, state/remaining/skill clocks, target guard and attributes. Higher form controller is composed; do not rewrite ordinary forms or shared entity sync. |
| MorZone / MorContent | Zone overlay lifetime/damage/owner and particle/registry facade. MorContent also owns MorFlaskProjectile and MorBolt; mixed registration boundaries, keep exact order. |
| morovoy | MorovoyFireZmey, MorovoyRaven, MorovoyZmeyBolt, MorovoyZmeyField, RavenBlightBolt, RavenMiasma, ZmeyBreathAttackGoal (inventory only; detailed source review pending). |
| ninemor/NineMorSerpent | Distinct boss, detailed source review pending. |

Existing test tooling: tools/mor-offline.gradle (morOfflineChecks), tools/likho93-offline.gradle (verifyLikho93Offline), tools/likho193-offline and tools/ninemor-visual.init.gradle; inspect current tests before enabling, no automatic game launches. Next after guardian integrated gate: higher-form rule/selector and source baseline contracts, then native execution and persistence review. Do not mark any family complete from this inventory alone.

## First implementation slice

Guardian final integrated gate SUCCESS (47651548997). Higher combat and passive presence rules now have canonical responsibility owners under higher/rules; original HigherRules and MorPresenceRules FQNs are compatibility facades. HigherAttackSelection under higher/ai preserves the original lazy group sweep, cloud, single sweep and ranged query sequence including kind lookup only for a selected ranged attack. Cooldown writes, target queries, RNG, native release and state sync remain in HigherMor; no change to ordinary Mor forms. Added exact inverse/source contract and Java 21 differential fixture. CI 47652158111 both jobs SUCCESS; 27402 assertions. Next: higher targeting and attack/zone execution, persistence boundary, presence ledger; then Morovoy and Nine Mor.

## Higher targeting, native release and shared hit cooldown

Extracted target admission/refresh without changing native setTarget guards; extracted ground/cloud spawn and native beam/ember/sweep execution, retaining live heading reads across native damage callbacks. Canonical release windows, recovery duration and valid persisted skill IDs. Shared weak-key accepted-hit ledger extracted with original minimum cooldown, rejected-hit and reentrant behavior. No MorZone or ordinary form edits. Added 100000-case differential cooldown fixture plus release boundary checks. CI pending; next actual HigherSnapshot NBT and historical scoped fixtures, then Morovoy registry and attributes.

HigherSnapshot retains the public record and sanitization; actual NBT key/type encoding is owned by higher/persistence/HigherSaveData. Canonical higher attack IDs now consumed by selection, release, recovery, persisted skill validation and native start paths. Added real CompoundTag fixture covering missing fields, invalid vectors, clamp boundaries, preserved foreign keys, roundtrip. Scheduled historical Likho93/193 policy fixtures. Full old MorChecks suite is not enabled: its ordinary-form natural spawn and eligibility expectations predate the current 2-day/12% and kinds 1..6 baseline, and it depends on an old release jar. No unrelated ordinary-form/test balance changes. CI pending.

## Morovoy first implementation slice

Seven native entity factories extracted from MorovoyRavenContent and MorovoyFireZmeyContent at original supplier sites; no holder, item, egg, staff, block, worldgen or attribute-listener order changes. Three native attribute variants use a canonical builder; raven's 2000/28 HP and Zmey internal/effective 1024/2600 HP remain distinct. All original public pose/state/action IDs forward to rules; Zmey wake/phase/hit/lifetime legacy facade remains. Native ordered attack choice delegates to pure rules, preserving turn overflow and raven signed remainder, distinct attack cycles and original duration. Source restoration and Java 21 differential fixture wired. CI pending. Next native targeting, geometry, attack execution/flight and persistence for both, then Nine Mor.

Morovoy Fire Zmey: extracted target eligibility/nearest-player selection, server-safe mouth/tail geometry, native projectile/strike/grab execution and owned grab state, typed action-window dispatch. Native phase, tracked fields, movement and breath goal scheduling remain in their original owners; breath window and field lifespan now use canonical rules without changing distinct reload clamp. Attack timeline deliberately re-reads current action only in the original bite path; no breath duplicate execution. Added exhaustive callback trace regression. CI pending. Next flight/NBT and Raven native combat/persistence.

Higher Mor verification: run 47655918503 both jobs SUCCESS; 212785 release/accepted-hit ledger checks. Run 47656162559 static gate, Java 21 clean build, 31681 actual NBT assertions and Likho193 policy fixture passed; Likho93 assertions reached report output but task failed with NoSuchFileException because the historical report directory is absent on CI. Create only the report parent directory; do not change production code or assertion expectations. Full expanded CI repeated on the current branch. Morovoy registry/rules run 47656354914 static and pure rule gates SUCCESS; integrated build still pending at inspection.

Morovoy Raven: extracted original boss target refresh and guard, native strike state and melee/wing/projectile/summon/miasma execution, loaded-only four-wing flight envelope/steering/landing. Native pose reset, yaw fields, tracked bank and public staff/parent/reward contracts remain on the entity. Staff and boss minion AI still native (their owner/credit/expiry semantics are distinct); both call the same flight helper. CI pending. Next NBT and sync boundaries, distinct minion policy review and Zmey flight.

Morovoy persistence: separated Raven and Zmey native NBT schemas, common elemental/owner/remaining hazard encoding with distinct reload clamps, and Zmey orbit/dive motion. Native sync updates, Raven health migration before restore, pose clock alignment, Zmey grab cancellation and gravity reset retained. Raven bolt single Damage field retained in native projectile. Added actual CompoundTag fixture and explicit 13-slot native owner/order gate. CI pending. Remaining: distinct minion AI policy review, Raven attack-window rules, and Nine Mor.

Morovoy Raven final structural slice: separate staff and boss minion AI with live native owner/target/lifetime/cooldown callbacks; retain public attach/alliance and reward ownership. Canonical release, recovery, warning and collision-short-circuit rules now drive the native pose scheduler. Shared wing warning/strike axes and fan/cone geometry extracted; added exhaustive offline timeline checks. CI pending. No equipment, staff item, worldgen or asset edits.

## Higher Mor verified checkpoint and Nine Mor start

Higher form integrated run 47656771272 both jobs SUCCESS after report-directory-only correction; repeat 47656880327 both SUCCESS. Verified 27402 priority/rules, 212785 release and accepted-hit ledger, 31681 actual NBT, historical Likho193 61495 and Likho93 assertions. Full old ordinary-form MorChecks not run because its independent baseline expectations and legacy jar are stale. Runtime NOT_RUN.

Nine Mor first slice: boss-only entity factory extracted from NineMorContent; keep mixed NineMorShot and weapon-only NineMorSkillEffect registration/execution and all rewards/ritual item untouched. Effective/internal health, native attributes, original mode IDs, packed head clock, active-head cap, warning/release/recovery, RNG choice and cooldown, victim score and tail cooldown now canonical. Exact-source contract and differential Java fixture added. Native 9+27+7 synchronization allocation order and rig/client APIs remain untouched; next native head targeting/scheduler, attack execution/flight and persistence. CI pending.

Nine Mor: separated per-instance head and tail schedulers with independent victim/mark/cooldown ownership; native entity retains tracked allocation/define order and writes via package-local callbacks. Retained head assignment iteration, cap, lazy LOS, random consumption, action release order, tail cooldown/swing and native load reset order. Attack execution still native pending next slice. CI pending.

Nine Mor: native attack execution (grab, area, beam, projectile, ambient and elemental application) and flight ownership extracted. Public elemental and rig facades retained; synced phase/age writes remain native. No shared weapon projectile or item changes. CI pending.

Morovoy final structural gate: CI 47657400340 both jobs SUCCESS, including full Java 21 build, Raven attack-window rules and actual CompoundTag fixture. Nine Mor: original NBT schema extracted into NineMorSaveData; saved head states retained on write but intentionally not restored, original load resets/legacy clamps preserved. Added actual CompoundTag regression and 43-slot native sync guard. Nine Mor final integrated gate pending; review remaining mixed MorContent/zone registry ownership after CI. Runtime NOT_RUN.

Nine Mor integrated gate 47658129544: both jobs SUCCESS, including full Java 21 build and native NBT. Final boundary slice extracts three distinct target/observer admission policies and only the higher-zone factory, at the original MorContent supplier; Flask/Bolt/particles unchanged. MorZone retains native sync, two distinct exposure policies, callbacks and client particles; canonical rules and exact three-field NBT adapter. Added CompoundTag fixture. Final boundary CI pending; do not mark whole family complete until it passes.

Final structural gate 47772612247 @ b3a47c8: both jobs SUCCESS. Full Java 21 build and actual Nine Mor/zone NBT, historical scoped Likho, exact source and sync checks passed. Mor architecture complete within the agreed boss boundary; ordinary transformations and shared reward/weapon implementations remain outside this task. Game/runtime NOT_RUN.
