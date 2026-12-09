# Seamless End generation — post-merge correction

Base: main 7d4d698ba. User reported too few custom islands, first encounters around 4000 blocks, and native terrain cut by rectangular region boundaries. Work in fix/end-seamless-islands; do not touch launch files or merge automatically.

- Keep central radius 768 untouched. Native terrain generation runs first everywhere; ordinary cells are planning indices only.
- Introduce 16 deterministic independent entry islands on radius 1120, two of each custom biome, using existing main-island profiles without satellites, with a radius cap of 200 for entry Forgotten Lands. No overlap of 216-block planning disks; chunk-center ownership has margin around the actual island. Outer normal archipelagos are admitted only when their full region is clear of the entry ring. Normal custom cell frequency becomes 80%, with 20% native-only cells. These are cell probabilities, not percentages of the terrain.
- Only apply custom solids and deliberately shaped interior cavities/lakes inside the actual column envelope. Outside it native blocks are kept exactly. Falling water adds only to native air, never clears native solids. Where shapes overlap, native blocks in a planned cave or lake can be replaced; native rock outside that exact volume remains. This is a union/volume overlay, not a guarantee of disjoint native/custom islands.
- Native biome lookup continues outside actual custom footprints and root bridges. Chunk-local nature features use the same chunk ownership and skip protected structures. Remove origin-biome placement filter for the eight guarded features to avoid dropping edge chunks; vanilla still selects features through neighboring biome decoration.
- All height and base-column queries share the overlay rule. Native gateway teleport code is unchanged. The nominal 1024-radius gateway accessibility test is geometric; actual exit landing position may vary.
- Existing generated chunks are not rewritten. Test with a new End or new chunks; do not delete an existing dimension without backup. Actual in-game borders, heightmaps, terrain/structure overlap, waterfall fluid flow, and portal exit locations still require runtime acceptance.

EndSeamlessCheck covers all eight types on the entry ring, seed stability, every nominal gateway bearing, native-preserving merge actions, chunk ownership, central protection, and outer custom frequency. The branch CI also runs prior geometry contracts and full NeoForge compilation. Results must be recorded only after CI confirms them.

## First CI evidence

Run [48012151967](https://github.com/Deserag/slavic-myths/actions/runs/48012151967) at b069203: all ten Java contracts passed. EndSeamlessCheck: checks=22,800,770, entryIslands=112, sampledColumns=401,000, keepNativeSamples=17,127,636, customSamples=3,141,740, worst nominal gateway distance=145.8 blocks, outer custom cell fraction=0.803. Native build was in progress.

The merged main was missing the prior branch audit scripts, spillway protection, expanded lake and shape regressions, and biome/mining tag corrections. Reapply only these End-specific changes, retaining unrelated current main tag entries. Rerun asset/geometry gates and native build. No main merge.
