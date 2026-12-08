package org.slavicmyths.world.dimensions.end;

import org.slavicmyths.world.terrain.DeterministicNoise;

/** Stateless, seed-stable material and decoration choices. */
public final class SilentIslandMaterials {
    public enum Surface { STONE, SCREE, MOSS }
    public enum Decoration { NONE, GRASS, FLOWER, RUBBLE, GROWTH }
    public static Surface surface(long seed, int x, int z) {
        if (DeterministicNoise.sample(seed ^ 0x45A1B3C9L, x, z, 23) > 0.39D) return Surface.MOSS;
        return DeterministicNoise.sample(seed ^ 0x17AB920DL, x, z, 17) < -0.22D ? Surface.SCREE : Surface.STONE;
    }
    public static Decoration decoration(long seed, int x, int z, Surface surface) {
        double value = DeterministicNoise.sample(seed ^ 0x32C73F21L, x, z, 1);
        if (surface == Surface.MOSS) {
            if (value < -0.94D) return Decoration.FLOWER;
            if (value < -0.59D) return Decoration.GRASS;
        }
        if (value > 0.982D) return Decoration.GROWTH;
        if (value > 0.90D) return Decoration.RUBBLE;
        return Decoration.NONE;
    }
    public static boolean hangingGrowth(long seed, int x, int z) {
        return DeterministicNoise.sample(seed ^ 0x781D9A22L, x, z, 1) > 0.985D;
    }
    private SilentIslandMaterials() {}
}
