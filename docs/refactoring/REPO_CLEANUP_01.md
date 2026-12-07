# REPO-CLEANUP-01 — ownership and integration plan
Date: 2026-12-07. Owner requested parallel repository cleanup.
Both branches start from main @ b856d8802a961abb3875691b0ec47ab73dab9648.
This is a repository-only task, separate from ongoing worldgen/entity and weapon architecture. Do not merge main/release or modify gameplay, registry IDs, balance, production resources, local worlds or other branches. No game launch.

| Owner | Branch | Exclusive scope |
|---|---|---|
| ChatGPT | refactor/repo-cleanup-infrastructure | experimental/raft26, design/ships, ship verification docs, test layout, tools audit/validation/refactoring/tests, CI workflows, Gradle and shared path compatibility |
| Codex | refactor/repo-cleanup-assets | art, packaging, release directory (not branch), other historical documentation and root backup/report files; art generators and deployment/release scripts only after inventory and explicit path ownership manifest |
| ChatGPT sequential integration | after both slices | shared references in build.gradle, gradle/, .github/workflows/, shared root config and mixed scripts; coordinate with Codex, no automatic merge |

## Rules
- Codex does not edit Gradle, CI, experimental/raft26, design/ships, ship verification documents, test/refactoring scripts, or src/main. ChatGPT does not move art, packaging, release or Codex-owned generators/deployment scripts.
- Before moving any file, search all references (including docs, dynamic paths, scripts, test fixtures, CI path filters, licenses and generated outputs); record owner, current path, target path, reason, dependencies and verification. For mixed/shared files record requested edits in the manifest; do not make competing changes.
- Preserve historical evidence and original bytes where possible; use Git moves or a documented archival location/tag before removal, not irreversible cleanup. No deleting tests just because they are old. Preserve assertions and current behavior; mark obsolete only with evidence and replacement.
- Target: src/main remains untouched; offline tests organized by domain in tools/tests (or dedicated Gradle source sets after coordinated migration); tools/audit, tools/validation, tools/generators, tools/deployment; docs/verification/ships and docs/releases; asset sources organized by purpose; generated logs/build products ignored. Exact target paths agreed through manifests. No sweeping moves without dependency verification.
- Validate each coherent slice with path/byte parity, static audit, Java 21 build and relevant offline regressions. Runtime acceptance NOT_RUN. Do not claim CI success before actual results. Keep branches independent until owner authorizes integration. Reconcile ongoing architecture commits before any main merge.

## Checklist
- [x] Establish ownership and independent branches from common main snapshot.
- [ ] ChatGPT: relocate ship design reports and active experimental tests with references; preserve prototype history.
- [ ] ChatGPT: inventory remaining tool/test dependencies, classify, consolidate CI/Gradle without reducing coverage.
- [ ] Codex: classify art files (583), keep source/license/provenance, archive redundant intermediate materials; move generation references.
- [ ] Codex: sanitize/modernize packaging lock, separate local deployment state, verify dependencies and hashes.
- [ ] Codex: relocate historical release documents and redundant root materials; record path map and unresolved shared references.
- [ ] Combined: review manifests, reconcile base drift and ongoing refactors, integrate only with owner approval, full checks.
