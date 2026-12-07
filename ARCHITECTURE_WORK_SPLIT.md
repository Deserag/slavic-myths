# Architecture work ownership — owner decision, 2026-12-06

Read this file at the start of every architecture chat. Last direct owner instructions
still take precedence. No agent spawning or cross-chat messaging is implied.

## Codex: equipment and item boundaries

Checkout: D:/Модификации славянского мода/slavic-myths.
Branch: refactor/weapon-architecture; starting HEAD bbdd9b3ea.
Completed previous stage: weapon contracts and 105 equipment class relocations.

1. COMPLETED for armor/jewelry/accessories: canonical immutable equipment definitions. Start with the seven base
   accessories: preserve registration order, Curios slots and public facade. Then
   inventory regional armor/accessory/rune metadata and migrate coherent families.
2. COMPLETED for this armor/accessory stage: separate server effect execution, immutable metadata, persistent state and client
   presentation. Preserve event priority, clocks, stacking and existing callback order.
3. COMPLETED for this armor/accessory stage: split item-side bootstrap by ownership: ModItems and mixed ModGear only after
   dependency/init-order mapping. Registry IDs and registration timing remain stable.
4. COMPLETED for this armor/accessory stage: persistence/network keys, component codecs, legacy migration and compatibility
   guards for equipment; no new balance or reload lifecycle without a separate plan.

Owned: content/{weapons,armor,accessories,runes}, equipment-facing combat contracts,
item-side registry adapters and client equipment consumers. Existing definitions in
regional packages may move only as part of this ownership. Do not edit entity/boss
implementation, AI, worldgen or ModEntities except minimal necessary imports.

## ChatGPT: entities and encounter boundaries

Branch: refactor/worldgen-architecture; starting HEAD 198f40e2a.
Completed previous stage: relocation of 141 boss/encounter classes.

1. Re-inventory the current entity tree after relocation. Identify shared mechanics,
   remaining mixed packages, class-level cycles and server-to-client candidates.
   Distinguish shared entity infrastructure from encounter-specific behavior.
2. Unify existing attributes/rules/phase and targeting contracts by coherent family;
   retain all current values, damage ordering, immunity, difficulty and scaling.
   Do not assume one implementation fits all bosses.
3. Separate AI, encounter lifecycle/summons, persistence and network responsibilities
   from entity facades in small verified slices. Preserve save keys and packet IDs.
4. Organize entity-side registration: ModEntities and entity-owned registrars. Preserve
   order/IDs/factories/attributes/spawn placement. ModItems/ModGear belong to Codex.
5. Update entity client renderer/model/animation adapters and their wiring only where
   required by the entity contracts. Preserve resources and dedicated-server safety.

Do not change weapons, armor, accessories, runes, item registrars, equipment HUD,
creative item catalog, equipment assets or their balance. Consumer imports may be
updated narrowly; shared gameplay changes require explicit coordination.

## Shared files and integration

- SlavicMyths: only minimal bootstrap calls/imports within owned subsystem.
- build.gradle/CI: append or update owned source sets/checks; do not overwrite files.
- Entity loot/reward calls use existing equipment facades. If a changed FQN is needed,
  record the dependency and apply the narrow import fix during integration.
- Each owner keeps a separate detailed checklist/report; this file is the common
  ownership index. Do not rewrite the other owner's history or copy entire snapshots.
- No automatic merge/cherry-pick into integration/main/release/default branch. Record
  tested source/target HEADs and integration requirements for the owner.
- The docs relocation is on fix/ships-post-flight-interactions. Do not duplicate its
  reorganization or silently undo it in architecture integration.

## Checks and reporting

No Minecraft client, GameTest server or other game launch for this stage. Sequential
Java 21 builds, static checks, offline value/codec/differential tests and compilation
of game-test sources are allowed. Preserve worlds and local changes. No performance
claim without measurements. Record exact PASS/FAIL/NOT_RUN per stage.

