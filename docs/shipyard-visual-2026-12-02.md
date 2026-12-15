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


## Revision 2 after owner feedback

Replaced the standard gray button layout with custom accessible paper tabs,
icon tabs, blueprint cards and a single main action. The 600x360 composition
puts the catalogue on the left, the real 3D block palette in the center and
materials/result on the right. Only menu slot POSITIONS moved; indexes,
quick-move semantics and server transaction action IDs did not change.
The 3D preview caches the blueprint surface on selection changes, omitting
fully enclosed blocks. It uses actual production block models, not artwork.

All table materials now use mod-owned static textures with a fixed palette,
no animation metadata, tint index or random blockstate variants. Face shading
and model AO are disabled for the table; world lighting can still alter its
brightness. This does not claim invariance under arbitrary shaders/resource packs.

The preview fixture selects the medium card, records actual screenshots, then
invokes the main action and verifies the server returned a MEDIUM packed vessel.
No operating-system input or desktop capture is used. Revision 2 images are
stored separately from the first revision. Appearance transactions remain
unimplemented and are explicitly marked in their tab.


Revision 2 verification: full build PASS, Ocean26 33/33 PASS, real client PASS
(actual block, custom catalogue, 3D preview and server-crafted MEDIUM vessel).
Screenshots: docs/media/shipyard-20261202-v2/shipyard-block.png and
shipyard-screen.png; marker: preview-result.txt in the same directory.
The preview renders the physical palette; decorative fabric rendered outside
that palette is not synthesized. No production ship geometry was changed.


## Revision 3: corner flicker, typography and selector

Root cause of the corner shimmer was coplanar faces shared by timber, shelf,
aprons and metal straps, rather than animated color. Recessed overlapping wood
surfaces and removed all same-facing coplanar intersections. The standalone
`python tools/shipyard_model_check.py` reproduces the failure on revision 2 and
passes the corrected model. Removed shadow from all centered workshop text and
reset shader color after the 3D preview. The category selector is teal and shows
only Корабль (default) or Плот. No transaction IDs or ship mechanics changed.

Full build PASS; visual screenshots recorded. The revision-3 combined craft
probe returned FAIL; its initial marker is retained. The probe selected controls
by child index, which is not reliable with injected widgets. Follow-up uses
semantic control labels and will record a separate result. Actual screenshots and initial marker are in
`docs/media/shipyard-20261202-v3/`. Owner approved the current appearance in chat.


Follow-up verification PASS: label-based controls selected the MEDIUM project,
both client and server reported the built vessel, and the selector switched to
Плот. `preview-result-verified.txt` records the successful run; the first failed
marker remains as evidence of the fixture defect. Gradle now rejects a missing
or FAIL marker instead of reporting only process exit status. Production visuals
were unchanged during this verification fix.


> Архив 2026-12-15: промежуточные скриншоты [v1](https://github.com/Deserag/slavic-myths/tree/3d5bb9a4cbed8a5807eda387828fe4c19a7d25af/docs/media/shipyard-20261202) и [v2](https://github.com/Deserag/slavic-myths/tree/3d5bb9a4cbed8a5807eda387828fe4c19a7d25af/docs/media/shipyard-20261202-v2) сохранены в историческом снимке. Финальный v3 сохранён в рабочей копии.
