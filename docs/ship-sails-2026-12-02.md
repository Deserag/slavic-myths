# Ship sail customization — 2026-12-02

Scope: current modular ships, in the existing approved shipyard appearance UI.
No rejected historical ship implementation was imported.

## Player workflow

Верстак корабела → Оформление → Паруса. Select all sails or an individual mast,
one of 16 vanilla dye colors, Прямой / Треугольный / Разрезной, and a size.
Small ships allow I; medium I–II; large and huge I–III. Existing sail tiers
supply actual dimensions, propulsion and cached flight sail assistance.
Color and decorative shape do not add thrust.

Make a banner using the vanilla loom, insert it into the new banner slot,
choose Узор со знамени and apply. Native registered banner pattern layers
are copied, including their colors; recoloring the cloth preserves the symbol.
Importing a plain banner clears symbols. Preview and world use the same
native banner atlas and cloth geometry. Each mast can retain its own look.

Survival charges one corresponding dye per recolored mast, one white wool
per changed shape, normal module costs for size changes, and one banner
only when its copied pattern changes. Creative is free. Unused templates
return on closing. No material refunds for downsizing.

Refits support packed ships and a nearby stopped unoccupied modular ship.
Server validates registry IDs, mast/class bounds, materials, occupancy,
open cargo and obstruction before committing. Failed actions leave cargo,
ship and payment unchanged. Sail state survives item/entity NBT, movement,
saving, loading and parking. Absent appearance data defaults to white/straight.
Network protocol is 2.6.5; server and client must use matching builds.

## Verification

- Four sail GameTests: serialization/per-mast isolation, actual banner and
  survival transaction, all class/type geometry and tier bounds, placed
  obstruction/refit with cargo and detach/save/load/park preservation.
- Existing Ocean26 regression: all 33 required tests passed.
- Offline build passed.
- Separate client fixture exercises actual shipyard buttons, server application,
  client synchronization, and placed-ship rendering in its disposable world.
  No OS input automation or user saves used. Volume 10%.
- Final rendering uses culled alpha-cutout faces on each side so opposite-side
  pattern layers cannot show through or occlude the visible symbol.

Evidence: [shipyard-sails.png](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/ship-sails-20261202/shipyard-sails.png) and [ship-sails-world.png](https://github.com/Deserag/slavic-myths/blob/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/ship-sails-20261202/ship-sails-world.png).
These are actual Minecraft screenshots. Full multiplayer/load/FPS acceptance
and owner visual acceptance are not claimed.

Commands used:

```powershell
.\gradlew.bat runOcean26Checks build -Pocean26Check -PshipSailCheck --offline
.\gradlew.bat runOcean26Checks -Pocean26Check --offline
.\gradlew.bat runShipyardPreview -Pocean26ClientProbe -PshipSailPreview --offline
```

The first client world shot revealed opposite-side pattern interference;
it is not final evidence. A subsequent client run stopped without a result
marker and is recorded as incomplete, not passed. The fixture now captures
exceptions into its result marker. Final screenshot evidence is taken only
from the completed cutout-renderer run.

Rendering follow-up: Material.renderType caches its first caller's pass.
Sail rendering therefore wraps the native atlas sprite around an explicitly
selected entityCutout buffer, avoiding the shared Material pass cache.
The disposable fixture also removes prior untagged preview actors in its
own scene before placing one new ship, preventing overlapping animation.


> 2026-12-15: original captured frames are archived at the immutable source snapshot [4ab60e5](https://github.com/Deserag/slavic-myths/tree/4ab60e53cb48388347aa67f8bd339b323f3d0ca9/docs/media/ship-sails-20261202). Result JSON/text and scope limitations remain in main; this historical capture is not new QA.
