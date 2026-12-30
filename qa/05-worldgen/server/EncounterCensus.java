package org.slavicmyths.perfqa;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.core.registries.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Native structure starts only. A start is not proof of a walkable arena or a live mob. */
@EventBusSubscriber(modid="slavicmyths")
public final class EncounterCensus {
    private static final int LIMIT = 10000;
    private static final Queue<Probe> work = new ArrayDeque<>();
    private static final List<Row> rows = new ArrayList<>();
    private static boolean running;
    private static final TicketType<Long> TICKET=TicketType.create("qa_encounter_start", Long::compare);
    // Region distance zero means FULL. Retain just the structure-start level until inspected.
    private static final int RANGE=ChunkLevel.byStatus(ChunkStatus.FULL)-ChunkLevel.byStatus(ChunkStatus.STRUCTURE_STARTS);
    private static final Queue<CompletableFuture<ChunkAccess>> pending = new ArrayDeque<>();
    private static final Queue<Probe> requested = new ArrayDeque<>();
    private record Probe(ServerLevel level, ChunkPos pos, Row row) {}
    private record Site(int x, int z) {}
    private record Row(String dimension, String set, int spacing, boolean bounded,
                       Map<String,List<Site>> starts, List<Site> candidates) {}

    @SubscribeEvent public static void start(ServerStartedEvent event) {
        if (!Boolean.getBoolean("slavicmyths.perfqa.encounters")) return;
        if (!event.getServer().getWorldData().worldGenOptions().generateStructures())
            throw new IllegalStateException("Structures disabled");
        for (var level : event.getServer().getAllLevels()) {
            var biomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
            var sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
            var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            for (var entry : sets.entrySet()) {
                var key = entry.getKey().location();
                if (!key.getNamespace().equals("slavicmyths")) continue;
                // Chud uses a multi-anchor regional planner, not a single random-spread draw.
                if (key.getPath().equals("chud_city") || key.getPath().equals("chud_abandoned")) continue;
                var members = new TreeMap<String,List<Site>>();
                for (var choice : entry.getValue().structures()) {
                    Structure structure = choice.structure().value();
                    if (biomes.stream().anyMatch(structure.biomes()::contains))
                        members.put(Objects.requireNonNull(structures.getKey(structure)).toString(), new ArrayList<>());
                }
                if (members.isEmpty()) continue;
                var placement = (RandomSpreadStructurePlacement) entry.getValue().placement();
                int step = placement.spacing();
                boolean bounded = Set.of("serpent_hill","two_sanctuaries").contains(key.getPath());
                Row row = new Row(level.dimension().location().toString(), key.getPath(), step,
                                  bounded, members, new ArrayList<>());
                rows.add(row);
                int low = bounded ? Math.floorDiv(-LIMIT, step * 16) : -2;
                int high = bounded ? Math.floorDiv(LIMIT-1, step * 16) : 2;
                for (int i=low; i<=high; i++) for (int j=low; j<=high; j++) {
                    var pos = placement.getPotentialStructureChunk(level.getSeed(), i*step, j*step);
                    int x = pos.getMiddleBlockX(), z = pos.getMiddleBlockZ();
                    if (bounded && (x < -LIMIT || x >= LIMIT || z < -LIMIT || z >= LIMIT)) continue;
                    row.candidates.add(new Site(x,z));
                    work.add(new Probe(level,pos,row));
                }
            }
        }
        var sorted = new ArrayList<>(work);
        sorted.sort(Comparator.comparing(p -> !p.row.bounded));
        work.clear();
        work.addAll(sorted);
        running = true;
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) throws Exception {
        if (!running) return;
        while (requested.size() < 4 && !work.isEmpty()) {
            var next = work.remove();
            var pos = next.pos;
            var cache = next.level.getChunkSource();
            cache.addRegionTicket(TICKET,pos,RANGE,pos.toLong());
            requested.add(next);
            pending.add(CompletableFuture.supplyAsync(() ->
                    cache.getChunkFuture(pos.x,pos.z,ChunkStatus.STRUCTURE_STARTS,true))
                    .thenCompose(future -> future).thenApply(result -> result.orElse(null)));
        }
        while (!requested.isEmpty()) {
            if (!pending.element().isDone()) return;
            var probe = requested.remove();
            var pos = probe.pos;
            var registry = probe.level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var chunk = pending.remove().join();
            if (chunk == null)
                chunk = probe.level.getChunkSource().getChunk(pos.x,pos.z,ChunkStatus.STRUCTURE_STARTS,true);
            if (chunk == null) throw new IllegalStateException("Missing chunk "+pos);
            for (var entry : chunk.getAllStarts().entrySet()) {
                var id = Objects.requireNonNull(registry.getKey(entry.getKey())).toString();
                var sites = probe.row.starts.get(id);
                if (sites != null && entry.getValue().isValid())
                    sites.add(new Site(pos.getMiddleBlockX(),pos.getMiddleBlockZ()));
            }
            probe.level.getChunkSource().removeRegionTicket(TICKET,pos,RANGE,pos.toLong());
            int left = work.size() + requested.size();
            if (left % 50 == 0) System.out.println("CENSUS remaining " + left + " " + probe.row.set);
        }
        if (!work.isEmpty()) return;
        running = false;
        var entities = new TreeMap<String,String>();
        for (var id : BuiltInRegistries.ENTITY_TYPE.keySet())
            if (id.getNamespace().equals("slavicmyths"))
                entities.put(id.getPath(),BuiltInRegistries.ENTITY_TYPE.get(id).getCategory().getName());
        var output = Path.of(System.getProperty("slavicmyths.perfqa.output"), "encounters.json");
        var result = Map.of("seed",event.getServer().overworld().getSeed(),"limit",LIMIT,
                            "rows",rows,"entities",entities);
        Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(result));
        for (var row : rows) row.starts.forEach((id,sites) ->
            System.out.println("CENSUS "+row.dimension+" "+id+" "+sites.size()+"/"+row.candidates.size()));
        event.getServer().halt(false);
    }
}