Codex current point (2026-12-06): latest assigned armor/jewelry/accessory code stage
completed with offline validation. 125 accessory definitions across nine families,
remaining armor/material metadata, jewelry/industry/Sisters definitions; 22 verified
effect/state separation steps, 12 bootstrap boundaries, 36 core item registrations
and 26 additional owned relocations. Public compatibility adapters, IDs, acquisition,
state/packet schemas and initialization order retained. The Two Winters artifact
remains inventory/use-based. One unchanged mixed Badlands weapon/Curios type is an
explicit frozen exception. No boss/AI implementation or other branch merged.
Java 21 clean/final builds PASS; 96,128 existing offline checks + 4,853 Two Winters
checks PASS; five fixture source-set compilations and resource/source gates PASS.
Minecraft/GameTest execution/multiplayer/visual/performance acceptance NOT_RUN.
Published code: 9f25c9459; equipment CI 47649740699 SUCCESS. No game launch.
Report: docs/refactoring/EQUIPMENT_OWNERSHIP_COMPLETION.md.
Checklist: docs/refactoring/EQUIPMENT_DEFINITIONS_CHECKLIST.md.
The earlier rune relocation/regressions remain; no new rune mechanics project is
implicitly included in the owner's final armor/accessory assignment.
ChatGPT next slice: entity dependency map, then the first justified shared contract.

## Codex full rune assignment — 2026-12-06

Owner explicitly extended the task from the marine pilot to ALL socket/item runes.
Same checkout/branch, baseline 58f2f9b83. Full code architecture and local validation
are now completed: canonical 105 identities, immutable family/legacy/bootstrap
metadata, native admission/state/inventory-operation boundaries, all regional and
external rune execution ownership, UI/executor separation and stable public adapters.
31 verified boundary steps / 271 preserved member-adapter records; source/resource
and common/client gates PASS. Independent metadata/admission differential: 453,993.
Clean Java 21 build and 111,491 existing/native offline assertions, six fixture
compilations PASS. Native crafting checks cover actual registry parity, late extension
contributors and live public ID adapter behavior. No game launch or branch integration.
Published full code 0a2eec45f; CI 47661147489 SUCCESS. The authorized code stage is
CLOSED; no extra unimplemented rune family or mining slice is left. Detailed every-family/state/verification map:
docs/refactoring/RUNE_ARCHITECTURE_COMPLETION.md.
Checklist: docs/refactoring/RUNE_ARCHITECTURE_CHECKLIST.md.
Only separately authorized GameTest/client/multiplayer/visual/performance acceptance
remains outside this no-launch code stage. ChatGPT entity/boss scope is unchanged.

## Latest synchronization and remaining work — 2026-12-06

See docs/refactoring/CURRENT_REMAINING_WORK.md before choosing a new slice.
Current weapon upstream was already synchronized at 9e568d09b; entity updates fetched
at 0130a4727 (exact-head CI SUCCESS) remain on their separate branch. No merge implied.
Armor/accessory and full rune code stages remain closed. The weapon catalog exists:
172 logical IDs, 72 typed definitions and 100 LEGACY fallback entries requiring role
classification (including ammunition/service variants) before further migration.
Recommended next Codex coding slice: classify that remaining coverage, then one native
weapon family. Global dependency/system audit and combined-branch/runtime acceptance
remain distinct open work; no game launch or performance claim in this synchronization.

Legacy weapon continuation started: complete 100-ID reference inventory recorded in
tools/refactoring/fixtures/legacy-weapon-inventory.json. Current checkpoint and next
implementation: docs/refactoring/LEGACY_WEAPON_CONTINUATION.md.


## Latest weapon continuation

21 base spear/sulitsa/throwing-knife definitions are implemented; current canonical
coverage is 93 typed / 79 fallback out of 172. Owner requested a parallel full weapon
icon audit and ordinary-LMB cooldown corrections (Shift-LMB explicitly excluded).
See docs/refactoring/WEAPON_PRESENTATION_AND_PRIMARY_ATTACK_AUDIT.md for the four
50-tick primary corrections, 172-weapon packaged model/icon audit, checks and limits.
Next Codex family: base flails and field bows. Armor/accessory/rune code stages remain
closed; ChatGPT entity/boss ownership is unchanged. No Minecraft launch was performed.

Latest weapon code HEAD 4e8ada036 passed CI 47685586004 (clean build and complete
weapon/equipment/rune offline gates). Publication/checkpoint documentation may be
newer than that code SHA. Runtime acceptance remains NOT_RUN.
