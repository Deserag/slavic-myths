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
