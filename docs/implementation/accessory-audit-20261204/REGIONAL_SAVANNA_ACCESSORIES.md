# Savanna / steppe ornaments — first implementation

Approved visual direction: twelve inventory icons, warm bone/leather/gold palette, speed and glass cannon. The exact previously discussed numeric catalogue was not retrievable; the following names, effects, ranks and recipes are a provisional implementation, not a claim of prior approval. No changes to weapons, armour, existing bosses, runes or casket release gate.

| ID | Name | Slot | Rank | Effects |
|---|---|---|---|---|
| steppe_amber_ring | Янтарное кольцо степи | ring | UNCOMMON | +10% скорость движения; +5% скорость атаки |
| steppe_fang_necklace | Ожерелье степных клыков | necklace | UNCOMMON | +10% скорость атаки; +12% прямой урон; -2 HP макс. здоровья |
| steppe_scout_headband | Очелье степного разведчика | head | UNCOMMON | +12% скорость движения |
| steppe_ruby_ring | Перстень алой ярости | ring | RARE | +25% прямой урон; +15% входящий урон |
| steppe_wind_charm | Оберег степного ветра | charm | RARE | +25% скорость при спринте |
| steppe_hunter_belt | Пояс степного охотника | belt | RARE | +20% скорость движения; +10% скорость атаки; +10% входящий урон |
| steppe_claw_ring | Кольцо хищного когтя | ring | UNCOMMON | +18% скорость атаки |
| steppe_feather_necklace | Ожерелье золотых перьев | necklace | RARE | +10% скорость движения; +12% входящий урон; +15% скорость при спринте |
| steppe_skull_ring | Перстень черепа гиены | ring | EPIC | +35% прямой урон; -4 HP макс. здоровья; +10% входящий урон |
| steppe_amber_heart | Сердце степного солнца | charm | EPIC | +50% прямой урон; -4 HP макс. здоровья; +20% входящий урон |
| steppe_warlord_necklace | Ожерелье степного воеводы | necklace | EPIC | +25% скорость атаки; +25% прямой урон; -4 HP макс. здоровья |
| steppe_twin_shard_ring | Перстень двух осколков | ring | EPIC | +20% скорость движения; +30% прямой урон; -4 HP макс. здоровья |

Identical items do not stack; regional movement +60%, attack speed +50%, direct damage +80%, vulnerability +50% and health penalty -10 HP are caps across different ornaments. Sprint speed is conditional. Direct damage excludes periodic and designated secondary sources. Attributes are transient and refreshed server-side. The first-pass wearable meshes are slot-specific, client visual check is pending. Recipes use verified existing steppe materials; precise boss trophies and casket allocation remain open. No new casket keys or loot activation.

Validation: static asset checks added; Java/Gradle/GameTests and actual gameplay must pass before treating this as finalized balance.
