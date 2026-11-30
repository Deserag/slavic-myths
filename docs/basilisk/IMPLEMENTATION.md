# Basilisk — implementation in progress
Approved: cockatrice mesh V1; 1200 HP, difficulty 9, two phases; 12 attacks; belly-collapse death V2.
This commit implements the dependency-free combat rules, individual petrification state, fractional-tick pose sampler and standalone contract tests. It does NOT register or spawn the entity. No gameplay/build/GameTest pass is claimed.

Remaining: port every approved polygon and deformation (including hock fold and tail relaxation), renderer and multipart hitboxes from the same pose, capped-health integration using existing CreatureHealthBalance, authoritative attack scheduler and exposure/LOS checks, statue summons, ally rescue and antidote/shield, boss bar, registry/egg, RU/EN, sounds, persistence and multiplayer tests, natural encounter in petrified city. No changes to Viy or other bosses.

ViyBoss already has long-memory glance accumulation; Basilisk uses a separate rapidly decaying 0–100 exposure meter, contact poison and bounded rescue immunity. Do not reuse Viy persistent keys/effect.

Standalone check: compile BasiliskRules.java, BasiliskPose.java and tools/basilisk-runtime/BasiliskContractTest.java with javac -d <temp>; run org.slavicmyths.badlands.BasiliskContractTest. This is not a substitute for Gradle/GameTests.

Death V2 in original model coordinates: no roll, body drops 24 model units, hock fold driven by collapse; keep foot contact, bend knees backwards, relax tail toward ground. Final pose must be held until removal (80 ticks); do not blend back to idle.
