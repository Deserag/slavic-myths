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
