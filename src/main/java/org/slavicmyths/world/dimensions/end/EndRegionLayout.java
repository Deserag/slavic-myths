package org.slavicmyths.world.dimensions.end;

import java.util.Optional;
import java.util.SplittableRandom;
import org.slavicmyths.world.terrain.DeterministicNoise;

/**
 * Seed-stable horizontal partition for the outer End. A region owns all Y levels.
 * Pure planning only: this class neither reads chunks nor modifies native terrain.
 */
public final class EndRegionLayout {
    public static final int CELL_SIZE = 1024;
    public static final int EDGE_BUFFER = 128;
    public static final int CENTRAL_PROTECTION = 2048;
    private static final long REGION_SALT = 0x6E144F94B23D1C75L;

    public enum Kind {
        VANILLA,
        SILENT_ISLANDS,
        OBSIDIAN_RIDGES,
        FORGOTTEN_LANDS,
        STAR_WASTELAND,
        CELESTIAL_GROVE,
        CELESTIAL_LAKES,
        CRIMSON_ARCHIPELAGO,
        DEEP_ISLANDS
    }

    public record Region(long seed, int cellX, int cellZ, Kind kind) {
        public int centerX() {
            return cellX * CELL_SIZE + CELL_SIZE / 2;
        }

        public int centerZ() {
            return cellZ * CELL_SIZE + CELL_SIZE / 2;
        }

        public boolean contains(int x, int z) {
            return Math.floorDiv(x, CELL_SIZE) == cellX
                && Math.floorDiv(z, CELL_SIZE) == cellZ
                && Math.floorMod(x, CELL_SIZE) >= EDGE_BUFFER
                && Math.floorMod(x, CELL_SIZE) < CELL_SIZE - EDGE_BUFFER
                && Math.floorMod(z, CELL_SIZE) >= EDGE_BUFFER
                && Math.floorMod(z, CELL_SIZE) < CELL_SIZE - EDGE_BUFFER;
        }

        public long localSeed(long salt) {
            return seed ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ salt;
        }
    }

    /** Stable future slots; unimplemented regions still delegate to vanilla. */
    public static Kind reservedKind(long seed, int cellX, int cellZ) {
        long left = (long) cellX * CELL_SIZE;
        long bottom = (long) cellZ * CELL_SIZE;
        // Reject every cell touching the protected square, not merely its centre.
        boolean protectedCell = left <= CENTRAL_PROTECTION
            && left + CELL_SIZE - 1 >= -CENTRAL_PROTECTION
            && bottom <= CENTRAL_PROTECTION
            && bottom + CELL_SIZE - 1 >= -CENTRAL_PROTECTION;
        if (protectedCell) {
            return Kind.VANILLA;
        }
        double sample = DeterministicNoise.sample(seed ^ REGION_SALT, cellX, cellZ, 1);
        if (sample < -0.60D) return Kind.SILENT_ISLANDS;
        if (sample < -0.48D) return Kind.OBSIDIAN_RIDGES;
        if (sample < -0.36D) return Kind.FORGOTTEN_LANDS;
        if (sample < -0.24D) return Kind.STAR_WASTELAND;
        if (sample < -0.12D) return Kind.CELESTIAL_GROVE;
        if (sample < 0D) return Kind.CELESTIAL_LAKES;
        if (sample < 0.12D) return Kind.CRIMSON_ARCHIPELAGO;
        if (sample < 0.24D) return Kind.DEEP_ISLANDS;
        return Kind.VANILLA;
    }

    public static Region region(long seed, int cellX, int cellZ) {
        Kind reserved = reservedKind(seed, cellX, cellZ);
        Kind active = switch (reserved) {
            case SILENT_ISLANDS, OBSIDIAN_RIDGES, FORGOTTEN_LANDS, STAR_WASTELAND, CELESTIAL_GROVE, CELESTIAL_LAKES, CRIMSON_ARCHIPELAGO, DEEP_ISLANDS -> reserved;
            default -> Kind.VANILLA;
        };
        return new Region(seed, cellX, cellZ, active);
    }

    public static Optional<Region> customRegionAt(long seed, int x, int z) {
        Region region = region(seed, Math.floorDiv(x, CELL_SIZE), Math.floorDiv(z, CELL_SIZE));
        return region.kind() != Kind.VANILLA && region.contains(x, z)
            ? Optional.of(region) : Optional.empty();
    }

    public static SplittableRandom random(Region region, long salt) {
        return new SplittableRandom(region.localSeed(salt));
    }

    private EndRegionLayout() {}
}
