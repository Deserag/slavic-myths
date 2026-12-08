# Entity-side final architecture review

Baseline f2fc6c7e6b6a33461f80626a3678ee068bf47daf, main. Owner scope: entities, world, settlements, ships, their presentation and persistence/network. Global joint acceptance and Codex domains remain separate. No manual build/test/game invocation.

## Blocking automatic CI finding

Existing push workflow Production Java 21, run 47990604788 at 693e85b, job 147221674869: compileJava FAIL, exactly one compiler error in ShipPackedMetadata.java:22 (Provider cannot be converted to RegistryAccess). This originated in the extracted packed-metadata helper. Correct its supplier type to the native RegistryAccess returned by Entity.registryAccess(); preserve lazy evaluation and every validation condition. No cast, new registry lookup, schema or behavior change. Existing CI only, post-fix result pending. Earlier structural closure does not constitute a passed build.

## Review queue
- [x] Inspect existing automatic CI and fix observed compile error.
- [x] Inspect selected extracted owner boundaries, remove stale imports and invert the four native biome role dependencies.
- [ ] Full current Java dependency graph and joint SCC review (not completed).
- [x] Record explicit integration/acceptance gaps and current checkpoints.

## Source hygiene and dependency review

Removed 19 explicit unused imports from six edited transport/network/presentation owners; each simple name absent outside imports, non-import source exactly identical. Removes a stale concrete Idolishche reference from BogatyrNetwork (actual action handler retains it) and two stale hull implementation imports from FirstShipRenderer (visual palette owner retains them). No claim that these remove whole-module SCCs. ShipDismountPolicy's original native accessors, collision and fallback were compared with the pre-transport source; the existing shared vessel smelting step preserves ordinary raft fuel/heat/recipe/output semantics. Common-safe ShipClientPose has no Minecraft client import; renderer-only ShipVisualPalette stays under ships.client; FirstShipNetwork uses only common/server classes. MaslenitsaMusicTarget is called by the existing Dist.CLIENT soundtrack owner. Remaining shared CombatTargeting still depends on concrete entity intent and RPG/rune control contracts; this is a known cross-owner coupling, not proof of an acyclic graph. A global rewrite of shared APIs is not authorized by the owner split and needs a coordinated pass.

## Native biome role dependency inversion

Read-only lexical review of 15 selected common/server sources found zero explicit Minecraft-client or feature-client references. It found CombatTargeting's direct references to content, dungeon, entity, hunt, industry, kalin, losthalls, military, navya and rpg. Four existing biome branches (NavyaMob, CinderMob, IslandsMob, HallsMob) now implement NativeBiomeCombatIntent and return their exact original role expression from the native owner. The dispatcher queries the narrow contract at the exact original precedence point after PROXY and before Chud/villager and generic role fallbacks. All four final concrete owners already depended on combat; no new module dependency direction introduced. The exact branch expression was compared after receiver and enum qualification normalization. CombatTargeting no longer directly references NavyaContent, HallsMob or the three Nether implementation classes; direct combat->navya and combat->losthalls edges in that file removed. Remaining concrete ownership, settlement and RPG/rune gates are not falsely described as cycle-free. No NBT, sync, event, registration, AI or resource changes, no manual build/tests.

## Current repository inventory and automatic CI evidence

Code checkpoint 3799ed4de012d1610d247c431379cee2d40af7d9. Complete non-truncated Git tree enumeration (paths and blob SHA only) under src/main/java/org/slavicmyths: 2596 Java sources in 104 top-level groups including root. Entity 522, client 410, ships 83, combat 43, village 30, world 24, worldgen 23, registry 13, flight 7, network 3. Relative to the final-stage starting checkpoint f2fc6c7, exactly one Java source added, 12 modified, none deleted. The complete src/main/resources tree SHA is unchanged: b954972284a0638e88e03f0767d0f42d5020d0e5. No item or asset changes. Tree counts are not a computed Java dependency graph. Connector-level targeted source reads do not constitute a full checkout; current global SCC counts remain NOT_RUN. The existing architecture_inventory.py can produce the heuristic graph from a full checkout; retain its known limitations (reflection, mixins, generated code and client class loading).

Automatic push CI evidence (no manual runs):
- [47990604788](https://github.com/Deserag/slavic-myths/actions/runs/47990604788), 693e85b: compileJava FAIL, sole compiler error was ShipPackedMetadata supplier type. Fixed in 55a3e97.
- [47991081441](https://github.com/Deserag/slavic-myths/actions/runs/47991081441), 55a3e97: clean production Java 21 build PASS, resource/JAR step FAIL. [47991081440](https://github.com/Deserag/slavic-myths/actions/runs/47991081440) first ship static/Creative audit PASS.
- [47991516334](https://github.com/Deserag/slavic-myths/actions/runs/47991516334), 882a8be: clean production build PASS (BUILD SUCCESSFUL in 2m 19s), resource/JAR FAIL. [47991516381](https://github.com/Deserag/slavic-myths/actions/runs/47991516381) first ship static/Creative audit PASS. Book regression skipped due to earlier resource failure.
- [47991782101](https://github.com/Deserag/slavic-myths/actions/runs/47991782101), 3799ed4: clean production Java 21 build PASS (2m 20s), resource/JAR FAIL on the identical winter_steel_ingot reference; book regression skipped.

Resource blocker in tools/verify_current_resources.py:93/98/106, missing slavicmyths:item/winter_steel_ingot. Actual referencing model is assets/slavicmyths/models/item/winter_armor_ingot.json, layer0. Blob d27e8f20d8ae52b9e967db6882b23b2e0fdb64c2 identical at bc738434 and current checkpoint; textures/item/winter_steel_ingot.png absent at both. winter_steel_ingot.json is a separate native 3D model using vanilla textures. Do not change the accepted 3D model or invent a PNG to satisfy the gate; item/armor asset owner Codex must resolve the actual reference using approved resources. This is a pre-existing shared integration blocker, not a new entity-side asset regression.

## Remaining final-stage obligations

- Full joint dependency graph on one exact common HEAD; review strongly connected components and common/client candidate imports against real Dist/mixin/registry wiring. No claim that all cycles are removed. Prior 2026-12-05 SCC figures are historical only.
- Joint owner coordination for remaining shared CombatTargeting links (settlement/chud, dungeon, Kalin, class/rune control). Preserve public signatures and precedence; no unapproved RPG or item rewrite.
- Codex resource blocker above; preserve CI and rerun only through normal authorized workflow.
- Exact-head production build/resource integrity and existing historical source/offline gates, save round-trips, dedicated-server and multiplayer checks, visual/audio and performance acceptance remain pending or blocked. No manual Gradle/test/game invocation by this work.

## Native encounter intent and spirit fallback

Five final native owners (CopperMistress, CopperTrialGolem, IceQueen, QueenMinion, NetherRetainer) implement NativeEncounterCombatIntent. The five original expressions are now evaluated through the narrow contract at exactly the old priority position, after BadlandsPlayerOwner override, before PROXY. Each expression compared after receiver normalization, and dispatcher plus native declarations reconstructed exactly by reversing the additions. Distinct from the post-PROXY biome role, deliberately not one blanket override. LandSpiritEntity owns the ordinary-spirit fallback capability, default true; WorldBoss overrides only for Tugarin, preserving nature check before species exception. Removes the direct hunt.BossKind reference and five concrete encounter references from CombatTargeting, without relocating sync, NBT, registry or native damage rules. The two contracts preserve precedence and do not claim a fully acyclic module graph. No manual builds or tests.
