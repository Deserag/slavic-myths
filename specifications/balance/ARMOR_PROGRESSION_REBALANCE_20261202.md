# Armor progression rebalance, 2026-12-02
Owner direction: biome sets optional side paths, able to compete with (but not replace) infernal endgame armor; expensive strong boss sets remain strong. No new required story progression, boss HP, ability redesign, model, or drop-table changes.

| Set | Defense | Toughness | Bonus HP | Sockets/piece |
|---|---:|---:|---:|---:|
| Steppe | 17 | 0 | 6 | 0→1 |
| Perunite | 18 | 4→6 | 5→8 | 3 |
| Rogue | 20 | 8 | 12 | 3 |
| Vedun | 18 | 6 | 14 | 3 |
| Zhara | 20→22 | 12 | 5→10 | 2–3 |
| Marine | 20→22 | 10→12 | 16 | 2→3 |
| Poloz | 20→24 | 12→14 | 14→18 | 2 |
| Gorynych | 19→25 | 8→12 | 20 | 3 |
| Snow | 24 | 16 | 16 | 3 |
| Desert | 25 | 10 | 16 | 3 |
| Infernal King | 26 | 16 | 15 | 3 |
| Sisters | 27 | 8 | 20 | 3 |
| Malachite | 28→25 | 14 | 18 | 3 |
| Earth World | 34 nominal | 18 | 26 | 4 |

Poloz retains netherite donor + 2 scales per piece, custom material keeps vanilla netherite enchantability/repair ingredient, existing 22% incoming damage reduction and knockback bonuses. Gorynych retains perunite donor route and adds diamond donor alternative (each piece still consumes 1 scale, 2 perunites, 2 diamonds; no cheaper boss bypass). Existing registry IDs and abilities preserved. Sisters, Infernal King, Earth World untouched including flight. No broad cap on mixed sets without measured evidence.

## Material budgets
- Marine: diamond donors; 4 shell plates, 3 pearls, 5 deep serpent scales, 3 storm hearts, 3 pike fangs. One kill of each of the five sources covers this armor in isolation. Alternative gear competes for the same rewards.
- Desert: 10 iron, 1 gold, 4 chitin, 1 solar crystal; the guaranteed minimum from Sand King, Hala, Indrik, Ant Queen covers one set. Reduced recipe cost rather than inflating loot or weapon supply. 
- Malachite: same 14 bronze / 4 agate gold / 4 jasper steel; one eye, griffon feather, clay core, gold lizard scale, four independent trophies. Aspid hearts deliberately reserved for Earth World, not required for this optional set.
- Snow: 4 netherite donors + 4 original upgrade templates + four tempered winter ingots. Batch of 4 made from four existing winter steel, one Gluheya shard, one Wolverine fang and one Auka core. No new mandatory boss or region. Existing winter steel remains available for weapons and armor repair.
- Rogue: actual Bauk loot is ONE hide, ONE wool, TWO claws, plus fang. Prior recipe incorrectly required five hides; redistribute across four leather donors without increasing drops. Retain class effects and stats. 
- Vedun: previous claim of no boss requirement corrected: two forest charms require two Leshy hearts, from actual recipe/loot. Retain cost and effects rather than invent a new trial or restrict class access.
- Earth World remains one full seven-serpent reward cycle in isolation; materials consumed by other equipment can require additional boss victories. Not a guarantee of obtaining all sets in one expedition.
- Unique single pieces and stacking of runes/classes remain separate follow-up measured tuning; no speculative blanket nerf.

Verification: changed existing historical health assertions to new values; add static recipe-budget regression to armor branch CI. Native build, combat/recipe GameTests, in-game loot reproducibility and exact balance are not certified in the connector-only environment. Prior CI had Marine GameTest failure; unchanged baseline must be distinguished from new regressions.
