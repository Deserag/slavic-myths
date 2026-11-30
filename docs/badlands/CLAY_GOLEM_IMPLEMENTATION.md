# Clay Ivanushka — approved design, implementation record
Branch: feature/badlands-biome-20261127; parent 60c905c26bc8da6a6fd06e7be117015402bfe737.
Owner-approved: 1500 HP, two phases, very slow movement, strong hits, attack rate increasing with armor damage, multi-player clay burial. The approved technical model has 251 cuboids and 7.5-block height.
This commit establishes deterministic combat and animation timing rules. Runtime registration, cuboid renderer, actual damage/temporary blocks, localized assets and GameTests must be integrated and verified before claiming release readiness.
No world generation or arena changes are included.
