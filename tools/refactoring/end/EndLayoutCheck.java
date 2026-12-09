package org.slavicmyths.world.dimensions.end;

import java.util.HashSet;
import java.util.Set;

/** Standalone Java 21 contract check; no Minecraft dependencies. */
public final class EndLayoutCheck {
    private static long checks;
    private static void require(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        long regions = 0;
        long nativeNeighbors = 0;
        long futureNeighbors = 0;
        long islands = 0;
        long ridgeRegions = 0, ridgeIslands = 0, ridgeSilentNeighbors = 0, ridgeNativeNeighbors = 0;
        long archColumns = 0, caveColumns = 0;
        Set<EndRegionLayout.Kind> seen = new HashSet<>();
        for (long seed : new long[]{0, 1, -1, 42, 123456789, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int cx = -20; cx <= 20; cx++) {
                for (int cz = -20; cz <= 20; cz++) {
                    var r = EndRegionLayout.region(seed, cx, cz);
                    var slot = EndRegionLayout.reservedKind(seed, cx, cz);
                    seen.add(slot);
                    require(r.equals(EndRegionLayout.region(seed, cx, cz)), "seed stability");
                    require(r.kind() == (slot == EndRegionLayout.Kind.SILENT_ISLANDS || slot == EndRegionLayout.Kind.OBSIDIAN_RIDGES || slot == EndRegionLayout.Kind.FORGOTTEN_LANDS || slot == EndRegionLayout.Kind.STAR_WASTELAND || slot == EndRegionLayout.Kind.CELESTIAL_GROVE || slot == EndRegionLayout.Kind.CELESTIAL_LAKES || slot == EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO || slot == EndRegionLayout.Kind.DEEP_ISLANDS
                        ? slot : EndRegionLayout.Kind.VANILLA), "only approved slots active");
                    if (Math.hypot((double)r.centerX(),(double)r.centerZ()) < EndRegionLayout.OUTER_CENTER_MIN) {
                        require(r.kind() == EndRegionLayout.Kind.VANILLA, "central protection");
                    }
                    if (r.kind() == EndRegionLayout.Kind.OBSIDIAN_RIDGES) {
                        ridgeRegions++;
                        var plan = ObsidianRidgeProfile.create(r);
                        require(plan.equals(ObsidianRidgeProfile.create(r)), "ridge determinism");
                        require(plan.islands().size() >= 4 && plan.islands().size() <= 7, "ridge count");
                        for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                            var neighbor = EndRegionLayout.region(seed, cx+d[0], cz+d[1]);
                            if (neighbor.kind() == EndRegionLayout.Kind.SILENT_ISLANDS) ridgeSilentNeighbors++;
                            if (neighbor.kind() == EndRegionLayout.Kind.VANILLA) ridgeNativeNeighbors++;
                        }
                        int edge = cx * EndRegionLayout.CELL_SIZE + EndRegionLayout.EDGE_BUFFER - 1;
                        require(plan.columnAt(edge, r.centerZ()).isEmpty(), "ridge cannot cross native edge");
                        require(EndRegionLayout.customRegionAt(seed, r.centerX(), r.centerZ()).orElseThrow().equals(r), "ridge owner");
                        for (int i = 0; i < plan.islands().size(); i++) {
                            var island = plan.islands().get(i);
                            ridgeIslands++;
                            int rad = island.radius();
                            require(r.contains(island.x()-rad, island.z()-rad)
                                && r.contains(island.x()+rad,island.z()+rad), "ridge footprint inside region");
                            for (int j = 0; j < i; j++) {
                                var other = plan.islands().get(j);
                                require(Math.hypot(island.x()-other.x(), island.z()-other.z()) > rad+other.radius(), "ridge footprints disjoint");
                            }
                            for (int dx = -rad; dx <= rad; dx += Math.max(1, rad / 8)) {
                                for (int dz = -rad; dz <= rad; dz += Math.max(1, rad / 8)) {
                                    var col = plan.columnAt(island.x()+dx, island.z()+dz).orElse(null);
                                    if (col == null) continue;
                                    require(col.bottomY() >= 1 && col.topY() <= 125 && col.bottomY() <= col.topY(), "ridge height");
                                    require(col.solid(col.topY()), "solid roof");
                                    if (col.archHigh() >= col.bottomY()) {
                                        require(!col.solid(col.bottomY()), "open arch underside");
                                        archColumns++;
                                    }
                                    if (col.caveLow() <= col.caveHigh()) {
                                        require(!col.solid(col.caveLow()) && !col.solid(col.caveHigh()), "cave mask");
                                        caveColumns++;
                                    }
                                }
                            }
                        }
                    }
                    if (r.kind() != EndRegionLayout.Kind.SILENT_ISLANDS) continue;
                    regions++;
                    int left = cx * EndRegionLayout.CELL_SIZE;
                    int bottom = cz * EndRegionLayout.CELL_SIZE;
                    int buffer = EndRegionLayout.EDGE_BUFFER;
                    require(EndRegionLayout.customRegionAt(seed, left + buffer - 1, r.centerZ()).isEmpty(), "west native edge");
                    require(EndRegionLayout.customRegionAt(seed, left + buffer, r.centerZ()).orElseThrow().equals(r), "west custom edge");
                    require(EndRegionLayout.customRegionAt(seed, left + EndRegionLayout.CELL_SIZE - buffer, r.centerZ()).isEmpty(), "east native edge");
                    require(EndRegionLayout.customRegionAt(seed, r.centerX(), bottom + buffer - 1).isEmpty(), "north native edge");
                    require(EndRegionLayout.customRegionAt(seed, r.centerX(), bottom + EndRegionLayout.CELL_SIZE - buffer).isEmpty(), "south native edge");
                    for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                        var neighbor = EndRegionLayout.region(seed, cx + d[0], cz + d[1]);
                        if (neighbor.kind() == EndRegionLayout.Kind.VANILLA) nativeNeighbors++;
                        var future = EndRegionLayout.reservedKind(seed, cx+d[0],cz+d[1]);
                        if (future != EndRegionLayout.Kind.VANILLA && future != EndRegionLayout.Kind.SILENT_ISLANDS) futureNeighbors++;
                    }
                    var plan = SilentIslandProfile.create(r);
                    require(plan.equals(SilentIslandProfile.create(r)), "plan determinism");
                    require(plan.islands().size() >= 3 && plan.islands().size() <= 9, "island count");
                    for (int i = 0; i < plan.islands().size(); i++) {
                        var island = plan.islands().get(i);
                        islands++;
                        int rad = island.radius();
                        require(r.contains(island.x()-rad, island.z()-rad)
                            && r.contains(island.x()+rad, island.z()+rad), "footprint inside region");
                        for (int j = 0; j < i; j++) {
                            var other = plan.islands().get(j);
                            require(Math.hypot(island.x()-other.x(), island.z()-other.z()) > rad+other.radius(), "disjoint footprints");
                        }
                        var center = plan.columnAt(island.x(), island.z()).orElseThrow();
                        require(center.bottomY() >= 1 && center.topY() < 128 && center.bottomY() <= center.topY(), "native vertical bounds");
                        for (int dx = -rad; dx <= rad; dx += Math.max(1, rad / 4)) {
                            for (int dz = -rad; dz <= rad; dz += Math.max(1, rad / 4)) {
                                var col = plan.columnAt(island.x()+dx, island.z()+dz);
                                if (col.isPresent()) {
                                    require(col.get().bottomY() >= 1 && col.get().topY() < 128
                                        && col.get().bottomY() <= col.get().topY(), "sample column bounds");
                                }
                            }
                        }
                    }
                    require(plan.columnAt(left+buffer-1,r.centerZ()).isEmpty(), "no custom terrain in native edge");
                }
            }
        }
        require(seen.size() == EndRegionLayout.Kind.values().length, "all future slots reachable");
        require(nativeNeighbors > 0 && futureNeighbors > 0, "neighbor coverage");
        require(ridgeRegions > 0 && ridgeSilentNeighbors > 0 && ridgeNativeNeighbors > 0, "ridge neighbor coverage");
        require(archColumns > 0 && caveColumns > 0, "ridge arch and cave coverage");
        System.out.printf("RIDGES regions=%d islands=%d silent_neighbors=%d native_neighbors=%d arch_columns=%d cave_columns=%d%n", ridgeRegions, ridgeIslands, ridgeSilentNeighbors, ridgeNativeNeighbors, archColumns, caveColumns);
        System.out.printf("PASS checks=%d regions=%d islands=%d native_neighbors=%d reserved_future_neighbors=%d%n",
            checks, regions, islands, nativeNeighbors, futureNeighbors);
    }
}
