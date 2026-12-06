# Ship fixes port to the architecture branch

Target baseline: refactor/weapon-architecture @ af7030f964e7a78a434c6193a702f7803e9ca539.
Source: fix/ships-post-flight-interactions @ d86bbaa440951cdcdd7d01ca318bda98ca4d5a92.
Common ancestor: 371208dbe8fb7999b3d5af0ed781e1609ce5aeff.
Owner explicitly requested this port on 2026-12-06. No rejected historical branch was used.

## Scope and dependencies

17 ship implementation classes: landing and stationary client reconciliation,
post-flight packing/bed/cargo interaction, deck carry at the final client frame,
collision/clearance, airborne renderer fallback, layered sail catalogue and
server-authoritative appearance payment, engine stacks and sail editor.
60 banner/shield/pattern resources, RU/EN ship strings, ship GameTests and isolated
client probes accompany the implementation. Source commit history contains nine
ship-only follow-up commits after the common ancestor.

Three-way application preserves the target architecture. The translated ship type
name in FirstShipEntity stays intact. Existing weapon, cooldown, registry and
regional execution implementations are unchanged. Locale conflicts were resolved
by applying only keys changed by the ship branch to the target dictionaries;
unrelated translations and their original formatting are retained. The Ocean CI
workflow now includes the target branch. Client safety is a development-only mod.

The source checkout and its pre-existing local changes are untouched. Documentation
reorganization commits are separate from this ship-only port. Historical client
screenshots/results have not been presented as verification of this new build.

## Validation

Localization audit: PASS, 8725 keys in each language, zero missing creative,
registry, direct/fallback keys or placeholder mismatches.
Production Java 21 build: PASS (2m29s).
17 ship source classes match upstream after preserving the localized type name;
both locale dictionaries match the exact target + ship-only semantic merge.
Server GameTests: 57/57 PASS: Ocean 34, Flight 7, Sail 7, IV damage/recovery 9.
Logs: work/ship-port-{build,ocean,flight,sails,damage}.log (local generated records).
Clean Java 21 build and development client probe/safety compilation: PASS (4m10s).
Production JAR inspected: test probes and development safety mod are excluded.
Client visual, two-client multiplayer, save/reload acceptance: NOT_RUN for this port;
no client or player world was launched. Owner gameplay acceptance remains open.
