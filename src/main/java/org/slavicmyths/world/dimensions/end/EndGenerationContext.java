package org.slavicmyths.world.dimensions.end;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/** World-scoped seed, registered biome bindings and one bounded cache for all End regions. */
public final class EndGenerationContext {
    private static final int MAX_PLANS = 128;
    private final long seed;
    private final Map<EndRegionLayout.Kind, Holder<Biome>> biomes;
    private final Map<Long, EndTerrainProfile> plans = new LinkedHashMap<>(16, 0.75F, true);

    public EndGenerationContext(long seed, Map<EndRegionLayout.Kind, Holder<Biome>> biomes) {
        this.seed = seed;
        this.biomes = Map.copyOf(biomes);
    }

    public Collection<Holder<Biome>> biomes() {
        return biomes.values();
    }

    public Optional<Holder<Biome>> biomeAt(int x, int z) {
        return EndRegionLayout.customRegionAt(seed, x, z).map(region -> biomes.get(region.kind()));
    }

    public Optional<EndTerrainProfile> planAt(int x, int z) {
        return EndRegionLayout.customRegionAt(seed, x, z)
            .filter(region -> biomes.containsKey(region.kind())).map(this::plan);
    }

    private synchronized EndTerrainProfile plan(EndRegionLayout.Region region) {
        long key = ((long) region.cellX() << 32) | (region.cellZ() & 0xffffffffL);
        EndTerrainProfile result = plans.get(key);
        if (result == null) {
            result = switch (region.kind()) {
                case SILENT_ISLANDS -> SilentIslandProfile.create(region);
                case OBSIDIAN_RIDGES -> ObsidianRidgeProfile.create(region);
                case FORGOTTEN_LANDS -> ForgottenLandProfile.create(region);
                case STAR_WASTELAND -> StarWastelandProfile.create(region);
                case CELESTIAL_GROVE -> CelestialGroveProfile.create(region);
                case CELESTIAL_LAKES -> CelestialLakesProfile.create(region);
                case CRIMSON_ARCHIPELAGO -> CrimsonArchipelagoProfile.create(region);
                case DEEP_ISLANDS -> DeepIslandProfile.create(region);
                default -> throw new IllegalArgumentException("No terrain profile: " + region.kind());
            };
            plans.put(key, result);
            if (plans.size() > MAX_PLANS) {
                plans.remove(plans.keySet().iterator().next());
            }
        }
        return result;
    }

    public interface Access {
        EndGenerationContext slavicmyths$endContext();
        void slavicmyths$bindEnd(EndGenerationContext context);
    }
}
