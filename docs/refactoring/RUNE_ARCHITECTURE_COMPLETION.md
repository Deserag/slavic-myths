# Rune architecture completion record — 2026-12-06

Checkout: `D:/Модификации славянского мода/slavic-myths`.
Branch: `refactor/weapon-architecture`. This stage starts at `58f2f9b83`.
The preceding marine pilot was verified at `d85052f3a` (CI 47651808903).
Current implementation covers the complete socket/item rune assignment, not only mining.
Final local validation and publication/branch CI: PASS. Authorized full rune code stage COMPLETE.

## Ownership and identities

`RuneIds` owns all 105 compile-time string identities. `RuneKey` gives a typed ordered
view; `RuneFamilyDefinitions` provides immutable family/order/category collections.
The legacy public `Runes.IDS` array remains a separate compatibility adapter, initialized
from that canonical catalog; operations still observe that live array. This is deliberate:
silently replacing the mutable public API with a frozen list would break existing extensions.
String-switch constants in SisterRunes retain their compile-time constant semantics.

The eight legacy parameter maps/categories live in pure `LegacyRuneDefinitions`.
Existing pure RuneBalance/AdvancedRuneRules/CraftRuneRules/RareRuneRules/MagmaRuneRules
remain their value/stacking authorities; they are not duplicated into a competing balance
engine. Mining, trial rarity/loot, Nether deadlines, native foundation materials and
substrate labels have explicit immutable/bootstrap owners. No runtime reload introduced.

The runtime compatibility registry remains the original single `RuneDefinition.ALL`
LinkedHashMap. `RuneDefinitionBootstrap` populates it through calls at every original
class-initializer position, preserving insert/overwrite order. The original late contributors
are still MiningRunes (three entries), EarthContent and UndergroundMobs. No NPC/boss
initialization is pulled forward just to populate the rune catalog. The map stays live for
those extension points; the new immutable definitions are not another mutable registry.

## Core boundaries

| Responsibility | Owner | Retained compatibility entry |
|---|---|---|
| Classification, nominal capacity, grandfathered earned sockets and item eligibility | RuneEquipmentPolicy | Runes tagged/heavy/armor/category/capacity/max/compatible |
| Native socket/component reads, filtering and writes | RuneSocketState | Runes slots/list/has/occupied/write/rune |
| Pure admission, conflicts, duplicates and socket bounds | RuneSocketRules, RuneIdentityRules, ToolRuneIdentityRules | Runes.installationReason; actual legacy ID adapter supplied explicitly |
| Preview, blocker, materials/XP, authoritative inventory operation | RuneOperations | Original Runes public methods, exact validation/charge/consume/commit order |
| Definition and per-item translated presentation | RunePresentation, RuneReworkPresentation | RuneDefinition and RuneRework public methods |
| Read-only projectile/count/equipped presentation | RuneItemQueries, RuneEquipmentPresentation | RuneRuntime calculation adapters remain; client calls read-only owners |
| Rare HUD tier/key query | RareRuneView | RareRuneRuntime.KEY/tier remain; client uses the common view |
| Native substrate/item bootstrap | RuneFoundation, RuneFoundationDefinitions | Same item IDs, suppliers, constructor defaults and registration order |
| Base component, recipe and repair safety | RuneBase, RuneCraftRecipe, RuneRepair, ItemState | Existing codecs, serializers, anvil/grindstone and legacy provenance unchanged |

## Every original family and integration surface

| Family/surface | Final classification |
|---|---|
| Original legacy runes | Pure LegacyRuneDefinitions; existing dedicated RuneEffects executes accepted native hooks |
| Modern strength/speed/resilience/heat/crushing/wind/blood/fortitude | RuneBalance is the pure authority; RuneRuntime executes effects; read-only queries/presentation separated |
| Advanced III and crafted IV | AdvancedRuneRules/CraftRuneRules retained; AdvancedRuneEffects holds advanced execution/session state; existing CraftRunes remains a dedicated accepted-hook executor |
| Rare runes | Existing RareRuneRules, RareRuneRuntime and RareRuneNetwork remain distinct; read-only RareRuneView removes client dependency on executor |
| Trial and ritual | Pure membership and trial rarity/weight metadata; TrialRuneEffects/RitualRuneEffects own execution and local state; original facades keep registration/rewards/eligibility and event wiring |
| Sisters/Viy and Nether progression | Canonical identities/membership/deadlines; SisterRuneEffects/NetherProgressionRuneEffects own caches, counters and execution; public MobEffect types in the original facade retained |
| Marine | Prior pure MarineRuneDefinition and MarineRuneEffects, now linked to canonical compile-time identities; item-specific eligibility retained |
| Magma, earth heart, tremor and Nether trophy runes | Existing pure rules/query contracts retained; MagmaRuneEffects/EarthRuneEffects/TremorRuneEffects/NetherBossRuneEffects execute effects behind stable facades |
| Mining | Pure MiningRuneDefinitions and canonical family IDs; original public item map/fallback naming and IndustryRules speed/Fortune authority retained |
| Tool III/IV | Pure ToolRuneIdentityRules admission; ToolRuneRules geometry, ToolRuneTrees planner, ToolRuneRuntime job lifecycle, ToolLogOrigins provenance and original mixins retain their existing specialized roles |
| Dragon and Poloz | GorynychRuneEffects and PolozRuneProc own rune execution; original equipment/reward handlers delegate at their previous points; live Poloz recursion guard passed by reference |
| Frost, resistance and waning | FrostRuneEffects/FrostResistanceRules/NightRuneEffects own rune-only behavior; cold/fear/credit/AI services and subscriber order stay in their encounter modules |
| Ash mantle | CinderRuneEffects owns item-use and installed proc; CinderMantle remains the original native Item constructor/tooltip/callback adapter |
| Shadow face | ShadowFaceEffects owns activation, leases, cleanup and target redirection; original rune holder/facade and shared decoy entities remain |
| Ominous aura | OminousRuneEffects owns rune count/target immunity/provocation; OminousAura retains independent underground knockdown/exhaustion mechanics and stable callback adapters |
| Trophy reward runes | RewardRuneEffects owns pursuit, battle line, suppression, stomp and dispelling at the original modifier positions; shared reward state/FX/hostility APIs remain with RewardEvents |
| Native combat/player/weapon/ore hooks | RpgEvents, Abilities, native weapons and accessory/ore adapters keep their shared integration context and call the existing rune APIs; no duplicate subscribers added |
| Common rune visual entity | RuneVisual keeps its focused entity/persistence role; client renderer/mesh resources unchanged |
| marinka/WitchRune | Encounter floor-spell entity, not an installed/item rune. Existing boss spell implementation was intentionally preserved for the entity owner; no equipment logic is deferred under this name |

