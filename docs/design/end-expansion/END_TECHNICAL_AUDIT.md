# End technical audit — 2026-12-08

Scope: feature/end-expansion only; all eight source-level biome slices. No changes to main, creatures or structures.

## Observed checks before audit commit

- Repository inventory at 023d52a: all 101 block IDs extracted from the eight registration classes have blockstate, item model, loot, RU/EN block name and creative catalog row. Eight native biome JSONs and their referenced placed-feature paths exist. Catalog scan: 2,000 distinct IDs, no duplicate IDs or malformed rows in retrieved catalog. This is path and metadata verification, not full asset graph or runtime validation.
- Java 21 local standalone test of exact lake and deep profiles and current lake/deep checks with semantically equivalent shared dependency copies: lake PASS 3,183,897 checks (18 regions); deep PASS 3,508,018 checks (56 regions).
- Expanded lake test initially failed due to a test bug: the square of a large island's nominal radius can include a neighboring island. Limit column ownership sampling to the island circle. Expanded local stress variant: PASS 41,179,080 checks, 240 regions, 5,285,200 wet columns, 745 waterfalls, 447 enclosed lakes, 2,235 spill lips. This predates the new explicit spillway predicate; rerun final source in CI.
- Independently enumerated 168 flower/coral geometry variants with six-neighbor flood fill (translated part predicate): all connected. Native game placement can still be interrupted by structure guards. Added the equivalent Java regression to CrimsonArchipelagoCheck; final Java execution pending.

## Fixes and reproducible gates

- Protect the full three-block spillway from underwater decoration, including its deep source section, rather than only skipping the lip and shallow channel.
- Expand lake regression from 18 to 240 sampled regions; verify spillway membership.
- Add complete Java 21 pure-check runner and recursive resource audit (blockstate/model/texture/PNG CRC, translations, loot, construction recipes, creative and biome feature links). Add branch-scoped CI for these and native Gradle compile/build if workflow permission allows.

## Open acceptance

Full checkout still blocked locally by DNS (git ls-remote github.com fails). Do not claim CI or native runtime PASS without recorded status. Check actual water ticks and flow at chunk boundaries, old-chunk borders, vanilla End compatibility including cities and gateways, light propagation, giant plants and grove growth, model render, creative tabs, cave access and performance. Grove boats/signs and complete leaf decay are deferred feature follow-ups; no new gameplay content during this audit. Actual game acceptance remains NOT_RUN.

## CI run 1 and biome tag correction

[Run 47997248194](https://github.com/Deserag/slavic-myths/actions/runs/47997248194), commit 878b2f3: contracts job completed SUCCESS. Resource graph PASS biomes=8 blocks=101 models=269 textures=80. All nine Java 21 checks PASS, including expanded lake sample (41,179,080 checks, 240 regions, 745 waterfalls) and all 168 Crimson shape combinations within CrimsonArchipelagoCheck. Native-build was still in progress at the time of this entry.

Additional inspection found minecraft:is_end listed only five custom biomes. Added the three missing memberships without replacing vanilla tag values, and extended the resource gate to detect future omissions. This does not intentionally enable End cities in all custom biomes; native structure placement on vanilla regions is unchanged. Game verification remains open.

## Mining tool parity

Run 47997526062 contracts job (after the End biome tag fix) completed SUCCESS. Found missing shovel tags for lake silt and crimson soil, and missing hoe tags for custom mosses, leaves and giant plant mass copied from vanilla moss/leaves/nether wart blocks. Added those tags without replacing vanilla membership; existing stone pickaxe and grove wood axe tags retained. Resource regression now verifies these memberships. Native build and game acceptance are separate gates.
