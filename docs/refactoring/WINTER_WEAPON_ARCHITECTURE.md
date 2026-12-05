# Winter weapon architecture

Baseline: 0e31bb992, 2026-12-05. Working branch: refactor/weapon-architecture.

## Target and current layout

Follow ARCHITECTURE_STANDARD.md. Logical ownership: combat/abilities for input contracts,
combat/cooldowns for shared deadline primitives, content/weapons/<region> for definitions,
registration adapters, regional mechanics and persisted state; client/hud for display.
Current winter classes remain in winter, steppe in savanna and display in client.
Package moves are deferred until regional boundaries are migrated, to avoid a mass rename.
WinterWeaponSpec owns ID lookup, four-action ownership, ordered HUD slots and cooldown-key mapping.
WinterWeaponState owns stable saved keys; WinterCooldownMirror owns only the legacy NBT mirror.
Item classes still own execution, construction and substantial ability tuning. This is not a
completed migration of the entire winter family or the entire equipment subsystem.

## Completed slice: winter melee bootstrap attributes and mirror traversal

For BLADES, CLAWS, SWORD, AXE, MACE, HALBERD and SCYTHE, immutable MeleeAttributes in
WinterWeaponSpec is the source of base damage, attack speed and added reach.
WinterMeleeItem.Kind remains the same public enum and delegates to those definitions.
Registration, attribute modifier ID, modifier operation, item types and rarity are unchanged.
These are bootstrap attributes, not reloadable datapack values.

The legacy cooldown mirror removes stale keys through the live CompoundTag key iterator,
without allocating a copy of every key on each mirror call. Prefix matching, unknown legacy
keys, non-long value coercion and unrelated item state remain governed by the existing
legacy contract and differential test. No claimed measured TPS/FPS improvement.

No common registration files, resources, client classes, world generation or creature logic changed.

## Verification

Winter pure contract: PASS, 325 assertions, including exact pre-refactor melee values and all
four input combinations in both queen modes. Steppe metadata: PASS, 765 assertions and 47 HUD slots.
Steppe architecture/resource gate: PASS, 20 IDs, 33 icon routes and six saved keys.
Full build and differential mirror results are recorded below after execution.
GameTests, real game, multiplayer and visual verification: NOT_RUN. No client assets or rendering changed.

Production clean build: PASS (4m31s); final-source build: PASS (24s).
Winter NBT differential mirror: PASS, 40106 assertions on both runs.
Gradle test reports NO-SOURCE; these offline regressions are not GameTests.

Follow-up tuning slice: 26 values extracted from all four winter item implementations.
Reverse substitution reconstructs all four baseline sources exactly. Build PASS (24s);
NBT differential regression PASS (40106 assertions). Other tuning remains to migrate.
