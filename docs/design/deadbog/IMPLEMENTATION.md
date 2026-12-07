# Dead Bog — implementation slice 1

Branch feature/living-world. Base 7d29a746. The approved visual board is a target, not a finished texture atlas.

- 14 regional blocks: peat soil, peat, mire, moss/carpet, three geological materials, rotten log/planks, four overgrown decor blocks. Block/item JSON, drops, names, tool tags and creative catalog. Initial procedural 16x16 textures. Vined fence and lantern excluded.
- Preset advertises new biome holder at construction time, shared existing biome-source hook refines only vanilla SWAMP when the deterministic quart mask matches. Mask target ~9% coordinate area, not measured swamp coverage; actual seed-specific swamp overlap and size vary. Standard Overworld preset only (custom dimensions using that preset may also receive the region). No Nether change intended.
- Vanilla swamp biome resources from Minecraft 1.21.1 data, with own colors, frogs and initial local surface feature. Surface is bounded to one chunk and avoids structure-reference chunks, water replacement, ores and non-native materials. Existing bog iron feature tag extended. No new mobs.
- Pending: native surface-rule integration / water coverage and depressions, deeper geology, trees, vegetation, three vines, all building derivatives, crafting, peat fuel, ambient density, structures, mobs, balance. Mire is an initial shallow slowdown block, not final sinking/escape mechanics.
- No Java build or Minecraft run in this slice. Validate registry bootstrap, possibleBiomes/locate, terrain seams, actual multi-seed rarity, resource rendering and gameplay before declaring ready. Existing main left unchanged.

## Slice 2 — construction and flora

32 additional blocks (46 total): two 10-block stone derivative sets, rotten stair/slab/door/trapdoor, three hanging vines, bog lightflower, black reed, hanging moss, bracket fungus and mire water lily. Initial RGBA textures, models, state permutations, tool and native construction tags, drops, crafting/smelting/stonecutting, peat fuel (400 ticks). Ghost vine emits light 8; lightflower 5; thorn vine slows and damages on contact. Hanging flora grows downward up to eight segments and requires support. Natural vegetation placement follows in slice 3. No fence or lantern added; no mob registration or shared gameplay rebalance. Visual and runtime acceptance pending; no Java build or game launch.

## Slice 3 — natural vegetation

Four deterministic tree plans (dead 4–8 blocks, willow 8–15, ancient 18–30, fallen 5–12 long), bounded preflight and six-neighbor leaf connectivity; replace the vanilla swamp tree feature only in Dead Bog. Live trees reuse existing willow/dark oak wood, dead trees use rotten logs. Surface plants, water lilies, bracket fungi, hanging moss and three vine varieties now participate in chunk decoration. No global ticking or forced chunk loads. Structure-reference chunks and occupied cells are avoided. Surface and vegetation features explicitly check Overworld. Actual multi-seed tree density, terrain and biome boundaries still require gameplay validation; deeper cave ecology and native swamp surface integration remain pending. No new mobs.

## Slice 4 — local surface and shallow pools

- Replaced fixed five-block square material patches with seed-dependent interpolated fields at 9- and 17-block scales. Wet areas use thicker peat (up to four native soil layers), moss forms coherent patches, mire is limited to wet shores. Native stone replacements extend up to 24 blocks below the local surface; rooted stone and black slate follow varying depth thresholds. Ore, caves and non-native blocks are not replaced.
- Added a one-in-five per-feature-invocation attempt at small enclosed ponds (radii 3–4 by 2–4 blocks, water depth 1–2, near the generator sea level). The actual success rate is lower and requires in-game measurement. Full basin and four-neighbor rim preflight requires native solid ground, air above the terrain, matching biome and writable positions. No neighboring chunk writes or structure-reference chunk edits. All 96 center/radius combinations checked for chunk containment by an offline geometry check.
- Retains vanilla macro terrain, aquifers and existing natural water bodies; this is a bounded decoration feature, not a native noise/surface-rule replacement. Surface feature continues to precede vegetation in the biome's feature list. Existing saved chunks are not regenerated. No new blocks, mobs or changes to main/End.
- Pending: compile against NeoForge 1.21.1, multi-seed runtime checks (pool frequency, fluid containment, chunk seams, peat and mire coverage, tree compatibility), then underground ecology and atmosphere. Native surface rules and larger-scale terrain remain candidates if bounded ponds do not provide the intended visual result.
