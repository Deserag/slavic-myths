# Regional trial dungeon — Badlands

A separate natural structure ID uses the existing DungeonPlan, room types, floor count, gate logic, encounter roster and persistent fight records. The region is persisted on each StructurePiece; missing NBT keeps the original desert palette. No desert resources or structure IDs removed. Badlands variants use terracotta bricks, polished terracotta stairs/floors, carved trim, cracked accents, copper inlays and mosaic. Water, air, soul lanterns, ladders and iron bar gates remain common. Ordinary room guardians and roaming encounters remain shared; new Badlands floor fights have their own roster. Existing desert floor fights are unchanged.

Natural starts only in the three Badlands biomes; spacing 96 / separation 48 chunks (provisional same as desert). Existing placement clearance checks retained. This is the trial dungeon, not the separate future mountain mine/crystal dungeon; no guarantee per massif is implied for trials. Test command: /slavicmyths dev dungeon generate badlands [floors] [seed]. Use a disposable world. Runtime worldgen, visuals, existing gameplay and multiplayer still need verification.

## Natural placement in rough terrain

The Badlands variant tries the original origin first, then up to twelve deterministic offsets (8–16 blocks) around the owning chunk. It rejects sampled wet or steep 5×5 well sites, includes the far edges of the first-floor footprint when sampling underground cover, and retains the native eight-chunk reference limit. A four-floor natural plan falls back to three floors if needed. The desert placement algorithm, structure salts, room graph, gate logic and ordinary room encounters are unchanged. The new variant is excluded from older structures' accepted-neighbor planning dependency graph, just like the desert trial dungeon.

Verification in a fresh disposable world: `/locate structure slavicmyths:badlands_trial_dungeon`; for a deterministic manual geometry test use `/slavicmyths dev dungeon generate badlands 4 12345`. Test with Survival difficulty above Peaceful and check that defeating the gate bosses unlocks the descent. The manual command does not prove natural generation. Run `./gradlew clean build` and `./gradlew runBadlandsTests -PbadlandsCheck` for the registry, palette, common gate, and persisted palette checks. Natural worldgen and multiplayer still require runtime verification.

## Regional floor bosses

Only the mandatory gate fights differ: early floors alternate great griffon vulture and gold lizard in seeded order; Basilisk and Clay Ivanushka occupy the final two boss slots (or share the final arena on a doubled plan). Three-to-five-floor geometry and ordinary room/roaming encounters remain identical for the same seed. Aspid is excluded until its entity registration and underground combat integration are available. Both the structure piece and saved site persist the new roster flag; older sites lacking the flag retain the original roster so existing fight UUIDs stay valid. Iron-bar descent gates are shared: the death of every registered boss of the preceding floor opens the gate, not the death of an optional room guardian.

## Regional lighting
Badlands-only existing fire torches on glowing coal pedestals; coal floor inlays in corridors and rooms, sun hearts in trial/boss/double arenas, coal along stair/shaft walls and pool floors. Desert materials, gates, geometry and encounters unchanged. Invisible light nodes are accepted at boss spawn points. Newly generated sites only; runtime brightness and GameTests require verification.
