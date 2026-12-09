# Tale book expansion

- Preserved existing tale IDs, saved stages, hints, quest actions and advancement tree.
- Added 34 authored entries (regional encounters, structures, seasonal rites and mechanics). Ritual instructions are derived from MaslenitsaRitual, KupalaRitual and DozhinnikRitual. Structure entries describe registered structures, not guaranteed spawns.
- The reload listener supplements missing registered creatures (non-MISC or explicitly known region entries) and groups registered items into read-only catalog pages of up to 16. Hidden technical aliases and spawn eggs are omitted from the item index. Unclassified registered items go to Other. Generated references cannot award discoveries and are excluded from the journal count.
- The client lists chapter groups and searches item display names as well as entry titles/IDs. The item catalog uses actual loaded recipe outputs and the installed ZnakharRecipes list. It does not invent crafting recipes for loot or unsupported custom stations.
- Missing creature-specific descriptions use an explicit registry-only fallback, not invented combat statistics or rewards. A later boss-by-boss audit is needed for full tactical descriptions. This pass does not document unreleased End concepts or change game balance.
- RU/EN entries use separate language namespaces. Existing localized pages are untouched.
