# Entity-side final architecture review

Baseline f2fc6c7e6b6a33461f80626a3678ee068bf47daf, main. Owner scope: entities, world, settlements, ships, their presentation and persistence/network. Global joint acceptance and Codex domains remain separate. No manual build/test/game invocation.

## Blocking automatic CI finding

Existing push workflow Production Java 21, run 47990604788 at 693e85b, job 147221674869: compileJava FAIL, exactly one compiler error in ShipPackedMetadata.java:22 (Provider cannot be converted to RegistryAccess). This originated in the extracted packed-metadata helper. Correct its supplier type to the native RegistryAccess returned by Entity.registryAccess(); preserve lazy evaluation and every validation condition. No cast, new registry lookup, schema or behavior change. Existing CI only, post-fix result pending. Earlier structural closure does not constitute a passed build.

## Review queue
- [x] Inspect existing automatic CI and fix observed compile error.
- [ ] Inspect extracted owner boundaries and remaining dependency hotspots.
- [ ] Record explicit integration/acceptance gaps and current checkpoints.

## Source hygiene and dependency review

Removed 19 explicit unused imports from six edited transport/network/presentation owners; each simple name absent outside imports, non-import source exactly identical. Removes a stale concrete Idolishche reference from BogatyrNetwork (actual action handler retains it) and two stale hull implementation imports from FirstShipRenderer (visual palette owner retains them). No claim that these remove whole-module SCCs. ShipDismountPolicy's original native accessors, collision and fallback were compared with the pre-transport source; the existing shared vessel smelting step preserves ordinary raft fuel/heat/recipe/output semantics. Common-safe ShipClientPose has no Minecraft client import; renderer-only ShipVisualPalette stays under ships.client; FirstShipNetwork uses only common/server classes. MaslenitsaMusicTarget is called by the existing Dist.CLIENT soundtrack owner. Remaining shared CombatTargeting still depends on concrete entity intent and RPG/rune control contracts; this is a known cross-owner coupling, not proof of an acyclic graph. A global rewrite of shared APIs is not authorized by the owner split and needs a coordinated pass.

## Native biome role dependency inversion

Read-only lexical review of 15 selected common/server sources found zero explicit Minecraft-client or feature-client references. It found CombatTargeting's direct references to content, dungeon, entity, hunt, industry, kalin, losthalls, military, navya and rpg. Four existing biome branches (NavyaMob, CinderMob, IslandsMob, HallsMob) now implement NativeBiomeCombatIntent and return their exact original role expression from the native owner. The dispatcher queries the narrow contract at the exact original precedence point after PROXY and before Chud/villager and generic role fallbacks. All four final concrete owners already depended on combat; no new module dependency direction introduced. The exact branch expression was compared after receiver and enum qualification normalization. CombatTargeting no longer directly references NavyaContent, HallsMob or the three Nether implementation classes; direct combat->navya and combat->losthalls edges in that file removed. Remaining concrete ownership, settlement and RPG/rune gates are not falsely described as cycle-free. No NBT, sync, event, registration, AI or resource changes, no manual build/tests.
