# Znakharstvo 2D visual acceptance — 2026-12-17

All 98 handheld/consumable items use native single-layer texture models (93 generated and five handheld); no custom element geometry or model overrides. Vanilla sprite extrusion remains, as with ordinary Minecraft items. The placeable table retains its normal block model. All source sprites remain unchanged from the outline pass. Four staffs use first-person scale 0.60, third-person 0.80; ritual needle 0.46/0.48. Left/right hand rotations follow vanilla handheld conventions. These values are provisional until in-game visual acceptance.

Static source check: `node tools/znakhar_folk_art.cjs --check`.

Dedicated workflow: `Znakharstvo visual QA`, isolated client with registry-driven 99 icon entries, 17 representative items in first/third person plus offhand checks on the five tools, and three table captures (world, native menu, open recipe book). 42 frames total. Native inventory pixel test and actual screenshot receipt are checked; a capture PASS does not certify aesthetics, clipping, animations, effect quality or balance. No production Java gameplay changes, no End/Academy or other section changes. The default global inventory audit retains its scope.

Follow-up: six action screenshots (heal, cleanse, vitality staff in first/third person) are added to the 42 static captures, for 48 total. Uses the real client interaction, checks the integrated server effect and cooldown before capture. Screenshots require artistic review; particle visibility and timing are not asserted by the receipt.
