# Village and settlement AI architecture — main

Baseline 4f37cee46e1b268b386af8801298718486b9573d. Owner scope: villager behavior, native Brain/WORK admission, encounters and settlement structure. Trade item/economy, production parameters, storage/container implementation and recipe logic remain Codex-owned. Existing WorkState is transient diagnostics; real inventory and production state remain on native owners.

- [x] Inventory VillageWork, VillageRoles, WorkState, WorkPolicy, events and existing native production/storage APIs.
- [x] VillageWorkNavigation owns exact bounded scan, reachable path endpoint, LOS and job-site checks; existing 768-position scan and 8-candidate storage admission not changed.
- [x] VillageWorkSession owns start clock, fishing wait and owned WALK_TARGET; native Behavior lifecycle retains priority, stop and work admission. Identity-based memory cleanup preserved, no replacement Brain or new tick event.
- [x] Review remaining villager military/settlement role and encounter boundaries.
- [ ] Deferred build, exact-source gates and gameplay/performance acceptance.

No manual build or tests. No changes to economic values, trade offers, production or recipes.

GuardPatrol owns anchor refresh, workstation grace/demotion, bounded patrol, path cooldown and exact owned WALK_TARGET. GuardCombat owns native target and banner priority memory, attack clocks, line-of-fire and impacts. Existing CORE behavior, role/equipment facade, damage modifiers and cleanup retained. No balance or trade changes. No build/test execution.

BanditRaidPlacement owns the native raid party size selection, bounded loaded-site placement and insufficient-party rollback. BanditRaids remains the sole persistent settlement event ledger and reward/lifecycle owner. Original random draws, NBT fields and admission ordering retained. No build/test execution.

BuyanPopulationRecord owns the original persisted resident slot bitmask and SavedData name/schema. BuyanResidentRoles owns the 24 citizen slots plus prince, native professions, workstations and display names. Population scheduler retains deterministic UUID, loaded placement and original per-site budget. Trade offers and world construction remain untouched. No build/test execution.

GuardThreatPolicy owns native hostility admission, damage-alert fanout and the original saved aggressor marker; GuardBehavior.hostile stays the public facade for all external callers. Source review corrected package visibility for the two Buyan resident slot constants used by the scheduler. No build/test execution.

BuyanResidentPlacement owns deterministic UUID generation, bounded loaded-site placement and supported workstation setup. Original spawn admission and post-insertion ordering retained; scheduler owns cadence, readiness and consumed-slot commit only. No worldgen or trade changes. No build/test execution.

VillageWorkPlanner owns native task selection, profession-specific target discovery and target/storage admission, with the original planner state and priority preserved. Existing inventory/production execution stays in VillageWork, and WorkPolicy/InventoryTransactions remain unchanged. No new economics, recipes, cooldowns or work behavior priorities. No build/test execution.

## Principal settlement AI closure

Original 8 guard and 14 raid string lookup/NBT keys, 3 Buyan population NBT keys and 17 work-task/role lookup literals compared across native owners and extracted components: no missing or added keys. The raid comparison also includes the existing druzhinnik role lookup (not an NBT field). VillageRoles.java and Military.java are byte-for-byte identical to baseline 4f37cee, preserving POI, profession, attachment and bootstrap order; original WORK/CORE mixin and conversion hooks unchanged. Native AI scheduling, guard modifiers and attack/raid thresholds remain on original expressions; source-only review is not runtime verification. Buyan population SavedData name, deterministic UUID and 24+1 roster retained. No production, trade/economy, structure/worldgen or RPG ownership changes. Principal settlement/NPC AI scope closed; deferred compile, source-exact gates and gameplay/performance acceptance remain open. Next review shared entity AI and cross-family dependencies, then remaining assigned transport/client/persistence boundaries. Do not reopen previously closed worldgen structural work.

## Shared entity AI continuation (2026-12-07)

BossAttackState retains the public attack-lock dispatcher and its original branch order. SistersAttackState (6 native classes), MarineAttackState (6), and BogatyrAttackState (3) now own their respective native action queries. LegacyAttackStatus distinguishes UNHANDLED from IDLE, preserving early false returns; LivingThreatBoss remains first, then native swing, then the original legacy checks. The original expressions, action IDs, entity classes, clocks, threat ledger and event subscriptions remain unchanged. No equipment, balance, resource or world generation edits. No manual build or tests; exact-source/CI and gameplay acceptance deferred, not PASS. Next: review remaining shared targeting and cross-family dependency contracts before transport/client/persistence.

BossThreat now owns the original public facade, three event subscriptions and one shared weak-key ledger. LivingBossThreatPolicy owns native living-target damage/selection; PlayerBossThreatPolicy owns player admission, damage/owner credit, tick and target-change policy. BossThreatEntries owns the shared score-decay mutation. Exact original method bodies reconstructed during patch preparation, including callback order, early returns, clocks and thresholds. Existing migration gate adapted by explicit inverse extraction, without changing its historical baseline; not executed. No new tests, manual build or game launch. Next: review remaining cross-family dependencies and transport boundaries.

Shared combat facade review: EntityCombatOwnership now owns the existing affiliation and player-responsibility lookups (different priority, binding and fallback rules). EntityEncounterPolicy owns scene protection and boss-mode queries; CombatTargeting retains its public API, tags, physical/PvP/intent/relation/control logic and all consumer-facing behavior. STORY tag is passed from its original owner. Original body reconstructed byte-for-byte during patch preparation after reversing the explicit delegates and visibility/parameter change; no changes to legacy NBT literals or their order, entity fields, RPG/equipment contracts, or tags. No manual build/test execution. The remaining cross-owner intent/physical/control relations are explicitly retained in the shared facade; do not merge the two ownership lookups or bypass native encounter gates. Transport review follows; overall dependency and runtime acceptance remain open.
