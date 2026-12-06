# Codex next equipment stage — 2026-12-06

Ownership and other-worker boundaries: ../../ARCHITECTURE_WORK_SPLIT.md.
Branch: refactor/weapon-architecture, baseline bbdd9b3ea.

- [x] Record Codex/ChatGPT scopes and shared file rules in the root ownership index.
- [x] Extract the seven base accessories into BaseAccessoryCatalog: immutable
  definitions, IDs in original registration order, derived Curios slot map.
- [x] Accessories facade now consumes the catalog; effects, registration callback
  order, rarity/stack size, registry IDs, SWIM attribute and cooldown rules unchanged.
- [x] Independent Java 21 contract: all seven IDs/slots/order and immutable views PASS.
- [x] Java 21 production build PASS (1m37s); 105 original class bodies and 13054 resource snapshots PASS.
- [ ] Inventory all remaining regional accessory definitions and armor metadata;
  record consumer and bootstrap phases before extraction, including loot and client.
- [ ] Migrate one coherent regional family at a time; no parameter copying into a
  second authoritative catalog. Preserve existing public bootstrap adapters.
- [ ] Separate immutable metadata from effects/persistence/presentation consumers.
- [ ] Prepare an item-side bootstrap dependency/order map for ModItems and ModGear.
- [ ] Equipment persistence/network inventory and offline compatibility checks.

The relocation gate retains the historical original bodies; only the two catalog
references are expanded back to the original literals for that one class. The pure
catalog has an independent baseline test in CI. This avoids silently rewriting the
old compatibility fixture or freezing all future architecture changes.

No entity implementation, ModEntities, worldgen or game runtime is part of this slice.
No Minecraft launch. Regional metadata/effects and item bootstrap are not complete.
