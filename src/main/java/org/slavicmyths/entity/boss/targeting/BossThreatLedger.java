package org.slavicmyths.entity.boss.targeting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Server-local encounter state. Keys must not be retained by ledger values. */
final class BossThreatLedger<K> {
    private final Map<K, Encounter> encounters = new WeakHashMap<>();

    Encounter get(K key) {
        return encounters.get(key);
    }

    Encounter getOrCreate(K key) {
        return encounters.computeIfAbsent(key, ignored -> new Encounter());
    }

    void remove(K key) {
        encounters.remove(key);
    }

    static final class Threat {
        double score;
        long active, last;

        Threat(long now) {
            active = last = now;
        }
    }

    static final class Encounter {
        final Map<UUID, Threat> players = new HashMap<>();
        UUID focus;
        long switched, diverted;
    }
}
