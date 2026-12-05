# Weapon catalogue and execution standard

Baseline: `0e31bb992`; working branch: `refactor/weapon-architecture`.

## Target and current package structure

Previously membership and HUD definitions were repeated in client switches, regional enums and
creative metadata. Some winter items also executed all server skills inside the item class.
The target keeps existing public packages and registry APIs compatible while separating owners:

- `combat/definitions/WeaponDefinition`: common, renderer-independent identity/family/rarity contract.
- `content/weapons/WeaponDefinitionCatalog`: canonical logical catalogue, 172 existing item IDs.
- `content/weapons/RegisteredWeaponCatalog`: registry bridge reading real default components.
- `content/weapons/WeaponHudCatalog`, `WeaponHudSlot`: immutable display/cooldown descriptors.
- Regional `*WeaponSpec`: bootstrap characteristics, input metadata and stable cooldown protocol.
- Regional server skill executors and state helpers: mechanics and saved keys.
- Existing item adapters and registrars: native Minecraft hooks and registration.
- `client/WeaponSkillHud`: display and injected client-only clock lookups.

There are 72 typed regional definitions (steppe, winter, marine, desert, nether, badlands).
The other 100 native/legacy implementations enter through the same catalogue and registry bridge;
their real default components remain authoritative, rather than a second copied numeric table.
Runtime stack effects, enchantments, runes and mode attributes must still read the actual stack.
This deliberately does not move unrelated legacy public classes or rename packages globally.

For a new regional weapon, add its definition, registry adapter and creative row; use reusable
execution and HUD descriptors. A genuinely unique skill can supply its executor without adding
another client switch or duplicating weapon membership. Client classes are absent from common
catalogue/spec dependencies. Server input validation remains in the existing unified router.

## Compatibility

All 172 real default item profiles were exported from an isolated baseline server and compared
in GameTest: full attribute modifiers, durability, stack limit, rarity, enchantability and fire
resistance are unchanged. The golden fixture is test-only and must not be updated to conceal a
balance regression. Existing registry IDs and saved cooldown keys remain unchanged.

The retired `storm_harpoon_ammo` name now uses NeoForge's native registry alias to
`storm_harpoon`, without registering another item. A saved-stack round trip preserves count,
custom name, enchantment and custom data; the canonical catalogue also resolves the alias.

HUD definitions cover 99 items. Differential tests compare original branches across all context
flags and clock edge cases (307200 assertions), including exact max/subtract ordering. Native
cooldowns and Frost/Night clocks remain injected by the client. Badlands metadata and winter
ranged execution are separated from item adapters; existing public APIs remain available.

## Verification at this checkpoint

Production `build` passed. Catalogue: 172 IDs / 3076 assertions. HUD: 99 IDs / 307200 assertions.
Winter mirror: 40106; marine mirror: 40000. Winter definition contract: 401; desert: 194.
Winter source reconstruction: 36 original tuning values and five source bodies. Steppe metadata,
tuning, pending queue, state and resource boundary checks passed. Input, legendary ability and
tooltip/localization checks passed.

Server: 49 GameTests, 47 passed. The two failures are existing trophy tests:
`multipartentitycontractallstates` and `trophynativeplacementandupperremoval`, also failing on
baseline. The complete GameTest command therefore FAILS; this is not full release acceptance.
No trophy/mob/boss production logic was changed to suppress these failures.

Client: isolated worlds, volume 10 percent. Final HUD probe produced 108 frames (36 samples,
three GUI scales), followed by 30 focused mode frames. All 162 visible weapon rows resolve to
unique registered items and names. Selected frames were inspected. Three Lomeya offhand probe
frames show the original automatic offhand stash, not a successful single-mode visual check;
that branch is covered by differential tests. This is not exhaustive animation or two-client
multiplayer acceptance. Server tests cover forged modifiers and two-player cooldown isolation.

## Shared files changed

`WeaponTooltips`: weapon membership only; `WeaponSkillHud`: weapon HUD only.
`TugarinPair`: cached existing weapon tag lookup only. `build.gradle` and architecture workflow:
opt-in weapon checks and their source dependencies. Creative catalogue: weapon rows only.
No world generation, structure, dungeon, creature or boss AI architecture changed.
