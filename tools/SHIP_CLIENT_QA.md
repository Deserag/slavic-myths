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
python tools/run_ship_two_clients.py respawn
python tools/run_ship_two_clients.py voyage
```

Run the modes separately, only after agreeing a visible game launch with the owner. Hidden desktops are prohibited; `isolated_desktop_probe.py` is retired and refuses to launch. The two-client runner uses the normal visible desktop and requires a separate development-only `ship_client_safety` mod that cancels MouseHandler.grabMouse, so the automated clients cannot capture or warp the desktop cursor. No OS keyboard/mouse input or window activation is used. Observe the project interval between fresh game launches; the two-client mode itself waits five minutes before starting the guest. The fixture copies only the generated project test world `run-ocean26-20261108/world`. Every run has unique directories under `work/two-client-results/`, separate client profiles, volume 10%, and loopback-only networking. `voyage --iv-only` checks IV without claiming a fresh four-class pass.

Two-client checks require both real processes to exit normally, both PASS receipts, shared 54-slot chest synchronization from 15 diamonds to zero, exactly 15 diamonds in the guest inventory, and distinguishable moving cargo menus (a 54-slot chest and a 27-slot barrel containing seven emeralds). Native client menu actions and packets are used. Test avatars stand in separate clear cells. Smooth-motion initialization matches normal item placement.

The host resolves its vessel's registered entity by UUID after fixture chunk loading. A retained Java reference may already have been unloaded/reloaded while teleporting to the fresh test site; controlling that stale object invalidates the test. The captain boards through the normal physical helm and waits for the client passenger state before moving.

The visual mode requests 96 raw frames: four hull classes, three cloth shapes, four views, and actual water/air motion. Each mast carries 16 colored layers. At least one rig per class uses its maximum supported tier. A test captain issues the normal server helm/flight actions; wind pressure is not replaced by a preview value. The spectator camera follows the sail through internal game state only. The launcher also verifies that all requested screenshot files exist.

The owner clarified that multi-part sails, rather than a folding/unfolding mechanic, are required. No folding mechanism or folded-state proof is introduced by this test.

A successful scenario marker alone is insufficient: nonzero process exit, timeout, missing files or missing receipts fail the run. The runner retains logs and screenshots, then closes only processes created through its own handles. Never point it at user saves or an installed client.

`respawn` uses one connected player, physical beds on all four hulls, normal sleeping to set spawn, actual death screens and the client's vanilla respawn request. It records both death and the living player's position after respawning, then waits for saving before exit.

`voyage` keeps two actual network clients connected while cycling I–IV. Native guest menu clicks verify shared cargo before movement and after landing. The captain's key mappings and normal helm/flight actions drive ascent/descent. Packing and item replacement are invoked through their normal server APIs on the connected captain, with test-position preparation; this is not an all-mouse/manual voyage. Assertions cover the single packed item, physical replacement, two bed halves, 16 sail layers, seven emeralds, 15 diamonds in the guest inventory, and exact conservation of the remaining furnace coal. Per-class marker prefixes and entity UUIDs prevent stale menus or previous vessels from satisfying the next case.

The camera probe retains its seat-error limit 0.04 and dismount-step limit 0.12. It collects enough rendered frames under low FPS, holds native Shift until both client and server acknowledge dismount, and includes the IV bridge in its vertical lookup. Water-motion bounds use the vessel's actual class: forward limit 0.30 for I–III, 0.72 for revision-4 IV; the latter also uses its tighter angular limit 0.85. Physical-tick tolerances are unchanged. Both success and failure wait for outstanding chunk generation and explicit saving before client shutdown. Zero-motion samples and FPS remain reported separately; passing spatial camera bounds is not a claim of stall-free rendering.
