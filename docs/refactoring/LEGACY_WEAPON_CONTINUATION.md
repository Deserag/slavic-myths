# Legacy weapon continuation — 2026-12-06

Baseline: 2bed181ce, refactor/weapon-architecture. Current upstream already synchronized.
The owner's latest AGENTS instructions supersede older rules and use specifications/
and design/ paths; this checkout still has the old docs tree. No branch switch or
cross-branch documentation migration was performed.

Read-only JVM query confirms 172 catalog entries, 72 typed and 100 legacy entries.
The complete per-ID literal-reference inventory is in
../../tools/refactoring/fixtures/legacy-weapon-inventory.json.
Roles are candidates, not an assertion that all matching sources own registration.

- bone_arrow and basilisk_spear_arrow are ammunition candidates.
- lomeya_hammer_offhand is a paired-item candidate; preserve automatic offhand ownership.
- Shield entries require native blocking/input and acquisition review.
- Other entries require registration/type inspection before assigning a shared definition.

First implementation family: base spears/sulitsas/throwing knives. Map ModItems factories,
ModGear tiers, attributes, repair materials, projectile ownership and native draw/use
before extracting immutable definitions. Preserve IDs, saved stack identity and damage.
Do not apply one generic ability contract to ammunition or paired items.

## Native spear / throwing dependency map

| Owner | Existing responsibility / contract |
| --- | --- |
| `registry/ModItems.java` | Canonical `spear` (stone) and `silver_spear` factories. |
| `combat/WeaponCatalog.java` | Seven material families, lazy repair suppliers, sockets and canonical ID aliases; five additional spears and fourteen throwing variants. Netherite remains fire resistant. |
| `item/ModGear.java` | Silver/perunite tier values and lazy repair ingredients; vanilla tiers remain vanilla. |
| `item/SpearItem.java` | Sword attributes, main-hand reach +1.25 blocks and server hit push. Netherite/perunite spear damage overrides stay in WeaponCatalog. |
| `combat/ThrowingWeaponItem.java` | Native use/release, server inventory transfer, creative handling, cooldown hooks, enchantment adapters and projectile hooks. |
| `combat/throwing/ThrowingWeaponRules.java` | Extracted pure melee/throw damage, attack speed, reach, release velocity and cooldown calculations. |
| `combat/WeaponProjectile.java` | Collision, owner/PvP checks, enchantment application, exact stack recovery, loyalty, NBT and synchronization; unchanged. |
| `nethersmithing/NetherSmithing.java` | Three zhara variants use the same spear/throw adapters, diamond tier and existing 1.15 throw multiplier. |
| `nethersmithing/NetherWeapons.java` | ShadowKnife inherits the native throwing adapter with its existing overrides. |
| `content/runes/RuneEquipmentPolicy.java` | Reads the retained public knife discriminator; rune compatibility unchanged. |
| `morozko/PlayerDouble.java` | Existing entity consumer of the retained discriminator and projectile API; unchanged. |
| `client/ThrowingMotionClient.java`, `ThirdPersonWeaponMotion.java`, `PlayerWeaponPose.java`, `WeaponSkillHud.java` | Existing ID/type-driven models, animation and HUD consumers; unchanged. |

Bootstrap attributes remain registration-time values. Tier lookup, supplier evaluation,
throw checks, projectile creation and side effects keep their original order in the
native item. Pure rules receive the existing tier bonus; they do not capture tier or
registry instances and introduce no reload lifecycle. No registry ID, resource, component,
NBT, network payload or ability input changes are part of this extraction.

This map identifies 21 base material weapons plus three zhara variants; it does not
reclassify all 100 fallbacks as ordinary weapons. Frozen whole-item source reconstruction
allows only seven declared substitutions (one import and six expressions). Numerical
regression uses the pre-refactor expressions and compares exact float/double bits,
including extreme inputs and release duration boundaries.

Status: full 100-ID inventory and native family dependency map recorded; the first pure
calculation boundary is implemented. Typed catalog coverage is still 72/172; the 100
fallback entries remain open. Next: immutable base-family bootstrap definitions connected
to the existing material factories, with native tier/attribute and registry parity checks.
Game launch and runtime acceptance are NOT_RUN.


## Verification — native calculation boundary

- `python tools/refactoring/run_throwing_weapon_offline.py`: PASS, 173,405 exact-bit
  differential assertions and whole-item baseline reconstruction.
- Equipment architecture, rune architecture and relocation gates: PASS; 105 historical
  class bodies and 13,054 resource snapshots preserved.
- Java 21 Gradle `build`: PASS (56 seconds, incremental build; not a new clean build).
- `verifyWeaponDefinitionCatalogOffline`: PASS, 172 IDs / 3,076 assertions.
- `verifyLegendaryAbilityCatalogOffline`: PASS, 613 assertions.
- `verifyWeaponHudCatalogOffline`: PASS, 99 IDs / 307,200 differential assertions.
- `compileWeaponCheckJava`: PASS. GameTest execution / Minecraft / multiplayer /
  visual / performance acceptance: NOT_RUN.
- New source-and-calculation gate added to the existing branch-specific equipment CI;
  remote result must be checked separately after publication.


## Updated continuation — base definitions implemented

The planned base-family slice is implemented: 21 immutable definitions wired into
existing factories; coverage is now 93 typed / 79 fallback out of 172 logical IDs.
Source reconstruction, catalog assertions and Java 21 build PASS. The native registry
fixture compiles but was not executed. The owner's added presentation/LMB assignment
and actual validation are recorded in [WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md](WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md).
The earlier 72/100 counts above are the preserved initial checkpoint. Next family:
base flails and field bows. Do not restart the completed armor/accessory/rune code stages.

## 2026-12-07 — base flails and field bows

After the combined architecture merge at `04cd7626a`, the seven material flails and
two field bows now have immutable `BaseFlailSpec` and `FieldBowSpec` definitions under
`content/weapons/base`. The canonical iron `flail` still uses the original one-argument
`FlailItem` constructor at its original `ModItems` registration position. The other
six flails retain the material loop order, tier suppliers, fire resistance and direct
multipliers 1 / 1.15 / 1.3 / 1.35. Short/heavy bows retain IDs, registration order,
durability 300/500, draw 12/26 ticks, velocity 2.4/3.6, inaccuracy 1.1/.7,
arrow damage multiplier .8/1.55, range 10/24 and pitch 1.3/.8. The native bow
constructor and boolean `heavy` API remain available.

The definitions are added to `WeaponDefinitionCatalog` after the existing 21 base
profiles, giving **102 typed / 70 fallback of 172 logical IDs** by source inventory.
Remaining fallback entries need role classification by actual registration and use;
ammunition, shields and paired items must not be forced into one weapon profile.
`compileJava --no-daemon` PASS on this code slice. GameTests, game launch, save/reload,
multiplayer and rendering remain NOT_RUN under the owner's deferred-testing instruction.
