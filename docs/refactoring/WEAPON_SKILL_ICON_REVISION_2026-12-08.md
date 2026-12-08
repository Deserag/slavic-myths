# Weapon skill icon revision — 2026-12-08

The Lomeya hammer skill icons were the visual reference. The eight icons added in the last base weapon audit were sparse line drawings, so they have been replaced with fuller silhouettes and effects: `critical_strike`, `split_blade_mode`, `serpent_blade_wave`, `skarapeya_needle_shot`, `shadow_knife_throw`, `volcanic_flail_cast`, `karachun_scythe_swing`, and `sling_basic_shot`.

The new source artwork was generated with the built-in image tool using the Lomeya sprite as a style reference, then reduced to 32×32, quantized to 48 colors, and given binary transparency. Each icon was inspected at 32×32 and 16×16. The reviewed PNGs are now the source artwork; `tools/weapon_skill_art.py` retains their manifest and no longer overwrites them with the old line drawings.

`exportWeaponPresentationOffline` and `tools/weapon_presentation_check.py` pass: 172 logical weapons, 245 models, 141 item textures, and 185 HUD icon routes. The check verifies the eight PNGs are distinct, transparent, sufficiently filled, and use more than a flat palette. In-game aesthetic acceptance remains a visual judgment.
