package org.slavicmyths.world.dimensions.end;

import org.slavicmyths.world.terrain.DeterministicNoise;

/** Pure geology and local decoration decisions; no world access. */
public final class ForgottenLandRules {
    public enum Material { STONE, WEATHERED, OVERGROWN, MOSS, RUNIC }
    public enum Decoration { NONE, GRASS, FLOWER, MUSHROOM, GROWTH }

    public static Material material(long seed, boolean surface, int x, int y, int z) {
        double weather = DeterministicNoise.sample(seed ^ 0x17DC902AL, x + y, z - y, 29);
        if (!surface) return weather < -0.36D ? Material.WEATHERED : Material.STONE;
        double green = DeterministicNoise.sample(seed ^ 0x6F2183CL, x, z, 19);
        if (green > 0.28D) return Material.MOSS;
        if (green > -0.08D) return Material.OVERGROWN;
        if (weather > 0.76D) return Material.RUNIC;
        return weather < -0.17D ? Material.WEATHERED : Material.STONE;
    }

    public static Decoration decoration(long seed, int x, int z, Material ground) {
        double value = DeterministicNoise.sample(seed ^ 0x61D7C2ABL, x, z, 1);
        if (ground == Material.MOSS || ground == Material.OVERGROWN) {
            if (value > 0.94D) return Decoration.FLOWER;
            if (value > 0.84D) return Decoration.MUSHROOM;
            if (value > 0.38D) return Decoration.GRASS;
        }
        return value < -0.975D ? Decoration.GROWTH : Decoration.NONE;
    }

    public static int vineLength(long seed, int x, int y, int z) {
        double value = DeterministicNoise.sample(seed ^ 0x2BB48F1DL, x + y, z - y, 1);
        return value > 0.965D ? 2 + (int) (Math.abs((long) x * 31 + z * 17L + y) % 4) : 0;
    }

    public static boolean caveGrowth(long seed, int x, int y, int z) {
        return DeterministicNoise.sample(seed ^ 0x1C4E83A5L, x + y * 2, z - y, 1) > 0.965D;
    }

    private ForgottenLandRules() {}
}
