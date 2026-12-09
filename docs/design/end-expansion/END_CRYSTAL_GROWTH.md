# End crystal growth — #568
Prototype on feature/end-dragon-mother. Existing end_crystal_block ID, item, recipe, texture and tip_direction retained; no additional registered blocks.
Five stages: 1/1/4/9/18 occupied cells, light 10/11/12/14/15. Stage 5 measures 3×3×2 in local coordinates; wall mounts rotate the footprint. Right-click with the same block to grow one stage, one item per successful growth (creative free). Air only, loaded chunks only, world border and player permission checks; each occupied cell uses a real block state, collision and lighting. Piston movement blocked.
Original stage-one silk/fortune loot unchanged. Stages 2–5 return their stage count of ordinary crystal blocks via a single anchor loot table; player mining a satellite uses the anchor loot with the held tool. Creative removal does not drop. Random/scheduled validation cleans invalid formations without loading other chunks. Cross-chunk cleanup may be delayed until both chunks tick. Existing natural and lighthouse generation still default to stage 1; future island jobs may call growTo on the server after placing an anchor.
## Manual acceptance (not yet run)
- [ ] Existing UP and DOWN crystals survive upgrade and reload.
- [ ] Right-click each stage from anchor and satellite; verify item count and failed growth without consumption.
- [ ] Test floor, ceiling, four wall orientations; verify model/shape alignment and light distribution.
- [ ] Check 3×3×2 size, blocked cells, chunk borders, world border, entity collision.
- [ ] Mine anchor and each satellite with diamond pickaxe, wrong tool, silk touch, creative; verify single loot and no orphan parts.
- [ ] Test support removal, piston, explosion, server reload and unloaded neighboring chunk.
- [ ] Verify Gradle Java 21 build and dedicated server.
