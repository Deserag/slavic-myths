package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SplittableRandom;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Immutable pilot archipelago plan, independent of Minecraft worldgen lifecycle. */
public final class SilentIslandProfile {
    private static final long ISLAND_SALT = 0x3D87B52F491A6CE1L;
    private static final int MAX_RADIUS = 175;

    public record Island(int x, int z, int radius, int surfaceY, int depth, long seed) {}

    /** Inclusive vertical bounds of one solid island column. */
    public record Column(int bottomY, int topY) implements EndTerrainProfile.Column {}

    public record Plan(EndRegionLayout.Region region, List<Island> islands) implements EndTerrainProfile {
        public Plan {
            islands = List.copyOf(islands);
        }

        public Optional<SilentIslandProfile.Column> columnAt(int x, int z) {
            if (!region.contains(x, z)) {
                return Optional.empty();
            }
            for (Island island : islands) {
                SilentIslandProfile.Column column = sample(island, x, z);
                if (column != null) {
                    return Optional.of(column);
                }
            }
            return Optional.empty();
        }
    }

    public static Plan create(EndRegionLayout.Region region) {
        if (region.kind() != EndRegionLayout.Kind.SILENT_ISLANDS) {
            throw new IllegalArgumentException("Expected Silent Islands region");
        }
        SplittableRandom rng = EndRegionLayout.random(region, ISLAND_SALT);
        int x = region.centerX();
        int z = region.centerZ();
        int count = rng.nextInt(3, 10);
        List<Island> islands = new ArrayList<>(count);
        islands.add(new Island(x, z, rng.nextInt(90, MAX_RADIUS + 1),
            rng.nextInt(64, 89), rng.nextInt(32, 49), rng.nextLong()));
        if(region.entry()) return new Plan(region,islands);
        int satellites = count - 1;
        double angle = rng.nextDouble(2 * Math.PI);
        for (int i = 0; i < satellites; i++) {
            double bearing = angle + 2 * Math.PI * i / satellites;
            int distance = rng.nextInt(260, 311);
            int radius = rng.nextBoolean() ? rng.nextInt(10, 26) : rng.nextInt(30, 61);
            // Maintain different elevations without introducing a second biome layer.
            int y = switch (i % 3) {
                case 0 -> rng.nextInt(100, 119);
                case 1 -> rng.nextInt(35, 54);
                default -> rng.nextInt(63, 90);
            };
            islands.add(new Island(x + (int) Math.round(Math.cos(bearing) * distance),
                z + (int) Math.round(Math.sin(bearing) * distance), radius, y,
                Math.min(y - 8, rng.nextInt(10, 31)), rng.nextLong()));
        }
        return new Plan(region, islands);
    }

    private static Column sample(Island island, int x, int z) {
        double dx = (double) x - island.x();
        double dz = (double) z - island.z();
        double radius = island.radius();
        // Hard footprint bound keeps each archipelago within its own cell.
        double distance = Math.sqrt(dx * dx + dz * dz) / radius;
        if (distance >= 1D) {
            return null;
        }
        double edge = 0.9D + 0.1D * DeterministicNoise.sample(island.seed(), x, z, 24);
        if (distance >= edge) {
            return null;
        }
        double t = distance / edge;
        double hills = 5D * DeterministicNoise.sample(island.seed() + 1, x, z, 32)
            + 2D * DeterministicNoise.sample(island.seed() + 2, x, z, 9);
        double rim = Math.max(0D, (t - 0.78D) / 0.22D);
        int top = island.surfaceY() + (int) Math.round(hills * (1D - rim) - 5D * rim);
        // Flat plateau above a tapered rocky underside, no blocks beneath the footprint.
        int thickness = Math.max(2, (int) Math.round(island.depth() * Math.pow(1D - t * t, 0.8D)));
        return new Column(Math.max(1, top - thickness + 1), top);
    }

    private SilentIslandProfile() {}
}
