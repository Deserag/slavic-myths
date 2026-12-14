# End boss V4 integration — 2026-12-14

Owner approved the V4 interactive preview. Both new assets were exported from that exact HTML, not approximated by a new design.

- Primordial Mor: 329 closed four-sided primitives, 1,974 quads / 3,948 triangles, 64 hierarchical nodes. Three hound heads, belly mouth, heterogeneous grafts, articulated forelimbs, hooves and arthropod leg, stitches, twelve tail links. Existing entity and skill code unchanged; new shin, paw and graft transforms extend the existing renderer's attack and split motion. No redundant head scaling.
- Mentor: removed 217 obsolete forearm/hand/weapon cuboids, retained 641 other cuboids and all 87 original nodes. Exported 678 quads (including triangulated chamfer and blade caps; 1220 nondegenerate triangles) of the accepted grip/weapon mesh. Both weapons retain their hand parent; carry poses retargeted while preserving original combat tracks, impact timings and throw path. Old weapon phase decorations were replaced by the common approved V4 shape across all forms; body/armor/tendrils retain original phases. Chain pivot and geometry translated together. White texture pass with fixed grip colors; only original non-grip emissives retain charge-dependent tint.
- Offline export checks: 329 closed oriented primitives, zero mismatched directed edges, 3,948 triangles; validation checks updated to the actual V4 schema. The original approved V4 HTML is preserved under docs/design/previews.
- No changes to server damage, stats, skills, registration, hitboxes or saving. No native Minecraft run or verified FPS claim.
