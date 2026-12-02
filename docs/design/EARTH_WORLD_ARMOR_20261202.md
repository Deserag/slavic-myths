# Earth World armor
Owner-approved serpent head and inventory reference, 2026-12-02. Four individual 32x32 pixel icons derived from the approved art; real independent cuboid armor geometry for both skin types, no forearm pieces, full leg circumference. 232 cuboids. Nominal armor 34 (vanilla armor attribute caps effective value at 30), toughness 18, +26 HP, knockback resistance 70%, 4 nominal rune sockets; all existing sets remain unchanged. Durability +500 over original regional baseline. Helmet poison immunity, harmful duration -35%, magic damage -15%; chest incoming -20%; legs outgoing +20%; boots speed +25%, fall damage -80%, crouching while falling supplies short slow fall. Active 400 ticks / cooldown 1800 ticks: flight lease, +35% outgoing and +4 additive elemental damage, ignition, incoming -25%, 35 damage burst (6 blocks, <=10 hostile visible targets). Particle serpent approximation, not a separate rendered serpent entity. Activate sneak + right-click a block with empty hands. Shared flight cleanup with existing sister/rune flight, no gamemode changes. Cooldown persisted through PathData.
## Material budget
- gorynych_scale: 4
- skarapeya_fang: 2
- indrik_venom_gland: 1
- poloz_core: 1
- aspid_heart: 2
- poloz_scale: 8
- skarapeya_scale: 5
- deep_sea_serpent_scale: 5
- ocean_zmey_storm_heart: 1
Minimum first-clear rewards cover one set if not already spent: Poloz 1 core and 8 scales; Gorynych 4 scales from legitimate claim; Skarapeya 5 scales and 2 fangs; Indrik 1 new unique gland (existing generic gland also drops from Lamya, so cannot prove Indrik origin); Aspid 2 hearts; Deep Sea Serpent 5 scales; Ocean Zmey 3 storm hearts. Poloz core limits one complete set per cycle. Poloz repeatable ritual and Gorynych existing shedding, other boss repeat/availability not changed. No arbitrary increase of existing rewards. Recipes on armorer table, no base armor or unrelated material. New gland reuses generic gland art. Fourth socket already supported by component codec and UI; nominal capacity added for this material only, standard rune-forging costs retained. Armor count/health values and resource references verified statically; compile, dedicated/client GameTests, combat/flight lifecycle, visual match and multiplayer remain unverified.
