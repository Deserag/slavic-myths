package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Massive terraced islands with spacious, sheltered interior galleries. */
public final class ForgottenLandProfile {
    private static final long SALT = 0x6B031C81EF59D4A2L;

    public record Island(int x, int z, int radius, int surface, int depth, long seed, boolean main) {}

    public record Column(int bottomY, int topY, int caveLow, int caveHigh) implements EndTerrainProfile.Column {
        @Override public boolean solid(int y) {
            return y >= bottomY && y <= topY && !(y >= caveLow && y <= caveHigh);
        }
    }

    public record Plan(EndRegionLayout.Region region, List<Island> islands) implements EndTerrainProfile {
        public Plan {
            islands = List.copyOf(islands);
        }

        @Override public Optional<ForgottenLandProfile.Column> columnAt(int x, int z) {
            if (!region.contains(x, z)) return Optional.empty();
            for (Island island : islands) {
                ForgottenLandProfile.Column column = sample(island, x, z);
                if (column != null) return Optional.of(column);
            }
            return Optional.empty();
        }
    }

    public static Plan create(EndRegionLayout.Region region) {
        if (region.kind() != EndRegionLayout.Kind.FORGOTTEN_LANDS) {
            throw new IllegalArgumentException("Expected Forgotten Lands region");
        }
        var random = EndRegionLayout.random(region, SALT);
        int x = region.centerX();
        int z = region.centerZ();
        int count = random.nextInt(2, 5);
        var islands = new ArrayList<Island>(count + 1);
        islands.add(new Island(x, z, region.entry() ? random.nextInt(165, 201) : random.nextInt(195, 231), random.nextInt(86, 102),
            random.nextInt(58, 76), random.nextLong(), true));
        if(region.entry()) return new Plan(region,islands);
        double phase = random.nextDouble(2 * Math.PI);
        for (int i = 0; i < count; i++) {
            double angle = phase + 2 * Math.PI * i / count;
            int distance = random.nextInt(300, 326);
            islands.add(new Island(x + (int) Math.round(Math.cos(angle) * distance),
                z + (int) Math.round(Math.sin(angle) * distance), random.nextInt(30, 46),
                random.nextInt(54, 94), random.nextInt(22, 38), random.nextLong(), false));
        }
        return new Plan(region, islands);
    }

    private static Column sample(Island island, int x, int z) {
        double dx = (double) x - island.x();
        double dz = (double) z - island.z();
        double radial = Math.hypot(dx, dz) / island.radius();
        if (radial >= 1D) return null;
        long seed = island.seed();
        double edge = 0.91D + 0.08D * DeterministicNoise.sample(seed, x, z, 42);
        if (radial >= edge) return null;
        double t = radial / edge;
        double broad = DeterministicNoise.sample(seed + 11, x, z, 58);
        double fine = DeterministicNoise.sample(seed + 21, x, z, 13);
        double terrace = Math.floor(Math.max(0D, t + 0.09D * broad - 0.43D) * 7D);
        int top = Math.min(119, island.surface() + (int) Math.round(3D * broad + 2D * fine - terrace * 5D));
        int thickness = Math.max(4, (int) Math.round(island.depth() * Math.pow(1D - t * t, 0.62D)));
        int bottom = Math.max(1, top - thickness + 1);
        int low = 1, high = 0;
        if (island.main()) {
            double nx = dx / (island.radius() * 0.52D);
            double nz = (dz + island.radius() * 0.09D) / (island.radius() * 0.58D);
            double dome = 1D - nx * nx - nz * nz;
            double tunnelAxis = dx - 7D * DeterministicNoise.sample(seed + 31, island.x(), z, 48);
            boolean tunnel = dz >= 0 && Math.abs(tunnelAxis) < 10D;
            if (dome > 0.04D || tunnel) {
                int center = island.surface() - 26 + (int) Math.round(3D * broad);
                int half = Math.max(tunnel ? 5 : 0, (int) Math.round(16D * Math.sqrt(Math.max(0D, dome))));
                low = Math.max(bottom + 3, center - half);
                high = Math.min(top - 5, center + half);
                // Open the tunnel through the tapering edge rather than enclosing a sealed cavern.
                if (tunnel && t > 0.7D) {
                    low = Math.max(bottom, center - 7);
                    high = Math.min(top - 2, center + 7);
                }
            }
        }
        return new Column(bottom, top, low, high);
    }

    private ForgottenLandProfile() {}
}
