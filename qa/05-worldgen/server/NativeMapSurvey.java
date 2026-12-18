package org.slavicmyths.perfqa;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Stratified noise-biome/placement census plus a bounded sample of real FULL owner chunks.
 * Does not claim surveyed candidates are generated structures or that missing rare structures are bugs. */
@EventBusSubscriber(modid="slavicmyths")
public final class NativeMapSurvey {
    private static final int[] SIZES = {1000, 3000, 5000, 10000, 20000, 50000};
    private static final int GRID = 32;
    private static final int[] HEIGHTS = {8, 16, 24}; // quart Y: 32, 64, 96 blocks
    private static final TicketType<Long> TICKET = TicketType.create("qa_map_survey", Long::compare);
    private static Session active;
    private record Member(String id, Structure structure) {}
    private record Probe(String set, ChunkPos pos, List<Member> members) {}

    @SubscribeEvent public static void start(ServerStartedEvent event) throws Exception {
        if (!Boolean.getBoolean("slavicmyths.perfqa.mapSurvey")) return;
        var dimension = System.getProperty("slavicmyths.perfqa.dimension");
        var level = event.getServer().getLevel(switch (dimension) {
            case "minecraft:overworld" -> Level.OVERWORLD;
            case "minecraft:the_nether" -> Level.NETHER;
            case "minecraft:the_end" -> Level.END;
            default -> throw new IllegalArgumentException(dimension);
        });
        if (level == null) throw new IllegalStateException("Missing dimension " + dimension);
        active = new Session(level);
        active.write(false, null);
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        if (active == null || active.done) return;
        try { active.step(); }
        catch (Exception ex) {
            ex.printStackTrace();
            try { active.finish(ex.toString()); }
            catch (Exception io) { io.printStackTrace(); event.getServer().halt(false); }
        }
    }

    private static int sample(int index, int count, int from, int width) {
        return from + (int)((2L * index + 1) * width / (2L * count));
    }

    private static final class Session {
        final ServerLevel level;
        final Path output;
        final long started = System.nanoTime();
        final List<Map<String,Object>> windows = new ArrayList<>(), nativeRows = new ArrayList<>();
        final List<Probe> probes = new ArrayList<>();
        final Set<String> possibleBiomes = new TreeSet<>();
        int cursor, windowCursor;
        Probe pending;
        long requested;
        boolean done;

        Session(ServerLevel level) throws Exception {
            this.level = level;
            output = Path.of(System.getProperty("slavicmyths.perfqa.output"));
            Files.createDirectories(output);
            if (!level.getServer().getWorldData().worldGenOptions().generateStructures())
                throw new IllegalStateException("Structures disabled");
            var source = level.getChunkSource().getGenerator().getBiomeSource();
            for (var biome : source.possibleBiomes())
                possibleBiomes.add(biome.unwrapKey().orElseThrow().location().toString());
            if (possibleBiomes.isEmpty()) throw new IllegalStateException("Empty biome source");
        }

