package org.slavicmyths.world.structures;

import java.util.List;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Ordered, inclusive chunk footprint and full-chunk vertical clips.
 * This only constructs coordinates; it never loads chunks or writes a world.
 */
public final class SiteFootprint {
    @FunctionalInterface
    public interface ChunkVisitor {
        void visit(int x, int z);
    }

    public static void forEachChunk(BoundingBox box, ChunkVisitor visitor) {
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                visitor.visit(x, z);
            }
        }
    }

    public static void appendChunks(BoundingBox box, List<ChunkPos> target) {
        forEachChunk(box, (x,z) -> target.add(new ChunkPos(x,z)));
    }

    public static void appendClips(BoundingBox box, int firstY, int sliceHeight, List<BoundingBox> target) {
        if (sliceHeight <= 0) throw new IllegalArgumentException("Nonpositive slice height");
        forEachChunk(box, (x,z) -> {
            for (int y = firstY; y <= box.maxY(); y += sliceHeight) {
                target.add(clip(x,z,y,Math.min(y+sliceHeight-1,box.maxY())));
            }
        });
    }

    public static BoundingBox clip(ChunkPos chunk, int minY, int maxY) {
        return clip(chunk.x,chunk.z,minY,maxY);
    }

    private static BoundingBox clip(int x, int z, int minY, int maxY) {
        return new BoundingBox(x*16,minY,z*16,x*16+15,maxY,z*16+15);
    }

    private SiteFootprint() {}
}
