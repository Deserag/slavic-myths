# Advancement rework (owner approved, 2026-12-08)
Status: implementation started; not release-ready.

Five branches: peaceful life, travel/discovery, combat/bosses, tales/allies, crafting/magic. All five need exact event-backed definitions. Individual boss victories use accepted encounter credit, never trophy possession. Composite requirements persist independently; no new global tick scans. Preserve all old IDs, criteria, requirements and rewards; visual parents do not gate awards. Avoid historical import from inventory.

Art direction: Minecraft-style 32x32 transparent pixel sprites, readable at 16x16, recognizable silhouettes, limited palettes, no realistic portraits, no filler or duplicate artwork. Existing item models when appropriate; otherwise distinct custom icon assets. First neighbors: blocky villagers/emerald motif, not realistic humans. Final armor icons must depict the corresponding real equipment. Concept sheets are visual references, not shipped sprite assets. Any dedicated display item must be hidden from creative catalogue and unobtainable through survival gameplay.

- [x] Branch from current main
- [x] Add four-criterion armor crafting challenges with original item icons as interim assets
- [ ] Verify vanilla smithing dispatch and normal/shift-click armorer crafting, persistence, no creative credit
- [ ] Complete unique pixel sprites and icon registration/rendering
- [ ] Audit all existing IDs and exact boss victory hooks, including swamp and End
- [ ] Five visual branches and catalog of all agreed achievements
- [ ] Composite and terminal achievements, event-driven progress
- [ ] Update generation and verification contracts, preserve old save data
- [ ] Book UI and bilingual localization
- [ ] Java 21 build and multiplayer game tests

The first two challenges are additive and deliberately do not overwrite v3 criteria. Their visual parent is provisional (root) until the fifth branch is arranged. Legacy v3 verification has fixed 75-card assumptions; it is historical, not a valid v4 acceptance test.
