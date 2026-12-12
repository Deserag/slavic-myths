# Buyan final quest audit — 2026-12-12

Baseline: `c49c9739233cbd84f608b5e9fd4013f7528e7fbb`, branch `main`.

## Evidence and scope

No desktop automation, user input, existing saves, or active game sessions were used. Native test fixtures are opt-in and excluded from the production source set. CI uses a new disposable GameTest world under `build/buyan-final-audit`.

Compilation, offline assertions, native GameTests, and visual inspection are separate evidence categories. A compiled fixture is not a passed gameplay test. Accelerated boss finishing blows test actual death/drop/kill-credit event paths, not a complete boss fight or arrow flight trajectory. Native player NBT load tests are not a real client reconnect or world restart.

## Objective corrections

- Return destination safety now rejects liquid anywhere in the player's collision box, including water/lava adjacent to a dry feet column. Previously the body could overlap a neighboring fluid block.
- `verify_buyan_final.py` explicitly reads UTF-8 resources on Windows; assertions are unchanged.
- The existing HUD regression oracle now includes the approved second Veles staff action and eight marine relics. Expectations are explicit independent values; no checks were deleted or bypassed.

## Completed local checks

- Entire production Java source set: Java 21 compilation succeeded against exact local NeoForge dependencies. This is not a Gradle production JAR build.
- Buyan static verification: passed.
- Weapon catalog: 181 IDs, 4,328 assertions passed.
- HUD catalog: 108 IDs, 350,208 differential assertions passed.
- Marine accessory catalog: seven identities, slots, ordering, immutable views passed.
- Independent cooldown state: 232 assertions passed.
- Native blueprint/voxel-shape offline check: 20,610 assertions, 6,869 blocks, five gate standing positions passed. No world was launched by this check.
- Four Seven Seas HUD PNGs decoded successfully and have distinct nonempty pixel content. This does not verify rendered HUD, cooldowns, models or particles.

## CI and native gameplay

Pending final run results. First audit attempt failed before gameplay because the opt-in source set was registered after Gradle evaluation. The initialization script was corrected to register when ModDev is applied.

Production workflow on `2ae5bf08d797ecef91d91d469e649802ddf00be2`: clean Java 21 production build succeeded; subsequent unrelated resource integrity verification failed on Russian `infernal_shchi` translation. Local early-accessory frozen refactoring verification also reports an unrelated `RpgClient` subscriber/facade mismatch. These failures have not been hidden or weakened.

## Unverified acceptance scenarios

Until an actual result is recorded, prepared GameTests remain unverified. Full island generation and genuine prince interaction, complete personal reward transaction and achievement, old-world migration, death/reconnect/world restart, cross-dimension journeys and real bed/anchor fallback, complete boss fights and scripted phases, combined full armor/accessory sets, client input routing, actual rendered HUD/models/particles and screenshots require separate native evidence. No successful visual acceptance is claimed.

## Workspace limits

Local Git metadata is read-only to this execution environment. Existing unrelated storage work and resolved language working-file content were preserved; the local index still contains the original unmerged language entries because marking them resolved requires writing `.git/index`. Scoped audit commits are published through the connected repository interface directly to `main`, preserving the latest parent and unrelated files. Local Gradle dependency resolution and native bootstrap are blocked by environment access; CI supplies a separate isolated execution environment.
