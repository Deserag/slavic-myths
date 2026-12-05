package org.slavicmyths.worldgen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Legacy loaded-only search plan: no ticket acquisition, generation or biome fallback. */
final class LoadedSiteSearchPlan {
    private static final int PLACEMENT_CELL_RADIUS = 4;
    private static final int MAX_CANDIDATES = 32;
    static final long TIMEOUT_NANOS = 30_000_000_000L;

    record Candidate(Structure type, ChunkPos chunk) {}

    private LoadedSiteSearchPlan() {}

    static List<Candidate> collect(ServerLevel world, List<Structure> types, BlockPos origin) {
        var candidates = new ArrayList<Candidate>();
        var seen = new HashSet<String>();
        for (Structure type : types) {
            if (type == null) {
                continue;
            }
            var placement = StructureCandidates.placement(world, type);
            if (placement == null) {
                continue;
            }
            for (int dx = -PLACEMENT_CELL_RADIUS; dx <= PLACEMENT_CELL_RADIUS; dx++) {
                for (int dz = -PLACEMENT_CELL_RADIUS; dz <= PLACEMENT_CELL_RADIUS; dz++) {
                    var chunk = placement.getPotentialStructureChunk(world.getSeed(),
                            (origin.getX() >> 4) + dx * placement.spacing(),
                            (origin.getZ() >> 4) + dz * placement.spacing());
                    // Preserve the legacy dedup key and evaluate loaded state before adding it.
                    String key = System.identityHashCode(type) + ":" + chunk.toLong();
                    if (world.getChunkSource().getChunkNow(chunk.x, chunk.z) != null && seen.add(key)) {
                        candidates.add(new Candidate(type, chunk));
                    }
                }
            }
        }
        return ordered(candidates, origin);
    }

    static List<Candidate> ordered(List<Candidate> candidates, BlockPos origin) {
        var sorted = new ArrayList<>(candidates);
        sorted.sort(Comparator.comparingDouble(candidate ->
                distance(origin, candidate.chunk().getMiddleBlockPosition(origin.getY()))));
        return List.copyOf(sorted.subList(0, Math.min(MAX_CANDIDATES, sorted.size())));
    }

    private static double distance(BlockPos a, BlockPos b) {
        double x = (double) a.getX() - b.getX();
        double z = (double) a.getZ() - b.getZ();
        return x * x + z * z;
    }
}
