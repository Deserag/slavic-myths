# Ordinary creatures architecture — main

Baseline f2b2125d3b4b85cb2e36aa4cd81bf2be6cd7a4ec. Nine land-spirit source files (including LandSpiritEntity), four water-spirit files, two wildlife files. Existing AttackTimeline, MorController, RusalkaEncounter and regional rules remain their authoritative owners. No mechanical unification of species-specific behaviors.

- [x] Inventory ordinary creature groups and shared spirit owner.
- [x] Shared spirit strike/face/chase geometry and bounded disturbance ledger; native virtual admission retained.
- [x] Land spirit relations and native ability ownership.
- [x] Water movement and native Rusalka dive.
- [x] Wildlife family and AI state.
- [x] Registry and attribute expressions, native sync and ownership review.
- [ ] Deferred build and gameplay acceptance.

Main only, no manual build or tests, no intentional balance changes.

DomovoyRelations now owns reputation, offerings, attack penalties, home binding, blessing cooldown and complete original NBT schema. Native interaction and damage callbacks and goal admission delegate to the single component; all original progression, item consumption and location admission retained. No build/test execution.

Six native ability components (Bannik, Igosha, Kikimora, Leshy, Polevik, Poludnitsa) own each original AttackTimeline and transient hit/aim/vanish state. Native public behavior, social admission, goals, phase sync and persisted scalar fields remain compatible. Leshy escape deadline and Igosha load reset delegated; no timing/damage values changed. No build/test execution.

RusalkaDive owns native dive countdown, collision/loaded-water admission, bounded physical travel and persisted deadline. Existing attack timeline is shared by reference, song/preview/encounter and synced actions retain native owners; distinct no-target tick-only reset versus full load/hurt reset preserved. No build/test execution.

NochnitsaCombat owns target memory, charging identity and active clock transitions with native dawn/Viy branches, audio and sync retained. VodyanoyRelations owns the original bounded NBT-backed reputation and gift/pressure operations, with native friendship and progression callbacks retained. No build/test execution.

WildlifeFamily owns natural herd/bear family spawn plans, family identity, pending child placement, rollback and original identity NBT fields. Native mother/fawn sync and stats, home/leash and lifecycle retained. Existing child admission/rollback sequence and RNG order preserved. No build/test execution.

WildlifeEncounter owns original reaction, target admission, pack roles, flee/charge/attack timeline and GreyPack/GreyWolf summon controls; native visual state and family membership remain separate. Existing native goal delegates the same tick, and original rage/territory NBT order and reset retained. No build/test execution.

CreatureEntityRegistry centralizes 15 factory expressions for 20 registered ordinary creature variants (six wildlife variants share one factory); CreatureAttributes centralizes 15 builders including fish and Nochnitsa. Registration holders and native attribute entry points remain compatible. Source review corrected two wildlife herd state references to use the native entity. No build/test execution.

WaterSpiritMoveControl names the original shared aquatic navigation acceleration without changing land fallback. PolevikOfferings owns bounded field gift maps, cooldown, reward admission and original FieldFriends/NextGift NBT. No build/test execution.

## Main structural closure

Compared all 15 original creature source files' native tracked allocation declarations and defineSynchedData defaults against baseline: all 23 tracked fields unchanged (10 LandSpiritEntity, 2 Nochnitsa, 1 Poludnitsa, 4 Rusalka, 6 Wildlife). The 15 original factory expressions (20 registered variants) and 15 attribute builders match baseline after only generic/class/whitespace normalization. Original wildlife variant holder expressions remain unchanged. The small native fish and Bolotnik AI remain on their natural owners; no artificial components introduced for simple logic. AttackTimeline, MorController, RusalkaEncounter and native callback/order remain authoritative. Ordinary-creature principal structural scope is closed. Source-only review, not compile, exact-source gates, gameplay or performance acceptance. Next settlement/villager AI ownership (trade item/economy and production parameters excluded from this owner scope).
