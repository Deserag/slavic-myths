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
- [x] ChatGPT: relocate ship design reports and active experimental tests with references; preserve prototype history (relocation implemented; remaining CI gates below).
- [ ] ChatGPT: inventory remaining tool/test dependencies, classify, consolidate CI/Gradle without reducing coverage.
- [ ] Codex: classify art files (583), keep source/license/provenance, archive redundant intermediate materials; move generation references.
- [ ] Codex: sanitize/modernize packaging lock, separate local deployment state, verify dependencies and hashes.
- [ ] Codex: relocate historical release documents and redundant root materials; record path map and unresolved shared references.
- [ ] Combined: review manifests, reconcile base drift and ongoing refactors, integrate only with owner approval, full checks.

## ChatGPT checkpoint — ship relocation
- Commits 3eff2f3, 7b4a175, 4d6b68a, 764a409: all 23 original files tracked as renames, including 9 Java files (all exact original Git blobs), 3 Python audits (only repository-root depth adjusted), 11 reports/metadata (3 command paths updated). Both former root directories removed from this branch. Production unchanged.
- Eight workflow path references updated without changing original checks. Six confirmed SUCCESS runs: [47798056382](https://github.com/Deserag/slavic-myths/actions/runs/47798056382), [47798056475](https://github.com/Deserag/slavic-myths/actions/runs/47798056475), [47798056870](https://github.com/Deserag/slavic-myths/actions/runs/47798056870), [47798056442](https://github.com/Deserag/slavic-myths/actions/runs/47798056442), [47798123126](https://github.com/Deserag/slavic-myths/actions/runs/47798123126), [47798123251](https://github.com/Deserag/slavic-myths/actions/runs/47798123251).
- Two remaining historical branch-only workflows did not run on the relocation branch; explicitly add this branch to push filter, retain existing trigger branches and checks. Add the preserved raft and shipyard offline proofs to the existing ocean safety workflow. New CI pending. Full Java 21 build and combined acceptance still pending; game NOT_RUN.
- Next: 2105 original tools files, 104 workflow files, build.gradle 1091 lines with 72 distinct literal tools paths; dependency inventory before any further moves. No classification of unreferenced files as dead without checking dynamic paths and human invocation.

## Gradle modularization — first slice
- Both remaining ship workflows completed SUCCESS on 41e361b: 47798488980 and 47798489170. All eight relocation workflows passed on their respective commits.
- Extract contiguous ship and marine/winter fixture configuration into gradle/verification/ships.gradle and marine-winter.gradle, retaining evaluation order. Exact textual reconstruction of original build.gradle PASS. Existing task/property/run names and sources unchanged; no game launch.
- Production Java 21 workflow now also runs on this cleanup branch; configuration-only fixture smoke check added. Build and runtime configuration verification pending.

## Tool inventory gate
Added read-only tools/audit/repository_tool_inventory.py. Scans every tracked text source, maps literal file/directory paths and weak filename/class-name hints, records CI/Gradle/source/docs evidence and unresolved path candidates. No static absence is treated as permission to delete. Self-test and full-tree JSON inventory run in the cleanup branch production workflow; report is uploaded before clean build removes its output. CI pending.

## Gradle modularization — full structural slice
- First production run 47798975712 failed at generateHalaAssets because NumPy was not installed (previous production workflow installed Pillow only). Added the same five Python dependencies used by existing worldgen verification (Pillow, numpy, matplotlib, scipy, soundfile); no generator or source resources modified.
- Root build.gradle reduced from 1091 lines to 125; 14 ordered scripts under gradle/verification and gradle/resources. Full recursive byte-for-byte reconstruction against pre-extraction 41e361b build.gradle PASS. No task, flag, source set, dependency, generated texture algorithm, resource gate or evaluation-order changes. Cross-module source-set extensions deliberately stay in original order.
- CI configuration-only smoke now runs before the build and covers the relocated fixture groups. It lists tasks, never runs Minecraft. Full build and source-set compilation remain pending.
- Existing workflow path filters that monitor only build.gradle must be extended to cover applicable new modules; next infrastructure slice.

## Inventory results and CI fix
- CI 47799671092 inventory PASS: 2119 tracked tools files, 1476 literal/directory evidence, 87 name-only hints, 556 no static evidence (manual review, not deletion candidates). 380 CI and 257 Gradle literal keys. The configuration smoke failed before Gradle execution because the wrapper was not executable; moved chmod before that smoke. Build still pending.

## Codex handoff
Reviewed published c8969704ce15d08a5d02d8116df56a9be9cc5c87 and its report. No direct overlap with infrastructure files in its 118-file compare. Codex reports Java 21 build PASS, 583 art files preserved, 16 disabled installers archived; combined acceptance still pending. Prepared 12 shared consumer fixes before integration: desert visual output selects moved path when available; two read-only/pinned API consumers select archival lock with old checkout fallback; seven historical deployment writers and two RC1 finalize/publish scripts fail early on reorganized checkout rather than modifying archived evidence or local installation. No historical scripts executed. Existing kurgan/rusalka inventory paths remain unchanged per Codex report. No merge performed.

## Worldgen offline fixtures
Relocate five exact Java blobs from tools/dungeon-plan-tests to tools/tests/worldgen. Existing Gradle source set and task names unchanged, contract and two documentation references updated. Integration of independent worldgen branch must reconcile any later edits to old paths. No test assertions removed; full build pending.

## Infrastructure CI and native ship layout
- Configuration smoke and Java 21 clean build PASS on 43bd024 (CI 47799965299), but existing resource verifier failed on generated Badlands palette because it searched only authored src/main. Updated verifier to inspect actual processed models/textures and all packaged resources byte-for-byte, require authored source presence and reject unexpected source modifications, track declared transforms and generated directories. No production source or resource changed. New verifier CI pending.
- 26 ship fixtures/resources relocated under tools/tests/ships/{iv,gametest,client,client-safety}; 25 exact blobs, IV PowerShell path/root adjusted. Four CI paths and Gradle paths updated. Ten CI path filters now cover extracted Gradle modules. No GameTest server/client launched by this work.
