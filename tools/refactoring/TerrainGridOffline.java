package org.slavicmyths.refactoring;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.IntBinaryOperator;
import org.slavicmyths.world.structures.TerrainGrid;

public final class TerrainGridOffline {
    private static int assertions;
    private static int oldMedian(int x, int z, int stepX, int stepZ, IntBinaryOperator sample) {
        int[] heights = new int[25];
        int i = 0;
        for (int dx = -stepX * 2; dx <= stepX * 2; dx += stepX)
            for (int dz = -stepZ * 2; dz <= stepZ * 2; dz += stepZ)
                heights[i++] = sample.applyAsInt(x + dx, z + dz);
        Arrays.sort(heights);
        return heights[12];
    }
    private static void verify(int x, int z, int sx, int sz, long seed) {
        List<Long> oldOrder = new ArrayList<>(), newOrder = new ArrayList<>();
        Random oldRandom = new Random(seed), newRandom = new Random(seed);
        int expected = oldMedian(x, z, sx, sz, (px, pz) -> {
            oldOrder.add(((long) px << 32) ^ (pz & 0xffffffffL)); return oldRandom.nextInt();
        });
        int actual = TerrainGrid.median5x5(x, z, sx, sz, (px, pz) -> {
            newOrder.add(((long) px << 32) ^ (pz & 0xffffffffL)); return newRandom.nextInt();
        });
        if (expected != actual || !oldOrder.equals(newOrder) || newOrder.size() != 25) {
            throw new AssertionError("Terrain median or sampling order changed");
        }
        assertions += 27;
    }
    public static void main(String[] args) {
        Random random = new Random(20261205L);
        for (int i = 0; i < 10_000; i++) {
            int x = random.nextInt(), z = random.nextInt();
            verify(x, z, 24, 26, random.nextLong());
            verify(x, z, 16, 20, random.nextLong());
        }
        System.out.println("PASS terrain grid baseline: " + assertions + " comparisons");
    }
}
