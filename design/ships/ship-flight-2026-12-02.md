# Native ship flight — 2026-12-02

Working branch: fix/ships-modular-length-20261201. Native palette implementation;
no Sable API integration and no rejected ship implementation imported.

## Behavior

Modular vessels carrying the existing infernal_furnace can enter AIR mode.
At the helm: W/S and A/D retain their meaning; jump (Space by default) rises,
sprint (Ctrl by default) descends, Shift dismounts. Releasing lift holds altitude.
Only the real first passenger can issue lift commands; input expires after 10 ticks.

Maximum forward air speed is 0.90 blocks/tick (18 blocks/second), versus water
caps 0.30 and 0.72 for the IV. Damage still reduces attainable air speed.
Rise cap is 0.12 blocks/tick; descent cap 0.08; vertical acceleration 0.008.
Reverse remains capped at 0.10. A powered descent can return to WATER at the
original waterline if the complete existing water clearance check succeeds.

One infernal_coal supplies one unit of flight energy. Baseline consumption is
one unit / 1600 ticks, with 1.5x consumption when commanding ascent. Cached
size factor = max(1, sqrt(width*length/77)) *
(1 + .15*(decks-1) + .1*cabin + .1*bridge) + attached block mass/100.
Inventory contents are excluded. Sail reduction is min(.35, sum(tiers)*.035)
multiplied by assembled rig integrity; it applies only during horizontal travel.
Configuration is evaluated on entry into flight, then saved. No flight mass
or sail scan is performed every tick. Fuel and collision handling remain server-owned.

Detached infernal furnace menus use their existing three slots. Fuel is consumed
from slot 1 and persisted through the existing container cache. A downward,
enabled hopper directly above the furnace transfers one coal every eight ticks;
a chest/barrel directly above that hopper replenishes it. Existing construction
restrictions still apply: stacked cargo is currently supported by the IV layout.
Generic moving hopper menus and arbitrary hopper networks are not implemented.

On exhaustion, horizontal motion stops and controlled descent begins. The
highest MOTION_BLOCKING height under the conservative rotated hull rectangle,
including added blocks, sets a contact anchor. Descent stops at contact + 2.
If already below that margin (e.g. one block), it holds height rather than
forcing the hull upward or lowering it further. Unloaded columns freeze descent.

Air movement validates the continuous swept prism of the entire palette and
three blocks above each palette voxel for crew headroom, with an angular arc
margin. This is intentionally conservative: empty corners and space above
masts can stop the vessel earlier than the visible wood would. Missing chunks,
world border, build limits and solid collisions reject movement. Flight does
not place or erase world blocks. In-air packing and structural edits are
blocked; descending to water restores the existing edit/packing path.

AIR height, vertical velocity, cached rate, sail assistance and remaining energy
are saved with the moving body. WATER v1 payloads remain readable. Crew carry
uses the old height when identifying contact, then applies the vertical delta.

## Verification

- Flight GameTests in a separate disposable directory run-ship-flight-20261202:
  kernel gaps 10/5/3/1, real block under hull edge at each gap, fractional-height
  collision, blocked ascent and crew headroom; powered body ascent and NBT
  round trip; real entity with captain/free crew, exact one-coal consumption,
  unpowered horizontal stop and no airborne materialization.
- Final flight run: 4/4 passed, including fractional water landing and malformed AIR NBT rejection.
- Existing Ocean26 regression: 33/33 passed; IV damage regression: 9/9 passed; build passed.
- Logs: work/ship-flight-tests.log and work/ship-flight-regression.log, work/ship-flight-iv-regression.log.

Limits: no CUA or player saves used. Client visual/input acceptance, real
multiplayer, on-disk server restart of AIR ships, moving hopper chain acceptance,
Create/Sable coexistence for this patch, and FPS/TPS/network load acceptance
remain unverified. In-memory NBT round trip is not an on-disk restart test.
