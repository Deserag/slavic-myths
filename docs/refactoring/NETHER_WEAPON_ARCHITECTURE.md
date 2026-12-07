# Infernal weapon architecture

The shared catalogue contract is in `WEAPON_CATALOG_STANDARD.md`. NetherWeaponSpec now also
owns charged attack profiles (damage, range, target cap, knockback, wear), both bow shot profiles,
knife projectile damage and passive/impact effect parameters. Native item hooks, enchantment
processing and visuals remain in their existing owners. No registry ID or saved key changed.

NetherWeaponState owns player/stack deadline reconciliation and stable effect/projectile keys.
HUD synchronization copies custom data once, preserves unrelated data and writes only when the
mirrored deadline changes. The pure HUD catalogue reads its key from the renderer-independent
specification; it does not depend on Minecraft server classes. Unknown release IDs preserve the
old fallback profile, including its distinct four-point wear. Quick bow damage continues to use
the existing LegendaryAbilityTuning source, rather than a second copied parameter.

Verification: 108 numerical assertions, key/null/unknown-ID checks, four exact original source
bodies reconstructed. Actual charged attack damage/wear, early/repeated release rejection,
item-swap protection and two-player isolation passed on the original baseline and migrated
code. All four native normal/upgraded bow shot combinations preserved raw damage, flags,
ammunition and durability cost on both versions. Default components for all 172 weapons and
all 688 four-action interception decisions match the original baseline.

The full server suite after fixing the hunting-horn fixture passed 52/54 tests; the remaining
two failures are existing trophy block contracts, not suppressed or modified here. The horn
fixture now places its player above the heightmap because elemental calls require open sky;
it restores sky brightness after restoring time. No hunt/mob production implementation changed.

The final client probe completed successfully in an isolated world at volume 10 percent:
57 frames, 19 weapon/mode samples at GUI scales 1–3. All 162 visible weapon rows had unique
registered IDs and resolved names. Selected desert and infernal model/HUD frames were inspected
and saved under `evidence/weapon-final-regions-20261205`. This does not constitute exhaustive
animation or two-client multiplayer acceptance. Earlier mode/single-offhand limitations remain
listed in WEAPON_CATALOG_STANDARD.md.

The new architecture fixtures have their own test namespace and opt-in CI invocation:
`gradlew -PweaponRuntimeCheck -PweaponArchitectureOnly runWeaponChecks`.
The ordinary weapon test invocation enables both namespaces and retains the full existing
suite, including its two failing trophy tests. This is a separate regression gate, not a claim
that the full repository suite passes. Fixtures never enter the production jar.

Local CI invocation completed successfully: all 10 architecture GameTests passed.
