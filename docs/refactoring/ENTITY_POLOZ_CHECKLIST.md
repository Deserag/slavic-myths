# Great Poloz entity architecture

Baseline: e748b6ce4c630f4202378eb9351748a02da81ec9. Scope: serpent/poloz entity family; Gorynych and other
serpents are separate follow-ups. No Minecraft launch. Equipment owned by Codex.

| Owner | Responsibility |
| --- | --- |
| GreatPoloz, PolozPart | Native multipart root/sections, sync slots, health, motion |
| PolozGlob, PolozStoneSpike | Native projectile actors; preserve type IDs |
| rules/PolozRules | Canonical immutable balance and geometry formulas; old API is forwarding facade |
| rules/PolozEntityAttributes | Single native default attribute builder |
| entity/registry/PolozEntityRegistry | Three deferred factories, one attribute callback |
| PolozContent | Mixed legacy item/sound/bootstrap facade; entity RHS delegates only |
| PolozEvent | SavedData, ritual/commit, tickets, restart reconciliation, finish/refund |
| PolozWorldImpact | Per-boss bounded terrain queues; world mutation order and budgets |
| PolozAim, PolozMinions, PolozEvents | Multipart hero adapter, retaliation, native goal/event hooks |
| Codex-owned | MorHorn, PolozRelic, PolozWhip, PolozRewards, PolozRewardEvents, PolozTrophy and armor internals; do not move or rewrite |

- [x] Review original family source and responsibility map.
- [ ] Obtain whole-branch reverse-consumer report (16 symbols).
- [x] Move exact canonical rule implementation; compatibility API aliases constants and delegates methods.
- [x] Separate one native attribute builder and three entity factories at original registration sites.
- [ ] Separate geometry/track serialization, AI selectors, native damage and attack execution.
- [ ] Separate entity save schema, encounter/terrain ownership and native goal hooks with compatibility.
- [ ] Audit native synchronization and client adapters; preserve IDs and resource paths.
- [ ] Clean Java 21 build, pure/offline regression and compile Poloz test sources.
- [ ] Runtime acceptance NOT_RUN by owner instruction.

Preserve fixed 3000 HP, absolute thresholds 2100/900, monotonic phase transitions,
all-part multiplier, attack cooldown tables, terrain budgets and native damage
dedup/ordinary hit caps. Keep PolozEvent State enum identity and SavedData name
unless a complete consumer/persistence plan proves a safe relocation. Horn/reward
facades are cross-owner boundaries, not candidates to rewrite.

CI pending for first slice. No game launched.

- Extracted multipart geometry, track encoding/interpolation and lazy attack selection; exact inverse/source contract and standalone differential trace test. Native synchronized fields and tick order remain in GreatPoloz.

- Extracted transient hit deduplication, ordinary-mob damage windows and bounded NBT collections/cooldown schema; scalar sync and superclass damage remain in original order. Added standalone damage-ledger boundary test.

- Extracted six native attack-effect branches, melee/tail area execution, rain volley cap and summoned-spirit encounter. Action completion and synchronized counters stay in GreatPoloz, and lazy state reads and original RNG are retained.

- Extracted encounter spawn search (random attempts and ordered fallback), and per-event chunk tickets. Original SavedData class/State enum, ID, ritual transaction, refund and phase transitions remain authoritative; item-owned behavior unchanged.

- CI 47638848662, 47639002131 and 47639117105 both jobs PASS, including clean Java 21 build and Poloz test-source compilation. Extracted movement/shore selection and target acquisition/ring clearance into AI owners; native heading updates, lazy reads, target setter, RNG and tick order preserved. New CI pending.

- Extracted encounter melee, flee and target goals from the native event subscriber, preserving priorities, guards, order and weak installation ledger. Corrected heading arithmetic grouping to match the original integer subtraction before float addition. New CI pending.
