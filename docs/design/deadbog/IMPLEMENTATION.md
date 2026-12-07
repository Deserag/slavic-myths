# Dead Bog — implementation slice 1

Branch feature/living-world. Base 7d29a746. The approved visual board is a target, not a finished texture atlas.

- 14 regional blocks: peat soil, peat, mire, moss/carpet, three geological materials, rotten log/planks, four overgrown decor blocks. Block/item JSON, drops, names, tool tags and creative catalog. Initial procedural 16x16 textures. Vined fence and lantern excluded.
- Preset advertises new biome holder at construction time, shared existing biome-source hook refines only vanilla SWAMP when the deterministic quart mask matches. Mask target ~9% coordinate area, not measured swamp coverage; actual seed-specific swamp overlap and size vary. Standard Overworld preset only (custom dimensions using that preset may also receive the region). No Nether change intended.
- Vanilla swamp biome resources from Minecraft 1.21.1 data, with own colors, frogs and initial local surface feature. Surface is bounded to one chunk and avoids structure-reference chunks, water replacement, ores and non-native materials. Existing bog iron feature tag extended. No new mobs.
- Pending: native surface-rule integration / water coverage and depressions, deeper geology, trees, vegetation, three vines, all building derivatives, crafting, peat fuel, ambient density, structures, mobs, balance. Mire is an initial shallow slowdown block, not final sinking/escape mechanics.
- No Java build or Minecraft run in this slice. Validate registry bootstrap, possibleBiomes/locate, terrain seams, actual multi-seed rarity, resource rendering and gameplay before declaring ready. Existing main left unchanged.
