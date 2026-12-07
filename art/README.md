# Art sources and evidence

This tree contains source material and review evidence, not the packaged game resources in `src/main/resources`. The 583 tracked files at `b856d8802` total 136,168,998 bytes. The file-level SHA-256 and disposition of every original file are recorded in `docs/refactoring/REPO_CLEANUP_01_CODEX_PATHS.csv`.

| Area | Purpose |
|---|---|
| `audio/` | Licensed recordings, selections, provenance, accepted alternatives, and review previews. Preserve source/selection relative paths. |
| `textures/desert-weapons/` | Generated 2D desert weapon review sheets and skill atlas. |
| `textures/swamp-0.9.7/` | Bolotnik original texture and provenance. |
| `references/desert-weapons/` | Approved concept and historical game screenshots/notes. |
| `references/` | Creature references and audio source samples. |
| `review/`, `kurgan-0.9.6/`, `kurgan-16-approved/` | Original review, texture sources, runtime backups and approved archive; exact paths remain because existing verifiers/importers depend on them. |
| `archive/desert-weapons/` | Byte-identical duplicate preview retained as historical evidence. |

Seven exact SHA-256 duplicate pairs were found in the baseline. They are listed in the cleanup report. No audio or approved source was deleted: byte identity alone does not establish interchangeable provenance or license. Audio previews and ZIP review packages remain because they capture selection/acceptance history. No model source in this tree was eligible for a safe move without changing shared validators; model generators and rigs under `tools/` are handled in the shared tool audit.
