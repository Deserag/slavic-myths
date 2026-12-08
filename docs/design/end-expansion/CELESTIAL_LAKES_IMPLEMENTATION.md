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
