# END-02/03 — Silent Islands pilot
Owner approved the visual concept on 2026-12-07. Scope: terrain, blocks, vegetation only.

## Initial code slice (historical snapshot before native integration)
- EndRegionLayout: deterministic 1024 x 1024 horizontal cells, 64-block native edge strips, protected central square +/-2048; every cell intersecting that square is native. A seed-stable pilot selector chooses roughly 20% of other cells. No Y dependence.
- SilentIslandProfile: immutable plan with 3–9 islands, main nominal diameter 180–350, satellites nominal diameter 20–50 or 60–120. Ring placement (285–340 radius) separates footprints; nominal Y surfaces 35–136 with small relief. Hard footprint boundaries, shared DeterministicNoise, tapered undersides. Parameters provisional; not a balance commitment. Edge strips remain native, not guaranteed empty until integration.
- Plan once per relevant region in future adapter, not per block. No world access, chunk mutation, registries or network.
- Native biome and terrain integration is NOT IMPLEMENTED. No changes to existing world generation, central dragon, or existing saves in this slice.
- Next: verify NeoForge 1.21.1 native TheEndBiomeSource and NoiseBasedChunkGenerator contracts, including seed, quart-coordinate lookup, possible biomes, serialization, surface/height queries, structure placement, and old/new chunk borders. Use one authoritative region decision shared by biome and terrain. Do not generate overlays in feature stage; do not overwrite existing chunks. Explicitly protect vanilla structures. Ensure native regions retain native biome and terrain behavior. Avoid changing global height in pilot.
- Then implement native biome JSON, registry and seven natural block families (stone incl. building forms, scree, moss, grass, flower, rubble, stone growths) with original 16x16 textures, models, loot, tags and localization. No new mobs/structures.
- Validation when permitted: deterministic multi-seed/negative coordinates, footprint separation, central exclusion, region Y invariance, chunk order, native region parity, old-world borders, height limits, no accidental structure collisions, dedicated server and client visuals. No build/test/game run in this slice (owner's deferred checks). No PASS claims.

## Initial slice status (historical)
END-01A approved; END-02 pure layout/profile started; END-03 not started. No main merge. 

## Native integration slice
- Source hooks: actual vanilla End stem only, world seed from server options, possible-biomes set extended even after memoization; generator feature order refreshed. All other sources unchanged.
- Noise fill replaces native terrain only in the selected chunk-aligned interior; native queries getBaseColumn/getBaseHeight use identical profile. Uses END_STONE placeholder until block phase. No retro-generation hook, no change to End height, dragon, central island or native structure definitions.
- 128-block native edges (256 between adjacent custom interiors), satellite ring 260–310, high surface 100–118: pilot values changed to respect native 0–127 noise interval and leave more native buffer. Seven stable reserved slots are native until implementation; existing explored chunks will remain native when those slots activate. Exact structure/old-world borders not yet validated in game.
- Added standalone EndLayoutCheck. Native compile, mixin startup, /locate biome, live city/feature compatibility and chunk parity still NOT_RUN. The standalone check does not prove actual game generation.

## Verification at f5e272d (2026-12-07)
PASS — owner requested adjacency check. Standalone Java 21.0.12.1 compilation/run of DeterministicNoise, EndRegionLayout, SilentIslandProfile and EndLayoutCheck (local copies; all four Git blob hashes verified against commit f5e272d). Command: javac -encoding UTF-8 -d <classes> <four sources>; java -cp <classes> org.slavicmyths.world.dimensions.end.EndLayoutCheck.
```
PASS checks=756265 regions=2313 islands=13882 native_neighbors=7375 reserved_future_neighbors=3809
```
7 seeds, 41x41 cells per seed (11,767 candidate cells), negative coordinates, protected center, deterministic plans, native edges, disjoint nominal footprints, sampled column height bounds, all 8 reserved kinds reachable, adjacency counts are directed cell-pair occurrences. No assertion failed. Native neighbor means a cell delegated to the vanilla generator; it does not prove that the neighboring native cell contains solid land or each specific vanilla biome. Future neighbors are reserved slots, not live biomes.
NOT_RUN — full NeoForge compilation and in-game mixin startup, live /locate biome, chunk border comparison, existing worlds and End city generation. No push workflow runs were returned for f5e272d at check time; container has Java 21 but cannot resolve GitHub or access a local Gradle/NeoForge checkout. No claim of live compatibility; existing structures/dragon definitions unchanged, but new city placement/extension across boundaries remains a game acceptance item. Native generated chunks are not retroactively written by the adapter. Existing worlds may have abrupt old/new chunk boundaries; make backup, validate on a new disposable world first.
Next: native game validation when permitted and natural block palette/vegetation. No changes to main, no merge.
