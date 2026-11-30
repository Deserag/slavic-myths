# Mountain mine — initial independent worldgen implementation

New structure ID: slavicmyths:badlands_mountain_mine. All three Badlands biomes. No changes to the trial dungeon geometry or fights.
Provisional variants (not recovered historical names): abandoned mine, crystal cavern, mineral rift. All use connected seeded chambers, a ladder entrance, a mining chamber, crystals, deposits and a large reserved final cavern. Native structure spacing 64/32; not a guarantee of one per mountain. The terrain check rejects flat and shallow sites.
New 11 blocks use vanilla texture placeholders. Mineral ore drops existing mineral blocks. Local shell veins add vanilla ores and regional minerals; no global biome modifiers, no regeneration. Frequency multipliers are not yet measured. Existing silver ore is not duplicated. 
The luminous dripstone base lights vanilla pointed dripstone; a true glowing pointed dripstone with fully preserved vanilla growth is not implemented. Aspid combat code exists but its entity is not registered, so the final cavern is reserved and no boss is spawned. Natural worldgen, new resources, traversal and build must be verified before release.
