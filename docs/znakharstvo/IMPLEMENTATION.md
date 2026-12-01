# Znakharstvo: first playable slice

Implemented: dedicated creative tab, table with 3x3 ingredient grid / 4 reusable catalyst slots, server-authoritative crafting, browsable recipe hints, initial consumables and 16 vitality variants. Static RGBA textures use a single layer; no item color registration. Vitality duration variants share the icon of their power tier and identify duration in the tooltip.

Known pending: data-driven recipe type and JEI, true cauldron/press/drying integrations (current preparation recipes are table prototypes), timed processing, consumable and durability catalyst modes, weapon coatings, staffs, accessories, dolls, inventory relics, boss rewards, full localization and automated GameTests. Build and in-game validation are required. No existing item recipes were removed.

## Coatings: initial slice

Three craftable tier-I bags: poison, paralysis, weakness. Apply to a weapon in the other hand; one coating, 10 landed melee hits or 180 seconds, persistent per-stack custom data, PvP rules inherited from Abilities.canHit. Coating tooltip and independent fixed RGBA textures. Cleansing no longer indiscriminately removes boss-specific effects. Remaining coating types and levels II–III, build and game tests pending.

Relic slice: six consumable relics and four reusable elite/boss drops; inventory activation, per-player and per-stack persisted cooldowns, death rescue, area attack and control, cleansing, healing and hunger recovery. Pending in-game verification and boss-specific custom encounter death paths. All new relic sprites are single-layer static RGBA.

## Rechargeable staffs

Three craftable staffs (healing, cleansing, vitality), three types of charge, 10 persistent charges each, refill using opposite hand. Self and explicitly allied players within five blocks, no charge spent without a useful target, five-second use cooldown. Six independent fixed-color PNGs. Higher capacity tiers and gameplay tests pending.

Catalyst and interface slice: retained the concurrently implemented support staves (heal, cleanse, vital; ten charges; self and allied players), removed overlapping registrations and assets. Category navigation in the recipe book. Catalysts support KEEP, CONSUME, DAMAGE with server-side validation; compact 234px UI. Pending staff upgrades, area staff variants, additional effects, cauldron and other station integration, ritual dolls, jewelry, JEI, full localization and game/build verification.

## Coating expansion

Nine coating types, tiers I–III (10/25/50 landed hits, 3/6/12 minutes). Tier III retains Leshy-heart catalyst. Added necrotic healing reduction, sleep debuffs, nearby-hostile Mor poison, native CutEffect, hunger exhaustion, frost control. Area and control respect existing combat policy. Fixed RGBA sprites per coating type; tiers identified by names and tooltips, with shared base sprite for now. Gameplay tests pending.

## Ritual dolls

Needle captures target UUID on successful player attack (sneak to replace sample); table binds blank doll using retained needle, clearing its sample. Seven craftable single-use compounds applied with opposite hand, persistent doll identity. Rituals target only loaded living entities within 64 blocks in the same dimension, obey combat/control and boss protections. Death threshold 50 HP, 15-minute player cooldown, lethal PvP off by default and configurable with allowRitualPvpExecution. Normal damage path preserves death protection. All assets static RGBA. The altar/cauldron process remains table prototype until station integrations. Build and gameplay validation pending.

## Jewelry saturation
Six craftable paper templates and existing altar integration. Hold the template and one eligible existing Slavic Myths Curios item in opposite hands; interact with idle altar. One persistent additional effect per stack, original item data retained. Effects only active in Curios slots and do not stack by type. Balance: +4 HP, 10% melee lifesteal capped at 2 HP, one vanilla debuff removed per minute, +15% received healing, poison for 3s per 10s, death rescue at 1 HP with 15-minute cooldown. Poison template uses spider eye as the existing ingredient; venom gland ID was not found. Independent single-layer RGBA textures; no tint. Build, Curios tooltip/altar interaction and gameplay verification pending.

## Actual preparation stations: press, vat, metal pot
Existing fruit press gains a bottle-first mode. Three different medicinal herbs or any three tagged berries are pressed for 160 ticks; the original fruit processing remains unchanged. Loaded ingredients can be retrieved before processing; pending results are saved using the existing BrewTile fields. The cleansing base uses the existing 50-second vat infusion. Blood base moves from its prototype vat recipe to a metal-pot alchemy recipe (60 seconds), poison concentrate moves from instant table prototype to the metal pot (40 seconds). Alchemy uses direct output slots instead of food servings and retains existing kitchen save fields. Table recipe book remains a station hint and rejects instant crafting of these five recipes. No new blocks or item tint. Build, recipes reload, in-game and regression tests pending.

