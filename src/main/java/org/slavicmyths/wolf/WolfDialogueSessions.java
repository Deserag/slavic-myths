package org.slavicmyths.wolf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** In-memory dialogue sessions, intentionally not durable or shared across players. */
final class WolfDialogueSessions {
    record Session(UUID wolf, UUID nonce, long expires) {}

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private WolfDialogueSessions() {}

    static Session get(UUID player) { return SESSIONS.get(player); }

    static void put(UUID player, UUID wolf, UUID nonce, long expires) {
        SESSIONS.put(player, new Session(wolf, nonce, expires));
    }

    static void remove(UUID player) { SESSIONS.remove(player); }
}
