package org.slavicmyths.refactoring;

import org.slavicmyths.blackcinder.CinderTerrainProfile;
import org.slavicmyths.navya.NavyaProfile;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Independent baseline from the old NavyaProfile and CinderTerrain expressions. */
public final class RegionalTerrainOffline {
    private static long mix(long x) {
        x = (x ^ (x >>> 30)) * 0xbf58476d1ce4e5b9L;
        x = (x ^ (x >>> 27)) * 0x94d049bb133111ebL;
        return x ^ (x >>> 31);
    }
    private static double value(long seed, int x, int z) {
        return (mix(seed + x * 341873128712L + z * 132897987541L) >>> 11) * 0x1.0p-52 - 1;
    }
    private static double smooth(double x) { return x * x * (3 - 2 * x); }
    private static double noise(long seed, int x, int z, int scale) {
        int gx = Math.floorDiv(x, scale), gz = Math.floorDiv(z, scale);
        double fx = smooth(Math.floorMod(x, scale) / (double)scale);
        double fz = smooth(Math.floorMod(z, scale) / (double)scale);
        double a = value(seed, gx, gz) * (1 - fx) + value(seed, gx + 1, gz) * fx;
        double b = value(seed, gx, gz + 1) * (1 - fx) + value(seed, gx + 1, gz + 1) * fx;
        return a * (1 - fz) + b * fz;
    }
    private static void equal(double expected, double actual) {
        if (Double.doubleToLongBits(expected) != Double.doubleToLongBits(actual))
            throw new AssertionError("Noise mismatch: " + expected + " != " + actual);
    }
    public static void main(String[] args) {
        long checks = 0;
        for (long seed : new long[]{0, 1, -1, 42, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int x = -512; x <= 512; x += 13) {
                for (int z = -512; z <= 512; z += 17) {
                    for (int scale : new int[]{11, 40, 48, 64, 80, 96, 128}) {
                        double expected = noise(seed, x, z, scale);
                        equal(expected, DeterministicNoise.sample(seed, x, z, scale));
                        equal(expected, NavyaProfile.noise(seed, x, z, scale));
                        checks += 2;
                    }
                    int height = (int)Math.round(65 + 8 * noise(seed+203,x,z,96)
                            + 3 * noise(seed+301,x,z,40));
                    double wx = x+12*Math.sin(z/53.0), wz=z+13*Math.sin(x/61.0);
                    boolean path = Math.abs(Math.IEEEremainder(wx,64))<2.5
                            || Math.abs(Math.IEEEremainder(wz,64))<2.5;
                    if (height != CinderTerrainProfile.height(seed,x,z)
                            || path != CinderTerrainProfile.path(x,z))
                        throw new AssertionError("Cinder terrain mismatch");
                    equal(noise(seed+851,x,z,11), CinderTerrainProfile.pool(seed,x,z));
                    checks += 3;
                }
            }
        }
        System.out.println("PASS regional terrain " + checks + " exact assertions");
    }
}
