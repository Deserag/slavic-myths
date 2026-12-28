package org.slavicmyths.entity.boss.deadbog;

/** Conservative, deterministic 8x20-body clearance; no world reads in this policy. */
public final class DeadBogSpawnPolicy {
    // At block-center coordinates, the 8-block-wide body intersects nine columns.
    public static final int RADIUS = 4, CORE_RADIUS = 2, CLEAR_HEIGHT = 21;
    public static final int MIN_FEET_Y = 54, MAX_FEET_Y = 76;

    public interface Columns {
        boolean eligible(int dx, int dz); // loaded, in the region and world border
        int supportDepth(int dx, int dz); // 1 = solid at feet-1, 2 = dry one-block depression, 0 = unsafe
        boolean clear(int dx, int dz, int dy); // no solid collision or fluid
    }

    private DeadBogSpawnPolicy() {}

    public static boolean validHeight(int feetY, int maxBuildHeight) {
        return feetY >= MIN_FEET_Y && feetY <= MAX_FEET_Y && feetY + CLEAR_HEIGHT <= maxBuildHeight;
    }

    public static boolean validFootprint(Columns columns) {
        // Check the whole footprint for loaded columns before examining block states.
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++)
            if (!columns.eligible(x, z)) return false;
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++) {
            int depth = columns.supportDepth(x, z);
            boolean central = Math.abs(x) <= CORE_RADIUS && Math.abs(z) <= CORE_RADIUS;
            if (depth != 1 && (central || depth != 2)) return false;
        }
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++)
            for (int y = 0; y < CLEAR_HEIGHT; y++)
                if (!columns.clear(x, z, y)) return false;
        return true;
    }
}
