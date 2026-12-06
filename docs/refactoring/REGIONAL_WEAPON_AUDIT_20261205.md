Later catalogue/desert/infernal blocks are documented in WEAPON_CATALOG_STANDARD.md,
DESERT_WEAPON_EXECUTION.md and NETHER_WEAPON_ARCHITECTURE.md. Counts below describe the earlier checkpoint.

# Regional weapon architecture — verified checkpoint

Baseline: 0e31bb992. Branch: refactor/weapon-architecture. Scope is weapons only.

## Winter execution and saved protocol

WinterMeleeSkills, WinterPairSkills and WinterLegendSkills now own server execution.
Item adapters retain construction, enchantment behavior, tooltips, held-instance validation,
public enums/constants, staffMode, axesInFlight, bladeHit and event adapters.
No mechanics class depends on the item adapters. Paired axe flight lookup is passed into
execution once; spin keeps its dimension-local clock, while player cooldowns keep overworld time.
WinterWeaponSpec owns all base cooldown durations for all four actions, including queen modes
and Kalin. Existing accessory modifiers remain at the same call sites and retain ordering.
WinterWeaponState owns the additional flurry, spin, silence, Kalin and arrow saved keys.
Public legendary damage fields remain compile-time aliases to WinterAbilityTuning.

## Nether definitions

NetherWeaponSpec owns six IDs, bootstrap damage/speed/durability, skill cooldown and charge timing.
NetherWeaponRules retains the public API, old unknown-ID defaults and null rejection.
Constructors and default-component modifications now read the same values. Stack deadline keys
are shared by server and HUD without renaming them. Native charge behavior is unchanged.
Other infernal effect tuning remains to migrate; this checkpoint is not completion of all weapons.

## Marine mirror

MarineWeaponState owns mirror keys. The mirror preserves exact legacy NBT output, including
numeric tag types and missing zero values, and avoids writing the item component when unchanged.
The server still owns state; the player's dimension-local clock is unchanged.

## Creative weapon metadata

Only weapon rows changed: retired storm_harpoon_ammo is marked hidden/legacy_alias (AMMO already
aliases storm_harpoon); missing registered neveya_scythe is added next to boss-material weapons.
No registry removal, ID migration, recipe, model, sound or balance change.

## Verification

Production build tasks passed. Winter pure contract: 385 assertions. Winter tuning: 36 exact
values and five original source bodies reconstructed. Winter NBT mirror: 40106 assertions.
Marine mirror: 40000 differential assertions. Nether definitions: 45 value assertions plus ID/key checks.
Steppe: metadata 765, tuning 123, queue 17, state 40012; resource/boundary gate also passed.

GameTests: 43/45 passed after updating stale weapon fixtures to the current input routes and
correct shaped-recipe 4x4 placement. Expected counts follow current unchanged resources: 38
armorer weapon recipes and 22 crafting part recipes. Scythe is exercised through LEFT_CLICK,
Kalin through RIGHT_CLICK and the player ledger; Likho rejects offhand and is tested in main hand.
Short sulitsa release is checked against its existing immediate release contract.
All ten winter actual-damage cases passed on baseline and migrated source. All four winter inputs,
mode routing, forged modifier rejection and two-player cooldown isolation passed.
Two remaining failures also occur on baseline: multipartentitycontractallstates and
trophynativeplacementandupperremoval. No trophy block production code changed. Overall GameTest
command is FAIL, not a fully green acceptance run.

Client probe: 75 frames of 25 weapons, GUI scales 1–3; 161 then-visible weapon entries were
registered and had resolved names/tooltips, with no duplicate IDs. Retired catalog entry was
corrected before the successful probe. Neveya row was added afterward and needs the next probe.
Four selected frames were inspected for visible models and HUD layout. This is not exhaustive
animation, multiplayer-client or every-skill visual acceptance. Final execution extraction was
server-tested after this client run; subsequent client run will cover the final source.

## Shared files

WeaponSkillHud: only regional weapon saved-key reads. build.gradle: one opt-in weapon mirror
regression task. Architecture workflow: weapon regression steps only. creative_catalog.tsv:
two weapon rows only. No world generation, structure, creature or boss AI code changed.