No entity AI implementation, ModEntities/worldgen architecture, balance, acquisition,
registry/resource identity, input scheme or model/animation asset is changed. Boss credit
handling still precedes waning execution. Shared modifier ordering is retained, including
counter ring -> pursuit -> trophy execute and armor reduction -> battle-line reduction.

## State, stacking and compatibility matrix

- RuneBase tier/material JSON, NBT and wire codecs and ItemState component IDs/layouts
  unchanged. Native legacy/duplicate/mixed III+IV records round-trip without a new migration.
- Socket reason order preserved: item count/capacity, recognized ID, item compatibility,
  tool family, special-IV exclusion, magma conflict, duplicates and prepared socket limit.
  Crafted IV independence, modern stacking and previously earned socket grandfathering remain.
- All moved clocks, keys, expiry comparisons, stack identity, pending source/target provenance,
  reentrancy guards, cleanup and callback priorities preserved. Ephemeral maps/records move
  together with their executor; no second map or timer lifecycle created.
- Shadow invisibility restores its original lease/potion state; marine vision keeps its
  ownership/foreign-effect rules; cinder item and installed proc retain shared saved deadlines.
- Poloz's existing Set guard is passed by reference. Reward partial-method extraction keeps
  original locals/state references and float accumulation; no modifier regrouping or RNG call
  reordering. Trial loot weights return independent arrays and preserve the original draw sequence.
- Rare packet ID/codec/order and server input validation unchanged. UI uses read-only common
  queries/received data; the server still evaluates its own actual equipment and health.

## Evidence

- Independent literal metadata and frozen pre-refactor admission differential: PASS,
  453,993 assertions, including legacy adapter mutations, unknown/null inputs, duplicate IDs,
  mixed families and socket/count bounds.
- `rune_architecture_contract.py`: PASS, 31 verified boundary steps and 271 preserved member/
  adapter records. Current facades/helpers compared to recorded source; moved bodies compared
  as tokens including strings; argument/receiver/getter rewrites separately reversed. Helper
  classes have no new event subscribers. Common/client and UI/executor gates PASS.
- Historical 105-class body/mixin and 13,054 resource gate remains authoritative and intact;
  only verified extraction views are reversed. Equipment architecture guards still PASS.
- Final native crafting/codec/catalog/public-extension checks: PASS, 3,632 assertions.
  The actual initial catalog has 100 entries and exactly the original five late entries
  absent before subsystem init. Tests verify every native registry key/record identity,
  all legacy scalar/category facades and the live mutable-ID/map extension contracts.
- Tool native codec/ABI/planner/provenance checks: PASS, 11,731 assertions, 40 detector
  scenarios, GAME_STARTS=0.
- Clean Java 21/NeoForge build: PASS, 5m35s. Four baseline offline suites PASS:
  398 / 75,066 / 173 / 20,491 (96,128). Together with the two native suites: 111,491.
- Marine/armor287/accessories278/weapon/Nether boss/rare fixture source compilations:
  PASS, six sets; compile only. Logs: ignored `work/rune-complete-final-build.log`.
- Production JAR ownership PASS: all 80 current rune source owners present, no new offline
  fixtures packaged. Marine independent baseline 35 checks, ten static asset groups and
  armor progression PASS. No resource/build.gradle changes.
- Updated branch CI repeats these gates and the existing equipment/Two Winters checks.
  Publication/CI: PASS, exact source and run linked below.

World/GameTest server execution, real multiplayer/relog/visual acceptance and FPS/TPS
measurements: NOT_RUN by owner instruction. This closes the authorized code architecture
implementation and local verification; publication/CI is recorded below. it does not claim gameplay acceptance or
prove the absence of all pre-existing gameplay bugs.

## Published completion

Code: `0a2eec45f29131155c6041d29425e90c4aa1be1c`, pushed without force to the current
upstream of `refactor/weapon-architecture`.
[CI 47661147489](https://github.com/Deserag/slavic-myths/actions/runs/47661147489)
completed SUCCESS on that exact source: clean Java 21 build, source/resource and
UI/common/server gates, six fixture compilations, four baseline offline suites,
Two Winters checks, new native rune crafting/tool suites, immutable equipment/marine
baselines and the complete 453,993-check rune catalog/admission differential.

No new unimplemented rune family or installation/state/tooltip slice remains from
the owner's full assignment. This is completion of code architecture and authorized
offline verification. The no-game-launch instruction was maintained; game/visual/
multiplayer acceptance and performance measurement are still NOT_RUN, not PASS.
Later documentation-only commits do not change this tested Java source.
