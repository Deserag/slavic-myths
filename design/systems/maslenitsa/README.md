# Maslenitsa — ritual flame prototype V1 (#551, parent #550)

Owner selected design direction #1 on 2026-12-01. This is a **review prototype**, not an accepted production asset. No gameplay Java, registry, ritual, rewards or other boss changes.

## Reproduce
Python 3 + numpy + matplotlib + Pillow:
```sh
python -m pip install numpy matplotlib pillow
python design/systems/maslenitsa/prototype.py
```
Outputs beside script: form1_views.png (front/side/back/3-4), anatomy.png (unclothed geometric rig without surface layers), forms.png (three geometry states), rig_motion.gif (28 frames at 100ms), idle_motion.gif (24 frames at 140ms), rig.json (one shared bone tree, three cuboid lists).
Source SHA256: 45cd9d535229867e2c6ed42e51c41bd7d6a374b5f5dbb5a75b1e7405b21f729f.
 
## Geometry and animation contract
Y up, +Z front, 16 units/block. Body approximately 104 units high; crown adds height. Parent-local rotations compose in hierarchy. 241 common bones (including many secondary cloth/hair nodes); 475/410/349 cuboids in states I/II/III. Independent pelvis, lumbar/mid spine, chest, neck/head/jaw, clavicles, elbow, forearm twist, wrist, fingers, thighs, knees, ankles, 12 articulated skirt chains, 9 hair chains. Crown and clothes physically disappear in states II/III; active geometry changes but rig identifiers and pivots stay identical. Preview attack uses interpolated key poses, wind-up/contact/follow-through/recovery, with ground-height correction; **not** IK, collision-aware cloth, full walk cycle, final animation, texture or emissive implementation. Burning and ash geometry currently uses opaque colored boxes only; smoke/flame rendering remains pending. Face and costume detail remain provisional. Review silhouette and joint motion before Java port.

## Evidence
PASS: Python render generation, all three rigs exactly equal (assertion), positive cuboid dimensions and valid bone references, sampled transforms produce six faces per cuboid, GIF 28 frames. NOT_RUN: Minecraft build/runtime, actual in-game rendering, multiplayer, final visual acceptance. No claim of release readiness. Baseline feature/ocean-rewards-completion-20261120 @ 18a6314bfef6fdebe0f16bf3126285a967e27b1f; isolated prototype branch, no merge. 
