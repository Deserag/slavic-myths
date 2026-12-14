# End drop armor

Implementation branch feature/end-drop. No Minecraft launch or gameplay acceptance performed.

- Wanderer: lighthouse, Sirin, sky whale materials. Armor 28, bonus HP 22; void rescue 72000 server ticks.
- Lord: dragon mother, Stargazer, Chernorizets materials. Armor 32, bonus HP 28; empty-hand LMB step up to ten blocks, 1200 ticks. Helmet shield 12 HP, recharge after 160 ticks without damage, 2 HP per second; chest ten charges, next hit burst.
- Archmagister: six Academy boss seals, two drops per eligible boss kill. Armor 34, bonus HP 30. Spell damage +15%, magic reflection 25% every 600 ticks, skill cooldown reduction, full-set heal.
- Primordial: retain IDs, Creator/Devourer rigs and final boss drop. Creator 34 armor/30 additional HP, Devourer 36 armor/40 additional HP. Both fly. Shift+RMB is shared transform slot and replaces swarm/infection slot; existing separate ring switching remains intact.
- All sets have generated 32x32 inventory icons extracted from the approved sheet. Three new rigs are interpretations of the concept art, not verified in-game screenshots.
- Cooldown modifier wired to Academy, End, regional family and independent/extra ability executors. Native legacy handlers outside these paths still require explicit coverage review.
- Shield is rendered as hit/recharge particles and a numerical segmented HUD; magic reflection currently uses a visible trace and direct retaliatory hit rather than a separate travelling projectile.
- QA scripts verify immutable numeric values, asset references and old Academy atlas preservation. Compile, in-world rendering, combat behavior, flight handoff, death/relogin and multiplayer require validation.
