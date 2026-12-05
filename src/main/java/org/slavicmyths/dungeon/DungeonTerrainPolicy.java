package org.slavicmyths.dungeon;

import java.util.List;
import java.util.function.IntBinaryOperator;

/** Native entrance/roof terrain sampling. Exact order and short-circuit semantics
 * are preserved; Minecraft lookup and the regional cache remain in the adapter. */
final class DungeonTerrainPolicy {
    static final List<DungeonPlan.Point> BADLANDS_OFFSETS = List.of(
        new DungeonPlan.Point(0,0), new DungeonPlan.Point(8,0), new DungeonPlan.Point(0,8),
        new DungeonPlan.Point(-8,0), new DungeonPlan.Point(0,-8), new DungeonPlan.Point(8,8),
        new DungeonPlan.Point(-8,8), new DungeonPlan.Point(-8,-8), new DungeonPlan.Point(8,-8),
        new DungeonPlan.Point(16,0), new DungeonPlan.Point(0,16), new DungeonPlan.Point(-16,0),
        new DungeonPlan.Point(0,-16));

    static boolean dryWell(int x, int z, int surface, IntBinaryOperator floor, IntBinaryOperator top) {
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
                int ground = floor.applyAsInt(x + dx, z + dz);
                if (Math.abs(ground - surface) > 1 || top.applyAsInt(x + dx, z + dz) != ground) {
                    return false;
                }
            }
        }
        return true;
    }

    static int lowestRoof(DungeonPlan plan, int x, int z, int surface, boolean includeFarEdges,
                          IntBinaryOperator floor) {
        int low = surface;
        for (var b : plan.boxes) {
            if (b.floor() != 0) continue;
            for (int dx = b.x0(); dx <= b.x1(); dx += 8)
                for (int dz = b.z0(); dz <= b.z1(); dz += 8)
                    low = Math.min(low, floor.applyAsInt(x + dx, z + dz));
            // Include the far edges that an eight-block grid may miss.
            if (includeFarEdges) {
                for (int dx = b.x0(); dx <= b.x1(); dx += 8)
                    low = Math.min(low, floor.applyAsInt(x + dx, z + b.z1()));
                for (int dz = b.z0(); dz <= b.z1(); dz += 8)
                    low = Math.min(low, floor.applyAsInt(x + b.x1(), z + dz));
                low = Math.min(low, floor.applyAsInt(x + b.x1(), z + b.z1()));
            }
        }
        return low;
    }

    private DungeonTerrainPolicy() {}
}
