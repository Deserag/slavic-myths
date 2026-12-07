package org.slavicmyths.savanna;

import org.slavicmyths.content.weapons.steppe.SteppeActionQueue;

import java.util.ArrayList;
import java.util.List;

/** Queue lifecycle tests with fake player/world/held state; no game or registry needed. */
public final class SteppeActionQueueOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    private static final class Held {
        boolean empty;
    }
    private static final class Player {
        boolean alive = true;
        Object world = new String("world");
        Held held = new Held();
        long now;
    }
    private static SteppeActionQueue<Player, Object, Held> queue() {
        return new SteppeActionQueue<>(new SteppeActionQueue.Access<Player, Object, Held>() {
            public boolean alive(Player p) { return p.alive; }
            public Object world(Player p) { return p.world; }
            public Held held(Player p) { return p.held; }
            public boolean empty(Held h) { return h.empty; }
            public long now(Player p) { return p.now; }
        });
    }
    public static void main(String[] args) {
        var q = queue();
        var p = new Player();
        var ran = new ArrayList<Integer>();
        q.tick(p);
        need(q.pendingCount(p) == 0, "idle");
        q.schedule(p, p.held, 5, x -> ran.add(1));
        q.schedule(p, p.held, 3, x -> ran.add(2));
        q.schedule(p, p.held, 5, x -> ran.add(3));
        p.now = 2;
        q.tick(p);
        need(ran.isEmpty() && q.pendingCount(p) == 3, "not yet due");
        p.now = 3;
        q.tick(p);
        need(ran.equals(List.of(2)) && q.pendingCount(p) == 2, "deadline inclusive");
        p.now = 5;
        q.tick(p);
        need(ran.equals(List.of(2, 1, 3)) && q.pendingCount(p) == 0, "due insertion order");

        ran.clear();
        q.schedule(p, p.held, 10, x -> ran.add(1));
        q.schedule(p, null, 10, x -> ran.add(2));
        p.held = new Held();
        q.tick(p);
        need(q.pendingCount(p) == 1, "held identity cancels before deadline");
        p.now = 15;
        q.tick(p);
        need(ran.equals(List.of(2)), "unbound delayed effect survives held change");
        ran.clear();
        q.schedule(p, p.held, 0, x -> ran.add(1));
        p.held.empty = true;
        q.tick(p);
        need(ran.isEmpty() && q.pendingCount(p) == 0, "empty stack cancels");
        p.held = new Held();

        q.schedule(p, null, 0, x -> ran.add(1));
        p.world = new String("world");
        q.tick(p);
        need(ran.isEmpty() && q.pendingCount(p) == 0, "world identity cancels even equals");
        q.schedule(p, null, 0, x -> ran.add(1));
        p.alive = false;
        q.tick(p);
        need(ran.isEmpty() && q.pendingCount(p) == 0, "death clears all");
        p.alive = true;

        var other = new Player();
        q.schedule(p, null, 0, x -> ran.add(1));
        q.schedule(other, null, 0, x -> ran.add(2));
        q.clear(p);
        q.tick(p);
        need(ran.isEmpty() && q.pendingCount(other) == 1, "logout clears only player");
        q.tick(other);
        need(ran.equals(List.of(2)), "independent players");
        ran.clear();

        for (int i = 0; i < 80; i++) {
            int n = i;
            q.schedule(p, null, 0, x -> ran.add(n));
        }
        need(q.pendingCount(p) == 64, "old queue cap");
        q.tick(p);
        need(ran.size() == 64 && ran.getFirst() == 0 && ran.getLast() == 63, "cap and order");

        ran.clear();
        q.schedule(p, null, 0, x -> {
            ran.add(1);
            q.schedule(x, null, 0, y -> ran.add(3));
        });
        q.schedule(p, null, 0, x -> ran.add(2));
        q.tick(p);
        need(ran.equals(List.of(1, 2)) && q.pendingCount(p) == 1, "callback-scheduled action deferred");
        q.tick(p);
        need(ran.equals(List.of(1, 2, 3)) && q.pendingCount(p) == 0, "next tick executes");

        ran.clear();
        q.schedule(p, p.held, 0, x -> { ran.add(1); x.held = new Held(); });
        q.schedule(p, p.held, 0, x -> ran.add(2));
        q.tick(p);
        need(ran.equals(List.of(1, 2)), "due batch eligibility fixed before callbacks as before");
        q.schedule(p, null, 0, x -> ran.add(4));
        q.clear(p);
        q.clear(p);
        need(q.pendingCount(p) == 0, "idempotent clear");
        System.out.println("Steppe action queue offline PASS: " + checks + " assertions");
    }
}
