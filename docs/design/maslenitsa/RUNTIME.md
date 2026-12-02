# Maslenitsa cloth runtime prototype (#551 / #550)
Owner approved the continuous cloth approach on 2026-12-01. The Java geometry mirrors the selected Python model's body, crown, face, hair and bone identifiers. The sleeve and skirt mesh replace rigid panels. No production boss registration, ritual, combat, loot, or new ingredient. This branch is an isolated visual review build.
Run in a separate test world with commands enabled:
```
/summon slavicmyths:maslenitsa_preview ~ ~ ~ {Form:1,Motion:0}
/data merge entity @e[type=slavicmyths:maslenitsa_preview,sort=nearest,limit=1] {Motion:1}
/data merge entity @e[type=slavicmyths:maslenitsa_preview,sort=nearest,limit=1] {Motion:2}
/data merge entity @e[type=slavicmyths:maslenitsa_preview,sort=nearest,limit=1] {Form:2}
/data merge entity @e[type=slavicmyths:maslenitsa_preview,sort=nearest,limit=1] {Form:3}
/kill @e[type=slavicmyths:maslenitsa_preview]
```
Motion 0=idle, 1=looping gesture/strike, 2=walk-in-place. Form 1=ritual, 2=burning, 3=ash. Form/motion are synchronized and saved. The renderer uses four vertices per quad, shared vertices between rings, 48 angular divisions and 24 vertical skirt rows, 20 angular divisions per sleeve, interpolated elbow and wrist transforms, analytic leg clearance and hem follow-through. No full cloth physics or final texture/animation approval. Rendering is client-only. Gameplay stats/AI not invented.
Minecraft build, client capture, actual clipping and multiplayer tests are NOT RUN. 

Follow-up: outward face winding, elbow cross-sections use orthonormal blended bases to avoid LBS volume loss, skirt expands around sampled leg/foot volumes, animation uses synchronized world time. Added standalone geometry check (360 sampled frames, identical adjacent skirt vertices, finite positions and nondegenerate quads). Run from repository root with `javac -d build/maslenitsa-check src/main/java/org/slavicmyths/maslenitsa/MaslenitsaMesh.java docs/design/maslenitsa/MaslenitsaMeshCheck.java` then `java -cp build/maslenitsa-check org.slavicmyths.maslenitsa.MaslenitsaMeshCheck`. Test source added; execution not yet verified.

## Standalone acceptance, 2026-12-01
Java 21 standalone compilation and check PASS: 241 identical bones, 360 frames, 1,105,680 quads; shared sleeve/skirt seams, sleeve volume (opposite ring vertices >4.5 model units), finite geometry and scale. The local copies matched Git blob IDs before the two tested fixes. Narrowed concealed pelvis boxes to eliminate protrusions observed on actual Java mesh preview. Verified final tested blob IDs: mesh `913da52cac81dd9a6d170e5202d4830662a7432a`; check `7a62af190cb60558e0092dee9339e62fef078f81`.
Reproduce preview with `python docs/design/maslenitsa/render_java.py` (Java 21, numpy, matplotlib, Pillow). It compiles and executes the same Java mesh, exports faces via Dump, renders three forms, three poses, and an animated GIF. Outputs `build/maslenitsa-preview/`. Python preview is not a Minecraft screenshot. Full NeoForge compile, client visual inspection, actual game performance and combat remain NOT_RUN. The original owner-approved cloth comparison remains in the chat; Java previews are reproducible from this branch.

## 2026-12-02 — in-game feedback correction
Old preview branch was mistakenly based on ocean-rewards. Corrected by porting only Maslenitsa's files and its single registration line to znakharstvo/brewing commit 459e821cac89f8edba99d52e6157261cbbfbc2ce; previous branch retained as reserve. Removed all overlapping torso, belt, collar and embroidery boxes; bodice is one connected mesh, its waist ring is shared with skirt. Sleeve-covered arm boxes no longer render; crown is an extruded colored arch with no overlapping panels. Scalp is a full fitted shell with temple and rear coverage, nine continuous tapered articulated locks. Same 241 bone names retained, adjusted hair root placement. Full client verification pending; screenshot reported z-fighting and bald patches, no claim of in-game resolution yet.

Scalp refinement: cap reaches full cross-section above head cube, covers square corners; neck opening and sleeve cuffs are closed, ribbons have continuous surfaces. Added regression checks for shared bodice/skirt waist and absence of old overlapping clothing boxes. New regression checks not executed here; prior 360-frame PASS applies only to original commit, not this revision.
