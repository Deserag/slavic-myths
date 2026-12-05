# Geology and resource generation architecture

Authority: native Minecraft configured features and placed features, plus NeoForge biome modifiers, remain authoritative for native ores. No duplicate Java balance catalogue is created for native ores. Existing worldgen resource parity gate compares these files to the original architecture snapshot.

| Scope | Authority | Constraints |
|---|---|---|
| Perunite and silver | ore_perunite / ore_silver + core_ores modifier | feature_overworld tag; underground_ores |
| Agate, jasper, malachite | respective configured feature; separate general and badlands placement | independent modifiers and placement counts preserved |
| Fire coal | fire_coal_vein + fire_coal_savanna | native ore, regional placement |
| Sulfur | sulfur_vein + sulfur_upper/lower/deep | overworld; underground_ores; stone and deepslate targets |
| Winter geology | seven frozen_*_deposit configs and winter_geology modifier | winter_regions; underground_ores; retain distinct stone targets and height rules |
| Bog iron | industry/BogIronRules and BogIronFeature | native biome modifier has_bog_iron; 45% chunk chance, 5% second vein; unchanged random-call order and placement predicate |
| Nether minerals | netherores/NetherMineral and NetherOreFeature | five ordered minerals; native host tag, top_layer_modification; preserve structure/crater exclusions, random consumption and legacy diagnostic order |
| Navya terrain | navya/NavyaProfile and NavyaGeology; NavyaNature consumes common bounds | exact rounding, native floor scan, biome edge blend and protected chunk checks; no changes to noise salts |

Winter deposit names: frozen_stone, frozen_cobblestone, frozen_granite, frozen_diorite, frozen_andesite, frozen_deepslate, frozen_cobbled_deepslate. Do not combine these into a single ore feature because target and placement semantics differ.

The new read-only geology_inventory.py discovers all native ore configurations by actual feature type, traces their placed features and biome modifier/biome consumers, and emits build/reports/refactoring/worldgen-geology.json. It checks all known native resource families plus procedural configurations and winter stage wiring. Report preserves configured data and ordered placement lists. Existing native resource parity gate remains in force. Neither this inventory nor numerical checks measure FPS/MSPT or actual generation parity in Minecraft.

## Verification
- Nether mineral catalog a1a1728 clean build PASS; corrected biome contract static job 47558070541 PASS.
- Bog iron/Navya code d685a74: static job 47558302265 PASS; numerical geology and existing Navya profile checks reached past their steps; final build pending at time of record.
- New geology inventory: NOT_RUN until CI. Runtime acceptance NOT_RUN.
- Next: verify current CI; classify remaining procedural terrain (Black Cinder, Burning Islands, Lost Halls) and vegetation. Do not treat this inventory as completion of all worldgen architecture.

## Regional terrain G4
- Navya/Cinder use world/terrain/DeterministicNoise (same seed hashing, salts, negative-coordinate floor operations and interpolation order). CinderTerrainProfile is pure; public old entry points delegate.
- WorldgenStructureGuard.hasReferences used only for strict any-reference exclusion in NetherOreFeature, HallsWorldgen and IslandsWorldgen; no change to chunk query position or Navya/Cinder exception semantics.
- G2 clean build/offline PASS; G3 static inventory PASS. G4 exact parity and clean build pending.

- G4 final clean build and static/offline regression PASS, run 47558795800. G3 final inventory and build PASS, run 47558491805. Runtime NOT_RUN; no measured performance claim.
