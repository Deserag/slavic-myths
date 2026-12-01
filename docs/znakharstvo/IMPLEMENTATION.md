# Znakharstvo: first playable slice

Implemented: dedicated creative tab, table with 3x3 ingredient grid / 4 reusable catalyst slots, server-authoritative crafting, browsable recipe hints, initial consumables and 16 vitality variants. Static RGBA textures use a single layer; no item color registration. Vitality duration variants share the icon of their power tier and identify duration in the tooltip.

Known pending: data-driven recipe type and JEI, true cauldron/press/drying integrations (current preparation recipes are table prototypes), timed processing, consumable and durability catalyst modes, weapon coatings, staffs, accessories, dolls, inventory relics, boss rewards, full localization and automated GameTests. Build and in-game validation are required. No existing item recipes were removed.

## Coatings: initial slice

Three craftable tier-I bags: poison, paralysis, weakness. Apply to a weapon in the other hand; one coating, 10 landed melee hits or 180 seconds, persistent per-stack custom data, PvP rules inherited from Abilities.canHit. Coating tooltip and independent fixed RGBA textures. Cleansing no longer indiscriminately removes boss-specific effects. Remaining coating types and levels II–III, build and game tests pending.
