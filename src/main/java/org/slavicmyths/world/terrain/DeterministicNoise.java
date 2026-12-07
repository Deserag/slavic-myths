package org.slavicmyths.world.terrain;

/** Stable value-noise sampler shared by regional terrain profiles. */
public final class DeterministicNoise {
    private static long mix(long x) {
        x = (x ^ (x >>> 30)) * 0xbf58476d1ce4e5b9L;
        x = (x ^ (x >>> 27)) * 0x94d049bb133111ebL;
        return x ^ (x >>> 31);
    }

    private static double value(long seed, int x, int z) {
        return (mix(seed + x * 341873128712L + z * 132897987541L) >>> 11) * 0x1.0p-52 - 1;
    }

    private static double smooth(double x) {
        return x * x * (3 - 2 * x);
    }

    public static double sample(long seed, int x, int z, int scale) {
        int gx = Math.floorDiv(x, scale), gz = Math.floorDiv(z, scale);
        double fx = smooth(Math.floorMod(x, scale) / (double) scale);
        double fz = smooth(Math.floorMod(z, scale) / (double) scale);
        double a = value(seed, gx, gz) * (1 - fx) + value(seed, gx + 1, gz) * fx;
        double b = value(seed, gx, gz + 1) * (1 - fx) + value(seed, gx + 1, gz + 1) * fx;
        return a * (1 - fz) + b * fz;
    }

    private DeterministicNoise() {}
}
