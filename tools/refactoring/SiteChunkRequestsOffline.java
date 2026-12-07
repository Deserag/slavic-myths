package org.slavicmyths.worldgen;

import java.util.Random;

/** No game bootstrap required. Compare pending state and tick limits against the former inline rules. */
public final class SiteChunkRequestsOffline {
    private static int assertions;

    private static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(expected + " != " + actual);
        }
        assertions++;
    }

    public static void main(String[] args) {
        var requests = new SiteChunkRequests<Integer>();
        var old = new java.util.HashMap<Integer, Long>();
        var random = new Random(527L);
        for (int i = 0; i < 10_000; i++) {
            int key = random.nextInt(8);
            long now = random.nextLong();
            equal(old.get(key), requests.since(key));
            equal(old.size() < 4, requests.canRequest());
            switch (random.nextInt(4)) {
                case 0 -> {
                    if (old.size() < 4 && !old.containsKey(key)) {
                        old.put(key, now);
                        requests.request(key, now);
                    }
                }
                case 1 -> {
                    old.remove(key);
                    equal(old.isEmpty(), requests.ready(key));
                }
                case 2 -> {
                    if (old.containsKey(key)) {
                        long since = old.get(key);
                        equal(now - since > 60_000_000_000L, SiteChunkRequests.timedOut(since, now));
                    }
                }
                case 3 -> {
                    old.clear();
                    requests.clear();
                }
            }
            long average = random.nextLong();
            equal(Math.clamp(20_000_000L - average, 2_000_000L, 8_000_000L),
                    SiteChunkRequests.budgetNanos(average));
            int from = random.nextInt(100), size = random.nextInt(100);
            equal(Math.min(from + 4, size), SiteChunkRequests.prefetchEnd(from, size));
        }
        equal(false, SiteChunkRequests.timedOut(0, 60_000_000_000L));
        equal(true, SiteChunkRequests.timedOut(0, 60_000_000_001L));
        requests.clear();
        for (int i = 0; i < 4; i++) requests.request(i, i);
        equal(false, requests.canRequest());
        equal(false, requests.ready(9));
        equal(false, requests.ready(2));
        equal(true, requests.canRequest());
        requests.clear();
        equal(true, requests.ready(9));
        System.out.println("PASS site request bookkeeping: " + assertions + " assertions");
    }
}
