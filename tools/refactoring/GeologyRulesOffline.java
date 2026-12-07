package org.slavicmyths.refactoring;

import org.slavicmyths.industry.BogIronRules;
import org.slavicmyths.navya.NavyaProfile;

public final class GeologyRulesOffline {
    public static void main(String[] args) {
        int assertions = 0;
        if (BogIronRules.CHUNK_CHANCE != .45F || BogIronRules.SECOND_VEIN_CHANCE != .05F
                || BogIronRules.CENTER_OFFSET != 3 || BogIronRules.CENTER_RANGE != 10
                || BogIronRules.MIN_SURFACE != 49 || BogIronRules.DEPTH_RANGE != 5
                || BogIronRules.MIN_SIZE != 2 || BogIronRules.SIZE_RANGE != 5) {
            throw new AssertionError("Bog iron sampling");
        }
        assertions += 8;
        for (int i = 0; i < 6; i++) {
            if (BogIronRules.offsetX(i) != i % 3 - 1 || BogIronRules.offsetY(i) != -(i / 3)
                    || BogIronRules.offsetZ(i) != ((i / 3) & 1)) {
                throw new AssertionError("Bog iron shape " + i);
            }
            assertions += 3;
        }
        if (NavyaProfile.BIOME_SAMPLE_Y != 80 || NavyaProfile.MIN_TERRAIN_Y != 33
                || NavyaProfile.MAX_TERRAIN_Y != 144 || NavyaProfile.LAVA_SAMPLE_Y != 31
                || NavyaProfile.BLEND_SAMPLE_DISTANCE != 12) {
            throw new AssertionError("Navya bounds");
        }
        assertions += 5;
        for (long seed : new long[]{0, 1, 42, -1, 2432026}) {
            for (int x = -128; x <= 128; x += 16) {
                for (int z = -128; z <= 128; z += 16) {
                    var target = NavyaProfile.at(seed, x, z);
                    for (int floor = 33; floor <= 144; floor++) {
                        for (int neighbors = 1; neighbors <= 5; neighbors++) {
                            double blend = neighbors / 5.;
                            int upper = (int)Math.round(floor * (1 - blend) + target.upper() * blend);
                            int middle = (int)Math.round(Math.min(floor, upper - 6) * (1 - blend)
                                    + target.middle() * blend);
                            var expected = new NavyaProfile.Column(target.lower(), middle, upper, target.pillar());
                            if (!expected.equals(NavyaProfile.blend(target, floor, neighbors))) {
                                throw new AssertionError("Navya blend parity");
                            }
                            assertions++;
                        }
                    }
                }
            }
        }
        System.out.println("PASS geology rules: " + assertions + " assertions");
    }
}
