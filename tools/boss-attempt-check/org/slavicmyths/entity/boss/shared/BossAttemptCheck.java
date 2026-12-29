package org.slavicmyths.entity.boss.shared;

import java.util.UUID;

public final class BossAttemptCheck {
    private static int assertions;

    public static void main(String[] args) {
        UUID solo = new UUID(0, 1);
        var empty = new BossAttempt();
        empty.died(solo);
        check(empty.deaths() == 0 && !empty.resetDue(), "An outsider spent a life");
        for (int size = 1; size <= 5; size++) {
            var attempt = new BossAttempt();
            for (int player = 1; player <= size; player++) attempt.join(new UUID(0, player));
            int limit = size == 1 ? 4 : 6;
            check(attempt.limit() == limit, "Wrong party limit for " + size);
            for (int death = 1; death <= limit; death++) {
                // Repeated deaths of the same player count; joining again must preserve them.
                attempt.died(solo);
                attempt.join(solo);
                check(attempt.deaths() == death, "Repeated death or reconnect lost");
                check(attempt.resetDue() == (death == limit), "Wrong reset threshold");
            }
        }
        var party = new BossAttempt();
        party.join(solo);
        for (int i = 0; i < 3; i++) party.died(solo);
        UUID second = new UUID(0, 2);
        party.join(second);
        check(party.limit() == 6 && party.deaths() == 3 && !party.resetDue(), "Late join erased progress");
        for (int i = 0; i < 3; i++) party.died(second);
        check(party.resetDue(), "Mixed party deaths were not pooled");
        check(!new BossAttempt().resetDue(), "New attempt inherited old deaths");
        System.out.println("PASS boss death budgets: " + assertions + " assertions");
    }

    private static void check(boolean value, String message) {
        assertions++;
        if (!value) throw new AssertionError(message);
    }
}
