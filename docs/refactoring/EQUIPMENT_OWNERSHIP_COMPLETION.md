# Armor, jewelry and accessory ownership — 2026-12-06

Checkout: `D:/Модификации славянского мода/slavic-myths`.
Branch: `refactor/weapon-architecture`. Stage baseline: `5d3bac172`.
Status: assigned armor/jewelry/accessory code architecture and offline validation complete. No game launch authorized or performed.

## Result and locations

| Responsibility | Canonical owner | Compatibility surface |
|---|---|---|
| 125 accessory identities, slots and ranks in nine families | `content/accessories/AccessoryDefinitions` | Original family `Spec` types and `SPECS` views retain order and public API |
| Seven base and six marine accessories | `BaseAccessoryCatalog`, `marine/MarineAccessoryDefinition` | Existing registration facades |
| Jewelry templates, industry accessories, Sisters artifacts | `znakharstvo/JewelryDefinition`, `industry/IndustryAccessoryDefinition`, `sisters/SisterArtifactDefinitions` | Kind names/order, component codecs and power insertion preserved |
| Snow, Sisters, Steppe, Zhara and King armor; nine material definitions | `content/armor/ArmorDefinitions` | Original material/item holders and enum names retained |
| Five regional sets and marine armor | Existing pure `regional/RegionalArmorDefinition`, `marine/MarineArmorDefinition` | Single source of values retained |
| Base material registry | `content/armor/bootstrap/BaseArmorMaterials` | `ModGear` aliases preserve tool-tier-before-material initialization |
| 36 core item registrations (7 armor, 29 accessories) | `armor/bootstrap/CoreArmorItems`, `accessories/bootstrap/CoreAccessoryItems` | `ModItems` fields call a factory at each original declaration position |
| Dragon, Poloz, trophy armor and accessory construction | Owned `armor/rewards/*Factory`, `accessories/rewards/*Factory` | Original encounter/reward registrars retain IDs, holders, registration order and acquisition |
| Regional, early, exchange, boss, marine and jewelry effects/state | Per-family `*Effects`, `*State`; industry `*Persistence` | Original annotated subscribers and public callbacks delegate |
| Unique armor, boots and armor networking | `content/armor/unique`, `content/armor/travel` | Consumer imports updated; payload and modifier identities unchanged |
| Finist ring/quiver, Bauk cloak/charm, Steppe cloak, Sisters artifacts, Nether trophies | Dedicated subpackages of `content/accessories` | Original registry and client entry points updated narrowly |
| Stone-bottom charm, falling-star effects, Viy reward accessories | `accessories/marine`, `accessories/hunt`, `accessories/viy` | Item use, effects and subscriber annotations preserved |
| Two Winters inventory/use artifact and recipes, receipt storage, aura | `content/accessories/winters` | Remains an inventory/use artifact, never converted into Curios equipment |
| Ninth Life item/effect | `accessories/ninemor/NineMorAmulet`, `NinthLifeEffects` | Public `NineMorNamedItems.Amulet` subclass and original subscriber callback retained |
| Client models, renderers, colors, HUD | Existing `client` owners | Common equipment modules have no client implementation references |

There are 26 additional class relocations after the previous 105-class stage.
The tracked relocation fixture records old/new FQNs and original bodies; Git records moves.
Historical audit snapshots remain historical, including the original 105-class manifest.

## Bootstrap and state compatibility

No second item/material registry is introduced. Registrations still occur at their
original facade field/static-block positions. Core item factories receive a lazy
properties supplier: `properties()` executes within the original deferred callback,
after the same material expression. Ingredient suppliers stay lazy. `ModGear` keeps
aliases because directly replacing every reference would bypass its tool-tier init order.

Event subscribers remain on their original facades when execution is split; helpers
are not additionally subscribed. Existing priorities, callback order, cancellation,
server checks, clocks and reentrancy guards are retained. The industry night-vision
ThreadLocal is initialized exactly once; its facade alias references that same instance.
Quiver session tracking remains one weak-key map. Record-field access crossing the
new helper boundary uses record accessors with identical values.

| State contract | Retained owner/behavior |
|---|---|
| Per-family cooldowns, delayed queues, anti-recursion guards and caches | Family-local state helpers; original key literals, units, clock reads, cleanup and access order |
| Industry external night vision | Existing `IndustryExternalNV` / `IndustryNVAt` compound and recursive hidden-effect codec; elapsed duration/provenance unchanged |
| Sisters artifact component | Original component registry, list codec, power IDs/order, maximum three powers and mutation rules |
| Unique armor and Clear Sight | Existing component/NBT and payload IDs, codecs and receiver direction; client-only presentation stays client-side |
| Dragon full-set proc | Existing PathData `GorynychEquipment` / `StandReady`, same level clock and cooldown |
| Ninth Life legacy migration | Existing `SlavicNineMorNinthLifeReady`: migrate the greater old persistent deadline to PathData, then remove old key, unchanged order |
| Two Winters | `TwoWinters197`, `TwoWintersReady`, template/receipt keys and SavedData name `slavicmyths_winters197_templates` unchanged |
| Reward/equipment integration | Original public registrars and callbacks remain narrow adapters; entity reward ledgers, summons, AI and boss implementations retain their owners |

The existing mixed `BadlandsWeapons.Weapon` is an explicit ownership exception:
15 weapon kinds share this public nested input/weapon type; only CROWN permits Curios
equip. Moving all weapons into accessories would assign them incorrectly. Its exact
unchanged source token hash is frozen in `equipment-boundary-exceptions.json`.
Dedicated armor and accessory implementations have owned locations; narrow nested
compatibility subclasses remain in CombatEquipment, NetherBossItems and NineMorNamedItems.

