# Rune architecture — active Codex continuation, 2026-12-06

Owner requested the next existing assignment after armor/accessory closure. The open
P0 rune item in CHECKLIST.md and the existing Codex ownership of content/runes define
this continuation. Entity/boss/AI work remains with ChatGPT. No game launch.

Checkout: `D:/Модификации славянского мода/slavic-myths`.
Branch: `refactor/weapon-architecture`. Baseline: `965a7d757`.

## Dependency and responsibility map

Baseline contains 40 Java sources under content/runes; the marine slice adds two,
for 42 sources. `python tools/refactoring/rune_inventory.py --output
work/rune-architecture-inventory.json` reproduces the lexical inventory. It records
imports, consumer candidates, registration/subscriber flags, persistent accesses,
public collection candidates and client-reference candidates. It is not a resolved
compiler/call graph; a public collection candidate may already be immutable.

| Current surface | Responsibility / consumers | Next boundary |
|---|---|---|
| `Runes` | Installation/removal, capacity/category and family eligibility routing; 59 lexical Java consumer files | Preserve routing order, native ItemState and category checks; do not merge family policies by ID alone |
| `RuneDefinition` | Central mutable ALL registry, old parameter maps, translation/tooltip dispatch; 14 consumer candidates | Introduce family definitions incrementally; preserve init-time additions/overwrites until all writers are mapped |
| `RuneBalance` | Existing pure eight-rune values and stacking arithmetic; 11 consumers | Keep this authority; do not duplicate values in a new unrelated catalog |
| `RuneBase`, `RuneFoundation`, craft/repair recipe classes | Native base components, tiers/materials, crafting and acquisition | Inventory codecs, base equality, registry and recipe order before changes |
| `Advanced*`, `Craft*`, `RuneRuntime`, `RuneEffects`, `RuneRework` | Legacy and III/IV effects, dispatch, stacking and provenance | Retain accepted damage hooks and all existing offline regressions |
| `RareRuneRules`, `RareRunes`, `RareRuneRuntime`, `RareRuneNetwork` | Pure rules, facade, runtime and payloads | Map public mutable maps vs existing immutable metadata; retain client wire contract |
| `marine/MarineRunes` | Three rune registrations, compatibility and server effects; 6 consumer candidates | First code slice: pure definitions plus effect executor, facade retained |
| `industry/MiningRunes`, `tools/*` | Mining tier/IDs/registration and tool origin/use/break semantics | Next small slice: mining bootstrap identities/order/tier metadata; keep IndustryRules speed/Fortune authority |
| `sisters/*`, `netherboss/*`, `TrialRunes`, `RitualRunes` | Independent progression and compatibility families | Inventory family metadata and component/cooldown sources before migration |
| `EarthRune`, `WitchRune`, `Magma*`, `RewardRunes`, `TremorRune` | Specific effects and encounter integrations | Preserve owner-specific eligibility, immunities and event ordering |

Rune components remain owned by existing ItemState; UI, anvil/smithing and recipe
consumers keep existing public entry points. Marine callers include SlavicMyths
bootstrap, Runes eligibility, RuneDefinition tooltip dispatch, RuneRework inactive
labels and package-local MarineRunesGameTests. No direct client consumer of the
marine executor was found. Mixins/JSON keep their existing paths.

## Marine slice 1: definitions and execution boundary

- [x] Record registration/consumer/persistence map before extraction.
- [x] Add pure `marine/MarineRuneDefinition`: tide/abyss/storm in original order,
  registry IDs, legacy category descriptors, modifier identities, saved keys and
  existing effective gameplay values. No Minecraft/registry/world/client dependency.
- [x] MarineRunes registration and RuneDefinition.ALL read this same catalog.
- [x] Move exact effect bodies into package-private `MarineRuneEffects`. Original
  facade retains item holders, registration positions, public supports/description,
  subscriber annotations, priorities and package-local apply/discharge test adapters.
  Private execution helpers/fields stay private inside their owner.
- [x] Keep supports() item classification exactly: marine armor rejects storm;
  Pharaohka trident accepts all three; other tridents reject abyss; unknown/empty
  inputs retain their original branches. Legacy categories remain armor/spear even
  though runtime eligibility is more specific. This distinction is not silently fixed.
- [x] Preserve abyss potion provenance, 260-tick duration, strict <220 refresh,
  four-piece armor precedence, original wet/underwater checks and cleanup behavior.
- [x] Preserve storm level clock, 160-tick deadline, accepted primary Pre bonus,
  secondary magic damage, chain target order/limit/radius, logout/respawn/dimension
  cleanup and original particle data. No new damage or stacking behavior.
- [x] Independent JDK 21 baseline: 35 identity/order/value/key/immutability/null
  assertions PASS. Source movement and subscriber/common separation contract PASS.
- [x] Historical 105-class and 13,054 resource gate PASS; canonical source view
  reverses only this explicit, validated extraction without rewriting the old fixture.
- [x] Clean Java 21 build PASS (6m43s): four offline suites 398 / 75,066 / 173 /
  20,491 checks (96,128 total), marine/armor287/accessories278 fixture compilation PASS.
  Final post-import build/marine compilation PASS (40s). Local logs:
  `work/rune-marine-final-validation.log`, `work/rune-marine-post-import-build.log`.
- [x] Code `d85052f3a8297bdf99d5f72cd068fd427a56b654` pushed to current upstream.
  [CI 47651808903](https://github.com/Deserag/slavic-myths/actions/runs/47651808903)
  SUCCESS on this exact code: clean build, existing offline suites, five fixture
  compilations, Two Winters offline fixture, equipment/rune source gates and all
  independent metadata checks including the new 35 marine-rune assertions.
- [x] Production JAR contains the facade, definition and effect classes, excludes
  MarineRuneDefinitionOffline. No game launch or other branch integration.

## Next assigned slices

- [ ] Mining bootstrap metadata: classify IDS, registration order vs Set iteration,
  itemId fallback behavior, tier labels, recipe acquisition and IndustryRules consumers.
  Preserve public maps/API until all callers and extension points are verified.
- [ ] Remaining regional rune metadata/eligibility one coherent family at a time.
- [ ] Installation/removal, cross-family stacking and provenance matrix; preserve
  all current codecs/keys and test legacy component round trips where relevant.
- [ ] General catalog/tooltip routing consolidation after writer/init-order inventory.

The global P0 rune item remains OPEN. This first marine slice is not completion of
all runes. Existing gameplay requirements and resources remain intact; no runtime
balance reload, new effects, rebalancing, boss implementation or branch merge is included.
Minecraft/GameTest execution, world save/load and multiplayer acceptance: NOT_RUN.

## Current continuation point

Marine slice 1 is completed and verified; the overall rune architecture remains active.
Next implementation: the mining bootstrap metadata slice above. Its init entry is
`Industry.register` -> `MiningRunes.init`; ChudPerson trades consume the existing
ITEMS map. Preserve List-based registration order separately from IDS Set iteration,
public itemId fallback behavior and the existing IndustryRules speed/Fortune authority.
Further documentation-only commits do not change the CI-tested Java source.
