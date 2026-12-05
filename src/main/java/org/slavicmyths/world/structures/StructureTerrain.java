package org.slavicmyths.world.structures;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import org.slavicmyths.worldgen.StructureCoverageService;

/** Shared terrain access without silently changing a planner's cache or budget contract. */
public final class StructureTerrain {
    public static int rawHeight(GenerationContext context, int x, int z, Heightmap.Types type) {
        return context.chunkGenerator().getBaseHeight(x, z, type, context.heightAccessor(), context.randomState());
    }

    public static int cachedHeight(GenerationContext context, int x, int z, Heightmap.Types type) {
        return StructureCoverageService.baseHeight(
            context.chunkGenerator(), x, z, type, context.heightAccessor(), context.randomState());
    }

    public static int rawFloorMedian5x5(GenerationContext context, int x, int z, int stepX, int stepZ) {
        return TerrainGrid.median5x5(x, z, stepX, stepZ,
            (px, pz) -> rawHeight(context, px, pz, Heightmap.Types.OCEAN_FLOOR_WG));
    }

    private StructureTerrain() {}
}
