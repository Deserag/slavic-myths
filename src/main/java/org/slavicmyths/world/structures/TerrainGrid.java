package org.slavicmyths.world.structures;

import java.util.Arrays;
import java.util.function.IntBinaryOperator;

/** Deterministic rectangular sampling independent of Minecraft's terrain API. */
public final class TerrainGrid {
    /** Sample the existing 5 by 5 grid in x-major order and return its median. */
    public static int median5x5(int x, int z, int stepX, int stepZ, IntBinaryOperator height) {
        int[] heights = new int[25];
        int i = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                heights[i++] = height.applyAsInt(x + dx * stepX, z + dz * stepZ);
            }
        }
        Arrays.sort(heights);
        return heights[12];
    }

    private TerrainGrid() {}
}
