# Ship physics engine spike — 2026-12-02

Scope: GitHub #548 and task section 9. This records an isolated compatibility probe, not an engine selection.

## Candidate versions and licenses

| Candidate | Minecraft 1.21.1 NeoForge | Published license | Integration implication |
| --- | --- | --- | --- |
| Valkyrien Skies 2.0 unofficial | 2.0.0 advertised | Fork page describes LGPL-3.0 source, while its CurseForge license tab displays Apache-2.0. Exact artifact provenance and license need resolution before code use. | Eureka depends on VS; migration would affect storage, transforms and ship movement. |
| Eureka! Ships 2.0 unofficial | 2.0.0 advertised | Apache-2.0 advertised | Ship assembly layer over VS, not an independent physics engine. |
| Sable | 2.0.6 tested | PolyForm Shield 1.0.0 | API exposes moving sub-levels and Rapier physics. No source was copied. |
| Create Aeronautics | 1.3.3 advertised | Simulated Project License (custom) | Depends on Create and Sable; content/assembly layer, not a standalone engine. |

Sources: [VS fork](https://www.curseforge.com/minecraft/mc-mods/valkyrien-skies-2-0-unofficial), [VS license tab](https://www.curseforge.com/minecraft/mc-mods/valkyrien-skies-2-0-unofficial/license), [Eureka release](https://www.curseforge.com/minecraft/mc-mods/eureka-2-0-unofficial/files/9709703), [Sable version](https://modrinth.com/project/T9PomCSv/version/fg9dTRz9), [Sable license](https://github.com/ryanhcode/sable/blob/main/LICENSE.md), [Create Aeronautics](https://modrinth.com/mod/create-aeronautics).

## Isolated Sable server probe

- Detached worktree based on `3c1ad2b4f` at `work/physics-spike/repo`; no production Gradle dependency or run profile changed.
- JAR: `sable-neoforge-1.21.1-2.0.6.jar`, SHA-256 `9C199157843BF953A47DFF625FC5BB41C01A90538D35AD18E6996BBCB8A617C2`.
- Command: `gradlew.bat runServer --no-daemon`, with JAR in the worktree's `run-server/mods` and a fresh test world.
- PASS: Mod list contains Sable 2.0.6 and Sable Companion 1.6.0 alongside Slavic Myths, Curios, JEI and Veil. Sable reported `Sable loaded!`; Rapier scenes initialized in overworld, Nether and End. Server reported `Done (31.833s)!`.
- FAIL: Sable logs `Failed to apply tag physics properties. Unknown block: create:flywheel` in each dimension without Create installed. This did not stop server startup, but the configuration failure must be resolved or explained before adoption.
- NOT_RUN: client rendering, assembling a moving sub-level, boarding, block placement/removal, save/reload, collisions, mass/buoyancy, flight, multiplayer, and measured performance. A successful dedicated server boot does not establish these behaviors.

## Follow-up with Create 6.0.10

- Added `create-1.21.1-6.0.10.jar` only to the same isolated `run-server/mods` profile. The file's SHA-512 matched the [Modrinth 6.0.10 release](https://modrinth.com/mod/create/version/UjX6dr61): `11CC8FC049D2F67F6548C7ABFADA6B82A3ADB5C7CA410A742DE04BBCA76E03862C518721B88D806F6E6D768A4D68531FDB903A85859B25D1484D550CC7BAFD4B`.
- Bound this test server to `127.0.0.1:25575` and reused only its isolated world.
- PASS: The mod list contains Create 6.0.10, bundled Flywheel 1.0.6 and Ponder 1.0.82, Sable 2.0.6, and Slavic Myths. Create and Sable initialized; Rapier scenes initialized in all three dimensions; server reported `Done (4.343s)!`.
- PASS: The new `latest.log` has no `Failed to apply tag physics properties` or `Unknown block: create:flywheel` entry. The previous tag error is resolved by loading Create in this profile.
- NOT_RUN at this boot stage: moving ship behavior and client compatibility. The test server was stopped after log inspection; native ship GameTests followed separately below.

## Native ship regression under Create + Sable

- Copied the same two verified JARs to the isolated worktree's `run-ocean26-20261108/mods`; no production dependency changed.
- PASS: `gradlew.bat runOcean26Checks -Pocean26Check --no-daemon` completed all 33 required Ocean 2.6 GameTests. This includes native movement, steering, crew, cargo, docking, damage and modular voyage cases. The run exited successfully and saved the test world.
- PASS: `gradlew.bat runOcean26Checks -Pocean26Check -PshipIVDamageCheck --no-daemon` completed all 9 required tier III/IV damage and length GameTests, including damaged voyage. The run exited successfully.
- These results establish server-side coexistence of the existing native ships with Create and Sable. The tests do not assemble ships as Sable sub-levels and do not measure performance or client rendering.

## Decision gate

Keep the native ship implementation. A usable adapter needs a stable ship-to-sub-level mapping that preserves existing models, shipyard, templates, recipes, upgrades and saves. Compare equivalent native and candidate scenarios for movement, crew, damage, cargo, collision and MSPT before changing production dependencies. Test a client/server pair and an actual moving ship first. Do not copy candidate source while artifact licensing is unsettled.
