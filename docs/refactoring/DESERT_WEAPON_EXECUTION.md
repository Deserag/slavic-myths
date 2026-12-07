# Desert weapon execution block

Compared with catalogue checkpoint `3437bd70a`, the item adapter now owns item construction,
public input validation and native hooks. `DesertWeaponSkills` owns delayed pulses, skill
execution, ranged volleys and logout cleanup. `DesertWeaponState` owns the held-stack mirror.
`DesertWeaponSpec` and `DesertAbilityTuning` supply damage, range, cooldown and effect parameters;
particle sampling and visual placement remain in execution. No entity implementation changed.

The native Mirage bow retains its separate slot convention (Shift+LMB slot 1, Shift+RMB slot 2),
including ammunition-free special projectiles. Existing generic legacy Mirage routing is kept.
Delayed pulses still run before held-item detection, survive item swaps, reject invalid owners
and dimensions, and are cleared on logout. Saved keys and clock source are unchanged.

Regression: four exact original server bodies reconstructed; 22 tuning values checked.
Build passed. Server 49/51 GameTests passed; only the same two unrelated trophy tests fail.
New actual tests cover scorpion immediate/delayed damage, repeat rejection, cooldown, item swap,
modifier rejection and Mirage volley/pierce count/cost/slot protocol. Both new tests also passed
against unmodified baseline `0e31bb992` (the baseline retains its previously recorded stale
weapon fixtures and trophy failures). No claim that the full suite is green.
