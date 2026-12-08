# Entity-side final architecture review

Baseline f2fc6c7e6b6a33461f80626a3678ee068bf47daf, main. Owner scope: entities, world, settlements, ships, their presentation and persistence/network. Global joint acceptance and Codex domains remain separate. No manual build/test/game invocation.

## Blocking automatic CI finding

Existing push workflow Production Java 21, run 47990604788 at 693e85b, job 147221674869: compileJava FAIL, exactly one compiler error in ShipPackedMetadata.java:22 (Provider cannot be converted to RegistryAccess). This originated in the extracted packed-metadata helper. Correct its supplier type to the native RegistryAccess returned by Entity.registryAccess(); preserve lazy evaluation and every validation condition. No cast, new registry lookup, schema or behavior change. Existing CI only, post-fix result pending. Earlier structural closure does not constitute a passed build.

## Review queue
- [x] Inspect existing automatic CI and fix observed compile error.
- [ ] Inspect extracted owner boundaries and remaining dependency hotspots.
- [ ] Record explicit integration/acceptance gaps and current checkpoints.
