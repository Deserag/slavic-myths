# Entity package standard — continuation of the existing hierarchy

Owner scope: refactor/worldgen-architecture; baseline a892c069.
Do not start a parallel entity hierarchy. The previous 180-class migration is the
foundation. Preserve existing entity families, registry IDs, resource paths, save keys
and packets. Equipment remains Codex-owned. No automatic branch merging.

## Canonical locations by responsibility

| Location | Ownership |
| --- | --- |
| entity/boss/<family> | Entity facade, native overrides, multipart lifecycle, family-specific projectiles and actors |
| entity/boss/<family>/rules | Family-only immutable stats, phase/attack definitions, pure rules; one source of truth |
| entity/boss/<family>/ai | Family-specific decision logic and attack execution where separation is justified |
| entity/boss/<family>/geometry | Shared collision/pose data and server-safe geometry; client renderer stays outside |
| entity/boss/<family>/sound | Entity-owned sound holders and keys; client audio presentation stays client-side |
| entity/boss/<family>/effect | Family-specific status effects and hooks with stable event contracts |
| entity/boss/<family>/combat | Cohesive native combat helpers and damage contracts |
| entity/boss/<family>/encounter | Encounter lifecycle, summoning, participants, completion and rewards orchestration via existing item facades |
| entity/boss/<family>/persistence | Family-specific save/load adapter when needed; exact key/type/version compatibility |
| entity/boss/<family>/network | Family-specific packets and server sync; client presentation stays client-side |
| entity/boss/shared | Cross-family boss rules, health display, bossbar, common attribute contracts |
| entity/boss/targeting | Threat ledger, numerical policy, target selection and event adapter; existing LivingThreatBoss contract |
| entity/ai | Reusable native AI clocks/goals/controllers; no dependency on a concrete boss |
| entity/creatures/<family> | Ordinary creatures and spirits, their local behavior |
| entity/projectile | Reusable projectiles, not unrelated equipment registrars |
| entity/spawn | Shared spawn/placement contracts; world generation remains world/ |
| entity/registry | Entity-owned subsystem registrars, eventually called by existing registry/ModEntities facade |
| client/ (and existing feature client adapters) | Render/model/animation/sound presentation; never a dependency of server-only mechanics |

Subpackages are created when a real responsibility is moved, not as empty directories.
Keep related family-specific classes together. Do not scatter one boss across unrelated
global folders. General combat/compat/worldgen code stays in its own subsystem;
separate only entity-owned responsibilities. Do not copy stats or add another registry
of the same values. Mixed regional Content classes must be split with ownership and
bootstrap-order evidence, not moved wholesale into an entity package.

## Migration order after the completed entity class relocation

1. Shared entity infrastructure: targeting/ledger/AI/bossbar, retain original event order.
2. Desert family first: Ant, Hala, Indrik, Lamya, SandKing, StormIdol rules/definitions;
   geometry and sounds are shared by entity/client consumers, classify before moving.
   DesertContent classes register both entities and item eggs; extract entity ownership
   without moving or changing item registration. SolarBurn/LamyaDrought/SandKingDamage
   may have weapon consumers, coordinate only narrow imports/adapters.
3. Badlands and serpent: Aspid/Basilisk/Griffon rules; PolozRules, PolozEvent,
   PolozMinions, PolozContent/Registration, PolozWorldImpact; leave MorHorn, relics,
   weapons and rewards' item internals to Codex. Same scheme for marine, savanna,
   winter, sisters, nether, bogatyr, underground, seasonal and other families.
4. Registrars and shared lifecycle: freeze order, factory, attributes, spawn placement;
   split ModEntities with its public facade intact. Split mixed Content classes by
   entity/item responsibility, no equipment implementation changes.
5. Persistence, networking and client adapters: explicit source compatibility and
   compiled side checks. Never infer dedicated-server safety from a build alone.
6. Final whole-tree audit: classify remaining mixed packages, close per-family checklist,
   repeat Java 21 build and test-source compilation. Runtime NOT_RUN until permitted.

## Implemented first responsibility slice

BossThreat remains the existing public event adapter. BossThreatLedger owns weak
encounter keys and per-encounter UUID state; BossThreatScoring owns numerical formulas.
No generic entity inheritance changes, no change to callback order, weak-map equality,
target validity, tie breaking, attack locks or timestamps. Player-only and living-target
policies remain distinct. The migration contract reconstructs the original exact source
using explicit, counted inverse edits; it does not reset historical baselines.
The next slice is the first whole regional rules family, not a series of isolated
balance tweaks. Start with a complete reverse-consumer list (including offline tools,
client adapters and generation scripts), then perform pure moves and compile.

## Current outstanding scope

The package tree above is the target standard, not a claim that every responsibility
is already extracted. All regional groups beyond the implemented shared targeting
slice require migration. See ENTITY_RESPONSIBILITY_CHECKLIST.md and
ENTITY_COMBAT_CONTRACT_MAP.md. Do not mark the architecture complete before all
families, registry and side/persistence boundaries have been reviewed.

## First full family reference

See [ENTITY_DESERT_CHECKLIST.md](ENTITY_DESERT_CHECKLIST.md) for the concrete desert implementation, compatibility boundaries and verification status. Keep native sync slot definitions with their owning classes. Structure-owned encounter records remain with the structure until a separate shared contract is justified.
