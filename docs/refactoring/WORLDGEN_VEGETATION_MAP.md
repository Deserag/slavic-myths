# Vegetation architecture

Baseline: fa5f393e0c890806691d5bfce91614d84f35d61c. Native feature/modifier JSON unchanged. Do not mix tree-generation refactoring with new species, density, fruit chances or inventory changes.

| Family | Plan owner | Placement owner / distinct policy |
|---|---|---|
| 10 woodland species + giant pine | wood/TreeShape | WoodlandFeature; sapling/natural and giant soil checks, water/frozen-water restrictions, replaceable blocks, hanging order |
| 4 swamp silhouettes | swamp/SwampTreeShape | SwampNatureFeature; swamp-only, water depth, root/soil allowances, preflight then writes |
| Navya 3 tree sizes | navya/NavyaTreePlan | NavyaTreeFeature and NavyaNature; same size roll, safe writable/resident cells, world border, separation of logs in 26 directions |
| Black Cinder 3 dead-tree silhouettes | blackcinder/CinderTreePlan | CinderTerrain; chunk-centered preflight and persistent leaves |
| Apple | garden/AppleTreeShape | fixed logs/canopy/fruitable mask, anchor regrowth, natural vs sapling stage |

Shared six-face BFS belongs to world/vegetation/LeafConnectivity. It accepts the existing shape-specific coordinates and directions; it does not prescribe growth rules. Do not replace different placement policies with one broad replaceability predicate. Do not apply generic BFS to giant pine's special distance formula, Navya/Cinder leaves or Apple leaf metadata.

Verification: 2432 baseline/current ordered plan hashes, including log axes, leaves, hanging order, Navya weathering and woodland caller RNG. Separate 12-roll Navya size test. Direct javac consumers updated. V1 new CI pending; actual sapling/worldgen, block placement, chunk boundaries and performance not measured.

Next: validate V1; review native vegetation/feature wiring and distinct placement lifecycle, then proceed to structure placement/search/template architecture.

- V1 final CI 47559369723: ordered plan/RNG parity, Navya roll parity, static gates and clean build PASS. Actual placement and game runtime NOT_RUN.
