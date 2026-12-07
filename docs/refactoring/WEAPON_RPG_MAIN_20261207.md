# Weapon and RPG architecture on main

Start: `main` at `bc738434b` after REPO-CLEANUP-01; fast-forwarded through `d61e3e0b3` before publication. Owner scope: item systems and RPG. No build, GameTest, new test or Minecraft launch in this stage.

## Weapon inventory and ownership

- [x] Recount the 172 logical IDs on main: 102 regional/base typed definitions and 70 fallback IDs before this slice. The old 100-ID lexical fixture minus 30 completed base definitions gives the exact 70 IDs.
- [x] Classify the 70: 61 registered native weapons, two ammunition (`bone_arrow`, `basilisk_spear_arrow`), five shields (`gift_ilya_shield`, `nine_mor_shield`, `perunite_shield`, `retainer_shield`, `ward_shield`), one paired offhand (`lomeya_hammer_offhand`), and one multitool (`chud_multitool_axe`). Existing typed `zhelva_shield` is also marked as a shield.
- [x] Give all 61 native weapons a typed identity in `NativeWeaponSpec`. Their existing item/skill classes remain the sole owners of damage, ability timing, costs, NBT and behavior. Rarity is read from the registered item, not copied into a second balance table. The catalogue now has 163 typed IDs and nine deliberately role-only entries; no ordinary weapon remains unclassified.
- [x] Use typed native IDs for 25 HUD entries and for the eight default-component durability overrides/three reach IDs. The eight durability values remain in `WeaponDefaults` and native item constructors now read them rather than repeating literals. Frost, Night, Morovoy, Gneteya and Nine Mor HUD deadlines now share the exact persisted key owner `WeaponCooldownKeys` with execution.
- [x] Preserve the 172-ID discovery set, creative membership, registration order, saved IDs, network payloads and active input labels. Native ability execution and HUD fallback remain in their original owners.
- [x] Static/source checks after final edits: `CreativeCatalog` plus non-creative IDs and specs yields 172 unique IDs, 163 typed, nine non-weapon role-only, zero unclassified ordinary weapons; eight durability override values match the prior literals. `git diff --check` passes. Builds and runtime checks remain deferred by owner instruction.

## Canonical parameter boundaries

| Parameter | Owner |
| --- | --- |
| Regional weapon bootstrap values | Existing `<region>WeaponSpec` or base spec |
| Isolated/native weapon combat and ability values | Existing registered item and skill owner; `NativeWeaponSpec` carries identity only |
| Eight tier-overwritten native durability defaults | `WeaponDefaults.DURABILITY`, read by registration and component modification |
| Native rarity and default attributes | Registered item components via `RegisteredWeaponCatalog` |
| Independent cooldown saved keys | `IndependentCooldownState` |
| Frost/Night/Morovoy/Gneteya/Nine Mor saved deadline keys | `WeaponCooldownKeys`, referenced by execution and HUD |
| Legendary extra action cooldown/input/icon | `LegendaryAbilityCatalog` |
| HUD presentation and saved-key lookup | `WeaponHudCatalog` and regional HUD adapters |

No additional generic ability engine was introduced. A remaining architectural boundary is that a few native item classes are physically located in boss/region packages; moving those source files requires entity-side ownership review and is not needed to find their public weapon definitions. `MorovoyStaff` references `MorovoyRaven`; `FrostSkills` references FrostHazard/FrostShard/PlayerDouble; `NightCombat` references NightBlade/NightRaven. These are execution hooks owned by item skills and kept in place while entity code changes in parallel. The [weapon package index](../../src/main/java/org/slavicmyths/content/weapons/README.md) lists the native item owners.

## RPG inventory and code slice

- [x] Three base classes: `druzhinnik`, `vedun`, `razboinik`; first/second specializations at levels 10/25, twelve level-40 ultimate definitions. All skill ranks, cooldowns, duration, range and power live in `ClassDefinitions`/`ClassUltimates`; effective modifiers live in `ClassBalance`.
- [x] Persisted player state remains under `SlavicPaths.Class2`; legacy migration, rank, active/passive slot, XP and cooldown keys remain in `ClassState`/`PathData`. No NBT key or network payload ID changes.
- [x] Server execution remains in `ClassRuntime`/`ClassUltimateRuntime`; client screens, key mappings and HUD remain in `client/Class*`; `ClassNetwork` validates intents and `RpgNetwork` syncs the presentation tag. Existing legacy activation payload remains supported.
- [x] Make the rank arrays in `ClassDefinitions.Skill` defensive copies so callers cannot mutate the canonical balance table. Route branch multipliers through `ClassBalance.branch` and isolate equipment modifiers in `ClassEquipmentPolicy` without changing the order of the armor and accessory adjustments. Passive trigger duration/cooldown and two ultimate ranges/healing now read their existing definitions instead of repeated literals. Static comparison: all 49 skill, evolution and branch definition rows are unchanged.
- [x] Centralize eleven transient RPG NBT keys shared by skill execution, events, trial accounting and XP credit in `ClassRuntimeStateKeys`. Preserve every persisted key string and its existing consumer/writer pairing.
- [x] Put the next-rank level requirement in `ClassLearningRules.requiredLevel`; server eligibility and both class-screen explanations call the same rule.
- [x] Name the eight stable class network action numbers in `ClassNetwork`; client senders and server dispatch now share one wire-action owner. Packet field order, registrar version and numeric values are unchanged.
- [x] Give the level-40 mastery gate one owner, `ClassDefinitions.ULTIMATE_LEVEL`, used by trial eligibility, selection, activation and the mastery screen.
- [x] Reuse the same Lomeya HUD slot lists for the main and paired items, preserving the existing display mode for each. Read Shadow Pact and False Ambush activation range from their existing ultimate definitions.
- [x] Separate common ultimate feedback, particles and sounds into `ClassUltimatePresentation`; the action runtime keeps its state, combat and timing. Existing translatable messages and visual parameters are unchanged.
- [ ] CLASS-REWORK-01 numerical changes await owner approval of [the proposal](CLASS_REWORK_01_PROPOSAL.md). Existing balance and skill behavior remain unchanged.
- [ ] Build, offline checks, GameTests, client/server visual acceptance and multiplayer/save reload remain NOT_RUN under current instruction.
- [x] Audit repeated ultimate values against `ClassUltimates`: snapshot definition range/power in each active action and use them for Earth Thunder impact, Unyielding Flurry splash, Sacred Circle and Living Wall defense, Banner/False Ambush attack boost, and Shadow Pact impact. Current numerical values remain 4/9, 2.5/0.4, 5/0.20, 4/0.30, 10/0.10, 8/0.10 and 12/10 respectively. The Banner's 8% defense reduction, its 10-block candidate scan, and Shadow Pact's 2.5-block impact area are phase-specific literals; they are not merged with the definition power/range.
- [x] Construct prepared-skill NBT keys through `ClassRuntimeStateKeys.armed` in both activation and hit/projectile consumption; the existing `ClassArmed_<skill>` strings are unchanged.

## Direct dependencies retained for ownership review

`ClassRuntime` still uses rune item categories and a thrown-net entity, `ClassXpService` checks spirit protection, and `ClassUltimateRuntime` consults military guard hostility and combat targeting. These are narrow game-rule calls; moving their implementations is outside this item/RPG slice. `ClassEquipmentPolicy` now contains the direct class-to-armor/accessory adjustment calls. No boss, mob, AI or worldgen source was changed.
