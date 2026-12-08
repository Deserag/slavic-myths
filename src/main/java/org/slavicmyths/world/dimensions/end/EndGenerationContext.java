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
    private final Map<EndRegionLayout.Region, EndTerrainProfile> plans = new LinkedHashMap<>(16, 0.75F, true);

    public EndGenerationContext(long seed, Map<EndRegionLayout.Kind, Holder<Biome>> biomes) {
        this.seed = seed;
        this.biomes = Map.copyOf(biomes);
    }

    public Collection<Holder<Biome>> biomes() {
        return biomes.values();
    }

    public Optional<Holder<Biome>> biomeAt(int x, int z) {
        return planAt(x,z).filter(plan -> EndTerrainPlans.hasBiome(plan,x,z)).map(plan -> biomes.get(plan.region().kind()));
    }

    public Optional<EndTerrainProfile> planAt(int x, int z) {
        return EndRegionLayout.customRegionAt(seed, x, z)
            .filter(region -> biomes.containsKey(region.kind())).map(this::plan);
    }

    public Optional<EndTerrainProfile> planForChunk(int x,int z) {
        return EndRegionLayout.chunkRegion(seed,x,z).filter(region -> biomes.containsKey(region.kind())).map(this::plan);
    }

    private synchronized EndTerrainProfile plan(EndRegionLayout.Region region) {
        EndTerrainProfile result = plans.get(region);
        if (result == null) {
            result = EndTerrainPlans.create(region);
            plans.put(region,result);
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
