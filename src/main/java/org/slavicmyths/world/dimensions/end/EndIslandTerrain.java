package org.slavicmyths.world.dimensions.end;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LiquidBlock;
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

    public static int baseHeight(EndTerrainProfile plan, int x, int z, LevelHeightAccessor height, Heightmap.Types type) {
        int bottom = Math.max(MIN_Y, height.getMinBuildHeight());
        int top = Math.min(MAX_Y_EXCLUSIVE, height.getMaxBuildHeight());
        var column = plan.columnAt(x, z).orElse(null);
        if (column == null || top <= bottom) {
            return height.getMinBuildHeight();
        }
        for (int y = Math.min(top - 1, highest(column)); y >= Math.max(bottom, column.bottomY()); y--) {
            if (type.isOpaque().test(stateAt(plan,column,x,y,z))) return y + 1;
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
            for (int y = Math.max(bottom, column.bottomY()); y < Math.min(top, highest(column) + 1); y++) {
                states[y - bottom] = stateAt(plan,column,x,y,z);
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
                for (int y = Math.max(bottom, column.bottomY()); y < Math.min(top, highest(column) + 1); y++) {
                    var state = stateAt(plan,column,startX+x,y,startZ+z);
                    if (state.isAir()) continue;
                    chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x, y & 15, z, state, false);
                    surface.update(x, y, z, state);
                    floor.update(x, y, z, state);
                    if (column instanceof CelestialLakesProfile.Column lake && y==lake.lakeLevel() && (lake.spillLip() || lake.cascade())) {
                        chunk.markPosForPostprocessing(new BlockPos(startX+x,y,startZ+z));
                    }
                }
            }
        }
    }

    private static int highest(EndTerrainProfile.Column column) {
        return column instanceof CelestialLakesProfile.Column lake ? Math.max(lake.topY(),lake.lakeLevel()) : column.topY();
    }

    private static BlockState stateAt(EndTerrainProfile plan, EndTerrainProfile.Column column,int x,int y,int z) {
        if(column.solid(y)) return material(plan,column,x,y,z);
        if(column instanceof CelestialLakesProfile.Column lake && lake.waterAt(y)) {
            if(!lake.cascade()) return Blocks.WATER.defaultBlockState();
            return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,y==lake.lakeLevel()?1:8);
        }
        return Blocks.AIR.defaultBlockState();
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
        if (plan.region().kind() == EndRegionLayout.Kind.CELESTIAL_LAKES) {
            var lake=(CelestialLakesProfile.Column)column;
            int depth=lake.topY()-y;
            if(lake.hasLake() && depth<=1) return CelestialLakeBlocks.SEDIMENT.get().defaultBlockState();
            if(depth==0 && !lake.hasLake() && org.slavicmyths.world.terrain.DeterministicNoise.sample(plan.region().seed()^0x1C89D7L,x,z,13)>0.04D) return CelestialLakeBlocks.MOSS.get().defaultBlockState();
            return CelestialLakeBlocks.STONE.get().defaultBlockState();
        }
        if (plan.region().kind() == EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO) {
            int depth=column.topY()-y;
            if(depth==0 && org.slavicmyths.world.terrain.DeterministicNoise.sample(plan.region().seed()^0x93BA4DL,x,z,17)>0.18D) return CrimsonIslandBlocks.MOSS.get().defaultBlockState();
            if(depth<=2) return CrimsonIslandBlocks.SOIL.get().defaultBlockState();
            return CrimsonIslandBlocks.STONE.get().defaultBlockState();
        }
        if (plan.region().kind() == EndRegionLayout.Kind.DEEP_ISLANDS) {
            return DeepIslandMaterials.state(plan.region().seed(),(DeepIslandProfile.Column)column,x,y,z);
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
