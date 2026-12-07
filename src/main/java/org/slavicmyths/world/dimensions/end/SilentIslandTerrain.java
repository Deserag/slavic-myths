package org.slavicmyths.world.dimensions.end;

import java.util.Arrays;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Shared column material and height semantics for noise fill and structure queries. */
public final class SilentIslandTerrain {
    public static final int MIN_Y = 0;
    public static final int MAX_Y_EXCLUSIVE = 128;

    public static int baseHeight(SilentIslandProfile.Plan plan, int x, int z, LevelHeightAccessor height) {
        int bottom = Math.max(MIN_Y, height.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, height.getMaxBuildHeight());
        var column = plan.columnAt(x, z).orElse(null);
        if (column == null || column.topY() < bottom || column.bottomY() >= top || top <= bottom) {
            return height.getMinBuildHeight();
        }
        return Math.min(top, column.topY() + 1);
    }

    public static NoiseColumn baseColumn(SilentIslandProfile.Plan plan, int x, int z, LevelHeightAccessor height) {
        int bottom = Math.max(MIN_Y, height.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, height.getMaxBuildHeight());
        var states = new BlockState[Math.max(0, top - bottom)];
        Arrays.fill(states, Blocks.AIR.defaultBlockState());
        var column = plan.columnAt(x, z).orElse(null);
        if (column != null) {
            for (int y = Math.max(bottom, column.bottomY()); y < Math.min(top, column.topY() + 1); y++) {
                states[y - bottom] = Blocks.END_STONE.defaultBlockState();
            }
        }
        return new NoiseColumn(bottom, states);
    }

    /** Called inside vanilla doFill, with its section locks already acquired. */
    public static void fill(SilentIslandProfile.Plan plan, ChunkAccess chunk) {
        var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        var stone = Blocks.END_STONE.defaultBlockState(); // pilot placeholder, not final block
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
                    chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x, y & 15, z, stone, false);
                    surface.update(x, y, z, stone);
                    floor.update(x, y, z, stone);
                }
            }
        }
    }

    private SilentIslandTerrain() {}
}
