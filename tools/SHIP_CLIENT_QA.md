# Isolated ship client checks (Windows, Java 21)

These probes are development-only and are excluded from the production JAR. They use actual NeoForge clients and Minecraft framebuffer screenshots. They do not send desktop input or switch the active desktop.

Prepare once, with Gradle running sequentially:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12'
.\gradlew.bat -Pocean26ClientProbe -I tools/ship-two-client.gradle exportShipProbeLaunch --no-daemon
```

This exports the exact development classpath and argument files into ignored `work/` files. Re-export after compiling changes. The launcher starts Java directly; no Gradle remains running during the two-client interaction.

```powershell
python tools/run_ship_two_clients.py
python tools/run_ship_two_clients.py visual
```

Run the modes separately. Observe the project interval between fresh game launches; the two-client mode itself waits five minutes before starting the guest. The fixture copies only the generated project test world `run-ocean26-20261108/world`. Every run has unique directories under `work/two-client-results/`, separate client profiles, volume 10%, and loopback-only networking.

Two-client checks require both real processes to exit normally, both PASS receipts, shared 54-slot chest synchronization from 15 diamonds to zero, exactly 15 diamonds in the guest inventory, and distinguishable moving cargo menus (a 54-slot chest and a 27-slot barrel containing seven emeralds). Native client menu actions and packets are used. Test avatars stand in separate clear cells. Smooth-motion initialization matches normal item placement.

The host resolves its vessel's registered entity by UUID after fixture chunk loading. A retained Java reference may already have been unloaded/reloaded while teleporting to the fresh test site; controlling that stale object invalidates the test. The captain boards through the normal physical helm and waits for the client passenger state before moving.

The visual mode requests 96 raw frames: four hull classes, three cloth shapes, four views, and actual water/air motion. Each mast carries 16 colored layers. At least one rig per class uses its maximum supported tier. A test captain issues the normal server helm/flight actions; wind pressure is not replaced by a preview value. The spectator camera follows the sail through internal game state only. The launcher also verifies that all requested screenshot files exist.

The owner clarified that multi-part sails, rather than a folding/unfolding mechanic, are required. No folding mechanism or folded-state proof is introduced by this test.

A successful scenario marker alone is insufficient: nonzero process exit, timeout, missing files or missing receipts fail the run. The runner retains logs and screenshots, then closes only processes created through its own handles. Never point it at user saves or an installed client.
