# New boss trophy heads — first implementation

Eight placeable trophies, 32px inventory sprites rendered from the same cuboids, original 64px material atlas. Geometry is divided into block-local models with greedy visible-face meshing. Only cell 0 drops the item. Existing trophies are deliberately not replaced in this commit because their saved multi-block states and animated renderers require migration checks.

- ant_queen_head: 2 × 2 × 2
- black_hyena_head: 2 × 2 × 2
- steppe_jackal_head: 1 × 1 × 1
- skarapeya_head: 2 × 1 × 2
- indrik_zmey_head: 2 × 2 × 2
- basilisk_head: 2 × 1 × 2
- aspid_head: 2 × 2 × 2
- great_sky_whale_head: 3 × 2 × 2

Jackals are a nine-member encounter, not a separate leader entity: exactly one head when the pack is cleared (mob loot gamerule respected). No Gorynych or Dragon Mother head. New models are static, not screenshots of the bosses.
