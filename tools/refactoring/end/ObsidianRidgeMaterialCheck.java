package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;
import org.slavicmyths.world.dimensions.end.ObsidianRidgeRules.Material;
import org.slavicmyths.world.dimensions.end.ObsidianRidgeRules.Decoration;

public final class ObsidianRidgeMaterialCheck {
    public static void main(String[] args) {
        var materials = new EnumMap<Material, Integer>(Material.class);
        var decorations = new EnumMap<Decoration, Integer>(Decoration.class);
        int samples = 0, floors = 0, ceilings = 0;
        for (long seed : new long[]{0, 1, -1, 42, 123456789, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int x = -512; x < 512; x += 3) {
                for (int z = -512; z < 512; z += 3) {
                    int y = 40 + Math.floorMod(x + z, 81);
                    var surface = ObsidianRidgeRules.material(seed, true, x, y, z);
                    var inner = ObsidianRidgeRules.material(seed, false, x, y, z);
                    var decoration = ObsidianRidgeRules.surfaceDecoration(seed, x, z, surface);
                    if (surface != ObsidianRidgeRules.material(seed, true, x, y, z)
                        || decoration != ObsidianRidgeRules.surfaceDecoration(seed, x, z, surface)) {
                        throw new AssertionError("Non-deterministic material or decoration");
                    }
                    if (inner == Material.MOSS || inner == Material.CRACKED) {
                        throw new AssertionError("Surface-only material in interior");
                    }
                    if ((decoration == Decoration.GRASS || decoration == Decoration.FLOWER) && surface != Material.MOSS) {
                        throw new AssertionError("Vegetation outside moss");
                    }
                    materials.merge(surface, 1, Integer::sum);
                    materials.merge(inner, 1, Integer::sum);
                    decorations.merge(decoration, 1, Integer::sum);
                    if (ObsidianRidgeRules.caveCrystal(seed, x, y, z, false, inner)) floors++;
                    if (ObsidianRidgeRules.caveCrystal(seed, x, y, z, true, inner)) ceilings++;
                    samples++;
                }
            }
        }
        if (materials.size() != Material.values().length || decorations.size() != Decoration.values().length
            || floors == 0 || ceilings == 0) throw new AssertionError("Unreachable material or decoration");
        System.out.printf("PASS samples=%d floors=%d ceilings=%d%n", samples, floors, ceilings);
        System.out.println(materials);
        System.out.println(decorations);
    }
}
