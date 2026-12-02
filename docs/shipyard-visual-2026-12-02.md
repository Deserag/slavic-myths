# Shipwright workbench: actual Minecraft preview — 2026-12-02

A real block model and real ShipyardScreen, not generated concept art.
Registry IDs, crafting recipes and server transaction actions are preserved.

## Changes

The block now has four timber legs, dark metal corner straps, an open lower
shelf with timber, a pixel blueprint, a ruler, a carpenter plane and folded
blue cloth. It occupies the original block footprint. noOcclusion preserves
the support block face visible between the legs. The inventory model inherits
the same geometry. Most surfaces use vanilla textures; the new blueprint is
a 64x64 pixel texture shipped in the resource pack.

The actual screen has fixed wood/parchment colors, metal frame corners,
three named sections (Постройка, Оснащение, Оформление), a visible catalogue
of hull classes instead of previous/next arrows, existing dimensions and
costs, and vanilla-style beveled inventory recesses. Existing slot coordinates
and server action IDs are unchanged. Оформление currently contains an explicit
unavailable notice; no appearance transactions were fabricated.

## Reproduction

`./gradlew.bat runShipyardPreview -Pocean26ClientProbe --offline`

The opt-in probe expects saves/SHIPYARD_PREVIEW under the isolated directory
run-shipyard-preview-20261202. This task used a COPY of the disposable flight
GameTest world, never a player save. It builds a small dock and the real block,
positions the test player by server code, opens the real menu by server code,
and saves shipyard-block.png and shipyard-screen.png with Screenshot.grab.
No CUA, desktop input or mouse/keyboard automation is used. Volume is 10%.
The ordinary movement probe is disabled only during shipyard.preview.

Validation: full build passed; real client preview marker and final screenshots
are recorded beside this report. Visual review caught and corrected a missing
vanilla texture reference, support-face culling and invisible inventory grid
borders. No ship movement or flight mechanics were changed in this patch.
