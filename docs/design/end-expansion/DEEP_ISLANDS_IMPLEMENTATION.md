# Deep Islands — END-04 / biome 8

Low archipelagos with 4–6 islands, main nominal diameter 260–340, satellites 80–130; base surfaces Y40–61 before relief. Each island has a large interior cavern with an intact floor and roof and a 7x7 entrance shaft in the planned geometry. Terrain below Y5 is limited to tapered rock spires, clipped at Y1. Shaft access by flight or player-built descent; no automatic stairs. All shapes deterministic and limited to the region and native noise heights.

Ten blocks: deep stone, void slate, moss, luminous mineral, directional crystal, twilight bloom, hanging tendril, slab, stairs and wall. Native resources, seven original 16x16 textures, models, loot, recipes, RU/EN and creative catalog. Reuse shared substrate, directional crystal, hanging plant and chunk-local placement contracts. Decor skips shaft columns and respects structure guard; no new entities, custom structures or old chunk migration. Eighth biome registered and activated in source. Dimensions and colors are implementation choices. Standalone check added; results, native compile, lighting, game and visual acceptance remain NOT_RUN at publication unless separately recorded. No main merge.

## Standalone geometry verification (2026-12-08)

Local Java 21.0.12.1 compilation and execution against exact DeepIslandProfile and DeepIslandCheck files (blob SHA verified: 5950997230c1e98b5ecab00e017d67fb3a8be0c8 and 745417b14077543e31bad1ba81748a912558fcdb) and local semantically equivalent copies of the shared pure dependencies:
```
PASS checks=3508018 regions=56 islands=267 caveColumns=371448 shaftColumns=3124 spireColumns=293676
```
Checks cover seed stability, separate island footprints, vertical bounds, solid floors and roofs, entrance opening and continuous center-to-entrance passage. Sampled columns are synthetic geometry, not generated chunks. Git compare for 17bbf1e confirms 78 files, 10 blockstates and 7 PNG textures. Full NeoForge compile and game verification remain NOT_RUN because GitHub DNS fails in the container; actual lighting, resource rendering and accessibility remain open. No main merge.
