package org.slavicmyths.dungeon;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Run unchanged against the baseline and refactored source in separate JVMs. */
public final class DungeonPlanParity {
    private static void add(MessageDigest digest, Object value) {
        digest.update(String.valueOf(value).getBytes(StandardCharsets.UTF_8));
        digest.update((byte) 0);
    }
    public static void main(String[] args) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        int count = 0;
        for (String region : new String[] {"desert", "badlands", "winter", "savanna"})
            for (int version = 1; version <= 3; version++)
                for (int floors = 3; floors <= 5; floors++)
                    for (int i = 0; i < 132; i++) {
                        long seed = switch (i) {
                            case 128 -> Long.MIN_VALUE;
                            case 129 -> Long.MAX_VALUE;
                            case 130 -> -1;
                            case 131 -> -123456789012345L;
                            default -> i;
                        };
                        DungeonPlan p = DungeonPlan.create(seed, floors, version, region);
                        p.validate();
                        add(digest, p.seed); add(digest, p.region); add(digest, p.version);
                        add(digest, p.doubled); add(digest, p.badlandsRoster);
                        add(digest, p.floors); add(digest, p.boxes);
                        add(digest, p.expectedBosses()); add(digest, p.entrance());
                        add(digest, p.bottom()); add(digest, p.top());
                        for (var f : p.floors) add(digest, p.encounters(f));
                        for (int surface : new int[] {-60, 64, 110, 319}) {
                            try { add(digest, p.anchorY(surface, -64, 320)); }
                            catch (IllegalArgumentException ex) { add(digest, ex.getMessage()); }
                        }
                        for (int wellY : new int[] {4, 25, 100}) add(digest, DungeonLayers.layers(p, wellY));
                        count++;
                    }
        System.out.println(count + " plans and layers SHA-256 " + HexFormat.of().formatHex(digest.digest()));
    }
}
