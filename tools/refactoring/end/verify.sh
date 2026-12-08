#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../../.."
dir=src/main/java/org/slavicmyths/world/dimensions/end
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 21 -d "$out" \
  src/main/java/org/slavicmyths/world/terrain/DeterministicNoise.java \
  "$dir"/{EndRegionLayout,EndTerrainProfile,SilentIslandProfile,SilentIslandMaterials,ObsidianRidgeProfile,ObsidianRidgeRules,ForgottenLandProfile,ForgottenLandRules,StarWastelandProfile,StarWastelandRules,CelestialGroveProfile,CelestialRootLayout,CelestialTreeLayout,CelestialLakesProfile,CrimsonArchipelagoProfile,CrimsonPlantLayout,DeepIslandProfile,EndTerrainPlans,EndTerrainMerge}.java \
  tools/refactoring/end/*Check.java
for file in tools/refactoring/end/*Check.java; do
  name=$(basename "$file" .java)
  printf '\n=== %s ===\n' "$name"
  java -Xmx1g -cp "$out" "org.slavicmyths.world.dimensions.end.$name"
done
