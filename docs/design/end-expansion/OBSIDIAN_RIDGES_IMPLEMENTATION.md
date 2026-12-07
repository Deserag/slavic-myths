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