## Recipe-book interface
Four catalyst slots in one vertical column, independent nonoverlapping 3x3 ingredient grid and output. Toggleable left book with all recipes, eight categories, search, craftable-only filter, pages, recipe thumbnails and narrow-window overlay. Selection uses indexed server menu actions; automatic transfer is planned on copies and applied only when all ingredients/catalysts fit. Sampled ritual needle and catalyst durability checked. Station recipes remain visible in all mode, but cannot be crafted on the table. Optional JEI plugin adds real table recipes and station/source hints. Static coverage: 95 item registrations, 91 recipe outputs in 102 variants, 4 intended mob reward relics; external resource IDs and in-game behavior require runtime verification. Build not run in connector environment.

Recipe-book follow-up: non-table recipes display station-specific ingredients/hints, press has its own JEI recipe category (any three tagged berries). Fixed unreachable Firebird relic: one additional rebirth relic per natural visit, persisted by encounter ledger; existing two/three ordinary drops retained and no death/spawn-egg route. Nine Mor, Leshy and Auka use actual registered entity IDs in LivingDropsEvent. Runtime validation still pending.

Static follow-up audit: 95 registrations; 102 variants / 91 distinct recipe outputs; all internal dependencies reachable given external resources and four encounter rewards; no unknown output IDs, no slot-capacity overflow. All 50 menu slot bounds are inside 224×230 and do not intersect either main control. Availability calculations now refresh only when inventory contents or selection change. Static checks are not a compiled build or gameplay test.

## Responsive side-by-side recipe book (windowed UI fix)
Removed the narrow-window overlay entirely. Both panels now use one layout record for rendering, pointer hit tests, paging and JEI exclusion dimensions. The book consumes available width, up to 270 logical GUI pixels; narrow screens use compact category icons with full-name tooltips and fewer recipe columns. The regular crafting-table icon is replaced by the actual Znakhar table item. The book background is drawn in the same pass as the table, before vanilla slots and cursor items; no elevated artificial Z layer. The book stays open after selection, and crafting/inventory remain interactive. Geometry audit: 6405 window sizes (logical width 320–1600 and five heights >=240), including 428×240, passed containment and separation. No compiled/in-game verification yet.

Compact pagination follow-up: full-width footer below the last category, so page counter is not truncated even with two recipe columns. Previous/next drawing and hit rectangles use identical 14×12 bounds. Static geometry verified at logical widths 320–1600.

## Polish and special items
Shared category/order catalog for creative and recipe book; names colored by five tiers (white, green, aqua, purple, gold). Category changes hide stale recipe ghosts until selection. Coatings support secondary-click with carried consumable on weapon in player inventory, and existing opposite-hand use; both share one server-side consumption path. New rare protection powder: 3-block mobile ring for 15 seconds, 30-second cooldown, four buffs and four debuffs subject to existing PvP/alliance/encounter/control rules. Legendary reflection staff: aim within 12 blocks, transfer one finite vanilla harmful effect from user to eligible enemy at twice remaining duration, three successful transfers then persistent 10-minute cooldown. Boss curses and protected targets excluded. Recipes, item models and custom static pixel sprites included. Transformation potions deferred pending approval. Runtime verification pending.

Follow-up checks: cooldown UI restored from persistent player deadlines after login; regeneration and poison tick down between applications. Switching or closing recipe categories cannot leave an invisible previous recipe active. Static coverage: 97 registered znakhary items, 104 recipe variants, 93 unique craftable outputs and 4 encounter rewards. All internal recipe dependencies reachable assuming external ingredients, no unknown outputs or oversized recipes. Actual Minecraft client/Gradle build and GameTests not run here.

## Brewing expansion
40 new drinks (25 agreed beer/mead/special recipes, 15 earlier berry wines and soft drinks), no new raw materials or intermediary item IDs. Shared wort/must items store validated BrewVariant data. Normal/rare/epic/legendary fermented batches yield 8/6/4/2 portions. Nonfermented infusions use existing vat with an empty mug, one portion per preparation; no intoxication. Effects scale duration by quality and complex recipes reach level II only at ready/aged. Unique boss hearts/cores are excluded. Existing items and recipes retained. Dedicated creative tab. Detailed JEI guide and individual textures follow. No runtime tests executed.
