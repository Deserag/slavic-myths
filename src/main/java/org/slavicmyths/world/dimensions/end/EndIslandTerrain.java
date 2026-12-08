package org.slavicmyths.world.dimensions.end;

import java.util.Arrays;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Shared column material and height semantics for noise fill and structure queries. */
public final class EndIslandTerrain {
    public static final int MIN_Y = 0;
    public static final int MAX_Y_EXCLUSIVE = 128;

    public static int baseHeight(EndTerrainProfile plan, int x, int z, LevelHeightAccessor height) {
        int bottom = Math.max(MIN_Y, height.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, height.getMaxBuildHeight());
        var column = plan.columnAt(x, z).orElse(null);
        if (column == null || column.topY() < bottom || column.bottomY() >= top || top <= bottom) {
            return height.getMinBuildHeight();
        }
        for (int y = Math.min(top - 1, column.topY()); y >= Math.max(bottom, column.bottomY()); y--) {
            if (column.solid(y)) return y + 1;
        }
        return height.getMinBuildHeight();
    }

    public static NoiseColumn baseColumn(EndTerrainProfile plan, int x, int z, LevelHeightAccessor height) {
        int bottom = Math.max(MIN_Y, height.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, height.getMaxBuildHeight());
        var states = new BlockState[Math.max(0, top - bottom)];
        Arrays.fill(states, Blocks.AIR.defaultBlockState());
        var column = plan.columnAt(x, z).orElse(null);
        if (column != null) {
            for (int y = Math.max(bottom, column.bottomY()); y < Math.min(top, column.topY() + 1); y++) {
                if (column.solid(y)) states[y - bottom] = material(plan, column, x, y, z);
            }
        }
        return new NoiseColumn(bottom, states);
    }

    /** Called inside vanilla doFill, with its section locks already acquired. */
    public static void fill(EndTerrainProfile plan, ChunkAccess chunk) {
        var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        int startX = chunk.getPos().getMinBlockX();
        int startZ = chunk.getPos().getMinBlockZ();
        int bottom = Math.max(MIN_Y, chunk.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, chunk.getMaxBuildHeight());
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                var column = plan.columnAt(startX + x, startZ + z).orElse(null);
                if (column == null) {
                    continue;
                }
                for (int y = Math.max(bottom, column.bottomY()); y < Math.min(top, column.topY() + 1); y++) {
                    if (!column.solid(y)) continue;
                    var state = material(plan, column, startX + x, y, startZ + z);
                    chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x, y & 15, z, state, false);
                    surface.update(x, y, z, state);
                    floor.update(x, y, z, state);
                }
            }
        }
    }

    private static BlockState material(EndTerrainProfile plan, EndTerrainProfile.Column column, int x, int y, int z) {
        if (plan.region().kind() == EndRegionLayout.Kind.OBSIDIAN_RIDGES) {
            return ObsidianRidgeMaterials.state(plan.region().seed(), column, x, y, z);
        }
        if (plan.region().kind() == EndRegionLayout.Kind.FORGOTTEN_LANDS) {
            return ForgottenLandBlocks.material(ForgottenLandRules.material(plan.region().seed(), y == column.topY(), x, y, z));
        }
        if (plan.region().kind() == EndRegionLayout.Kind.STAR_WASTELAND) {
            return StarWastelandBlocks.material(StarWastelandRules.material(plan.region().seed(), column.topY()-y, x,y,z));
        }
        if (plan.region().kind() == EndRegionLayout.Kind.CELESTIAL_GROVE) {
            return CelestialGroveMaterials.state(plan.region().seed(), column.topY()-y, x,y,z);
        }
        if (y != column.topY()) return SilentIslandBlocks.STONE.get().defaultBlockState();
        return switch (SilentIslandMaterials.surface(plan.region().seed(), x, z)) {
            case STONE -> SilentIslandBlocks.STONE.get().defaultBlockState();
            case SCREE -> SilentIslandBlocks.SCREE.get().defaultBlockState();
            case MOSS -> SilentIslandBlocks.MOSS.get().defaultBlockState();
        };
    }

    private EndIslandTerrain() {}
}
