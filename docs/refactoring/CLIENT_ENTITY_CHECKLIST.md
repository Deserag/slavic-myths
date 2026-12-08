# Entity and transport presentation — main

Baseline 7a795d39d6c3b6a70c9b034862631e1b06437a9b. Scope: entity/transport presentation only. Equipment, item models, RPG, production UI and other Codex-owned registrations are not moved. Preserve native registration order and IDs, textures, animation timing, geometry, sounds and common/client distribution boundaries. No new event subscriptions. Manual builds, tests, game and visual/audio acceptance remain deferred.

## Checklist

- [x] Inventory shared ClientSetup (581 lines): mixed explicit listener registration, direct entity renderers, layer definitions, item properties, menus and extensions. Shared dispatcher stays in place; only narrow entity-owned slices.
- [x] SistersClientBindings owns 17 sister/Viy renderer bindings and 4 layer definitions; preserve the intervening Posad projectile registration at its original position. Three identical renderer/layer locations are single-source constants, with unchanged resource namespace/path/layer. Ledeya native constant retained.
- [x] MorovoyRavenClientBindings owns the four raven family renderer bindings.
- [ ] Continue entity renderer groups and explicit listener ownership; account for existing source gates before moving assertions.
- [ ] Review model/animation common helpers and transport render boundaries; preserve approved ship visuals.
- [ ] Review entity sound playback and lifecycle boundaries.
- [ ] Final source dependency/registration/resource review, deferred build and visual/audio acceptance.

Source preparation reversed delegate replacements to the exact baseline ClientSetup. Existing listener method references, resource files, all renderer implementations and equipment/production registration remain unchanged. No manual build or tests executed.

Regional binding continuation: SavannaClientBindings (18 registrations, including separately ordered eagle), BadlandsClientBindings (11), NetherEncounterClientBindings (6, including existing Mor visual entities). Native factory expressions, shadow sizes, type references and original interleaving are unchanged; RuneVisual and all production/item registrations remain in ClientSetup. Exact dispatcher source reconstructed during preparation. Existing renderers/resources untouched. No manual build/tests.

Additional direct renderer families: Kurgan, bandits, water creatures, spirits, hunt and wildlife. Original statement order and native factories retained; wildlife keeps the original regional interleave. Existing historical resource/Rusalka source assertions now follow their precise owner and verify dispatcher wiring; not executed. Singleton and mixed equipment/production calls remain in ClientSetup pending review.

Model/animation shared helper: FolkModelGeometry.pose performs exactly the original setPos then X/Y/Z writes, with authored constants retained at call sites. Poludnitsa (62), Polevik (43), Bannik (31) and Kikimora (34) now use it for 170 explicit baseline pose writes only. Original statements reconstructed exactly by reversing the call transformation. Constructor meshes, animation phase formulas, visibility, transitions and public fixture APIs unchanged. No manual build/tests or visual acceptance.

Transport presentation: ShipVisualPalette owns the existing renderer-local 8-entry access-ordered palette cache, visual decode/fallback and opaque-neighbour culling. FirstShipRenderer retains native render order, bed/chest block-entity rendering, helm, sails, lighting, transforms and public renderer identity. No physical collision, cargo, resource or geometry changes. Original dispatcher/source block reconstructed; manual build/visual tests deferred.

Entity audio slice: BayunAudioController owns original UUID song map, 10-tick loaded-cat scan, 32-source admission and logout clear; TaleClientEvents retains original event subscriptions, charm and dialogue and call order. BayunSong retains native fade, audibility and position. MaslenitsaMusicTarget owns original nearest-active-boss selection; phase tracks, score, music channel, duck, clock, reset and tone lifecycle remain native. RusalkaSound gate APPROVED_VOCALS_AVAILABLE=false and audio quarantine explicitly unchanged; FrostStreamSound and Gusli item channel remain native (item ownership Codex). No sounds.json, OGG, ModSounds registration or approved resource change. No audio acceptance claimed.

Explicit listener review: regional entity-only marine/desert/winter/underground listeners extracted to RegionalEntityClientListeners, each still registered individually on the original bus in the original order; marine trophy block renderers are kept in their exact original positions. Mixed client families, equipment input/extensions and shared registrars retain original ownership to avoid changing ordering or crossing Codex scope. No new listeners or resources; no manual build/tests.
