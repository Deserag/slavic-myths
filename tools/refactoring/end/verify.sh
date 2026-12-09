#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../../.."
dir=src/main/java/org/slavicmyths/world/dimensions/end
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 21 -d "$out" \
  src/main/java/org/slavicmyths/world/terrain/DeterministicNoise.java \
  "$dir"/{EndRegionLayout,EndTerrainProfile,SilentIslandProfile,SilentIslandMaterials,ObsidianRidgeProfile,ObsidianRidgeRules,ForgottenLandProfile,ForgottenLandRules,StarWastelandProfile,StarWastelandRules,CelestialGroveProfile,CelestialRootLayout,CelestialTreeLayout,CelestialLakesProfile,CrimsonArchipelagoProfile,CrimsonPlantLayout,DeepIslandProfile,EndTerrainPlans,EndTerrainMerge,LighthousePlan}.java \
  $(find tools/refactoring/end -maxdepth 1 -name '*Check.java' ! -name EndFaunaRulesCheck.java -print)
for file in tools/refactoring/end/*Check.java; do
  [[ "$(basename "$file")" == EndFaunaRulesCheck.java ]] && continue
  name=$(basename "$file" .java)
  printf '\n=== %s ===\n' "$name"
  java -Xmx1g -cp "$out" "org.slavicmyths.world.dimensions.end.$name"
done

fauna=src/main/java/org/slavicmyths/entity/creatures/end
javac --release 21 -d "$out" "$fauna"/{EndFaunaSpecies,EndFlightRules}.java tools/refactoring/end/EndFaunaRulesCheck.java
java -cp "$out" org.slavicmyths.entity.creatures.end.EndFaunaRulesCheck

guardian=src/main/java/org/slavicmyths/entity/boss/end/lighthouse
javac --release 21 -d "$out" "$guardian/GuardianSkill.java" tools/refactoring/guardian/GuardianSkillCheck.java
java -cp "$out" org.slavicmyths.entity.boss.end.lighthouse.GuardianSkillCheck
