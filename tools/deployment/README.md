# Deployment script inventory

`archive/` contains 16 installers already guarded by an explicit `ARCHIVED historical tool` exit. `historical-root/` contains nine version or branch specific root scripts. None is a current deployment command; archival preserves the code and its historical assumptions.

The 81 deployment candidates and one historical report generator, with their decisions are listed in `docs/refactoring/REPO_CLEANUP_01_CODEX_TOOLS.csv`. Unguarded installers remain at their original paths until their call sites, pinned release JARs, and local PolyMC assumptions can be reconciled with the parallel infrastructure work. Do not run archived scripts against the current branch.
