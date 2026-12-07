# Bogatyr entity architecture — main

Baseline cef152bf60005b362588e2c196092f05d9ae4b56. Five native subfamilies: core (Ilya/Idolishche), finist (Finist/Kartaus), kalin (Kalin/soldiers/horse), marinka (Dobrynya/Marinka), skim (Alyosha/Skim). Four native shared actor facades retain their original tracked IDs and animation protocols. Existing external family rule/content/encounter ledgers remain distinct owners.

- [x] Inventory five subfamilies and four shared actor facades.
- [x] Common primitive combat geometry and absolute cooldown/NBT operations, with distinct Poloz admission, edge clamps, cone tolerances and reload map-clear policies retained.
- [x] Core encounter combat and state (principal source boundaries).
- [x] Finist and Kartaus principal combat and prop/controller boundaries.
- [x] Kalin native combat, lance and army lifecycle; existing soldier/horse owners retained.
- [x] Dobrynya and Marinka principal combat boundaries.
- [x] Alyosha and Skim principal combat and threat boundaries.
- [x] Factory/attribute expressions, principal native sync and helper ownership source review.
- [ ] Deferred build, exact-source contracts and gameplay acceptance.

Main only; no manual build or tests; no intentional gameplay or balance changes.

IlyaAttackExecution owns native action impacts, finish transitions and taunt delivery. IlyaRecovery owns refuge planning, movement, recovery timeline and its three existing NBT fields. Public owner/encounter/recovery-budget fields and hero ledger callbacks remain native; no duplicated state or changes to action/sync protocol. Source inspection only.

IdolishcheAttackExecution owns native skill priority, attack timeline, locked heading, capture/rescue, minion feeding, poison and hit journals, and interrupt accumulation. Existing multipart hands, public state/methods, encounter journal, target policy, contribution/reward and native tracked IDs remain with IdolishcheEntity. Preserved cleanup sequence and original state reset boundaries. Ilya/Idolishche principal combat/recovery extraction complete; remaining family ownership review. Source-only, uncompiled.

Post-extraction source review corrected the poison tick target predicate to use the native owner. Idolishche tracked declarations/defaults compared with baseline and unchanged. Compile still deferred.

IdolishcheThreat owns taunt deadlines, player/ranged-hit journals, pressure and original ordered target selection; native reward contribution and encounter reset remain separate. Existing reset deliberately clears only hit/pressure journals, not taunt deadlines. Core main combat/recovery/threat slice complete. No compile or runtime acceptance.

Finist falcon watch/dive/intercept controller and Kalin lance flight/collision extracted. Existing sync writes and projectile cleanup retained; no new native entity types. Further family boundaries remain open. No build/test execution.

Kartaus native wave/chain and action impacts, Dobrynya native spear/ward/transformation/recovery timeline extracted. Existing owner state, synchronized fields and encounter callbacks retained. No build/test execution.

MarinkaAttackExecution owns spell impacts, offensive budget, footprint and flight/aim state; native clone/arena/ward lifecycle remains authoritative. AlyoshaAttackExecution owns dodge planning, saber/bow/taunt impacts and accuracy/daring state, retaining original NBT deadline. No build/test execution.

SkimBeastAttackExecution owns native attacks, locked leap and flank motion; public capture and stamina remain native. FinistLeapExecution owns collision-checked leap planning and motion; synced morph and committed target stay native. No build/test execution.

KalinAttackExecution owns mounted/ground action sequencing, cast selection, parry, charge journal and army command dispatch. Existing lance component, horse native clock, soldier list, encounter and surrender ledger retained. No build/test execution.

BogatyrEntityRegistry owns 22 original factory expressions; BogatyrAttributes owns 19 original attribute builders. Original content registration holders/listener order, IDs, dimensions, tracking and values retained. Kalin extracted distance queries qualified in source review. No build/test execution.

KalinArmyEncounter owns soldier spawn placement, pruning and removal through the original public membership set. FinistAttackExecution now owns active sword, mark, inspiration and leap dispatch with original native sync callbacks. No manual build/test execution.

KartausProps owns anchor/curse lifecycle, guard planning/spawning and prop admission; original public membership sets and synced guard positions remain native. SkimBeastThreat owns score policy, taunt/adaptation deadlines and miss journal, using the original public threat map. No build/test execution.

## Main structural closure

All five principal Bogatyr subfamilies now have separate native combat execution components. Seven principal entities changed in the remaining four subfamilies; compared their 33 tracked allocation declarations/defaults against baseline 682a610e503f3031bcdc938cb253c9da2c6357c5, unchanged. All 22 deferred factory builder expressions and 19 attribute expressions compared against the same baseline (only generic qualification and class qualification normalized), unchanged. Original public membership maps/sets are not duplicated; props, horse, soldiers, projectile and rune entities retain their own lifecycle, existing content holders/listeners retain registration order, and encounter ledgers/reward APIs retain ownership. Native phase, selection where naturally tied to the entity, lifecycle hooks and simple NBT remain in their owners. No blanket claim of identical runtime behavior: full compile, source-exact verification contracts, integration and gameplay/performance acceptance are deferred. Next remaining direction is the hunting family, then ordinary mobs/NPCs.
