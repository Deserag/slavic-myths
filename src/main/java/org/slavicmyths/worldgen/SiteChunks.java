package org.slavicmyths.worldgen;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/** Native ticket preparation. Only the server thread touches the world; no blocking futures. */
@EventBusSubscriber(modid = "slavicmyths")
public final class SiteChunks implements AutoCloseable {
    private static final TicketType<Long> TICKET = TicketType.create("slavicmyths_site_build", Long::compare);
    private static final Map<ServerLevel, SiteChunks> IN_FLIGHT = new HashMap<>();
    private static final Set<SiteChunks> ACTIVE = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final AtomicLong NEXT_TOKEN = new AtomicLong();

    private final long token = NEXT_TOKEN.incrementAndGet();
    private final ServerLevel world;
    private final Set<ChunkPos> held = new HashSet<>();
    private final SiteChunkRequests<ChunkPos> requests = new SiteChunkRequests<>();
    private boolean closed;

    public SiteChunks(ServerLevel world) {
        this.world = world;
    }

    public boolean ready(ChunkPos pos) {
        if (closed) {
            throw new IllegalStateException("Closed site preparation");
        }
        if (world.getChunkSource().getChunkNow(pos.x, pos.z) != null) {
            hold(pos);
            if (requests.ready(pos)) {
                IN_FLIGHT.remove(world, this);
            }
            return true;
        }

        Long since = requests.since(pos);
        if (since != null) {
            if (SiteChunkRequests.timedOut(since, System.nanoTime())) {
                throw new IllegalStateException("Chunk preparation timed out: " + pos);
            }
            return false;
        }
        SiteChunks other = IN_FLIGHT.get(world);
        if (other != null && other != this) {
            return false;
        }
        if (!requests.canRequest()) {
            return false;
        }

        IN_FLIGHT.put(world, this);
        requests.request(pos, System.nanoTime());
        // A region ticket schedules FULL conversion and keeps the chunk accessible.
        // The normal chunk-cache tick does the work; getChunkNow is the only readiness test.
        hold(pos);
        return false;
    }

    public long budgetNanos() {
        return SiteChunkRequests.budgetNanos(world.getServer().getAverageTickTimeNanos());
    }

    public void prefetch(List<ChunkPos> footprint, int from) {
        for (int i = from; i < SiteChunkRequests.prefetchEnd(from, footprint.size()); i++) {
            ready(footprint.get(i));
        }
    }

    private void hold(ChunkPos pos) {
        if (held.add(pos)) {
            ACTIVE.add(this);
            world.getChunkSource().addRegionTicket(TICKET, pos, 0, token);
        }
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        ACTIVE.remove(this);
        IN_FLIGHT.remove(world, this);
        requests.clear();
        for (ChunkPos pos : held) {
            world.getChunkSource().removeRegionTicket(TICKET, pos, 0, token);
        }
        held.clear();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void unload(LevelEvent.Unload event) {
        for (SiteChunks owner : List.copyOf(ACTIVE)) {
            if (owner.world == event.getLevel()) {
                owner.close();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void stop(ServerStoppingEvent event) {
        for (SiteChunks owner : List.copyOf(ACTIVE)) {
            if (owner.world.getServer() == event.getServer()) {
                owner.close();
            }
        }
    }
}
