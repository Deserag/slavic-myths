package org.slavicmyths.world.vegetation;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Ordered six-face leaf connectivity. Shape-specific coordinates and RNG remain with each planner. */
public final class LeafConnectivity {
    @FunctionalInterface
    public interface Offset<C> {
        C apply(C cell, int x, int y, int z);
    }

    public static <C> void retainSupported(Set<C> logs, Map<C, Integer> leaves,
                                           int[][] directions, Offset<C> offset) {
        ArrayDeque<C> queue = new ArrayDeque<>();
        Map<C, Integer> distance = new HashMap<>();
        for (C cell : logs) {
            distance.put(cell, 0);
            queue.add(cell);
        }
        while (!queue.isEmpty()) {
            C cell = queue.remove();
            int d = distance.get(cell) + 1;
            if (d > 6) {
                continue;
            }
            for (int[] direction : directions) {
                C next = offset.apply(cell, direction[0], direction[1], direction[2]);
                if (leaves.containsKey(next) && !distance.containsKey(next)) {
                    distance.put(next, d);
                    queue.add(next);
                }
            }
        }
        leaves.entrySet().removeIf(entry -> !distance.containsKey(entry.getKey()));
        leaves.replaceAll((cell, previous) -> distance.get(cell));
    }

    private LeafConnectivity() {}
}
