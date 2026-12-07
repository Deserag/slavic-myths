# Codex equipment architecture — 2026-12-06

Current armor/accessory stage: code architecture and offline validation complete. Game acceptance is NOT_RUN.
Current report and compatibility inventory: [EQUIPMENT_OWNERSHIP_COMPLETION.md](EQUIPMENT_OWNERSHIP_COMPLETION.md).
The dated slices below preserve their historical next-step notes; use this current status.

Ownership and other-worker boundaries: ../../ARCHITECTURE_WORK_SPLIT.md.
Branch: refactor/weapon-architecture, baseline bbdd9b3ea.

- [x] Record Codex/ChatGPT scopes and shared file rules in the root ownership index.
- [x] Extract the seven base accessories into BaseAccessoryCatalog: immutable
  definitions, IDs in original registration order, derived Curios slot map.
- [x] Accessories facade now consumes the catalog; effects, registration callback
  order, rarity/stack size, registry IDs, SWIM attribute and cooldown rules unchanged.
- [x] Independent Java 21 contract: all seven IDs/slots/order and immutable views PASS.
- [x] Java 21 production build PASS (1m37s); 105 original class bodies and 13054 resource snapshots PASS.
- [x] Inventory all remaining regional accessory definitions and armor metadata;
  record consumer and bootstrap phases before extraction, including loot and client.
- [x] Migrate one coherent regional family at a time; no parameter copying into a
  second authoritative catalog. Preserve existing public bootstrap adapters.
- [x] Separate immutable metadata from effects/persistence/presentation consumers.
- [x] Prepare an item-side bootstrap dependency/order map for ModItems and ModGear.
- [x] Equipment persistence/network inventory and offline compatibility checks.

The relocation gate retains the historical original bodies; only the two catalog
references are expanded back to the original literals for that one class. The pure
catalog has an independent baseline test in CI. This avoids silently rewriting the
old compatibility fixture or freezing all future architecture changes.

No entity implementation, ModEntities, worldgen or game runtime is part of this slice.
No Minecraft launch. Regional metadata/effects and item bootstrap are not complete.

## Regional armor slice — 2026-12-06

- [x] Static owner/bootstrap/consumer map: EQUIPMENT_METADATA_MAP.md. Consumer
  counts are lexical references; detailed value/phase mapping for later families remains open.
- [x] Five RegionalArmor sets (20 pieces): pure immutable RegionalArmorDefinition.
  Defense/HP/toughness/knockback/durability/speed use one source of truth.
- [x] SetKind names/order/public key and item/material registration facade retained.
  No changes to ingredient supplier timing, modifier IDs/operations, effect conditions,
  sockets, textures, loot, event subscribers or save/network contracts.
- [x] Independent Java 21 baseline: 106 assertions; defensive copy, immutable piece
  lists, all original piece values and exact floating-point values PASS.
- [x] Original RegionalArmor source restored exactly by reversing only the documented
  metadata extraction, with the original relocation fixture left intact. Gate PASS.
- [x] Java 21 build and armor287 test-source compilation PASS (1m31s); armor offline 173 checks PASS; armor recipe/progression static gate PASS.

Next coherent family: inventory and extract marine armor bootstrap definitions,
keeping MarineRewards ingredient suppliers and existing public armor/effect facades.
Do not start a shared reloadable balance system or alter server effect ordering.

## Marine bootstrap slice — 2026-12-06

- [x] MarineArmorDefinition owns four IDs, defense/durability, material/layer ID,
  enchantability, toughness and knockback. No Minecraft/bootstrap dependencies.
- [x] MarineArmor keeps public holder fields and their original declaration order;
  MarineRewards ingredient resolution stays inside its original lazy supplier.
  Health, water support, buffs, effects and callbacks are untouched.
- [x] MarineAccessoryDefinition owns six IDs and Curios slots. MarineAccessories
  keeps original public holders, registration order, rarity/stack properties,
  wears checks, effects, cooldowns and saved keys.
- [x] Independent armor contract: 22 baseline checks PASS. Independent accessory
  ID/order/slot/immutable-view contract PASS. Original-body/resource gate PASS.
- [x] Existing early/exchange/regional/marine/rune static asset gate PASS after
  adapting its source lookup to the new definition owner.
- [x] Final Java 21 build and marine test-source compilation PASS (1m45s); no game launch.

Next within the already assigned scope: snow/winter armor bootstrap metadata,
then nether and Sisters armor; remaining regional accessory/rune definitions.
Effect/persistence separation and item bootstrap mapping are still open stages.
The Codex assignment as a whole is not complete; no new task allocation is needed yet.

## Final armor/jewelry/accessory closure — 2026-12-06

- [x] Nine accessory family catalogs (125 definitions), remaining armor/material metadata,
  jewelry, industry and Sisters artifact bootstrap definitions.
- [x] Execution/state separation in 22 verified steps; 36 core item factories and
  owned armor material/bootstrap and encounter reward constructors.
- [x] 26 additional relocations, including unique armor, Finist/Bauk/Sisters/Nether
  trophies, Stone-bottom charm, Viy reward accessories and Two Winters artifact module.
- [x] Key/component/payload/clock/order compatibility inventory and frozen mixed
  Badlands weapon/Curios exception; no new common-to-client references.
- [x] Java 21 clean build and final build, 96,128 existing offline checks + 4,853
  Two Winters checks; five fixture source-set compilations PASS.
- [x] Independent metadata, original-body/resource, progression and static asset gates PASS.
- [x] CI workflow updated; scope and integration handoff recorded in
  [completion report](EQUIPMENT_OWNERSHIP_COMPLETION.md).
- [ ] GameTest execution, Minecraft, multiplayer/relog/visual acceptance: NOT_RUN,
  excluded from this owner-authorized architecture stage. Do not mark accepted.

This completes the latest owner assignment for armor, jewelry and accessories.
Further global/rune architecture work and game acceptance need their own scope;
keep the entity/boss worker's implementation separate during later integration.
