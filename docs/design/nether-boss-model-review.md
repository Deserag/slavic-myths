# Nether boss models — final code-level review

Branch: fix-mod. Scope: the eight Nether bosses; this pass completes the three remaining models after Zharenitsa, Magma Lord, Posten, Thicket Guardian and Mytar.

| Boss | Final approach | Geometry | Offline coplanar audit |
| --- | --- | --- | --- |
| Bauk | Original design, texture, dimensions, pivots and animation preserved; minimal seam offsets | 45 cuboids / 540 triangles | 58 sampled poses, 0 overlapping coplanar pairs |
| Morova Deva | New custom mesh, opaque 128×128 atlas, independent dress folds, hair, ribbons, limbs and fingers; phased emissive eyes | 73 nodes, 57 unique closed meshes, 1876 rendered triangles; height ≈2.647 blocks before hover | 61 sampled poses, 0 overlapping coplanar pairs |
| Prince of Last Trizna | Original model, texture, dimensions, pivots and animations preserved; local seam offsets | 69 cuboids / 828 triangles | 65 sampled poses, 0 overlapping coplanar pairs |

The audits used CPU-side reconstruction of model geometry and sampled animation poses (bind, idle/movement, attacks, transitions and hit/death where modeled). They tested same-facing coplanar surfaces with positive area, not general intersections or GPU behavior. No claim is made that every possible interpolated pose is covered. Morova's initially overlapping skirt panels were separated and all 61 poses retested. New mesh uses one opaque atlas with per-face minimum light for eyes; ritual boss opaque base, translucent death/copies, no duplicate glow for copies. Existing server combat, stats and attack schedules unchanged.

Visual review: [Morova interactive preview](previews/morova-v2-viewer.html); [earlier four bosses](previews/nether-bosses-4-viewer.html); [Mytar preview](previews/mytar-v2.png). The HTML previews are approximations of game lighting and animations, not Minecraft screenshots.

Runtime status: NOT RUN. The GitHub connector was used for source changes; no local Gradle checkout or Minecraft client was available. Build, render-thread compatibility, GPU flicker, performance and owner visual approval remain unverified. No merge to main was performed.