        void survey(int side) {
            var cache = level.getChunkSource();
            var source = cache.getGenerator().getBiomeSource();
            var climate = cache.randomState().sampler();
            var state = cache.getGeneratorState();
            int half = side / 2;
            var histograms = new TreeMap<String, Map<String,Integer>>();
            for (int height : HEIGHTS) {
                var counts = new TreeMap<String,Integer>();
                for (int x = 0; x < GRID; x++) for (int z = 0; z < GRID; z++) {
                    int qx = Math.floorDiv(sample(x, GRID, -half, side), 4);
                    int qz = Math.floorDiv(sample(z, GRID, -half, side), 4);
                    var biome = source.getNoiseBiome(qx, height, qz, climate);
                    String id = biome.unwrapKey().orElseThrow().location().toString();
                    if (!possibleBiomes.contains(id) || !biome.equals(source.getNoiseBiome(qx, height, qz, climate)))
                        throw new IllegalStateException("Unexpected or unstable biome " + id);
                    counts.merge(id, 1, Integer::sum);
                }
                histograms.put(Integer.toString(height * 4), counts);
            }
            var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
            var entries = new ArrayList<>(registry.entrySet());
            entries.sort(Comparator.comparing(e -> e.getKey().location().toString()));
            var summaries = new ArrayList<Map<String,Object>>();
            for (var entry : entries) {
                var key = entry.getKey().location();
                if (!key.getNamespace().equals("slavicmyths")) continue;
                var set = entry.getValue();
                var members = new ArrayList<Member>();
                for (var choice : set.structures()) {
                    var structure = choice.structure().value();
                    if (source.possibleBiomes().stream().anyMatch(structure.biomes()::contains))
                        members.add(new Member(Objects.requireNonNull(structures.getKey(structure)).toString(), structure));
                }
                if (members.isEmpty()) continue;
                if (!(set.placement() instanceof RandomSpreadStructurePlacement placement))
                    throw new IllegalStateException("Unsupported compatible placement " + key);
                int spacing = placement.spacing();
                int lo = Math.floorDiv(Math.floorDiv(-half, 16), spacing);
                int hi = Math.floorDiv(Math.floorDiv(half - 1, 16), spacing);
                int width = hi - lo + 1, steps = Math.min(width, GRID);
                int inside = 0, eligible = 0, matched = 0;
                var positions = new HashSet<ChunkPos>();
                Probe best = null;
                long bestDistance = Long.MAX_VALUE;
                for (int x = 0; x < steps; x++) for (int z = 0; z < steps; z++) {
                    int gx = sample(x, steps, lo, width), gz = sample(z, steps, lo, width);
                    var pos = placement.getPotentialStructureChunk(level.getSeed(), gx * spacing, gz * spacing);
                    if (!positions.add(pos)) throw new IllegalStateException("Duplicate placement " + key);
                    if (!pos.equals(placement.getPotentialStructureChunk(level.getSeed(), gx * spacing, gz * spacing)))
                        throw new IllegalStateException("Unstable same-seed placement " + key);
                    int bx = pos.x * 16 + 8, bz = pos.z * 16 + 8;
                    if (bx < -half || bx >= half || bz < -half || bz >= half) continue;
                    inside++;
                    if (!placement.isStructureChunk(state, pos.x, pos.z)) continue;
                    eligible++;
                    boolean biomeMatch = false;
                    for (int y : HEIGHTS) {
                        var biome = source.getNoiseBiome(pos.x * 4 + 2, y, pos.z * 4 + 2, climate);
                        if (members.stream().anyMatch(m -> m.structure().biomes().contains(biome))) {
                            biomeMatch = true; break;
                        }
                    }
                    if (!biomeMatch) continue;
                    matched++;
                    long distance = (long)pos.x * pos.x + (long)pos.z * pos.z;
                    if (distance < bestDistance) {
                        bestDistance = distance; best = new Probe(key.toString(), pos, List.copyOf(members));
                    }
                }
                // One distinct native witness per set, preferring the smallest window where a candidate is found.
                if (best != null && probes.stream().noneMatch(p -> p.set().equals(key.toString()))) probes.add(best);
                summaries.add(Map.of("id", key.toString(), "spacing_chunks", spacing,
                    "grid_cells", (long)width * width, "sampled_cells", steps * steps,
                    "inside", inside, "eligible", eligible, "center_biome_matches", matched,
                    "members", members.stream().map(Member::id).toList()));
            }
            windows.add(Map.of("side_blocks", side, "biomes_at_y", histograms, "structure_sets", summaries));
        }

        void step() throws Exception {
            if (System.nanoTime() - started > 3_000_000_000_000L)
                throw new IllegalStateException("50 minute survey budget");
            if (windowCursor < SIZES.length) {
                survey(SIZES[windowCursor++]); write(false, null); return;
            }
            if (pending != null) {
                var chunk = level.getChunkSource().getChunkNow(pending.pos().x, pending.pos().z);
                if (chunk == null) {
                    if (System.nanoTime() - requested > 180_000_000_000L)
                        throw new IllegalStateException("FULL owner timeout " + pending.pos());
                    return;
                }
                var starts = new ArrayList<Map<String,Object>>();
                for (var member : pending.members()) {
                    var start = chunk.getStartForStructure(member.structure());
                    if (start == null || !start.isValid()) continue;
                    var b = start.getBoundingBox();
                    starts.add(Map.of("id", member.id(), "bounds", List.of(b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ()),
                        "pieces", start.getPieces().size()));
                }
                nativeRows.add(Map.of("set", pending.set(), "owner", List.of(pending.pos().x,pending.pos().z),
                    "native_starts", starts, "wait_ms", (System.nanoTime()-requested)/1e6));
                release(); cursor++; write(false, null); return;
            }
            if (cursor == probes.size()) { finish(null); return; }
            if (Files.exists(output.resolve("pressure.flag")) ||
                java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() > Runtime.getRuntime().maxMemory() * .90) return;
            pending = probes.get(cursor); requested = System.nanoTime();
            level.getChunkSource().addRegionTicket(TICKET,pending.pos(),0,1L);
        }

        void release() {
            if (pending != null) {
                level.getChunkSource().removeRegionTicket(TICKET,pending.pos(),0,1L); pending = null;
            }
        }

        void write(boolean complete, String error) throws Exception {
            var receipt = new LinkedHashMap<String,Object>();
            receipt.put("schema",1); receipt.put("complete",complete); receipt.put("error",error);
            receipt.put("dimension",level.dimension().location().toString()); receipt.put("seed",level.getSeed());
            receipt.put("possible_biomes",possibleBiomes); receipt.put("windows",windows);
            receipt.put("native_probe_count",probes.size()); receipt.put("native_rows",nativeRows);
            receipt.put("elapsed_ms",(System.nanoTime()-started)/1e6);
            Path tmp = output.resolve("native-map-survey.json.tmp");
            Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(receipt));
            Files.move(tmp,output.resolve("native-map-survey.json"),StandardCopyOption.REPLACE_EXISTING);
        }
        void finish(String error) throws Exception {
            done = true; release(); write(error == null,error);
            System.out.println(error == null ? "QA_MAP_SURVEY_COMPLETE" : "QA_MAP_SURVEY_INCOMPLETE " + error);
            level.getServer().halt(false);
        }
    }
    private NativeMapSurvey() {}
}
