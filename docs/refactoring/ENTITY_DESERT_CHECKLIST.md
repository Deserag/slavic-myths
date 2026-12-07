# Desert entity family — responsibility layout and verification ledger

Code HEAD: f39d8de9e2db2cc1d7cfead1bc432da1ddc08389.
Scope: six boss families, seven concrete entity classes, eight registered types
(ground and flying ant minion variants). Existing 180-class migration retained.
No game launch. No changes to equipment, ModItems, ModGear, runes, HUD or resources.
Do not merge branches automatically.

## Completed structural slices

- [x] Existing family facades under entity/boss/desert (AntEntity base + seven concrete).
- [x] Six canonical rules classes; common strict phase policy reused where equivalent.
- [x] Seven native attribute builders in rules/DesertEntityAttributes, eight type variants.
- [x] Five server/client shared geometry implementations in geometry/; old copies removed.
- [x] Five sound implementations in sound/; original registered holders and init triggers.
- [x] Effect/combat ownership: SolarBurnEffect, LamyaDroughtEffect and SandKingDamage.
- [x] Encounter components: AntColonyEncounter and SandKingQuicksand, unchanged save filename.
- [x] Persistence: seven native entity save/read schemas in persistence/DesertPersistence.
- [x] AI: seven attack selectors in ai/, plus shared DesertTargeting acquisition.
- [x] Entity-only registry: entity/registry/DesertEntityRegistry owns eight exact factories
  and six attribute callbacks; original lazy bootstrap and item/creative calls retained.
- [x] Client adapters updated for all five relocated geometry implementations.
- [x] Native sync owner, slot, serializer and default inventory; 21 exact declarations.
- [x] Preserve historical migrations and all 47 registration baselines.
- [x] Verify previous full code snapshot c071f5f in CI 47630463541 (static gates,
  clean Java 21 build, 280000 decision/callback assertions, 24 actual NBT assertions,
  compiled layout 3668 classes/571 classified/0 unresolved superclasses,
  compileDesertCheckJava PASS).
- [x] Verify final targeting slice f39d8de in CI 47630787788: both jobs SUCCESS, all static gates, Java 21 clean build and desert test-source compilation PASS.
- [ ] Runtime acceptance: old worlds, client/dedicated server, GameTests, combat,
  spawn, event subscriber ordering and network behavior NOT_RUN by owner instruction.
- [ ] Further separation of stateful native attack execution where a cohesive controller
  can replace it without exposing internals; not a claim that every entity method has moved.

## Explicit ownership boundaries

- rules/, ai/, geometry/, sound/, effect/, combat/, encounter/, persistence/ are real
  components, not empty organizational folders. Keep family-local behavior inside
  the family. Shared bossbar and threat ledger stay in existing shared packages.
- Six old rules classes and five old sound classes are compatibility facades only.
  No independent implementation or duplicate values. Some external/test/render
  consumers still use the old APIs. Retain them until Codex integration confirms
  no caller needs the old package; do not copy the rules into equipment files.
- Six mixed legacy Content classes retain item registration, public holder aliases
  and original bootstrap callbacks. The registrar has no ModItems dependency.
  Do not initialize all registry groups eagerly or move egg registration.
- Worldgen-linked IndrikLairRecords, LostOasisRecords, SunTempleRecords and
  FourWindsRecords stay with their structures: they own reservation, overlap,
  geometry/plan versions, loaded chunks and encounter persistence together.
  Entity code consumes these existing site contracts; moving the whole classes
  would reverse worldgen ownership. Further split only with explicit site-state
  and spawn-order parity, not a blanket package move.
- Native entity overrides, multipart hitboxes, attack execution using native state,
  movement, target events, action resets and SynchedEntityData.defineId remain
  with native entity owners. Moving these just to create a network folder would
  change owner allocation or require exposing private state. No custom payload
  handler exists in the eight facade files. Source common/client check passes;
  it is not dedicated-server runtime proof.
- Shared DesertTargeting deliberately preserves two acquisition policies; Sand
  King retreating and ant minion owner/colony behavior remain distinct.
- New tests cover static source parity and offline data/decision behavior, not
  performance, gameplay event reentrancy, world effects or multiplayer.

## Repeatable next-family sequence

1. Inspect actual family source and reverse consumer inventory; distinguish entity,
   worldgen, equipment and client owners before moving.
2. Centralize canonical rules/attributes and pure geometry; preserve references and resources.
3. Extract cohesive targeting, AI decisions, encounter and persistence components;
   retain native execution at the boundary until a safe stateful component is justified.
4. Isolate entity registrations with lazy group order, unchanged IDs, factories,
   attribute builders, spawn placements and public aliases.
5. Update client references and explicit native sync contract.
6. Run original migration gates, source equivalence, actual offline fixtures,
   sequential Java 21 clean build and test-source compilation. Do not start a
   game or GameTest server without permission.

Next family: Badlands (Aspid, Basilisk, Clay Golem, Gold Lizard, Griffon and
kingdom encounters), after final desert CI evidence. The inventory includes
GriffonVulture outside entity/, and known Griffon/Aspid/Basilisk cycles.
