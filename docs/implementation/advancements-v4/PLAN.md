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

## Regional implementation 2026-12-09
117 new definitions (53 individual boss victories, 41 visit events, 23 composites) at this stage. The machine-readable `REGIONAL_IMPLEMENTATION.json` maps every new ID, display parent, icon, criterion, and actual direct-death/visit hook. Native encounter settlement is used for queen, guardians, dungeon bosses, ritual bosses, Posad bosses and Nether arena bosses; direct bosses use accepted vanilla death and the existing bounded contributor ledger. No changes to loot tables, boss attributes or prior advancement criteria.

The recovered original catalogue is still incomplete: the full exact 190-name list, exact nine final criteria for "Имя, пережившее века", and approved final sprite sheets were not retrievable. Names recovered exactly are retained; other titles are provisional from subsequent design discussion. Current icons reuse distinct registered item models or vanilla sprites (including provisional spawn eggs); no claim of approved final sprite acceptance. Remaining household/crafting/class achievements and the original terminal milestone still need final catalogue reconciliation. CI compile and native regression are separate from client visual acceptance.

## Progression and crafts follow-up
147 new definitions / 29 composites now include Survival class promotions and learned-skill lineage, twelve main planted crops, nine tier-III coatings, four staffs, real successful shipyard builds and launches, and recovered grand story and boss titles. Criteria progress is visible in the Tale Book as completed/total plus individual prerequisite titles. The old full list of 190 and exact nine prerequisites for the original terminal milestone remain unrecovered. Unique item icons are interim; remaining specialized equipment/crafting catalogue and the final approved icon designs are not marked complete. Long-distance travel/cargo milestones require a verified persistent owner-distance contract and are intentionally not awarded from possession.

## Regional equipment crafting follow-up
Five additive four-piece armor crafting challenges: Snow, Sun Lord (desert), Steppe, Malachite and Heat Alatyr (Nether). All 20 recipe IDs and all five helmet icon model paths were checked against main. The armorer's successful craft path calls `ServerPlayer.triggerRecipeCrafted` after consumption and is shared by ordinary and shift-click output; Snow and Heat Alatyr use vanilla smithing transforms. Existing armor milestones and legacy criteria are unchanged. The five new titles are provisional and the icons use actual item models until the approved pixel artwork is available. The static verifier now checks the expanded armor manifest, both language namespaces and creative exclusion. Native smithing and armorer gameplay tests remain outstanding.

## Brewing and folk alchemy scope (owner clarification)
Further weapon, armor, jewelry and accessory collections are out of scope. Preserve all already committed IDs and saved progress. Expand only brewing and folk alchemy: two beer collections (8 legacy + 10 catalogue varieties), their composite mastery, all 11 bandages/decoctions, all seven ritual mixtures, and the maximum vitality recipe. Brewing credit is stored per starter and variety when an actual batch becomes ready, including offline delivery via existing TaleData. Old pending first-beer credit remains compatible; no inventory import or tick scan. Folk alchemy uses the existing successful craft callback. Icons are existing registered item models and titles are provisional. Runtime verification remains outstanding.

## Boss-to-armor progression (owner clarification)
Regional armor nodes are combat-tree rewards visually descending from the corresponding regional boss completion; the existing craft criteria remain unchanged and do not impose a new retroactive gate. The marine set is added using its four actual recipes. Earth World armor follows an additive composite requiring the four actual trophy sources (Gorynych, Great Poloz, Aspid, Deep Sea Serpent). Sisters armor follows the sisters composite. The other boss-specific armor sets using custom upgrade recipes still require a result-specific craft audit. No weapon, jewelry or accessory achievements are added. Runtime and remaining boss coverage audit are not complete.

## Custom icon pass: story milestones
First eight bespoke 32x32 transparent pixel-art sprites replace book placeholders for Yaga, Bayun and the Mor story. Display-only items are registered and explicitly hidden in the creative catalogue. Criteria, rewards, parent IDs, and existing item textures are untouched. Remaining story, regional boss, armor, exploration and crafting art is pending. Visual acceptance in game remains outstanding.

## Approved combat icon sheet — group 1
All 68 listed combat milestones use individual 32x32 RGBA sprites extracted from the approved pixel-art sheet, retaining the golden badge borders and transparent outer margins. Hala and Indrik use the corrected distinct silhouettes (pale closed-mouth serpent with turquoise ornament vs open-mouthed red-winged dragon). Source-order mapping is recorded in ACHIEVEMENT_ICONS.json. All existing criterion, requirements, reward and parent data are preserved. The eight story icons remain unchanged. Other groups still require art approval and implementation. Client visual/runtime acceptance remains outstanding.

