# Legacy weapon continuation — 2026-12-06

Baseline: 2bed181ce, refactor/weapon-architecture. Current upstream already synchronized.
The owner's latest AGENTS instructions supersede older rules and use specifications/
and design/ paths; this checkout still has the old docs tree. No branch switch or
cross-branch documentation migration was performed.

Read-only JVM query confirms 172 catalog entries, 72 typed and 100 legacy entries.
The complete per-ID literal-reference inventory is in
../../tools/refactoring/fixtures/legacy-weapon-inventory.json.
Roles are candidates, not an assertion that all matching sources own registration.

- bone_arrow and basilisk_spear_arrow are ammunition candidates.
- lomeya_hammer_offhand is a paired-item candidate; preserve automatic offhand ownership.
- Shield entries require native blocking/input and acquisition review.
- Other entries require registration/type inspection before assigning a shared definition.

First implementation family: base spears/sulitsas/throwing knives. Map ModItems factories,
ModGear tiers, attributes, repair materials, projectile ownership and native draw/use
before extracting immutable definitions. Preserve IDs, saved stack identity and damage.
Do not apply one generic ability contract to ammunition or paired items.

Status: full inventory recorded; registration/type and numeric dependency map pending.
No production Java/resources changed, no game launch. This is the start of the remaining
weapon assignment, not completion of those 100 entries.
