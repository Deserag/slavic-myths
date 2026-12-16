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
