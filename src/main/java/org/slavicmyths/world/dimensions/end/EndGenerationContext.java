package org.slavicmyths.world.dimensions.end;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/** World-scoped immutable seed and biome binding; bounded cache of pure plans. */
public final class EndGenerationContext {
    private static final int MAX_PLANS = 128;
    private final long seed;
    private final Holder<Biome> silent;
    private final Map<Long, SilentIslandProfile.Plan> plans = new LinkedHashMap<>(16, 0.75F, true);

    public EndGenerationContext(long seed, Holder<Biome> silent) {
        this.seed = seed;
        this.silent = silent;
    }

    public Holder<Biome> silent() {
        return silent;
    }

    public boolean owns(int x, int z) {
        return EndRegionLayout.customRegionAt(seed, x, z).isPresent();
    }

    public Optional<SilentIslandProfile.Plan> planAt(int x, int z) {
        return EndRegionLayout.customRegionAt(seed, x, z).map(this::plan);
    }

    private synchronized SilentIslandProfile.Plan plan(EndRegionLayout.Region region) {
        long key = ((long) region.cellX() << 32) | (region.cellZ() & 0xffffffffL);
        SilentIslandProfile.Plan result = plans.get(key);
        if (result == null) {
            result = SilentIslandProfile.create(region);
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
