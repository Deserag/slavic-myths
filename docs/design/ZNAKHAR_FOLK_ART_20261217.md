# Znakharstvo folk art pass — 2026-12-17

Approved direction: no glass jars; clay, linen, wood, birch bark, bone and herbs. Preserve gameplay and IDs. Source sprites at native pixel resolution; distinguish effect and tier.

Scope: 97 distinct item sprites (93 at 16×16, four staffs at 32×32), 97 explicit item model mappings, two 16×16 table face textures. The existing crafting-table block geometry and interaction are retained. Staffs use the standard extruded handheld item model. No Java, recipes, loot or gameplay changes. No modifications to End or Academy.

Reproduce: `node tools/znakhar_folk_art.cjs`. Verify byte-for-byte source assets, uniqueness and transparency: `node tools/znakhar_folk_art.cjs --check`. All assets are committed; no Node dependency at build or runtime.

Visual acceptance in the actual game (creative inventory, held items, table) remains pending. Reference images are artistic direction, not pixel-exact source textures.
