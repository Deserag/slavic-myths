# Great Lighthouse — #570 (geometry v2)

- Dedicated native End structure: `slavicmyths:great_lighthouse`, random-spread, spacing 96 chunks, separation 64.
- Radius 20 tower, flared entrance, 136-block crown, base at Y112; 201×201 bounding area. One connected island and rising 1.5-turn causeway, upper bridge, internal staircase, hollow shaft, observation room, suspended rings.
- Placement: outside entry ring, sampled clearance from other End terrain, End City candidate guard. Per-chunk clipped rendering, never clears native terrain. Existing chunks are not retroactively modified.
- Six new blocks, shard, creative groups, pixel-art textures, models, recipes and loot tables. Crystal clusters are attached natural shapes, sampled in all End biomes; Silk Touch gives the cluster, Fortune uses vanilla ore_drops. Nine shards craft a cluster; the heart uses four clusters, four luminous glass and a vanilla End Crystal.
- The generated heart has a monument block state and a client renderer for a rotating 192-block horizontal beam and two suspended counter-rotating rings. Crafted hearts emit a smaller 64-block beam without the monumental rings. No server tick, moving collision or repeated world writes. Version 1 saved pieces retain their original static ring geometry. Boss and runtime visual validation remain separate; no boss combat is introduced.
- Validation: pure Java geometry check in End CI; native build and visual/locate smoke test required.

## Operator generation
`/slavicmyths dev generate great_lighthouse` uses current X/Z and base Y112. Optional `<center>` is a block position (base, not crown). End only, permission 2, native 201×201 geometry, ticketed preflight and sliced placement, no terrain overwrite. Status/cancel: `/slavicmyths dev generation status` / `cancel`. The output gives entrance and center coordinates. Cancellation after writes preserves the partial reservation. Manual placement is not constrained by random-spread rarity; use a clear void site and a spectator/creative administrator. Native start and references are recorded on completion.
