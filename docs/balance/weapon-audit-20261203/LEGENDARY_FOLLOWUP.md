# Legendary weapon follow-up (2026-12-03)
Branch: feature/boss-audit.

## Nether-forged weapon mechanics
All original melee, draw/release, throw and charged abilities are preserved. Six additional action slots are wired through the existing independent server cooldown system:
- `navya_ostroga` / `SHIFT_LEFT_CLICK`: Spectral sweep: 15 damage to up to 3 targets in front, 4.5-block range, knockback; 8 seconds cooldown.
- `navya_ostroga` / `SHIFT_RIGHT_CLICK`: Grave seal: 18 damage within 7 blocks; Slowness for 2 seconds, or Wither for 3 seconds against an already slowed target; 12 seconds cooldown.
- `shadow_throwing_knife` / `SHIFT_LEFT_CLICK`: Shadow veil: Invisibility and Speed I for 3 seconds; 14 seconds cooldown.
- `volcanic_heart_flail` / `SHIFT_LEFT_CLICK`: Molten lash: 16 damage within 6 blocks, fire for 3 seconds and knockback; 9 seconds cooldown.
- `infernal_bow` / `SHIFT_LEFT_CLICK`: Ember shot: quick shot without drawing, 9 base damage; standard arrow consumption; 6 seconds cooldown.
- `empowered_infernal_bow` / `SHIFT_LEFT_CLICK`: Ash shot: quick shot without drawing, 12 base damage and the upgraded bow's Slowness; standard arrow consumption; 6 seconds cooldown.

Both bow quick shots use the native ammo/draw/shoot pipeline and do not consume the existing charged skill timer. No new terrain editing is introduced.
The six new ability art files are **pending**: generated sheets returned unrelated status posters, not usable standalone sprites. The HUD uses the real held item's icon as an explicit temporary preview for those six slots. Do not mark visual acceptance complete until each gets a unique transparent 32×32 generated PNG and the pending entry is removed. Existing individual icons are still strictly verified.

Automated tests: see GitHub Actions for the exact commit. No client-side gameplay or visual acceptance is claimed here.
