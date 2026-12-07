package org.slavicmyths.blackcinder;

import org.slavicmyths.world.terrain.DeterministicNoise;

/** Stable Cinder topography and surface pool sampling, without registries or world access. */
public final class CinderTerrainProfile {
    public static int height(long seed, int x, int z) {
        return (int) Math.round(65 + 8 * DeterministicNoise.sample(seed + 203, x, z, 96)
                + 3 * DeterministicNoise.sample(seed + 301, x, z, 40));
    }

    public static boolean path(int x, int z) {
        double wx = x + 12 * Math.sin(z / 53.0), wz = z + 13 * Math.sin(x / 61.0);
        return Math.abs(Math.IEEEremainder(wx, 64)) < 2.5
                || Math.abs(Math.IEEEremainder(wz, 64)) < 2.5;
    }

    public static double pool(long seed, int x, int z) {
        return DeterministicNoise.sample(seed + 851, x, z, 11);
    }

    private CinderTerrainProfile() {}
}
