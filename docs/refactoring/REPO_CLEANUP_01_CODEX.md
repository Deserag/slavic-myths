# REPO-CLEANUP-01 — Codex asset/release slice

Base: `main` at `b856d8802a961abb3875691b0ec47ab73dab9648`. Branch: `refactor/repo-cleanup-assets`. Owner plan: `docs/refactoring/REPO_CLEANUP_01.md` on `refactor/repo-cleanup-infrastructure`.

## Checklist

- [x] Inventory all 583 `art` files (136,168,998 bytes), historical release files, packaging lock, root candidates and 81 deployment candidates before moving them; inventory the historical report generator before editing it.
- [x] Preserve original bytes and SHA-256 values in [asset/root path map](REPO_CLEANUP_01_CODEX_PATHS.csv) and [tool ownership map](REPO_CLEANUP_01_CODEX_TOOLS.csv). Three text files were intentionally edited after inventory; both before and after hashes are recorded.
- [x] Separate desert review evidence, generated texture sheets and approved concept; move swamp texture with provenance. Update owned desert generators and provenance.
- [x] Keep licensed audio sources, acceptance metadata, approved kurgan materials and review ZIPs. No asset was deleted.
- [x] Separate current portable dependency summary from the 0.9.4/1.1.0 machine-specific PolyMC lock, preserving the original lock in release history.
- [x] Move historical `release/` documents and checksums to `docs/releases/history/`; preserve the Git branch and tags.
- [x] Archive historical root records, nine branch/version-specific root scripts, and 16 installers with an explicit historical guard. Redirect the Karachun changelog generator to the historical release directory.
- [ ] Combined integration: apply shared path changes below, recheck branch drift, and run combined CI/runtime acceptance after owner authorizes integration.

## Art audit

The baseline had 450 audio files, 40 desert weapon files, 50 kurgan 0.9.6 files, two approved kurgan archive files, 17 reference files, 21 review files, two swamp source files and `art/README.md`. `art/audio/` already separates recorded source, review preview, selection, acceptance, and licenses. No content was deleted on age or hash alone.

Seven exact duplicate SHA-256 pairs exist: three glass-break sources in pack A and project 61; `blocked.json` and `deferred.json` in project 61; Rusalka `gasp.mp3` and the project 61 source; two wood-impact FLAC sources; desert `model-preview.png` and `actual-assets.png`. The duplicate desert preview is archived; the other pairs retain separate provenance and/or selection context. Approved sources, licenses, and source URLs remain with their corresponding collections.

No `.bbmodel`, `.obj` or `.mtl` source was tracked under `art` at the base. Two model files are tracked under `tools/`; those belong to the shared tools audit. Existing kurgan source and backup paths stay in place because importers and verifiers use exact paths.

## Shared path edits requested from ChatGPT

These are deliberately outside this branch's ownership and must be applied during integration before using the named tools:

1. `tools/desert-visual-client/DesertVisualProbe.java`: change output from `../../art/desert-weapons/revision-2/game` to `../../art/references/desert-weapons/game`.
2. Historical lock consumers `tools/deploy_polymc_094.py`, `tools/farming_finish_docs.py`, `tools/fetch_xaero_api_095.py`, `tools/install_playtest_rc2.py`, `tools/repair_polymc_neoforge_094.py`, `tools/update_polymc_095.py`, `tools/update_polymc_096.py`, `tools/update_polymc_097.py`, and `tools/verify_polymc_094.py`: read `docs/releases/history/test-pack-lock-0.9.4.json` only for historical verification, or retire the tool if its pinned artifacts are unavailable. Do not treat `packaging/dependencies.json` as a drop-in replacement for the historical lock.
3. `tools/finalize_playtest_rc1.py` and `tools/publish_playtest_rc1.py` contain historical `release/0.9.10-rc1/` paths; switch to `docs/releases/history/0.9.10-rc1/` if those scripts must be replayed. Other release JAR output paths remain unchanged in untouched scripts.
4. `tools/verify_kurgan_096.py`, `tools/verify_kurgan_16.py`, `tools/verify_rusalka_49.py`, and `tools/refactoring/repository_data_inventory.py` retain their exact source paths. Any further art migration needs a coordinated validator change.

## Verification

- Path audit: 617 asset/packaging/release/root rows, 75 moves; 82 tool rows, 16 moves. Every mapped target exists and each unedited move matches its pre-move SHA-256. Three asset text files and one generator were intentionally edited after inventory; current hashes are recorded separately.
- `python tools/refactoring/repository_data_inventory.py`: PASS; 583 art files, 3,198 candidate references, 28 duplicate groups across repository data, 4,313 datapack files, 0 JSON issues.
- `gradlew.bat build --no-daemon` with Java 21.0.12.1: PASS; `verifyCreativeCatalogResource` and `verifyDungeonPlan` passed (3,000 layouts, 606 combined arenas); Gradle `test` had NO-SOURCE. No Minecraft launch.
- `src/main`, Gradle, CI, ship design, and experimental raft paths: no staged or unstaged changes. All links introduced in the new indexes/path maps resolve; existing historical documentation contains unrelated pre-existing dead links, which this slice does not rewrite wholesale.
- Minecraft runtime and visual acceptance: **NOT_RUN** by owner instruction.
