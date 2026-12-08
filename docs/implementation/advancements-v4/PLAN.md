# Advancement rework (owner approved, 2026-12-08)
Status: implementation started; not release-ready.

Five branches: peaceful life, travel/discovery, combat/bosses, tales/allies, crafting/magic. All five need exact event-backed definitions. Individual boss victories use accepted encounter credit, never trophy possession. Composite requirements persist independently; no new global tick scans. Preserve all old IDs, criteria, requirements and rewards; visual parents do not gate awards. Avoid historical import from inventory.

Art direction: Minecraft-style 32x32 transparent pixel sprites, readable at 16x16, recognizable silhouettes, limited palettes, no realistic portraits, no filler or duplicate artwork. Existing item models when appropriate; otherwise distinct custom icon assets. First neighbors: blocky villagers/emerald motif, not realistic humans. Final armor icons must depict the corresponding real equipment. Concept sheets are visual references, not shipped sprite assets. Any dedicated display item must be hidden from creative catalogue and unobtainable through survival gameplay.

- [x] Branch from current main
- [x] Add four-criterion armor crafting challenges with original item icons as interim assets
- [ ] Verify vanilla smithing dispatch and normal/shift-click armorer crafting, persistence, no creative credit
- [ ] Complete unique pixel sprites and icon registration/rendering
- [ ] Audit all existing IDs and exact boss victory hooks, including swamp and End
- [x] Five independent vanilla tab roots and matching book category routing (initial existing graph)
- [ ] Complete catalog of all agreed achievements and final individual placement
- [ ] Composite and terminal achievements, event-driven progress
- [ ] Update generation and verification contracts, preserve old save data
- [ ] Book UI and bilingual localization
- [ ] Java 21 build and multiplayer game tests

The first two challenges are additive and deliberately do not overwrite v3 criteria. Their visual parent is now the crafting/magic tab. The tab-root icons are temporary existing items; the approved custom sprite catalog and visual acceptance remain outstanding. Legacy v3 verification has fixed 75-card assumptions; it is historical, not a valid v4 acceptance test.

## Five-tab slice
Existing `root` retains its ID and first-join criterion; four additive roots have no toast or chat broadcast. Only visual parents/display were edited on existing achievements. The book recognizes all five roots. Linen, brewing, ritual and both armor collections are initially routed to crafting/magic; final placement remains subject to full catalog reconciliation. No recipe, reward, criterion or boss behavior change. Static assertions were added; Java/CI and Minecraft gameplay have not been run for this slice.

A branch-scoped Java 21 CI workflow is configured to run the v4 graph and recipe checks, compare legacy saved criteria against `67881e4`, then compile Java and process resources without launching Minecraft. CI results must be checked on the actual commit; gameplay and approved sprite acceptance remain separate.

Integration: preserved concurrent main translations by key; routed the previously standalone `copper_mistress_trial` to combat without touching its criterion. The first v4 CI run passed armor resources but failed the five-root assertion; re-run on the integrated revision is required.
