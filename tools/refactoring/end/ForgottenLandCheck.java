package org.slavicmyths.world.dimensions.end;

import java.util.EnumSet;

public final class ForgottenLandCheck {
    private static long checks;
    private static void require(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        long regions = 0, islands = 0, caves = 0, samples = 0, vines = 0, growth = 0;
        long silent = 0, ridge = 0, nativeCount = 0;
        var materials = EnumSet.noneOf(ForgottenLandRules.Material.class);
        var decorations = EnumSet.noneOf(ForgottenLandRules.Decoration.class);
        for (long seed : new long[]{0, 1, -1, 42, 123456789, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int cx = -20; cx <= 20; cx++) {
                for (int cz = -20; cz <= 20; cz++) {
                    var r = EndRegionLayout.region(seed, cx, cz);
                    if (r.kind() != EndRegionLayout.Kind.FORGOTTEN_LANDS) continue;
                    regions++;
                    var p = ForgottenLandProfile.create(r);
                    require(p.equals(ForgottenLandProfile.create(r)), "determinism");
                    require(p.islands().size() >= 3 && p.islands().size() <= 5, "island count");
                    require(EndRegionLayout.customRegionAt(seed, r.centerX(), r.centerZ()).orElseThrow().equals(r), "ownership");
                    int left = cx * EndRegionLayout.CELL_SIZE;
                    int bottom = cz * EndRegionLayout.CELL_SIZE;
                    int b = EndRegionLayout.EDGE_BUFFER;
                    require(p.columnAt(left+b-1,r.centerZ()).isEmpty(), "west buffer");
                    require(p.columnAt(left+EndRegionLayout.CELL_SIZE-b,r.centerZ()).isEmpty(), "east buffer");
                    require(p.columnAt(r.centerX(),bottom+b-1).isEmpty(), "north buffer");
                    require(p.columnAt(r.centerX(),bottom+EndRegionLayout.CELL_SIZE-b).isEmpty(), "south buffer");
                    for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                        switch (EndRegionLayout.region(seed, cx+d[0], cz+d[1]).kind()) {
                            case SILENT_ISLANDS -> silent++;
                            case OBSIDIAN_RIDGES -> ridge++;
                            case VANILLA -> nativeCount++;
                            default -> { }
                        }
                    }
                    for (int i = 0; i < p.islands().size(); i++) {
                        var island = p.islands().get(i);
                        islands++;
                        int rad = island.radius();
                        require(r.contains(island.x()-rad,island.z()-rad) && r.contains(island.x()+rad,island.z()+rad), "footprint");
                        for (int j = 0; j < i; j++) {
                            var other = p.islands().get(j);
                            require(Math.hypot(island.x()-other.x(), island.z()-other.z()) > rad+other.radius(), "overlap");
                        }
                        for (int dx = -rad; dx <= rad; dx += Math.max(1, rad / 8)) {
                            for (int dz = -rad; dz <= rad; dz += Math.max(1, rad / 8)) {
                                int x = island.x()+dx, z = island.z()+dz;
                                var col = p.columnAt(x,z).orElse(null);
                                if (col == null) continue;
                                require(col.bottomY() >= 1 && col.topY() <= 119 && col.bottomY() <= col.topY(), "height");
                                require(col.solid(col.topY()), "roof");
                                if (col.caveLow() <= col.caveHigh()) {
                                    require(!col.solid(col.caveLow()) && !col.solid(col.caveHigh()), "cave mask");
                                    caves++;
                                }
                                int y = col.topY();
                                var m = ForgottenLandRules.material(seed,true,x,y,z);
                                var inner = ForgottenLandRules.material(seed,false,x,y-1,z);
                                var dec = ForgottenLandRules.decoration(seed,x,z,m);
                                require(m == ForgottenLandRules.material(seed,true,x,y,z), "material determinism");
                                require(inner == ForgottenLandRules.Material.STONE || inner == ForgottenLandRules.Material.WEATHERED, "interior stone");
                                if (dec == ForgottenLandRules.Decoration.GRASS || dec == ForgottenLandRules.Decoration.FLOWER || dec == ForgottenLandRules.Decoration.MUSHROOM) {
                                    require(m == ForgottenLandRules.Material.MOSS || m == ForgottenLandRules.Material.OVERGROWN, "plant substrate");
                                }
                                int len = ForgottenLandRules.vineLength(seed,x,col.bottomY(),z);
                                require(len == 0 || len >= 2 && len <= 5, "vine bounds");
                                if (len > 0) vines++;
                                if (ForgottenLandRules.caveGrowth(seed,x,col.bottomY(),z)) growth++;
                                materials.add(m); materials.add(inner); decorations.add(dec); samples++;
                            }
                        }
                    }
                }
            }
        }
        require(silent > 0 && ridge > 0 && nativeCount > 0, "neighbor coverage");
        require(caves > 0 && vines > 0 && growth > 0, "decoration and caves reachable");
        require(materials.size() == ForgottenLandRules.Material.values().length && decorations.size() == ForgottenLandRules.Decoration.values().length, "all materials and decorations reachable");
        System.out.printf("PASS checks=%d regions=%d islands=%d samples=%d cave_columns=%d silent_neighbors=%d ridge_neighbors=%d native_neighbors=%d vine_samples=%d growth_samples=%d%n",checks,regions,islands,samples,caves,silent,ridge,nativeCount,vines,growth);
    }
}
