# End progression audit — 2026-12-16

Scope: independent site clearance, reward recoverability, and natural generation. Production mechanics unchanged.

## Findings

- P0: KoscheiProgression grants the primordial dragon fragment once per player using persistent data. The needle recipe consumes the fragment and Koschei consumes the needle after a successful final hit. Loss before victory cannot be recovered through a second Mother Dragon victory. The new lostFragmentBeforeKoscheiVictory contract is expected to expose this defect; do not treat a red result as infrastructure failure.
- P1: Academy encounter ledgers persist spawned/resident flags. Environmental death releases unfinished encounters, but removal without LivingDeathEvent can leave a stale resident. Normal chunk unload must not be interpreted as destruction. Requires a separate entity removal and reload scenario before changing logic.
- P1: AcademyRewardLoot uses direct player or kill-credit fallback, whereas site progression requires an eligible direct killer and matching resident. This can produce different item and progression outcomes. Real-player survival test required; FakePlayer is excluded by reward code.
- P1: EndNaturalHomesPopulation registers a site after finding any nearby successful chunk marker, not after validating the whole complex. Existing census checks samples, not all blocks or routes.
- Intended: clearing a site is shared between players; each independent site has independent progress. Repeated encounters are expected at other sites.

## Tests

EndProgressionQA: native final-boss unlock for six distinct seals, save/load isolation, synthetic Magister death callbacks for foreign/canceled/environmental/out-of-arena/eligible/replayed events, and fragment recovery before victory. The fragment check calls the actual grant function, not a full dragon fight. FakePlayer callback tests do not certify real multiplayer or item drops.

CI: QA End progression authority. No PASS claimed until CI returns evidence.

## Correction attempt

Native census run 49802813000 matched all 44,100 candidate calculations but crashed during sign initialization in a protochunk (SignBlockEntity.level null). Serialize the generated sign text into NBT for detached block entities instead of triggering a live update. Run 49803631870 failed before tests because the test mod exported a production package; move the QA class into its own namespace. Recover a lost fragment on a later accepted Mother Dragon victory before Koschei's recorded defeat, but do not grant another if the player's inventory already contains a fragment or needle. New CI required. No balance or generation frequencies changed.

## 2026-12-17 follow-up

Run 49804627363: 3/3 tests PASS, including fragment recovery. Run 49804687362: candidate census and Academy samples PASS; castle samples matched 224/224 planned sampled blocks but tower chunk marker absent. Allow marker replacement of natural End stone only, below the footprint, and mark unsuccessful writes obstructed. Add full above-origin block-type census of both castle chunks, retaining the marker assertion. This is a targeted hypothesis, not a confirmed root cause until CI. Seven Academy encounter ledgers now release unfinished matching residents only on destructive removal; unload, wrong UUID and completed sites keep their records. New test covers all seven encounter handlers with four event scenarios each (28 checks); explicit callbacks do not prove actual chunk unload or disk restart. No spawn frequencies or rewards changed.

## 2026-12-17 second follow-up

Run 49990217976: 4/4 PASS, including 28 resident-removal cases. Run 49990217979: 2/3 PASS. Both castle chunks matched all 14,680 expected above-origin non-air block types; tower marker is air. The previous native-stone marker hypothesis is not supported. Add opt-in per-chunk placement receipts (first obstruction, rejected writes, marker before/after) and full foundation verification; preserve failed marker assertion. Permit marker creation for a fully matching already-placed chunk, not only one with new writes. This does not certify the underlying missing-marker cause until rerun.

## Reward audit follow-up

Added separate native QA for all six needle ingredients and 12 negative recipe cases, 256 distinct End boss reward callback fixtures for Sirin, Stargazer, Whale and Chernorizets, 14 distinct Academy boss callbacks, reward eligibility and post-Koschei fragment recovery. These invoke real recipe/loot functions with synthetic ServerPlayer fixtures, not completed natural fights or clients. The source audit confirms Gorynych scale via purification claim and periodic shedding, deep-sea serpent scale via MarineRewards, Morovoy fire zmey bone via BossLootV25. Acquisition of ancient serpent steel and all physical encounter paths still needs dedicated validation. No balance changes.

## 2026-12-17 third follow-up

- Native rewards run 49993562749: 4/5 PASS. Repeated distinct boss callbacks yielded 512 guaranteed materials from 256 events; Sirin 22 weapons/22 runes, Stargazer 24/21, Whale 21/21, Chernorizets 19/19, each out of 64. Academy repeat 14/14; guards and post-victory fragment recovery PASS. Needle matched six ingredients, all 12 negatives and output; the remainder assertion failed because dragon breath is expected to return one empty glass bottle. Corrected the test to require exactly that bottle in its slot and no other remainder (880fcb2f); run 49994041456 pending verification.
- Natural homes run 49993562818: 2/3 PASS. Seed 20261024, castle chunk 230,166: 6205/6205 above-origin blocks, 2988/2990 foundation blocks. The two conflicts were a native chorus plant and flower inside planned End stone. No rejected writes. Missing completion marker was therefore caused by foundation obstruction in this reproduced case. Commit 2b9d1460 permits replacement only of chorus plant/flower in the planned below-origin End stone foundation during world generation; other nonmatching blocks remain protected. Full block/foundation and marker assertions unchanged; run 49994158493 pending.
- Candidate census: 100 seeds, 44,100 grid cells; Academy 19,114; Koschei 19,106; empty 5,880. Minimum observed same/mixed center separation 1,024 blocks. Median nearest Academy and Koschei 2,985 blocks from origin; p90 4,404 and 3,899 respectively. These are candidate locations, not confirmed boss availability in fully generated worlds. No frequency changes.
- Separate Academy rewards QA run 49993562843 failed in its visual-source assertion `mesh(stack,id,"_cuff"` before metadata validation or compilation. Coordinate with weapon visual QA; do not treat it as a loot failure.
- Open: fully generated encounters, real multiplayer and disk reload, acquisition of ancient serpent steel, full-complex marker readiness and cross-type spacing for all End bosses.

## Ingredient acquisition audit — 2026-12-17

Reward rerun 49994041456 passed 5/5, including the corrected vanilla glass bottle remainder. Ancient serpent steel is not limited to reciprocal storage recipes: SerpentHillPiece assigns the authored chest at local (45,81,44) to fortress_main via OverworldRewards276.fortress. Its dedicated pool guarantees 2–4 steel, plus 0–2 from the nested original serpent_fortress table (5/8 probability of 1–2). Ordinary fortress caches reference the original table once. GorynychRewards.claim grants four scales to eligible participating survival players after purification; interact permits repeat shedding on the saved cooldown. HillEvents requires Likho, Fire and Water receipts and ward effect/item. MarineRewards grants five scales; BossLootV25 grants 2–3 fire serpent bones and records per-entity reward receipt. Vanilla dragon breath and Mother Dragon fragment are separate sources. No direct Koschei-victory gate in these source contracts before needle acquisition. Full upstream quest dependency graph and natural encounter availability are not yet certified.

Commit a486df28 adds three native GameTests: 256 main and 256 cache draws plus a real chest unpack/no-reroll check and authored chest route; marine event-bus and fire serpent callback/replay; qualified survival Gorynych claim and cooldown recovery using synthetic player and ledger states. Commit f02475ca extends CI triggers to relevant upstream source/table changes. Run 49994763789 is the latest triggered validation; no PASS asserted until complete. These fixtures do not substitute for full natural fights, actual quest completion, elapsed cooldown or a real multiplayer session. No production balance changes.
