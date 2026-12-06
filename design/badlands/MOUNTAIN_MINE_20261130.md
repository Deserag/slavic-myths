# Mountain mine — initial independent worldgen implementation

New structure ID: slavicmyths:badlands_mountain_mine. All three Badlands biomes. No changes to the trial dungeon geometry or fights.
Provisional variants (not recovered historical names): abandoned mine, crystal cavern, mineral rift. All use connected seeded chambers, a ladder entrance, a mining chamber, crystals, deposits and a large reserved final cavern. Native structure spacing 64/32; not a guarantee of one per mountain. The terrain check rejects flat and shallow sites.
New 11 blocks use original deterministic 16×16 pixel textures. Mineral ore drops existing mineral blocks. Local shell veins add vanilla ores and regional minerals; no global biome modifiers, no regeneration. Frequency multipliers are not yet measured. Existing silver ore is not duplicated. 
The luminous dripstone base lights vanilla pointed dripstone; a true glowing pointed dripstone with fully preserved vanilla growth is not implemented. Aspid combat code exists but its entity is not registered, so the final cavern is reserved and no boss is spawned. Natural worldgen, new resources, traversal and build must be verified before release.

Follow-up: registered bilingual names, reused existing silver ore, opened the bottom of the entrance shaft, kept graded corridor floors, and placed actual vanilla dripstone blocks and water above the growth formations (luminous support beside them). Trial structures take priority over new mines; vanilla mineshaft candidate checks are intentionally omitted rather than rejecting every mountain based on unconfirmed mineshaft cells. A registry and seeded geometry GameTest is included. This remains a prototype pending traversal, ore balance, texture and actual natural-world verification.

## Manual test generation (operator level 2)

- `/slavicmyths dev dungeon generate mountain_mine` — random seed and variant.
- `/slavicmyths dev dungeon generate mountain_mine 12345` — deterministic seed.
- `/slavicmyths dev dungeon generate mountain_mine abandoned_mine`, `crystal_cavern`, or `mineral_rift` — select a variant; prints the actual seed for reproduction.

Uses the same geometry renderer as natural generation, at the command source's X/Z entrance coordinates. On shallow superflat worlds it raises the complex above ground; the natural mountain/biome selection checks are deliberately bypassed. The OP-only command can replace terrain and buildings: use an empty disposable test world, stay out of the footprint until the completion message, and do not close the world mid-build. It places blocks, not a native structure start, so manually generated sites are not discoverable via /locate. No boss is generated yet. Build and runtime verification are still required.

Trial-dungeon candidate clearance is 14 chunks. Textures are provisional pending visual inspection.

## Lighting pass
Existing sun hearts in the lair, crystal caverns, geodes and natural caves; glowing coal in other chamber floors and entrance shaft walls; fire torches in mine and tunnel floors. Deterministic spacing, ore veins and dripstone bases excluded from floor light substitution. No new registry IDs. Newly generated sites only; in-game brightness and performance require verification.

## Boss integration status
Aspid remains deliberately unregistered per specifications/balance/ASPID_COMBAT_20261130.md: approved V2 client mesh, animated multipart hitboxes and related integration must be completed before spawning. No placeholder entity is spawned in the reserved lair.
