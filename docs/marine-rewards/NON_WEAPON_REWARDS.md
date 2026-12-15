# Marine bosses — non-weapon reward pass

Base: ad01ff17a1deda8de87a13fd6317f062d84d9927 (forbidden-city). 37 items: 12 Curios accessories, 11 socket runes, 14 resources. Individual independent drop rolls from the killing blow; 12% pair reward once both ship bosses die. No weapon registrations, recipes, or first-weapon flags. The guarantee must be implemented with the weapon pool later.

- captain_signet — Перстень капитана
- boarding_belt — Пояс абордажника
- fallen_crew_medallion — Медальон погибшей команды
- lost_souls_necklace — Ожерелье заблудших душ
- dead_sea_earrings — Серьги мёртвого моря
- navigator_compass — Компас погибшей кормчей
- kindred_souls_amulet — Амулет родственных душ
- mor_depths_heart — Сердце Моровых глубин
- drowned_king_crown — Корона затонувшего царя
- bottomless_pool_ring — Кольцо бездонного омута
- sunken_kingdom_eye — Око затонувшего царства
- depth_pressure_ward — Оберег глубинного давления
- rune_boarding_iii — Руна абордажа III
- rune_captain_resolve_iii — Руна капитанской стойкости III
- rune_last_order_iv — Руна последнего приказа IV
- rune_drowned_iii — Руна утопших III
- rune_ghost_trail_iii — Руна призрачного следа III
- rune_wandering_soul_iv — Руна блуждающей души IV
- rune_infected_waters_iii — Руна заражённых вод III
- rune_depth_pressure_iv — Руна глубинного давления IV
- rune_abyss_absorption_iv — Руна поглощения IV
- rune_sunken_kingdom_iv — Руна затонувшего царства IV
- rune_abyss_shell_iv — Руна бездны IV
- fallen_captain_soul — Душа погибшего капитана
- fallen_navigator_soul — Душа погибшей кормчей
- cursed_steel — Проклятая сталь
- ghost_chain_link — Звено призрачной цепи
- ghost_pearl — Призрачная жемчужина
- dead_sea_shard — Осколок мёртвого моря
- captain_seal — Печать капитана
- navigator_seal — Печать кормчей
- mor_abyss_core — Ядро Моровой бездны
- infected_tentacle — Заражённое щупальце
- mor_abyss_scale — Моровая чешуя
- depth_pressure_crystal — Кристалл глубинного давления
- infected_prismarine — Заражённый призмарин
- sunken_kingdom_seal — Печать затонувшего царства

Known QA needs: dedicated server/client compile, all effect paths, launcher/projectile provenance, Curios removal and multiplayer. The wandering-soul bonus is applied to the fifth hit rather than a separate autonomous projectile in this pass. Summon-duration support covers explicitly timed mage, Viy and medallion summons. Inventory assets authored separately.

## Main integration resolution
The existing SeaRelicMaterials and SeaRelicWeaponLoot own all 14 material registrations and drops, plus the first-weapon guarantee. Do not register or drop a second copy from MarineBossRewards. Existing IDs retained: captain_soul (fallen_captain_soul), navigator_soul (fallen_navigator_soul), spectral_chain_link (ghost_chain_link), spectral_pearl (ghost_pearl), mor_scale (mor_abyss_scale); the nine shared material textures and translations stay as in main. Only 12 accessories and 11 socket runes are newly integrated. The rune rows use the main runes tab. Runtime and Gradle QA remain pending.

## Trophy correction — 2026-12-15
The three placeable marine boss heads were removed at the owner's request. Do not generate head trophies for human or formerly human bosses; do not use inventory portraits as block-face textures. All other marine reward definitions and their drop chances are unchanged.
