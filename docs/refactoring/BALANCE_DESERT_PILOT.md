# Balance source inventory — pilot 02: desert weapons
Baseline: 59f2488 / 2026-12-05.
DesertWeaponSpec is a pure Java catalog with 12 existing IDs and explicit rank/damage/cooldown data. Registry order and actual item constructors remain in ModItems; do not change resource IDs or registry references. This is a static-bootstrap pilot, not a reloadable balance system.

| Consumer | Source after pilot |
|---|---|
| DesertWeaponItem membership | DesertWeaponSpec.byId (case sensitive, null safe) |
| DesertWeaponItem and MirageBowItem cooldown key | DesertWeaponSpec.cooldownKey |
| WeaponSkillHud (22 desert references) | DesertWeaponSpec.cooldownKey, not combat item class |
| Native Mirage bow base damage | DesertWeaponSpec.MIRAGE_BOW.baseDamage (26) |
| Mirage volley | MIRAGE_ARROW (12 HP), MIRAGE_VOLLEY_COOLDOWN_TICKS (160) |
| Mirage piercing shot | MIRAGE_BOW.shiftRightDamage (44 HP), MIRAGE_PIERCE_COOLDOWN_TICKS (300) |

Legacy cooldown key protocol CD_desert_<id>_<slot> stays byte-for-byte identical; Mirage slot 1 is Shift+LMB (not ordinary RMB), slot 2 is Shift+RMB. Hala uses IndependentWeaponCooldowns and is deliberately not merged into this key protocol. All 12 IDs, rank, damage and existing cooldown values locked by offline test. Registry IDs remain literal in ModItems pending tooling dependency review. HUD labels/icons, attack dispatch, tooltips, draw/release, server-authority and save data are not changed. Other inline attacks and tooltip text still need audit; do not silently rebalance to match design values. Next: map individual action definitions by weapon and distinguish effective damage from tooltip/catalog metadata.
