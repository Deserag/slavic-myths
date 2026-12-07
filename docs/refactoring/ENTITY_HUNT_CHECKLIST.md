# Hunting entities — main

Baseline a8ed9c853d8b37a6a9871672f37e8256b574a908. Native HuntMob (Ovinnik and old Volkolak), ElementHuntMob (Fire Serpent and Podvey), WorldBoss (Likho and Tugarin), CursedVolkolak; TugarinCombat already owns its dedicated scheduler. Preserve distinct old and cursed Volkolak identities and Mor/spirit integration.

- [x] Inventory existing rules and native owners.
- [x] Extract native trails, marks, vortex, deflection and projections (HuntHazards, ElementHuntHazards). Shared elemental hit journal and CopiesUntil NBT retained.
- [x] Principal native combat and capture boundaries.
- [x] Registry/attributes and source-level ownership review.
- [ ] Deferred build, exact-source contracts and gameplay verification.

Main only, no manual build or tests, no intentional balance changes.

WorldBossCapture owns held identity, clock and release. CursedVolkolakCapture owns native riding capture and release, holding clock and rider tags; native stance, hit mask, riding callbacks and synced HELD retain ownership. Elemental hazard particle dispatch uses native bridge for inherited protected API. No build/test execution.

CursedVolkolakCombat owns native active attacks, exact frame windows, hit mask, pounce path, flank and aim; native phase, move start/finish, escape and riding callbacks stay authoritative. No new damage, timing or save keys. No build/test execution.

HuntAttackExecution owns native Ovinnik/old Volkolak move priority, strike admission and impacts; original scheduler remains responsible for windup, movement and timers. WorldBossAttackExecution owns native Likho/legacy boss impacts, gaze and strike diagnostics, with native hold transition and journals retained. Existing dedicated TugarinCombat remains sole Tugarin scheduler. No build/test execution.

ElementHuntCombat owns native elemental action scheduler, cooldowns, movement, alignment, memory, water recovery and original ElementReady NBT. Original goal and sync declarations retained. Source review corrected HuntAttackExecution basic wait and restored private base cue dispatch (separate elemental cue behavior). No compile/test execution.

HuntEntityRegistry owns all ten deferred factory expressions for the seven primary types, projection and two projectile types; original holders/listener order stay native. IDs, dimensions, eye heights, tracking and update intervals are retained. No build/test execution.

HuntEntityAttributes centralizes the five original attribute builders (eight registered living variants) behind compatible native methods. No default numbers or attribute order changed; health migrations remain native. No build/test execution.

## Main structural closure

All seven primary hunting variants now have separate native combat execution or existing dedicated scheduler components; projection and projectile lifecycle stays native. Compared 15 original tracked allocation declarations/defaults across HuntMob, ElementHuntMob, WorldBoss and CursedVolkolak against baseline: unchanged. All ten factory expressions and five attribute builders (eight registered living variants) compared with baseline, with only explicit generic/class qualification normalized: unchanged. Original Mor integration, old/cursed Volkolak distinction, HuntRecords, VolkolakStory, health migrations, native goal admission and native cooldown/reset boundaries are retained. The native HuntMob/WorldBoss windup and pursuit loops remain at their original goal owners; TugarinCombat remains separate. Source-only principal structural scope complete; no compile or runtime equivalence claim. Deferred build, exact-source contracts and gameplay/performance acceptance remain open. Next review ordinary creatures and NPC/AI owners.
