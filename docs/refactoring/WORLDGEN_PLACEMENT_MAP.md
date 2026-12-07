# Structure placement, search and template architecture

## P1: ordered footprints and explicit template policy
- SiteFootprint visits inclusive chunk bounds in X-major/Z-minor order using signed shifts. Full-chunk clips keep original Y start and thickness (manual 4, template 2, large 4, Chud full height). Does not acquire tickets or mutate world state.
- ManualStructureJobs retains sort by distance and phase machine; LargeSiteJobs retains candidate order, native owner and reference publication; TemplateSiteJobs retains its direct or SwampPiece placement, underwater rules, reservation and template future; Chud retains actual raster section order, only its final full chunk clip is shared.
- ManualStructureRecords uses the same chunk order for index, unindex and overlap. SavedData name, NBT fields, insertion order, legacy bounds migration and immutable published list preserved.
- TemplateSiteCatalog enumerates eight explicit manual command templates. Native structure variants are a separate policy; swamp_remnants is intentionally not offered by this command. No NBT asset edits.
- SiteChunks remains sole ticket preparation owner; no new chunk loads, workers, cache or lifecycle changes.
- P1 new actual Minecraft object fixtures: record indexing/NBT, exact chunk and clip sequences, catalog paths and asset existence. CI pending.

## P2: search and priority
ExistingSiteSearch checks native starts in resident chunks and validates manual records only after radius filtering. OnDemandStructures checks family/tier records and burial fallback. TemplateSiteJobs looks up completed site records. Preserve inclusive saved-record radius, strict native radius, iteration/tie order and the distinct per-caller validation rules. BoundedStructureSearch is a separate legacy loaded-only search with explicit teleport preparation. Do not combine creation with locate.

StructureCandidates simple and accepted-neighbor paths have different exclusions; accepted-neighbor dependency exclusions prevent recursive structure planning. Preserve native frequency restriction, biome rules, eight-chunk window, resource paths, and no chunk loads. Runtime/game acceptance and profile metrics remain NOT_RUN.
