package org.slavicmyths.entity.boss.shared;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Shared death budget, independent of respawned player entity instances. */
public final class BossAttempt {
    public final Map<UUID, Member> members = new LinkedHashMap<>();

    public void join(UUID id) {
        members.computeIfAbsent(id, ignored -> new Member());
    }

    public void died(UUID id) {
        var member = members.get(id);
        if (member != null) member.deaths++;
    }

    public int limit() { return members.size() > 1 ? 6 : 4; }

    public int deaths() { return members.values().stream().mapToInt(member -> member.deaths).sum(); }

    public boolean resetDue() {
        return !members.isEmpty() && deaths() >= limit();
    }

    public static final class Member {
        public int deaths;
    }
}
