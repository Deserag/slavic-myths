# Cursed helmsmen — prototype V2

Owner-selected sea-encrusted pair reference. Model-only stage, not registered gameplay entities.

- Captain: 1,158 cuboids, 130 bones; about 2.28 blocks tall including headwear (target 2.30).
- Navigator: 1,091 cuboids, 146 bones; about 1.94 blocks tall (target 1.95).
- 16 units/block. Front is -Z. Independent weapon bones, hierarchical limbs, hair, coat tails, wheel and lantern.
- The navigator uses a detachable hand-thrown harpoon, not a crossbow.
- Captain parry design: 8 tick tell, 24 tick active guard, frontal weapon parry, 180 tick cooldown, optional counterattack. Design only; gameplay and animation are not implemented here.

Run `python build.py` to export the two JSON rigs, then `python render.py` for transparent renders from three views. Renderer dependencies: numpy and Pillow. Preview pixels are procedural shading, not yet the runtime texture atlas. The original source is deterministic. Review proportions, faces, garment silhouette and weapon placement before wiring animation and combat.

V2: narrower navigator shoulders and waist, revised face and long locks, captain temple hair. Paired previews share a scale and ground plane. Model-only stage.
