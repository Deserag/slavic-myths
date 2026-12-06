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

## Codex active continuation — runes, 2026-12-06

Owner requested the next existing assignment after equipment closure. Continue the
open P0 rune architecture item in docs/refactoring/CHECKLIST.md, within the already
owned content/runes area. Baseline 965a7d757, same branch and checkout. First bounded
slice: marine rune bootstrap definitions and server execution boundary. Next: mining
rune bootstrap metadata, then remaining regional families and installation/stacking
provenance. Do not silently include new gameplay, runtime reload or boss implementation.
Current checklist/dependency map: docs/refactoring/RUNE_ARCHITECTURE_CHECKLIST.md.
Armor/jewelry/accessory stage remains closed; game acceptance is still NOT_RUN.

Rune continuation checkpoint: marine definitions/effect boundary completed in
`d85052f3a`; CI 47651808903 SUCCESS. Full rune stage remains ACTIVE. Next bounded
implementation is mining rune bootstrap metadata (see its checklist and consumer map).
No Minecraft client/GameTest server launched, no boss branch integrated.
