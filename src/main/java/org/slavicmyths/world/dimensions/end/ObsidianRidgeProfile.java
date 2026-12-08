package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Jagged rocky archipelagos with traversable arches and interior tunnels. */
public final class ObsidianRidgeProfile {
    private static final long SALT = 0x7B19D542C8AF360EL;
    private static final int MAX_Y = 125;

    public record Island(int x, int z, int radius, int plateauY, int depth, long seed, boolean main) {}

    /** Holes are inclusive; top always remains solid. Empty interval has low > high. */
    public record Column(int bottomY, int topY, int archLow, int archHigh, int caveLow, int caveHigh)
            implements EndTerrainProfile.Column {
        @Override public boolean solid(int y) {
            return y >= bottomY && y <= topY
                && !(y >= archLow && y <= archHigh)
                && !(y >= caveLow && y <= caveHigh);
        }
    }

    public record Plan(EndRegionLayout.Region region, List<Island> islands) implements EndTerrainProfile {
        public Plan {
            islands = List.copyOf(islands);
        }

        @Override public Optional<ObsidianRidgeProfile.Column> columnAt(int x, int z) {
            if (!region.contains(x, z)) {
                return Optional.empty();
            }
            for (Island island : islands) {
                ObsidianRidgeProfile.Column column = sample(island, x, z);
                if (column != null) {
                    return Optional.of(column);
                }
            }
            return Optional.empty();
        }
    }

    public static Plan create(EndRegionLayout.Region region) {
        if (region.kind() != EndRegionLayout.Kind.OBSIDIAN_RIDGES) {
            throw new IllegalArgumentException("Expected Obsidian Ridges region");
        }
        var random = EndRegionLayout.random(region, SALT);
        int x = region.centerX();
        int z = region.centerZ();
        int satellites = random.nextInt(3, 7);
        var islands = new ArrayList<Island>(satellites + 1);
        islands.add(new Island(x, z, random.nextInt(120, 171), random.nextInt(78, 91),
            random.nextInt(43, 61), random.nextLong(), true));
        if(region.entry()) return new Plan(region,islands);
        double phase = random.nextDouble(2 * Math.PI);
        for (int i = 0; i < satellites; i++) {
            double angle = phase + 2 * Math.PI * i / satellites;
            int distance = random.nextInt(255, 301);
            int radius = random.nextInt(28, 66);
            islands.add(new Island(x + (int) Math.round(Math.cos(angle) * distance),
                z + (int) Math.round(Math.sin(angle) * distance), radius,
                random.nextInt(53, 89), random.nextInt(22, 38), random.nextLong(), false));
        }
        return new Plan(region, islands);
    }

    private static Column sample(Island island, int x, int z) {
        double dx = (double) x - island.x();
        double dz = (double) z - island.z();
        double distance = Math.hypot(dx, dz) / island.radius();
        if (distance >= 1D) {
            return null;
        }
        long seed = island.seed();
        double edge = 0.87D + 0.11D * DeterministicNoise.sample(seed, x, z, 28);
        if (distance >= edge) {
            return null;
        }
        double t = distance / edge;
        double broad = DeterministicNoise.sample(seed + 11, x, z, 43);
        double ridged = 1D - Math.abs(DeterministicNoise.sample(seed + 21, x, z, 19));
        double fine = DeterministicNoise.sample(seed + 31, x, z, 7);
        double steep = Math.pow(Math.max(0D, ridged), 4D);
        double interior = 1D - Math.pow(t, 3D);
        double peak = (island.main() ? 38D : 26D) * steep * interior;
        double ravine = Math.max(0D, -broad - 0.25D) * 32D;
        int top = (int) Math.round(island.plateauY() + peak + 6D * fine - ravine - 12D * Math.pow(t, 6D));
        top = Math.max(15, Math.min(MAX_Y, top));
        int thickness = Math.max(3, (int) Math.round(island.depth() * Math.pow(1D - t * t, 0.55D)));
        int bottom = Math.max(1, Math.min(top, island.plateauY() - thickness - (int) Math.round(5D * fine)));

        int archLow = 1, archHigh = 0, caveLow = 1, caveHigh = 0;
        if (island.main()) {
            // An east-west open-bottom arch, with an intact rocky bridge above.
            double archAxis = dz + 7D * DeterministicNoise.sample(seed + 41, x, island.z(), 52);
            double archHalf = 16D * Math.sqrt(Math.max(0D, 1D - Math.pow(archAxis / 25D, 2D)));
            if (archHalf >= 3D) {
                archLow = 1;
                archHigh = Math.min(top - 4, island.plateauY() - 13 + (int) Math.round(archHalf));
            }
            // A narrower north-south cave with an independently varying floor.
            double caveAxis = dx - 32D + 8D * DeterministicNoise.sample(seed + 51, island.x(), z, 37);
            double caveHalf = 9D * Math.sqrt(Math.max(0D, 1D - Math.pow(caveAxis / 13D, 2D)));
            if (caveHalf >= 2D) {
                int center = island.plateauY() - 19 + (int) Math.round(4D * broad);
                caveLow = Math.max(bottom + 2, center - (int) caveHalf);
                caveHigh = Math.min(top - 3, center + (int) caveHalf);
            }
        }
        return new Column(bottom, top, archLow, archHigh, caveLow, caveHigh);
    }

    private ObsidianRidgeProfile() {}
}
