# Equipment ownership and remaining architecture work — 2026-12-06

Working checkout: D:/Модификации славянского мода/slavic-myths.
Branch: refactor/weapon-architecture. Baseline: f19fec3537e2e1c7d83cfd7ad9c8c5d3c78cbf7c.
Fetch and ff-only upstream update: already synchronized. Separate ongoing entity/boss
work on origin/refactor/worldgen-architecture was inspected by commit summary only;
no boss relocation or unrelated branch integration was performed.

## Completed ownership migration

105 classes are grouped under content/armor, content/accessories and content/runes,
with regional subpackages retained. The five migrated armor client classes live in
client/armor/{nethersmithing,sisters}; they stay outside common gameplay packages.
The manifest records every old/new fully qualified name and original class body.
Accessories include the Curios/event/payment helpers and four base passive charms.
Runes include definitions, balancing, foundation/rework/rare/craft/runtime/network,
regional adapters, projectile entities and tool-rune mixins. RPG paths/classes and
workstation UI remain in their existing owning system.

References were updated across Java, registration/bootstrap, client/JEI, tools,
source-reading checks, Gradle and five mixin package configurations. Registry IDs,
NBT/data components, packet identifiers, attribute IDs, balance values and resources
remain unchanged. Existing regional register/event ordering is retained. The one
visibility adaptation is ZnakharJewelry.register: public entry point for the existing
ZnakharContent bootstrap; its implementation and invocation order are unchanged.
Other class bodies compare exactly after reversing qualified-name changes.
Boss consumers receive imports/qualified-name changes only.

## What remains

- Equipment semantic consolidation: shared immutable armor/accessory metadata,
  canonical effect and acquisition descriptions; current regional tables and
  public mutable catalogs are retained to avoid changing behavior in a relocation.
- Mixed item bootstrap remains in item/ModGear, registry/ModItems and related
  registration facades. Split ownership only after initialization-order baselines;
  never relocate just the armor half of a mixed registrar by filename guessing.
- Existing general armor/accessory renderers are already under client; grouping
  all client models/renderers/screens is a separate broader client migration.
- Rune stacking, reload lifecycle, schema migration and all multiplayer/visual
  acceptance remain separate work. Offline codec tests cover only their stated scope.
- Outside this task: bosses/entities (parallel owner work), worldgen/settlements,
  storage/brewing remaining lifecycle boundaries, ship internals, shared persistence,
  global balance bootstrap/reload and formatter gates. The architecture checklist
  still contains historical pending entries and is not a percentage-complete metric.
- The root docs reorganization is on fix/ships-post-flight-interactions, not yet
  integrated into this architecture branch. Do not silently restore or overwrite
  that migration when integrating branches.

## Verification

PASS: 105 original class bodies (one documented visibility change), all configured
mixin class targets, 13054 runtime resource snapshots, architecture inventory self-test.
Snapshot normalization ignores text checkout line endings, not binary content.
Java compilation and clean production build: PASS.
Existing offline suites: PASS, 96128 checks total (rework 398, foundation 75066,
rare runes 20491, armor 173). Three profile server test source sets: compilation PASS (marine armor, armor287, accessories278). Three same-package marine tests moved with their owning classes; production package-private test seams remain private to their package.
Two obsolete fixture contracts were corrected against unchanged baseline code:
RuneBase already supports tier IV/perunite; RuneState already persists four slots
and repeated IDs. The armor task no longer requires a missing local .tools folder.
No gameplay rule was changed to satisfy these tests.
Minecraft clients, GameTest servers and multiplayer were not launched for this task.
