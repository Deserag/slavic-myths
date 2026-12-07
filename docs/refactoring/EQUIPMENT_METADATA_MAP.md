# Equipment metadata and bootstrap map — 2026-12-06

Baseline: 66f574cf5. Static source inventory; consumer counts are lexical references, not a compiler graph.

| Owner source | Other Java consumers | Registers content |
|---|---:|---|
| `src/main/java/org/slavicmyths/content/accessories/Accessories.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/accessories/BaseAccessoryCatalog.java` | 1 | no |
| `src/main/java/org/slavicmyths/content/accessories/BossAccessories.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/accessories/EarlyAccessories.java` | 9 | yes |
| `src/main/java/org/slavicmyths/content/accessories/ExchangeAccessories.java` | 19 | yes |
| `src/main/java/org/slavicmyths/content/accessories/ExchangeAccessoryMenu.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/accessories/NetherAccessories.java` | 6 | yes |
| `src/main/java/org/slavicmyths/content/accessories/PeacefulAccessories.java` | 12 | yes |
| `src/main/java/org/slavicmyths/content/runes/RareRunes.java` | 9 | yes |
| `src/main/java/org/slavicmyths/content/runes/RitualRunes.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/runes/RuneBalance.java` | 11 | no |
| `src/main/java/org/slavicmyths/content/runes/RuneCraftRecipe.java` | 3 | yes |
| `src/main/java/org/slavicmyths/content/runes/RuneDefinition.java` | 14 | no |
| `src/main/java/org/slavicmyths/content/runes/RuneFoundation.java` | 11 | yes |
| `src/main/java/org/slavicmyths/content/runes/RuneRepair.java` | 1 | yes |
| `src/main/java/org/slavicmyths/content/runes/RuneRework.java` | 12 | yes |
| `src/main/java/org/slavicmyths/content/runes/RuneVisual.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/runes/TrialRunes.java` | 7 | yes |
| `src/main/java/org/slavicmyths/content/runes/industry/MiningRunes.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/runes/marine/MarineRunes.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/runes/netherboss/NetherProgressionRunes.java` | 7 | yes |
| `src/main/java/org/slavicmyths/content/runes/sisters/SisterRunes.java` | 7 | yes |
| `src/main/java/org/slavicmyths/content/runes/sisters/TremorRune.java` | 2 | yes |
| `src/main/java/org/slavicmyths/content/runes/tools/ToolRuneTrees.java` | 1 | no |
| `src/main/java/org/slavicmyths/content/armor/marine/MarineArmor.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/armor/nethersmithing/NetherArmor.java` | 8 | yes |
| `src/main/java/org/slavicmyths/content/armor/regional/RegionalArmor.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/armor/savanna/SteppeArmor.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/armor/sisters/SistersArmor.java` | 9 | yes |
| `src/main/java/org/slavicmyths/content/armor/winter/SnowArmor.java` | 5 | yes |
| `src/main/java/org/slavicmyths/content/accessories/badlands/RegionalBadlandsAccessories.java` | 6 | yes |
| `src/main/java/org/slavicmyths/content/accessories/desert/RegionalDesertAccessories.java` | 7 | yes |
| `src/main/java/org/slavicmyths/content/accessories/industry/IndustryAccessories.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/accessories/marine/MarineAccessories.java` | 4 | yes |
| `src/main/java/org/slavicmyths/content/accessories/savanna/RegionalSavannaAccessories.java` | 9 | yes |
| `src/main/java/org/slavicmyths/content/accessories/winter/RegionalWinterAccessories.java` | 10 | yes |
| `src/main/java/org/slavicmyths/content/accessories/znakharstvo/ZnakharJewelry.java` | 2 | yes |

## Phases and boundaries

Definitions needed by item/material registration are bootstrap metadata, not runtime
reload data. Registration facades retain IDs, callbacks, deferred holders and order.
Armor material ingredients remain lazy suppliers in the facade to avoid initializing
boss/content dependencies while loading pure definitions. Item attributes and tooltips
are consumers; effect event handlers remain server authorities. Loot/JEI/client
consumers keep existing facade APIs. No effect or persistence algorithm moves in this slice.

First regional family: RegionalArmor (desert, malachite, earth_world, rogue, vedun).
Consumers include RegionalArmorEvents, ClassArmorEvents, EarthWorldArmorEvents,
RegionalArmorModel, armor tooltips, crafting/loot and item bootstrap. Pure definitions
own defense/HP/toughness/knockback/durability/speed; material ingredient suppliers,
rarity, callback sequence, modifier IDs/operations and activation remain in the facade.

Remaining families: marine, snow/winter, nether, sisters armor; regional and early/
peaceful/exchange/boss/industry/burial/znakhar accessory catalogs; rune bootstrap and
regional definitions. Preserve existing small pure Rules classes and public adapters;
do not duplicate their authoritative values into an unrelated new table.
