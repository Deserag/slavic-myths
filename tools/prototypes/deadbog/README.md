# Dead Bog — living trees V2

Offline Python prototype, not a Minecraft model or runtime implementation.

```sh
python -m pip install numpy pillow
python tools/prototypes/deadbog/prototype.py ./deadbog-renders
```

The deterministic source produces three JSON cuboid geometries (normalized Y-up coordinates and block scale), six transparent PNGs, three awakening GIFs, and a comparison PNG. The same geometry is interpolated between dormant and active forms. Awake-only eyes and heart are absent while dormant. Counts from the executed V2: cursed 258, willow 694, boss 841. Nominal awake heights: 5, 9, 20 blocks. Root counts 4, 6, 8. This is a geometric concept: no collision, Minecraft UV atlas, skeletal runtime, locomotion/attack animation or phase-III breakage implemented. Counts are not an approved runtime rendering budget. The regenerated images are not exact copies of the original AI references; visual approval remains pending. Generated outputs can be reproduced locally, not committed to avoid adding large binary files. Source SHA-256: 33891cf4895fdd03f2a75436b9d991b38a9386a0d000799c9097f7a733c3049f.

Design and implementation order: ../../../docs/design/deadbog/CONCEPT.md. Biome first, mobs later.
