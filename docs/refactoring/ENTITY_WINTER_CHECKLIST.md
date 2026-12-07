# Winter boss family — architecture checklist

Baseline b3a47c851d4ff408ad49b1f44300054f0ef96910. Preserve balance, native IDs, order, sync, NBT and all item/reward code. No game launch.

- [x] Inventory winter boss native packages: six primary encounters, 14 Java files (owl, wolverine, captain, queen, Morozko, Karachun and native helpers).
- [x] Extract 17 native entity factories at original deferred registration suppliers; preserve holder and listener order. Queen minion factory retains all eight original kind values, including shared player-bound large golem.
- [x] Canonical boss attributes and pure family rules; do not copy mixed FrostRules/NightRules weapon or reward data.
- [x] Family targeting, attacks, flight/movement, summons and encounter lifecycle.
- [x] Native persistence and sync review; preserve historical health migration, trial cancellation and client tracking.
- [x] Full Java 21 build and source/offline regression, historical tests where compatible. Runtime NOT_RUN.

| Owner | Scope |
|---|---|
| ShipCaptain / ShipCaptainAxe | One-phase timeline in ShipCaptainCombat; separate native attack execution, returning axes, cooldown NBT. |
| NorthernWolverine | Native phase, action timeline, attack selection, burrow and roar; trophy API unchanged. |
| WinterOwl | Boss and spirit variants, air/ground actions, grab, trails, child lifecycle. |
| IceQueen / QueenMinion | Trial participants, phase, shield/reactive, storm, summons, wall clock cooldown. Large golem also player-bound: preserve distinct owner path. |
| Morozko / IceDouble | Trial and participant ledger, action clocks, cold aura, phase, summon. FrostShard/FrostHazard/PlayerDouble shared with equipment: leave execution and registry at existing owners. |
| Karachun | Trial and participant ledger, action clocks, phase, config, status and raven lifecycle. NightRaven and NightBlade also equipment-owned: leave their factories and implementation untouched. |

First registry slice: original builders moved exactly; old Content classes retain registration invocation order, eggs/items, attributes, sound/network initialization. No resource or balance changes. Source contract verifies exact pre-slice baseline; integrated CI pending.

Default attributes now have one owner, WinterBossAttributes, for six primary bosses and QueenMinion (eight kinds); owl spirit branch and Morozko double override retain their original semantics. Existing public attributes() methods and listeners delegate without changing registration order. FrostRules and QueenRules remain authoritative for their original constants, not copied. CI pending.

Canonical pure WolverineRules, OwlRules and CaptainRules: native public action constants remain aliases; ordered Wolverine attack choice preserves lazy phase and RNG calls, original duration/recovery, roar damage and health migrations. Owl attack rotation, phase and dive timing centralized; captain damage/HP canonical. Added 50000 seeded and exhaustive boundary/differential cases to CI. Integrated gate pending. Next: Queen, Morozko and Karachun mixed-policy review and native AI/execution.

Queen, Morozko and Karachun boss-only attack rules now own ordinary attack choice and duration/priority; retain Queen's native trial priorities, Karachun config cooldown reads after action callbacks, combo and marker writes, Morozko exact cooldown arithmetic and lazy distance reads. Added 100000-case differential fixture. Mixed FrostRules/NightRules remain unchanged, no item or reward edits. CI pending.

Captain native execution now owns axe timeout/return state, direction, captured aim, dash hits, event application, hand geometry and projectile launch; native entity keeps all four sync slots and scheduler/goal callbacks. Wolverine native execution owns strike, roar and captured burrow destination, preserving lazy loaded-only landing and original RNG/accepted-hit order. Native health, phases and cooldown writes stay on facades. Exact source restoration extended. CI pending.

CI 47773071947 and 47773207242 both jobs SUCCESS (native factory and attribute slices). CI 47773900214 winter trial fixture failed assertion 273: the test accidentally added the original 50+240+560 storm cooldown as 840 instead of 850. Verified original source at d073c5e; corrected only fixture to the exact original sum. No production rule change. Repeat CI pending.

Winter native persistence: captain cooldown enum keys, wolverine and owl phase/cooldowns, Queen wall clock/interrupted flag and Morozko session/owner/packed anchor now have one native schema owner. Karachun exact old NightMax migration moved to dedicated adapter, preserving lazy config access, copy/mark semantics and native cancellation ordering. All original native tracked fields remain on original classes. Added actual CompoundTag regression for clamps, missing fields, packed anchors, legacy health conversion and config reads. CI pending. Remaining: owl flight/encounter, Queen/Morozko/Karachun native attack execution and target policies, final native sync review.

Owl slice: native facade retains all four tracked slots, native passenger callbacks, boss bar, health and NBT wrappers. OwlEncounter owns original combat clocks, exact priority/attack switch, target admission, trails, grab, and spirit lifecycle; OwlFlight owns original steering, loaded collision and landing. No new behavior, equipment changes or resources. Prior winter integrated gate 47774678825 both jobs SUCCESS. Owl CI pending.

Queen slice: QueenEncounter owns trial state, admission/participants, original hurt shield and projectile gates, native attack execution, summons, storm viewer lifecycle, victory/cancel and clocks. IceQueen keeps the seven native tracked slots, native dimensions/phase attributes, health override (null-safe before construction), superclass damage dispatch and saved-state callbacks. All reward and equipment interfaces remain at their original call positions. CI pending.

Morozko slice: native MorozkoEncounter owns original phase/stage, cold aura, participant credit, target admission, combat execution, children/storm and cleanup. Public/protected native facade APIs stay virtual, especially IceDouble overrides and inherited ready/battleTicks/absent fields; original session/owner/anchor, health and native tracked slots retained. No equipment projectile or reward changes. CI pending.

Karachun slice: native encounter owns original admission/credit, phase/stage, aura and marker clocks, attack selection/execute, raven summon lifecycle and cleanup. Karachun native facade retains all four tracked slots, session/owner/anchor, health and superclass callbacks/NBT. NightRaven and NightBlade remain mixed equipment consumers, not modified. CI pending.

Final native sync review: 37 original tracked slots across 14 native classes, including shared equipment-projectile/minion variants; guard compares actual allocation owner, order, serializer, define defaults and native superclass call against verified ed393f7. No controller allocates network slots. Native no-save and mixed helper registrations remain unchanged. Encounter execution structural coverage now spans all six bosses. Integrated winter gate pending; game/runtime NOT_RUN.

**Winter structural completion:** [CI 47787955152](https://github.com/Deserag/slavic-myths/actions/runs/47787955152) at ed6c9ed both jobs SUCCESS. All six primary boss facades, native 37-slot sync, inherited IceDouble virtual hooks, eight QueenMinion kinds and original mixed equipment helpers verified within the agreed boundary. Shared FrostShard/FrostHazard/PlayerDouble, NightRaven/NightBlade and player-bound QueenMinion path remain untouched. No game launch, runtime NOT_RUN. Next marine family.