Encounter summon services (NightCombat/FrostSkills and their entity lifecycle), reward
issuance and boss immunity predicates are integration dependencies, not duplicate
accessory implementations. This stage preserves their existing public contracts.
The other owner's entity/AI/worldgen architecture is not merged or rewritten.

## Verification

| Check | Actual result |
|---|---|
| Java 21 / NeoForge clean build | PASS, 6m40s; followed by final build after the last accessory relocations |
| Final Java 21 build and validation | PASS, 1m15s |
| Rune rework / foundation / armor / rare rune offline suites | PASS: 398 / 75,066 / 173 / 20,491 (96,128 total) |
| Two Winters offline fixture | PASS: 4,853 recipe/native metadata/receipt NBT/shield/aura checks; no game world |
| Marine armor, armor287 + unique armor, accessories278, weapon, Nether boss fixture compilation | PASS; compile only, no game tests launched |
| Ownership/execution/bootstrap compatibility | PASS: 144 owned common classes, 22 separation steps, 12 boundaries, 26 relocations and one frozen mixed-weapon exception |
| Historical class/resource preservation gate | PASS: 105 class bodies, mixin targets, 13,054 resource hashes |
| Armor recipes/progression | PASS |
| Early/exchange/nether/winter/desert/savanna/badlands/marine accessory and rune assets | PASS, all ten existing static groups |
| Old relocated names in resource/reflection configuration | No matches |
| Git synchronization | `fetch` + `pull --ff-only`: already up to date; no other branch merged |

The clean build preceded the last small accessory moves; the final build recompiled
those sources and repeated all four suites plus the Two Winters fixture. Generated
resource tasks were up to date in the final build. Compilation warnings concern existing
deprecated APIs; they are not reported as fixed. Full local logs are in ignored
`work/equipment-final-clean-build.log` and `work/equipment-final-validation.log`.
The workflow `equipment-relocation.yml` now repeats the gates on this branch.
Independent metadata checks already PASS: 940 new assertions, 106 regional and 22 marine
armor checks; base and marine accessory identity/order/immutability contracts PASS.

`equipment_architecture_contract.py` verifies 22 separation steps, 12 bootstrap
boundaries, 26 additional relocations, owned implementation locations, the mixed
weapon exception and common/client isolation. Moved execution bodies are compared
as Java tokens, including strings; callback facades/helpers are checked against
recorded before/after sources. Bootstrap substitutions are reversed to validate
original registration order and constructor expressions. Adapter receiver changes
and initializer aliases are checked separately. No parser dependency is needed in CI.

`equipment_relocation_check.py` retains the historical 105-class fixture and checks
all 13,054 resource hashes. Its compatibility view reverses only verified documented
extractions; independent TSV baselines check actual current immutable values.
The two fixture types are complementary and neither is a runtime acceptance test.

Historical version-pinned task audits (`verify_armor287.py`, `verify_unique_equipment.py`,
`verify_runes_craft.py`, `verify_winters.py`) compare old releases/task-only diffs and
are not current acceptance gates. A trial run of the rune-craft audit failed at its
pre-relocation historical Git path, before its obsolete task baseline; no PASS is
claimed. Those requirements were not deleted or relaxed. Live source references in
other tools/test source sets are updated for compilation and future use.

Minecraft client, GameTest/server execution, multiplayer, relog/save/load in the game,
visual acceptance and FPS/TPS measurements: NOT_RUN by owner instruction.
No claim of gameplay acceptance or performance improvement is made.

## Published verification

Implementation commit: `9f25c9459c049194cb1517f6afe13ad298a9d820`, pushed to the
upstream of `refactor/weapon-architecture` without force. GitHub Actions
[Equipment relocation verification](https://github.com/Deserag/slavic-myths/actions/runs/47649740699)
completed SUCCESS on that exact source commit: clean build, offline suites, five
fixture compilations, Two Winters fixture, source/resource gates and all independent
catalog checks. Later documentation-only commits do not change the tested source.

The local production JAR `slavicmyths-2.6.1-ocean-accessories-20261121.jar` contains
all 26 additionally relocated classes at their new names, no duplicate old class
entries and no EquipmentDefinitionsOffline/WintersChecks fixture classes.
SHA-256: `387f181f449d455b3b382ffe61103ca7b6bdfe9738f2fc5977ddb54b69c1c721`.

Changing build.gradle also automatically triggered the pre-existing ship GameTest
workflow. [Run 47649740812](https://github.com/Deserag/slavic-myths/actions/runs/47649740812)
was cancelled to honor this stage's no-game-launch instruction; its headless server
step is SKIPPED. It is not a failed equipment gate or a gameplay acceptance result.
The shared ship workflow itself was not changed.

## Scope closure

The assigned code architecture for armor, jewelry and accessories is implemented:
ownership, immutable bootstrap definitions, effect/state separation, item/material
bootstrap, resource preservation and compatibility gates. Runes retain their earlier
relocation and existing offline regressions; a new rune mechanics/refactoring project
is not silently added to this armor/accessory assignment. A reloadable external balance
system, wholesale elimination of compatibility facades and global subsystem graph
cleanup require separate requirements. They are not represented as runtime defects.

Remaining acceptance for this scope is authorized game testing when the owner chooses
that stage. Global architecture completion and a percentage for the whole mod cannot
be inferred from this equipment-only source audit.