## Approved armor icon sheet — group 2
All eight armor milestones use the owner-approved complete-set mannequin compositions, extracted into individual 32x32 RGBA sprites with the established gold badge border and transparent outer margin. Source order: snow, desert, steppe, malachite, marine, heat Alatyr, sisters, Earth World. Existing recipes, criteria, rewards and combat parent links are unchanged. Display-only items are hidden from creative and have no survival recipe. The 68 combat and eight story icons are unchanged. Client visual/runtime acceptance remains outstanding.

## Approved exploration icon sheets — group 3
All 48 exploration milestones use 32x32 RGBA gold-bordered location illustrations selected by meaning from the two owner-approved sheets. Mapping order follows REGIONAL_IMPLEMENTATION.json, not raw sheet order. No criteria, rewards or parent links changed. Display-only items remain hidden from creative and have no survival recipe. The 68 combat, eight armor and eight story icons are unchanged. Client visual/runtime acceptance remains outstanding.

## Approved folk medicine icon sheet — group 5
All 11 znakhars' milestones now use unique 32x32 RGBA gold-bordered sprites extracted from the approved coarse-pixel concept. Match by subject: the healing kit (cell 6) belongs to the complete remedies milestone, the antlered healer emblem (cell 9) to the three-staff milestone. Other cells follow catalog order. Existing criteria, rewards and parent links are unchanged. Display-only items remain hidden from creative and have no survival recipe. Class/skill group deliberately deferred at owner's request. Client visual/runtime acceptance remains outstanding.

## Approved brewing icon sheet — group 6
All three new brewing milestones use unique 32x32 RGBA gold-bordered sprites extracted from the approved sheet: traditional brewing vat, assorted special beverages, and master brewer's golden trophy composition. Existing criteria, rewards and parent links are unchanged. Display-only items remain hidden from creative and have no survival recipe. The legacy first-batch achievement is unchanged. Client visual/runtime acceptance remains outstanding.

## Approved shipbuilding icon sheet — group 7
All six shipbuilding milestones use distinct 32x32 RGBA gold-bordered sprites extracted from the approved sheet. Meaning-based source order: blueprint (1), first sail (3), larger vessel (4), shipyard hull (2), ship under sail (5), shipwright emblem (6). Raft launch and cargo motifs are symbolic sailing vessels, not literal renders of in-game rafts. Existing criteria, rewards and parent links are unchanged. Display-only items remain hidden from creative and have no survival recipe. Client visual/runtime acceptance remains outstanding.

## Approved story and allies icon sheet — group 8
All four new narrative milestones use distinct 32x32 RGBA gold-bordered sprites extracted from the approved sheet. Meaning-based source order: allied heroes (2), friendship handshake (4), ritual trial stones (3), sealed tale scroll (1). The artwork is symbolic: the hero group is not an exact four-character portrait and the wolf trial motif does not literally depict the wolf. The eight earlier legacy story icons, all existing criteria, rewards and parent links remain unchanged. Display-only items are hidden from creative and have no survival recipe. Client visual/runtime acceptance remains outstanding.

## Approved peaceful life icon sheet — group 9
Both peaceful life milestones use distinct 32x32 RGBA gold-bordered sprites extracted from the owner-approved sheet: harvest basket and homestead (1), settlement banner and crown (2). Existing criteria, rewards and parent links are unchanged. Display-only items are hidden from creative and have no survival recipe. The agreed new-achievement art pass is complete: 150 approved icons plus eight earlier legacy story icons, with the 12 class/skill icons deliberately unchanged. This does not claim that every legacy achievement in the mod has new art, nor that outstanding achievement content or client visual/runtime acceptance is complete.

## Content audit 2026-12-09
Nine additive achievements cover the registered Stargazer and observatory, End composite, two previously missing Kurgan bosses plus their composite, and Dragon/Poloz/Infernal King complete armor. See AUDIT_20261209.json for the verified sources, counts and remaining limitations. All existing definitions and 158 approved icons are preserved. Three new armor sets use actual output/operation/recipe credit, not possession. New icons and titles are provisional. Existing visual parent semantics do not impose a new award gate. Exact nine terminal prerequisites remain unrecovered; do not claim final completion. This audit is static; native tests and client acceptance remain outstanding.
