package org.slavicmyths.world.biomes;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/** Narrow bridge to the existing Nether preset mixin, independent of regional content. */
public interface NetherPresetAccess {
    void slavicmyths$append(Holder<Biome> biome);
}
