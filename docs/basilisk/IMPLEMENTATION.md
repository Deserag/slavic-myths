# Basilisk — implemented boss
Approved: cockatrice mesh V1 (1361 faces); 1200 HP, difficulty 9, two phases; 12 attacks; belly-collapse death V2 (80 ticks).

- Java geometry is a procedural port of the approved polygon mesh. The client renderer and twelve server hit zones use the shared pose transforms.
- Server-authoritative attack timeline, gaze/line-of-sight checks, poison, puddles, stone guards, independent persistent petrification state, antidote, mirror shield and ally rescue with validated keepalive packets.
- Multiplayer encounter HP scales by 360 per extra participant up to 3000, via the existing uncapped-health implementation.
- Boss bar, spawn egg, creative catalog, recipes, Russian/English translations, synchronized player stone overlay and four original OGG sound events.
- Death V2: no roll, body drops 24 model units, hock fold and tail relaxation, terminal pose held until removal (80 ticks).

Verification: standalone rules/geometry tests and Badlands native GameTests are part of the branch CI. Workflows for 57a1605, c45d8a6 and 78ba01b passed clean build and native tests; see GitHub Actions for subsequent commits. This does not constitute a manual client visual/audio or multi-client playthrough.

Natural encounter placement is deferred to the planned petrified-city structure; the boss is currently accessible through its spawn egg and /summon slavicmyths:basilisk. No other boss or branch is intentionally changed.
