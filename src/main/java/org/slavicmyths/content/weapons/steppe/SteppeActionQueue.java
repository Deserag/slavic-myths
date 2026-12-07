package org.slavicmyths.content.weapons.steppe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Delayed steppe actions. Server tick owns access; callbacks run only after the due
 * batch has been removed. Identity checks intentionally bind a task to its original
 * world and (when non-null) original held stack, not an equivalent replacement.
 */
public final class SteppeActionQueue<P, W, H> {
    public static final int MAX_PENDING = 64;

    public interface Access<P, W, H> {
        boolean alive(P player);
        W world(P player);
        H held(P player);
        boolean empty(H held);
        long now(P player);
    }

    private record Task<P, W, H>(long due, W world, H held, Consumer<P> run) {}

    private final Map<P, List<Task<P, W, H>>> tasks = new WeakHashMap<>();
    private final Access<P, W, H> access;

    public SteppeActionQueue(Access<P, W, H> access) {
        this.access = access;
    }

    public void schedule(P player, H held, int delay, Consumer<P> action) {
        var queue = tasks.computeIfAbsent(player, ignored -> new ArrayList<>());
        if (queue.size() < MAX_PENDING) {
            queue.add(new Task<>(access.now(player) + delay, access.world(player), held, action));
        }
    }

    public void tick(P player) {
        var queue = tasks.get(player);
        if (queue == null) {
            return;
        }
        if (!access.alive(player)) {
            tasks.remove(player);
            return;
        }
        var due = new ArrayList<Task<P, W, H>>();
        queue.removeIf(task -> {
            if (task.world() != access.world(player)
                    || task.held() != null && (access.empty(task.held()) || access.held(player) != task.held())) {
                return true;
            }
            if (task.due() <= access.now(player)) {
                due.add(task);
                return true;
            }
            return false;
        });
        for (var task : due) {
            task.run().accept(player);
        }
        if (queue.isEmpty()) {
            tasks.remove(player);
        }
    }

    public void clear(P player) {
        tasks.remove(player);
    }

    public int pendingCount(P player) {
        var queue = tasks.get(player);
        return queue == null ? 0 : queue.size();
    }
}
