package org.slavicmyths.entity.boss.targeting;

import java.util.UUID;

public final class BossThreatLedgerOffline {
    private static int assertions;

    public static void main(String[] args) {
        var ledger = new BossThreatLedger<Object>();
        Object bossA = new Object(), bossB = new Object();
        check(ledger.get(bossA) == null);
        var a = ledger.getOrCreate(bossA);
        var b = ledger.getOrCreate(bossB);
        check(a != b && ledger.getOrCreate(bossA) == a);
        check(a.players.isEmpty() && a.focus == null && a.switched == 0 && a.diverted == 0);
        UUID id = new UUID(0, 1);
        var entry = a.players.computeIfAbsent(id, ignored -> new BossThreatLedger.Threat(120));
        check(entry.score == 0 && entry.active == 120 && entry.last == 120);
        entry.score = BossThreatScoring.credit(entry.score, 32);
        entry.score = BossThreatScoring.decay(entry.score, 280, entry.last);
        entry.last = 280;
        check(entry.score == 16 && entry.active == 120 && entry.last == 280);
        check(a.players.get(id) == entry && b.players.get(id) == null);
        a.focus = id;
        a.switched = a.diverted = 280;
        check(ledger.get(bossA).focus.equals(id) && b.focus == null);
        ledger.remove(bossA);
        check(ledger.get(bossA) == null && ledger.get(bossB) == b);
        var next = ledger.getOrCreate(bossA);
        check(next != a && next.players.isEmpty() && next.focus == null);
        check(next.switched == 0 && next.diverted == 0);
        // WeakHashMap uses key equality, not identity; do not silently change that contract.
        String first = new String("equal"), second = new String("equal");
        check(ledger.getOrCreate(first) == ledger.getOrCreate(second));
        ledger.remove(second);
        check(ledger.get(first) == null);
        System.out.println("PASS threat ledger: " + assertions + " assertions");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Ledger assertion " + assertions);
        assertions++;
    }
}
