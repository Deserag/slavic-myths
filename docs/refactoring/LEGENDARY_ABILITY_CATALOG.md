# Legendary additional abilities — shared catalog migration
Baseline d309048 (2026-12-05).

Scope: existing 19 additional actions on 16 weapons. Not the entire legendary weapon implementation.

- Canonical metadata: combat/abilities/LegendaryAbilityCatalog.java. Stable weapon path, icon, action, cooldown ticks, wear, fallback description, translation key, persisted key.
- Server: combat/LegendaryExtraSkills.java retains execution, target rules, cast validation, sounds and state sync. Public Skill enum names/order/API remain as delegating compatibility facade. Execution methods from control() onward are byte-for-byte identical in this slice.
- Client: WeaponSkillHud and WeaponTooltips now consume the catalog, not the server executor. Existing Lomeya offhand filter, HUD sorting, icon maps, tooltip fallback and style stay unchanged.
- Input router, packet ID, action wire IDs, existing action dispatch, native draw/release and server authorization are unchanged. WeaponInputHandler.Action remains network-authoritative; tests verify catalog input labels/IDs are equivalent.
- Persistence: LegendaryExtraReady_<icon> unchanged; deadline math unchanged. Independent cooldown ledger remains separate; no aliases or clocks merged.
- Asset checker now reads catalog rather than obsolete executor declarations. Removed stale minimum-count assertion (20) while retaining explicit baseline action coverage (19) and unique keys/icons. Added to branch CI.
- Baseline fixture is test-only; snapshot contains exact source metadata at d309048. Test verifies original enum compatibility, action IDs, descriptions, labels, legacy keys, ordering, immutable lists and unknown/foreign paths.

## Boundaries still open
Execution numeric parameters (damage, effects, range) are still in server code; local descriptions are not a proof of runtime balance. Native skill families outside these 19 entries retain their own paths. No claim of all legendary weapons fully migrated. Follow-up: typed values for additional actions and common input/definition design, with actual GameTests and dedicated-server validation when authorized.

## Shared input protocol and lookup (slice 2)
WeaponActionSpec is the common four-action wire/label/modifier contract. WeaponInputHandler.Action keeps its original enum/API and delegates to it. LegendaryAbilityLookup is the only ItemStack-to-definition adapter for additional abilities; the client router and common vanilla guards no longer reference the server executor. Server network still validates real player/held stack, modifier, menu and throttling before dispatch; event order and packet payload unchanged. Action mapping regression now checks stable IDs 0/1/2/3, shift flags and invalid IDs. The HUD still consumes path-based definitions, avoiding registry relookup. No other weapon family input rules were remapped.

## Effective numerical tuning (slice 3)
LegendaryAbilityTuning.java contains the existing effective numeric values for all 19 additional abilities, including both native infernal bow quick-shot values. Immutable typed line/cone/effect/pull records and named scalars preserve the original literal values. The executor retains branch order, ownership, hit effects, particles, mark/bleed semantics, control checks and damage sources. The native bow retains all non-quick damage calculations and projectile behavior. Test-only independent baseline LegendaryAbilityTuningOffline verifies 35 value groups. No balancing, formula changes, translated text, sound or texture changes were intended. The pure contract/client dependency gate is now in the existing asset checker. Effect values not part of the additional action (e.g. ordinary bow shot velocity, particles, sound pitch) remain in their original owner.

## Acceptance of the code slice
Verified code HEAD: ecee0a54b543cc7ff044cb8d3f0856ce8e6ce077. Three code commits: 7728248, 50f6e93, ecee0a5.
GitHub Actions [47509631237](https://github.com/Deserag/slavic-myths/actions/runs/47509631237): SUCCESS, jobs architecture and java both PASS. Earlier catalog and shared input commits also passed (47509166246, 47509420701).

| Verification | Result |
|---|---|
| Java 21 clean production build | PASS |
| Effective numerical baseline | 35 assertions PASS |
| Additional ability metadata, legacy API, actions and NBT | 613 assertions PASS |
| Independent cooldown protocol | 232 assertions PASS |
| Poloz + desert | 6067 + 182 assertions PASS |
| Fermentation/drying and storage | 319729 + 19 assertions PASS |
| Asset/localization + boundary gate | 19 action definitions, 30 unique 32px PNGs, RU/EN PASS |
| Architecture inventory self-test and full source report | PASS |
| GameTests / dedicated server / multiplayer / profiling | NOT_RUN |

### Static differential review
Compared actual pre-refactor d309048 and verified ecee0a5 files. Parsed the 25 typed tuning records and 10 scalar constants from new source; reversed the extraction by inlining line/cone records, damage, pull, effects and scalar values into the apply() method. A Java-token comparison (preserves literals and operators, ignores whitespace) matched all 1406/1406 tokens. Expanded the single shifted() predicate in cast(), compared tokens: identical. The original targeting helpers and sync() body matched byte-for-byte; native InfernalBow entire file matched after restoring 26F/20F from named constants. All 19 metadata rows matched the old source exactly, action IDs 0/1/2/3 preserved. This is a scoped static equivalence check, not a proof of runtime behavior or substitute for native GameTests.

### Graph evidence
Compared CI artifact 15922310429 (a1aee65 baseline) and 15928635243 (ecee0a5): Java files 2033 -> 2040; packages 148 -> 150; 105 top groups, 1192 directed module edges, largest SCC 104, 28 common-to-client candidates and 1299 wildcard-import files unchanged. Current improvement is class-level separation; top-level dependency reduction and performance profiling remain open.

Scope is code-level verified and complete; overall weapon migration and in-game acceptance are not complete. Next: [ledger map](WEAPON_COOLDOWN_LEDGER_MAP.md).
