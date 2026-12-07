package org.slavicmyths.worldgen;

import java.util.HashMap;
import java.util.Map;

/** Server-thread bookkeeping only. Does not own tickets, clocks or a world. */
final class SiteChunkRequests<K> {
    static final int MAX_PENDING = 4;
    private static final long TIMEOUT_NANOS = 60_000_000_000L;
    private final Map<K, Long> pending = new HashMap<>();

    Long since(K key) {
        return pending.get(key);
    }

    boolean canRequest() {
        return pending.size() < MAX_PENDING;
    }

    void request(K key, long now) {
        pending.put(key, now);
    }

    /** True when the world preparation slot may be released. */
    boolean ready(K key) {
        pending.remove(key);
        return pending.isEmpty();
    }

    void clear() {
        pending.clear();
    }

    static boolean timedOut(long since, long now) {
        return now - since > TIMEOUT_NANOS;
    }

    static long budgetNanos(long averageTickNanos) {
        return Math.clamp(20_000_000L - averageTickNanos, 2_000_000L, 8_000_000L);
    }

    static int prefetchEnd(int from, int footprintSize) {
        return Math.min(from + MAX_PENDING, footprintSize);
    }
}
