# Two-storey fuller sail rig — 2026-12-02

Owner requested larger, fuller sails whose dimensions follow their supporting
mast and yards, with two cloth tiers.

Small/medium new modular vessels use hull revision 5, preserving their hull
shape and deck coordinates but installing a taller mast, separate middle yard
and a narrower upper yard. Size I has a 9-block lower yard and 7-block upper
yard; size II (medium only) has 13/11-block yards. Cloth widths are 8.9/6.9
and 12.9/10.9 blocks respectively. The second size also raises the mast by six
blocks. Each cloth tier is independently pinned and has additional belly even
at rest, with the original pressure/flutter animation retained.

Existing revision-1 vessels retain their exact saved layout until a deliberate
sail appearance/size application at the shipyard. Preview and bill include the
revision-5 refit. It uses the existing atomic packed/placed transaction with
material payment and obstruction checks. Reverse migration is not offered.
Real mast/yard blocks enter the existing collision/flight assembly; dimensions
are not only a client rendering scale. Colors, banner layers and per-mast
styles remain. Existing III/IV hull/support geometry is retained; their custom
cloth uses the fuller presentation. No new propulsion multiplier is added for
decorative fullness: selected sail size still determines the existing tier power.

Protocol 2.6.6 requires matching client/server. Culling height now derives from
all configured mast heights, including a medium ship's raised deck.

Validation:
- All 5 sail GameTests passed: prior transaction/geometry checks plus separated
  tiers, physical support, size growth, volume at rest, revision-1 isolation,
  serialization, permitted one-way upgrade. Placed refit test now starts with
  an actual legacy rig and checks obstruction, cargo and detach/save/load/park.
- All 33 Ocean26 required regression tests passed.
- Offline build passed.
- Isolated actual client: PASS two-storey size-II colored rig with native banner
  layers applied through shipyard controls, synchronized and placed in world.
  Real screenshots are in the [historical snapshot](https://github.com/Deserag/slavic-myths/tree/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/ship-sails-tall-20261202). No user worlds or OS
  input automation used. Full multiplayer/performance acceptance not claimed.


> 2026-12-15: original captured frames are archived at the immutable source snapshot [4ab60e5](https://github.com/Deserag/slavic-myths/tree/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/ship-sails-tall-20261202). Result JSON/text and scope limitations remain in main; this historical capture is not new QA.
