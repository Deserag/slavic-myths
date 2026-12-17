# Native weapon rune admission inventory — 2026-12-17

Evidence: [run 50030490534, accessory job](https://github.com/Deserag/slavic-myths/actions/runs/50030490534/job/154226676830), artifact 17104439881, SHA 8ac6a1f123f8afe70807b362c44a0f679444e709. Full console.log contains one WEAPON_LOADOUT_COMPAT JSON line per registered ID and WEAPON_LOADOUT_COMPAT_COMPLETE. This checks native admission, not activation of every rune.

- 199 total IDs: 189 WEAPON, 6 SHIELD, 2 AMMUNITION, 1 TOOL, 1 PAIRED.
- 40/189 WEAPON IDs have empty category, zero nominal slots and no compatible runes. All 40 have explicitNoReforging=false. 149/189 have at least one admitted rune.
- 2 End support relics have intentional zero slots per docs/design/END_RUNES_V_IMPLEMENTATION.md (support relics get none).
- Remaining 38 require family-specific contract review. A weapon role alone does not establish a right to sockets: support, healing, paired and unusual skill weapons require design confirmation. Do not blanket grant slots or new damage bonuses.

| Family | Count | IDs |
|---|---:|---|
| BADLANDS | 12 | badlands_aspid_furnace, badlands_axe, badlands_berdysh, badlands_clay_heart, badlands_copper_crown, badlands_gold_tongs, badlands_mace, badlands_malachite_gauntlets, badlands_scythe, badlands_spear, badlands_sword, badlands_wind_horn |
| DESERT | 11 | buried_hammer, colony_scepter, desert_glass_blade, dune_mace, four_winds_fists, hala_solar_staff, lamya_weapon, quicksand_whip, sand_sling, scorpion_double_sting, stinger_dagger |
| STEPPE | 10 | div_claws, div_staff, hyena_knuckles, jackal_daggers, polkan_axe, polkan_spear, skarapeya_blade, skarapeya_gusli, skarapeya_needle, skarapeya_whip |
| WINTER | 2 | northern_beast_claws, silence_blades |
| NATIVE | 2 | fire_healing_staff, ice_healing_staff |
| MARINE | 1 | seven_seas_staff |
| END (documented exception) | 2 | end_living_star_chalice, end_sphere_choir |

Source investigation: RuneEquipmentPolicy.category() recognises native weapon types, a small list of bespoke classes, and rune_* tags; capacity() falls through to zero on empty category. no_reforging.json is empty. This explains the observation, not the intended contract for each item. Candidate next step: compare each family with approved specifications, preserve deliberate exceptions, add explicit category and capacity only when established, then rerun native anvil admission and actual combat/proc checks. No balance change in this audit.
