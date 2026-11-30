# Clay Ivanushka
Branch: feature/badlands-biome-20261127. Owner-approved: 1500 HP, two phases, very slow movement, strong hits, attack rate increasing with armor damage, multi-player clay burial. The approved technical model has 251 cuboids and 7.5-block height.
## Implemented code
- clay_ivanushka and clay_ivanushka_minion; spawn egg; numeric tier-7 bossbar; Russian and English names.
- Local uncapped 1500 HP adapter; shared boss health, independent armor zones, mask and saved per-zone damage.
- Eleven attacks, timed contacts, frozen burial positions, temporary block expiry, minion ownership, bounded reconstruction, phase change at 750 HP.
- Java geometry port and procedural renderer with emissive details, joint motion and death breakup.
- Pure combat test plus opt-in Badlands GameTests.
## Verification
CI workflow builds and runs Badlands GameTests. Compile, in-game and multiplayer verification remain required before release. No claim is made that the build has passed until results are inspected.
Arena/worldgen and rewards are separate design work, intentionally not included.
