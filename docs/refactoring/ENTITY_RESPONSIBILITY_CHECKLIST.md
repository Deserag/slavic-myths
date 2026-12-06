# Entity responsibilities — dependency map and continuation

Branch: refactor/worldgen-architecture. Baseline 198f40e2ae78eb06731ff81aca5370dd854ee30b (2026-12-06).
Ownership: ARCHITECTURE_WORK_SPLIT.md on refactor/weapon-architecture; read only, no merge.
Do not modify equipment, runes, ModItems, ModGear, equipment HUD or their assets. No game launches.

## Baseline and confirmed dependency map

The Git tree has 183 Java paths under entity/ including package-info.java. The previous
migration gate covers 180 moved bodies and 47 registration baselines; preserve that gate.
Remaining responsibilities have not moved simply because entity paths changed.

| Confirmed source edges (sample) | Responsibility and risk |
| --- | --- |
| HalaEntity -> SolarBurnEffect -> HalaEntity | Combat/effect cycle; keep damage application and effect order; eventually extract narrow effect contract. |
| LamyaEntity -> LamyaDroughtEffect -> LamyaEntity | Same class-level cycle, distinct effect semantics. |
| GreatPoloz -> PolozEvent -> GreatPoloz | SavedData/encounter lifecycle cycle; preserve finish/reload/credit ordering. |
| GreatPoloz -> PolozContent -> GreatPoloz | Entity factory/bootstrap cycle; PolozContent also owns entity registrations via ModEntities. |
| GreatPoloz -> PolozRewards -> ModItems | Cross-owner reward facade; leave equipment implementation untouched. |
| Hala/Indrik/Lamya/SandKing entities -> LivingThreatBoss, BossThreat, CreatureBossBar | Compatible targeting adapters, not identical damage or lifecycle. BossThreat includes special IceQueen participant and HigherMor paths. |
| BossThreat -> BossAttackState -> marine entities and LivingThreatBoss | Attack-lock dispatch and targeting tightly coupled; preserve special branches and event ordering. |
| SisterBoss -> SistersContent, SistersLedger, TryaseyaSounds, CreatureHealthBalance | Mixed encounter, persistence, sound and health responsibilities. |
| GreatPoloz -> PolozRules | Absolute HP thresholds 2100/900; phase monotonicity lives in entity, not pure rule. |
| AspidRules | Scaled maximum and monotonic phase with double cross multiplication; not equivalent to desert ratio policy. |
| ModEntities / regional registrars | Registry root plus subsystem-owned deferred holders; freeze IDs, factory/order/attributes/spawn placement before restructuring. |

Hala, Indrik, Lamya combine explicit tick AI, multipart hitboxes, sync and NBT in entities.
Sand King has synchronized phase; Lamya tracks seenPhase with persisted transition state;
Hala and Indrik derive phase directly. Do not merge those lifecycles. No direct client-package
imports identified in the four sampled desert entity files; absence is not a dedicated-server
proof. Client models may consume regional geometry/rules; leave their APIs intact.

Reproducible whole-tree candidate inventory: tools/refactoring/entity_dependency_inventory.py.
It records class-level import/FQN/same-package edges, wildcard candidates separately, SCCs
touching entity classes with and without client/registry/bootstrap/compat, client references
and responsibility candidates. It is lexical (false positives/negatives possible), not a
resolved Java graph. Full report and fixture self-test scheduled in branch CI; review
reflection, mixins, event subscriptions, side gates and every candidate before moving code.

## First contract: strict desert health-ratio phases

HalaRules, IndrikRules and LamyaRules all select 1 for fraction > 0.70F, 2 for
fraction > 0.35F, otherwise 3. Use DesertPhaseRules.phase(float) with unchanged
public regional facades. Exact float thresholds and NaN -> 3 preserved. SandKingRules
is deliberately excluded: descending <= comparisons yield NaN -> 1. Aspid and Poloz
are excluded (different thresholds/units/monotonicity). No health, damage, immunity,
targeting, spawn, registry, NBT, packet, resource or migrated entity body changes.
Historical standalone desert javac invocations include the new dependency.

## Continuation checklist

- [x] Confirm baseline and ownership; review regional rules and first dependency cycles.
- [x] Add source-level dependency inventory and fixture for reproducibility.
- [ ] Obtain whole-tree CI report; review exact class SCCs, mixed packages and client candidates.
- [x] Extract strict desert phase policy and retain regional public APIs.
- [ ] Verify actual regional facades, baseline migration gate, Java 21 clean build and desert test compilation in CI.
- [ ] Inventory attribute/damage/scaling/phase matrix by family, including Aspid and Poloz; no global abstraction without equivalence.
- [ ] Separate threat scoring/clock from target selection; preserve two ledger policies, priorities, ties, cooldowns and participant checks.
- [ ] Separate AI and encounter lifecycle/summons in one family at a time; baseline persistence and network keys first.
- [ ] Map registry order/IDs/factories/attributes/spawn placement; split only entity-owned registrations.
- [ ] Check entity client adapters and side safety; retain resources.
- [ ] Review integration dependency with Codex; do not merge automatically.

## Verification ledger

Local Java 21 isolated pure helper differential run: PASS 100012 ratios (threshold
neighbors, signed zero, NaN, infinities and deterministic random raw float bits).
This run tested the helper, not the full checkout or actual regional facade classes.
Branch CI adds the five-rule differential check, inventory self-test/report, previous
migration/compiled-layout gates, sequential clean build and compileDesertCheckJava.
CI results are NOT_RUN until the actual run is observed; no local checkout (Git DNS blocked).
Minecraft client, dedicated server, GameTest runtime, multiplayer, old save reload,
visuals and performance: NOT_RUN by owner instruction. No performance claim.
Next: retrieve CI evidence, resolve any failures, then review map and attributes/targeting.
