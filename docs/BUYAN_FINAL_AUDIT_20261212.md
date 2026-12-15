# Buyan and marine finale audit — 2026-12-12

Baseline: c49c9739233cbd84f608b5e9fd4013f7528e7fbb; changes published directly to remote main, preserving subsequently integrated Academy and End work.

## Evidence categories and results

| Executed category | Result | Evidence |
| --- | --- | --- |
| Native NeoForge server GameTests | 53/53 PASS, including full armor/charm/potion compatibility | [run 49007890151](https://github.com/Deserag/slavic-myths/actions/runs/49007890151) |
| Genuine complete island, normal world, real generated prince | PASS, 116 assertions | [run 49002552513](https://github.com/Deserag/slavic-myths/actions/runs/49002552513) |
| Genuine complete island, approved Slavic Oceans preset, quest and travel | PASS, 145 assertions; expanded physical gate/respawn/trade run pending | [run 49003524005](https://github.com/Deserag/slavic-myths/actions/runs/49003524005) |
| Separate server JVM restart of same isolated world | PASS, 8 assertions | same run 49003524005 |
| Actual client framebuffer capture, survival inventory and all four skills | PASS, seven PNG frames | [run 49008557401](https://github.com/Deserag/slavic-myths/actions/runs/49008557401) |
| Native client input routing and disconnect/reopen | PASS: two native client JVMs, same saved world, health 16.1/23 before and after, all four persisted deadlines and actual cooldown refusal | [run 49008557401](https://github.com/Deserag/slavic-myths/actions/runs/49008557401) |
| Weapon definition catalog | PASS: 193 IDs, 4,394 assertions | audit CI |
| HUD catalog | PASS: 120 IDs, 406,528 differential assertions | audit CI |
| Marine accessory catalog | PASS: seven IDs, order, slots, immutable views | audit CI |
| Independent cooldown state | PASS: 232 assertions | audit CI |
| Blueprint/voxel offline verification | PASS: 20,610 assertions, 6,869 blocks, five gate positions; zero worlds launched | audit CI |
| Book regression | PASS: 50,289 assertions | Java 21 local run and production CI |
| Clean Java 21 Gradle production build and resource/JAR integrity | PASS, including explicit exclusion of Buyan QA fixtures | [run 49009753201](https://github.com/Deserag/slavic-myths/actions/runs/49009753201) |
| Advancement graph and historical save compatibility baselines | PASS | [run 49009753266](https://github.com/Deserag/slavic-myths/actions/runs/49009753266) |

Compilation and offline assertions are not counted as gameplay tests. Repeated CI executions are not counted as additional unique scenarios. Final counts will be updated after the last expanded fixtures finish.

## Actual gameplay coverage

Twenty trophy cases execute native melee or owned-arrow finishing blows against each of the nine required marine bosses and ordinary Pharaohka. Each case repeats the kill, checks actual ItemEntity quantities and kill credit; ordinary Pharaohka must produce zero leader tokens. These are native death/drop paths, not give commands, complete boss fights or simulated projectile flight.

Support GameTests dispatch all four actions through the registered server payload handler. They check healing 8 HP, additive crown/aura healing 11.6 HP, full-health refusal, shared fire/ice healing cooldowns, independent control cooldowns, item replacement, durations/ranges/widths, no ordinary melee damage, ally safety, protected creatures and an actual navigator scripted phase. Crown tests cover inventory inactivity, equip/removal, health, swim speed, underwater air and vision, retained potion, aquatic damage, depth pressure and the actual Dead Sea curse zone. Native death cloning and player NBT persistence are separate from the real client reconnect fixture.

Full world runs use the mod’s complete island terrain/nature/city pipeline and find the generated prince. They exercise survival interaction, nine distinct trophy requirements and every missing trophy, duplicate trophies, distance/dimension refusal, full inventory including freed trophy slots, failed submission without consumption, exactly one token of each kind, blocked construction, success-only generation, no repeated temple, one personal claim, second player claim and advancement. Native progress messages 0/9 through 9/9 are checked. The legacy branch supplies the actual old saved claim format to the genuine built temple; no real user world was imported.

Return stone journeys execute from Overworld, Nether and End. Native physical gate collision returns players safely; bed, charged anchor, destroyed/blocked bed fallback and world-spawn paths have native tests. Whole player bounding boxes are checked against blocks and fluids. Anchor return preserves all four charges. The stone deadline is player-owned and tested across replacement, death cloning and native persistence. Actual world restart reloads SavedData, claimant NBT and advancement data and checks every temple block.

## Bugs corrected

1. Return safety accepted a dry feet column whose player bounding box overlapped adjacent fluid. Reject liquid anywhere in the box.
2. Full Buyan construction could reserve a natural site whose future city contained protected blocks, then stall after terrain work. Perform the existing city plan preflight before reservation/writes; existing structures remain protected.
3. Crown blocked some Dead Sea effects but the native curse zone still damaged, slowed and pulled its wearer. Skip the entire Dead Sea curse for crowned players; ordinary vortex still works and has a regression test.
4. Resource verification overlooked translated items such as infernal_shchi in the shipped localization namespace. Validate the union Minecraft actually loads, retaining nonempty key checks.
5. Strict resource/JAR verification did not model the declared Sirin sound merge and its consumed fragment. Verify exact merge inputs and packaged output; reject a leaked fragment and altered merged bytes.
6. Shallow achievement CI lacked the second immutable historical Git baseline. Fetch both exact objects; compatibility comparisons are unchanged.
7. bauk_head_item catalog entry had no item model alias. Reuse its existing authored model.
8. Book regression report writer assumed its output directory already existed. Create the parent; all 50,289 assertions retained.
9. Seven runtime subtitle keys were missing. Add Russian and English translations in the shipped localization carriers.
10. Frozen weapon/HUD expectations omitted approved marine and subsequently integrated End entries. Add explicit IDs, metadata and action expectations; existing assertions are preserved.
11. Shift + right-click left the prince quest handler but vanilla Villager refuses all secondary-use trading. Route this gesture through native villager trading with temporary secondary-use suppression, restoring sneaking in finally. This preserves native prices, offers, statistics and MerchantMenu.

Test harness corrections (initialization timing, template roof, native spawn invulnerability, simulated client Shift state and event-bus lifecycle) are not presented as production gameplay bugs. Isolated QA classes/resources are excluded from the production JAR and checked explicitly.

## Native screenshots

The seven final frames are from successful native client input/reconnect run 49008557401 on source 6b0e86ce223ac2f0d8430be57411d032270b3b2a. They show Russian legendary item tooltips, 3D staff, four distinct HUD icons and native cooldown values 15/25/20/45 seconds, actual particles, and an equipped crown absent from the survival avatar. Static frames cannot establish absence of transient flicker on every GPU. Audio uses a null device in CI and was not audibly evaluated. The actual result JSON is retained locally; frames are archived: [client persistence result](media/buyan-final-audit/visual-lifecycle-result.json).

| Native frame | File |
| --- | --- |
| Crown icon, tooltip and survival avatar | [Inventory](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-01-inventory.png) |
| Staff geometry and four HUD icons | [Staff/HUD](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-02-staff-hud.png) |
| Living Water | [Healing](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-03-living-water.png) |
| Water Prison | [Prison](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-04-water-prison.png) |
| Binding Tide | [Tide](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-05-binding-tide.png) |
| Blessing of the Seas | [Aura](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-06-blessing.png) |
| Legendary staff Russian skill tooltip | [Equipped inventory](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit/buyan-07-inventory-equipped-crown.png) |

## Limits and safety

- No desktop automation, system mouse/keyboard, active user game or existing user world was accessed. All worlds are new disposable directories under build/buyan-final-audit.
- Boss finishing-blow tests do not establish full-fight balance, projectile trajectories or long-fight performance.
- Multiplayer server logic uses multiple real ServerPlayer identities with embedded network listeners; two independent remote clients, latency and hostile packet timing were not tested.
- Legacy-format compatibility is not an imported historical user save test. Third-party mod combinations and all graphics drivers were not tested.
- An additional local legacy checker, `python tools/verify_early_accessories.py`, still fails before accessory assertions: its archived architecture contract reports `src/main/java/org/slavicmyths/client/RpgClient.java subscriber/facade differs`. This pre-existing general refactor-contract mismatch was not changed or counted as a pass. The current marine accessory suite and production checks pass; the extra legacy checker is outside their totals.
- Normal-world generation’s functional run was accelerated to 200 TPS. Its mean tick time 2.3533 ms and maximum 3744.9058 ms are observations, not a 20-TPS load benchmark or long soak test. No crash was observed in successful runs; absence of every possible crash is not claimed.
- Local git metadata is read-only and the index retains pre-existing language UU entries. fetch fails at FETCH_HEAD and pull refuses unresolved index entries. Local storage work and working language translations are preserved. Scoped changes are published atomically through the GitHub API using the current remote main as parent; local HEAD must not be mistaken for the published SHA.

Final tested source and evidence links will be recorded after the pending runs complete.

## Reproduction and build

Dispatch `.github/workflows/buyan-final-audit.yml` manually to run the native GameTest, full island/restart and native client/reconnect jobs. Each job uses new isolated directories in a fresh checkout. The client checkpoint and reload must use the same test directory; the mandatory result check fails if reopening or any original assertion fails. No desktop automation is involved.

Clean production build on source `87961ba4140245ce94d4aa3a0b881cbf95134665`: Java 21, 4,949 Java-21 classes; packaged JAR `slavicmyths-2.6.1-ocean-accessories-20261121.jar`, SHA-256 `cb5e56da5f9eed234fc9f233d5a6fa816450fe408e3f59026f2ba6e8c263d874`. The Book run executed 50,289 checks. Compiler/resource verification does not substitute for the native gameplay evidence above.

## Initial quest audit (historical snapshot)

Baseline: `c49c9739233cbd84f608b5e9fd4013f7528e7fbb`, branch `main`.

### Evidence and scope

No desktop automation, user input, existing saves, or active game sessions were used. Native test fixtures are opt-in and excluded from the production source set. CI uses a new disposable GameTest world under `build/buyan-final-audit`.

Compilation, offline assertions, native GameTests, and visual inspection are separate evidence categories. A compiled fixture is not a passed gameplay test. Accelerated boss finishing blows test actual death/drop/kill-credit event paths, not a complete boss fight or arrow flight trajectory. Native player NBT load tests are not a real client reconnect or world restart.

### Objective corrections

- Return destination safety now rejects liquid anywhere in the player's collision box, including water/lava adjacent to a dry feet column. Previously the body could overlap a neighboring fluid block.
- `verify_buyan_final.py` explicitly reads UTF-8 resources on Windows; assertions are unchanged.
- The existing HUD regression oracle now includes the approved second Veles staff action and eight marine relics. Expectations are explicit independent values; no checks were deleted or bypassed.

### Completed local checks

- Entire production Java source set: Java 21 compilation succeeded against exact local NeoForge dependencies. This is not a Gradle production JAR build.
- Buyan static verification: passed.
- Weapon catalog: 181 IDs, 4,328 assertions passed.
- HUD catalog: 108 IDs, 350,208 differential assertions passed.
- Marine accessory catalog: seven identities, slots, ordering, immutable views passed.
- Independent cooldown state: 232 assertions passed.
- Native blueprint/voxel-shape offline check: 20,610 assertions, 6,869 blocks, five gate standing positions passed. No world was launched by this check.
- Four Seven Seas HUD PNGs decoded successfully and have distinct nonempty pixel content. This does not verify rendered HUD, cooldowns, models or particles.

### CI and native gameplay

Pending final run results. First audit attempt failed before gameplay because the opt-in source set was registered after Gradle evaluation. The initialization script was corrected to register when ModDev is applied.

Production workflow on `2ae5bf08d797ecef91d91d469e649802ddf00be2`: clean Java 21 production build succeeded; subsequent unrelated resource integrity verification failed on Russian `infernal_shchi` translation. Local early-accessory frozen refactoring verification also reports an unrelated `RpgClient` subscriber/facade mismatch. These failures have not been hidden or weakened.

### Unverified acceptance scenarios

Until an actual result is recorded, prepared GameTests remain unverified. Full island generation and genuine prince interaction, complete personal reward transaction and achievement, old-world migration, death/reconnect/world restart, cross-dimension journeys and real bed/anchor fallback, complete boss fights and scripted phases, combined full armor/accessory sets, client input routing, actual rendered HUD/models/particles and screenshots require separate native evidence. No successful visual acceptance is claimed.

### Workspace limits

Local Git metadata is read-only to this execution environment. Existing unrelated storage work and resolved language working-file content were preserved; the local index still contains the original unmerged language entries because marking them resolved requires writing `.git/index`. Scoped audit commits are published through the connected repository interface directly to `main`, preserving the latest parent and unrelated files. Local Gradle dependency resolution and native bootstrap are blocked by environment access; CI supplies a separate isolated execution environment.


> 2026-12-15: original captured frames are archived at the immutable source snapshot [4ab60e5](https://github.com/Deserag/slavic-myths/tree/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/buyan-final-audit). Result JSON/text and scope limitations remain in main; this historical capture is not new QA.
