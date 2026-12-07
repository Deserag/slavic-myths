# Obsidian Ridges — END-04 / biome 2
Owner accepted visual concept and reuse of existing blocks, 2026-12-07.
- Mountainous outer End archipelagos, high sharp peaks, cliffs, ravines, natural arches, caves, black/graphite rock and violet mineral veins; sparse flora later.
- Reuse vanilla blackstone, basalt, deepslate, obsidian, amethyst block and existing mod charred_stone / cracked_charred_stone via public CinderBlocks API. No new resource/ore registrations in terrain slice, no modification of existing blocks or their behavior.
- Stable reserved OBSIDIAN_RIDGES slots activated; other six future slots remain native. Preserve Silent Islands coordinates, profile and materials. Shared EndTerrainProfile, EndIslandTerrain, world-scoped bounded context, catalog, source and noise mixins. No second chunk generator.
- Initial terrain: main radius 120–170, 3–6 satellites radius 28–65, spacing 255–300 from center, max Y 125 (existing native noise interval 0–127). Nominal dimensions/thresholds are engineering choices, not final balance. The concept's Y 200+ is not implemented; would require separate dimension height change and compatibility review.
- Main island has open-bottom east-west arch and north-south interior cave; shared column mask used in noise fill and base column; top remains solid for height query.
- Current slice: terrain and biome source implemented, not yet tested in Minecraft. Next: name/tag, adjacency/profile checks, native decorations and decision on any truly missing blocks. Flora, crystal clusters, structures, mobs, bosses and mechanics not yet implemented. No main merge or old-chunk migration.

## Follow-up
RU/EN and native is_end tag added. Shared height query now scans solid mask for clipped height accessors (arch/cave gaps). Extended standalone EndLayoutCheck for actual active neighbor kinds and ridge masks. Test code added, execution NOT_RUN at this point; native compile and game NOT_RUN. Next: review vegetation/crystal decoration with reused assets, then actual resource/worldgen acceptance. No main merge.

## Standalone Java 21 verification (2026-12-07)
The first javac check found nested interface Column name shadowing in concrete Plan records; explicit profile-specific Column types fix it and preserve typed callers. Recompiled and ran six pure Java sources (DeterministicNoise, EndRegionLayout, EndTerrainProfile, SilentIslandProfile, ObsidianRidgeProfile, EndLayoutCheck).
```
RIDGES regions=694 islands=3835 silent_neighbors=569 native_neighbors=2028 arch_columns=26679 cave_columns=12332
PASS checks=2187225 regions=2313 islands=13882 native_neighbors=6812 reserved_future_neighbors=3809
```
Seven seeds, 41x41 cells/seed, sampled column masks and footprint separation. Neighbor counts are directed cell occurrences, not actual in-game terrain adjacency. Previous Silent Islands count preserved. Native compile, game, structure and resource acceptance remain NOT_RUN. No new flora in this slice.
