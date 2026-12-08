# Equipment test sweep — 2026-12-08

Branch: `проверка`. Checks were written before the first runtime sweep; gameplay changes followed the failing runs.

## Verified

- Weapon GameTests: 57 executed. Both new Veles staff tests now pass. The full suite still reports three unrelated failures listed below.
- Rare weapon GameTests: 16/16 pass after correcting the disorientation target rule and the stale two-stack bleed expectation.
- Accessory GameTests: `runAccessories278Checks` passes; covers the 193-item catalog and runtime scenarios.
- Rune offline checks: rework 398, foundation 75,066, armor runes 173, rare runes 20,491 checks pass.
- Weapon presentation: 172 logical weapons, 245 models, 141 item textures and 185 HUD icon routes pass resource checks. The steppe Veles summon now has its own icon. This checks presence and basic image validity; visual taste still needs an in-game review.
- Weapon input: 102 catalog IDs pass static input checks. Legendary skill checks cover 19 action slots, 30 unique PNGs, and RU/EN text.

## Remaining failures and limits

- `runWeaponChecks`: `baseweaponregistereddefaults` constructs new items after registries are frozen; `trophynativeplacementandupperremoval` rejects `NINE_MOR_SERPENT`; `multipartentitycontractallstates` reports a missing Morovoy raven head entity state. These predate this sweep and concern the existing test fixture or trophy/entity direction.
- `runArmor287Checks`: 26/28 pass. Two tests require `docs/implementation/armor287-20261026/catalog.json`, which is absent from both this branch and `origin/main`.
- `runMarineArmorTests`: test sources do not compile against the moved production classes. This suite could not be evaluated.
- `weapon_tooltip_style_check.py`: stale historical membership expectation. No gameplay failure established from this check.
- No client-side screenshot or hands-on balance judgment was automated. Icon quality and combat balance beyond the exercised assertions remain for playtesting.
