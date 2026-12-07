# Packaging metadata

`dependencies.json` is the current, portable dependency summary derived from `gradle.properties`, `build.gradle`, and `neoforge.mods.toml` at the common base `b856d8802`. Versions must be rechecked when those files change.

The original `test-pack-lock.json` was a historical PolyMC installation receipt for mod version 1.1.0, with machine-specific paths and a recorded 0.9.4 test pack. It is preserved byte for byte in `docs/releases/history/test-pack-lock-0.9.4.json`. It is not a current deployment lock. Historical scripts that read its former path are listed in the cleanup handoff and require coordinated updates before use.
