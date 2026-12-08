# Celestial Lakes — END-04 / biome 6

## Geometry pilot (2026-12-08)

Implemented a pure CelestialLakesProfile using the existing EndTerrainProfile, EndRegionLayout and DeterministicNoise contracts. The sixth region remains reserved, not active in native generation. The five earlier biome profiles, central protection, native heights and main branch are unchanged.

Pilot dimensions (not final visual approval):
- 4–6 islands, including one main island nominal diameter 252–340 blocks and three to five satellites nominal diameter 72–120 blocks. Noise reduces the actual footprint.
- Main lake levels Y94–109, satellite lake levels Y76–109. Basin depths 9–14 and 5–9 blocks respectively.
- Rounded irregular shorelines, continuous raised rim, solid base at least four blocks thick and isolated island silhouettes. One independent basin per island. All candidate columns are restricted to the region and native Y0–127.
- Lake columns carry a proposed fill level independent of the fluid implementation. No water, fluid block, waterfall, material, vegetation, biome JSON, feature registration or worldgen activation yet. Liquid composition was not settled in the approved world concept. No changes to creatures, structures or existing saves.

## Checks

Local Java 21.0.12.1 compilation and execution of CelestialLakesCheck against local semantic copies of EndTerrainProfile, EndRegionLayout and DeterministicNoise from the branch:
```
PASS checks=3151303 regions=18 lakeColumns=401812
```
The exact new profile and test blob hashes were verified after publication (e4f35dcdd78462b8f3a2ef6698afdff3b7aa1941 and 8aa135688061421c8e7b7572279b473b89936052). Six seed values, deterministic plans, bounds, solid floors and four-neighbor shoreline containment at the proposed liquid surface were checked. Counts are synthetic column/rule checks, not generated chunks. Full NeoForge compilation and in-game acceptance NOT_RUN; GitHub DNS prevented a local full checkout.

Next slice: settle liquid and block palette, implement native fluid-safe placement and consistent heightmaps/column queries, cascades with bounded behavior, assets and decorations; then activate the sixth biome and test adjacency and worldgen. Do not mark the biome complete before these steps.

## Follow-up — owner approved waterfalls into the void

Owner approved lake landscape and explicitly permits water to spill beyond the island. Implemented vanilla water (design default, no new fluid registry), one seed-stable outlet on the main island and on a deterministic subset of satellites; other lakes remain enclosed. Each outlet has a three-block source-water channel, raised banks through the rim, and an initial one-column falling stream from the first void position to Y0. Native flowing water may expand naturally after generation; no forced neighbor loading or recurring custom fluid task. The exact final width, flow persistence and visuals need gameplay acceptance.

The shared noise fill now resolves solid, water and air states consistently in fill/baseColumn and uses the requested heightmap predicate for baseHeight. Water-only cascade columns contain no solids; only the outlet lip and top of the cascade are marked for native postprocessing. Lake profile is routed through the shared context, but its region slot remains reserved until materials, biome resources and decorations are ready. Temporary lake bed uses existing silver scree and land uses silent stone. No custom fluid tint, aquatic plants, new blocks or creatures in this slice. No main merge or old-chunk migration.

Java 21.0.12.1 standalone geometry check executed successfully against the locally verified profile and check blobs (17729b9bc1c6b4fc706702dfb6d72ea9d06ca2ec and aeb6cd714943a6a9d2d04448c4f60486d714dc50):
```
PASS checks=3183897 regions=18 lakeColumns=407899 waterfalls=56 closed=39 lips=168
```
These are synthetic geometry checks, not in-game generated chunks. Checked contiguous source channel, planned outlets only, enclosed lakes, cascade bounds, no solids within falls, regional ownership and deterministic geometry. Native APIs Heightmap.Types.isOpaque, ChunkAccess.markPosForPostprocessing and LiquidBlock.LEVEL checked against 1.21.1 mappings. Full NeoForge compile, fluid ticks, chunk boundary flow and gameplay verification NOT_RUN. Next: natural materials, native biome data, flora, then activate the sixth region and validate in game.

## Natural block and activation slice
Nine registered blocks: limestone, silt, moss, silver reed, azure flower, luminous watergrass, slab, stairs and wall. Six original 16x16 textures; native model, item, loot, crafting, language and catalog resources. Watergrass subclasses native seagrass and disables vanilla tall-seagrass conversion; decoration replaces only source water in deeper pools. Land flora uses the shared substrate contract. Waterfall geometry remains unchanged. Sixth region activated in existing catalog and profile routing. Updated pure-check source expectations; native build, test execution and gameplay acceptance NOT_RUN for this slice. No mobs, structures or main merge. Material names, density and palette are provisional implementation choices.
