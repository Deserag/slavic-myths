package org.slavicmyths.entity.boss.serpent.poloz.encounter;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;

/** Transient region-ticket ownership for one persisted encounter. */
public final class PolozChunkTickets {
 private static final TicketType<Long> TICKET=TicketType.create("slavicmyths_poloz",Long::compare);
 private final Set<ChunkPos> tickets=new HashSet<>();
 public void hold(ServerLevel w,Set<ChunkPos> wanted){for(var p:new ArrayList<>(tickets))if(!wanted.contains(p)){w.getChunkSource().removeRegionTicket(TICKET,p,2,p.toLong());tickets.remove(p);}for(var p:wanted)if(tickets.size()<16&&tickets.add(p))w.getChunkSource().addRegionTicket(TICKET,p,2,p.toLong());}
 public void release(ServerLevel w){hold(w,Set.of());}
}
