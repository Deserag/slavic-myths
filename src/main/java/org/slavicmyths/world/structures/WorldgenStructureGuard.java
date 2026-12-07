package org.slavicmyths.world.structures;

import net.minecraft.world.level.chunk.ChunkAccess;

/** Shared strict policy: any nonempty native structure reference protects this chunk.
 * Region-specific exceptions (Navya heart, Cinder arena) deliberately stay separate.
 */
public final class WorldgenStructureGuard {
    public static boolean hasReferences(ChunkAccess chunk) {
        return chunk.getAllReferences().values().stream().anyMatch(ref -> !ref.isEmpty());
    }

    private WorldgenStructureGuard() {}
}
