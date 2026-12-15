# Soul progression I–V (15 December 2026)

Owner approved five tiers, five matching fragments, no upward conversion, Overworld I–IV, Nether IV, End V. The visual reference is translated into flat 32×32 pixel sprites: I small blue soul in a flask; II reinforced green flask; III blue chains; IV purple chains; V gold runic seal without chains. Ten textures; existing registry IDs preserved.

| Tier | Full item | Fragment | Assembly / split |
|---|---|---|---|
| I | soul | soul_fragment | 4 |
| II | empowered_soul | soul_fragment_ii | 6 |
| III | bound_soul | soul_fragment_iii | 8 |
| IV | nether_soul_iv | soul_fragment_iv | 12 |
| V | end_soul_v | soul_fragment_v | 16 |

- Pre-release only: owner confirmed there are no distributed builds or existing player worlds. No old-world migration is required. Obsolete `nether_soul_v` and `legendary_soul` are hidden from the creative catalog. Their registrations and temporary conversion recipes remain until all live chest, quest and recipe references are audited; this is dependency safety, not a backwards-compatibility commitment.
- Native runic anvil, recipes and JEI recipe type are reused. Existing blank IV upgrades using IV soul, V uses V soul plus star core (chorus removed because station accepts three inputs). Same-tier assembly and splitting have equal fragment counts.
- SoulRules contains initial fixed entity rank catalog rather than live HP classification. Entity ID and native admission coverage must be checked against the live registry; the thresholds (I ≤400, II 401–999, III 1000–1499, IV ≥1500 outside Nether/End) are design guides, not automatic health rules.
- Natural combat deaths: separate soul authority, player credit, no creative/spectator/fake players, exclusions for ownership, summons and projections. Existing native reward paths for winter trials, Mother Dragon, Copper Mistress, five story encounters, four Nether reward inboxes, Chernorizets, Mor Raven, Gorynych purification, the Ice Queen's repeated trial, Poloz and native Posad boss victories are integrated separately. Other custom victory paths need runtime coverage. Vanilla mobs do not enter the new catalog.
- Existing old chest and quest rewards are preserved unless explicitly migrated. Original non-soul rewards are not intentionally changed. Ordinary I–III mobs may grant full souls; IV/V mobs supply fragments. Final bosses grant extra souls.
- This is an implementation batch, not a balance acceptance: JSON and localization consistency and source-level inspection only; Java build, real client appearance, survival acquisition, multi-player/reload and full source coverage remain to be verified. Some historical QA fixtures may still expect the previous economy. Do not mark release accepted until these checks pass.

## Follow-up audit
- All 13 `EndFaunaSpecies` ranks corrected to V; fixed three previously misclassified species. Four ordinary hostile bandit types receive rank I. The offline verifier checks those ranks, additional End creature ranks, uniqueness and the ten canonical creative items plus two hidden obsolete items. Source-level assertions passed; full verifier, Java build and in-game acceptance are still pending.

## Nether loot cleanup and Mor form follow-up
- Nine Nether entity tables no longer contain 17 old soul item entries; non-soul entries and their conditions/counts were retained. All 21 checked Nether entity tables (including the ritual retainer) have no competing standard soul entries. The Navya, Cinder and Halls resource generators and the Navya loot verifier were updated accordingly. Special materials such as soul_blight and the named infected soul are not part of this cleanup.
- Four Nether biome families: 20 native ranks checked as IV, with explicit no-reward exclusions for the two ambient species (navya_wisp and sparkling). Native summoned Navya helpers and Mor clones are excluded, independently of other ownership tags. Nether retainer remains unranked. The 24 nether_* chest tables were inspected; no standard soul entry found there, so their contents were left unchanged.
- Mor forms reuse their normal registry entity IDs: the reward lookup now maps six fully transformed forms to the existing Mor ranks. The two higher Mor bosses (Likhо and Ovinnik) use guaranteed boss rewards at III rather than common-mob rolls; other transformed forms retain their assigned ranks. The transformation-in-progress state does not upgrade the reward.
- Standalone JDK 21 test SoulRulesCheck compiled and passed against the exact two Git blobs in e9f177a. The offline Python verifier now runs this Java regression and is part of temporary-testing/run.py (soul-progression, equipment, all). All 21 Nether loot tables and 20 IV ranks passed an independent source check. Full resource verifier, NeoForge build, native death/reload/co-op acceptance and native inbox admission coverage are still pending. Remaining scope: other Overworld sources, quests and chest chains, obsolete registration and recipe references, balance.

## Kurgan and player-facing follow-up
- Owner reported PASS for the previous standalone soul-progression suite. The subsequent Kurgan changes have source-level checks only and must be retested.
- Native KurganFighter.Kind treats DRUZHINNIK as ordinary, not boss. Corrected its rank category to ordinary I; UPYR/NAV stay ordinary I and VOEVODA/VOLKHV/PRINCE stay bosses I. Removed three legacy soul pools; all six entity tables checked for competing canonical soul entries. Both historical Kurgan and Rune Foundation generators no longer reinsert those pools.
- Inspected nine primary Kurgan coffin tables and six burial base tables. Their existing tier-I soul/fragment loot chances and counts are retained. The nine primary tables now have explicit regression assertions. NPC exchanges inspected in ExchangeAccessoryMenu and YagaServices use canonical I/II IDs; their approved costs were deliberately not repriced. The wolf quest descriptor still grants an empowered soul II; native quest claim path has not yet been exhaustively audited.
- Deleted redundant lapis-assisted assembly recipe and removed its tale reference. Historical Rune Foundation generator now uses same-tier-only recipes and does not overwrite the canonical soul assets or tooltips. JEI and the existing runic-materials tale reference all five soul/fragment pairs and ten assembly/split recipes; RU/EN guide corrected to the 55% upyr chance.
- Source inspection: six ranks, six entity tables, ten canonical book item refs, ten canonical book recipe refs, duplicate recipe absent. Full updated verifier, book/JEI client behavior, Gradle build, runtime rewards and multiplayer remain NOT_RUN for this batch. Remaining: other Overworld encounter sources, quest claims, obsolete registries, economy balance.
