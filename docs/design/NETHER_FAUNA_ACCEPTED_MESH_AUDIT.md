# Audit of previously accepted ordinary Nether species
Preserved existing design, texture dimensions, joint pivots and UV coordinates.
| Species | Cuboids | Triangles, base | Sampled poses | Same-facing coplanar overlaps before → after |
|---|---:|---:|---:|---|
| coal_crawler | 50 | 600 | 25 | 7 distinct part pairs → 0 |
| ash_spirit | 14 | 168 | 33 | 0 → 0 (unchanged) |
| sparkling | 10 | 120 | 17 | 2 distinct part pairs → 0 |
| rootling | 29 | 348 | 37 | detected limb, branch, bark pairs → 0 |
| navya_wisp | 8 | 96 | 21 | 0 → 0 (unchanged) |

The old accepted Cinder and Navya models retain their authored cubes and intentional masked emissive render layer. The base geometry counts exclude the existing second glow pass. Sub-pixel local cuboid offsets were adjusted for coal_crawler hot tips and coal plates, sparkling gold core and rootling forearms, fingers, leg/knee, bark ridges and branch fork. No texture, part dimension, animation pivot, server attribute, AI or sound change. The offline sampled calculation models current source pose formulas (approximate floating-point evaluation, not Minecraft renderer). Only overlaps with matching normal and positive projected area were counted; opposite-facing interior contact is intentionally excluded. No runtime FPS, audio, hitbox, compiled client or exhaustive animation claims are made.
