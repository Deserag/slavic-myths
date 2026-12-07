package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.structures.WorldgenStructureGuard;

/** Chunk-local decoration on new natural substrate only. */
public final class SilentIslandNatureFeature extends Feature<NoneFeatureConfiguration> {
    public SilentIslandNatureFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel world = context.level();
        var level = world.getLevel();
        if (!level.dimension().equals(Level.END)) return false;
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        if (!(source instanceof EndGenerationContext.Access access)) return false;
        var end = access.slavicmyths$endContext();
        if (end == null) return false;
        int bx = context.origin().getX() & ~15;
        int bz = context.origin().getZ() & ~15;
        var plan = end.planAt(bx, bz).orElse(null);
        if (!(plan instanceof SilentIslandProfile.Plan) || WorldgenStructureGuard.hasReferences(world.getChunk(new BlockPos(bx,64,bz)))) return false;
        boolean placed = false;
        long seed = plan.region().seed();
        for (int x = bx; x < bx + 16; x++) {
            for (int z = bz; z < bz + 16; z++) {
                var column = plan.columnAt(x, z).orElse(null);
                if (column == null) continue;
                BlockPos top = new BlockPos(x, column.topY(), z);
                if (SilentIslandBlocks.substrate(world.getBlockState(top))) {
                    var decoration = SilentIslandMaterials.decoration(seed, x, z, SilentIslandMaterials.surface(seed, x, z));
                    BlockState state = switch (decoration) {
                        case GRASS -> SilentIslandBlocks.GRASS.get().defaultBlockState();
                        case FLOWER -> SilentIslandBlocks.FLOWER.get().defaultBlockState();
                        case RUBBLE -> SilentIslandBlocks.RUBBLE.get().defaultBlockState();
                        case GROWTH -> SilentIslandBlocks.GROWTH.get().defaultBlockState();
                        case NONE -> null;
                    };
                    if (state != null) placed |= placeIfAir(world, top.above(), state);
                }
                BlockPos bottom = new BlockPos(x, column.bottomY(), z);
                if (SilentIslandMaterials.hangingGrowth(seed, x, z)
                    && world.getBlockState(bottom).is(SilentIslandBlocks.STONE.get())) {
                    placed |= placeIfAir(world, bottom.below(), SilentIslandBlocks.GROWTH.get()
                        .defaultBlockState().setValue(SilentStoneGrowthBlock.TIP, Direction.DOWN));
                }
            }
        }
        return placed;
    }

    private static boolean placeIfAir(WorldGenLevel world, BlockPos pos, BlockState state) {
        return !world.isOutsideBuildHeight(pos) && world.ensureCanWrite(pos)
            && world.getBlockState(pos).isAir() && state.canSurvive(world, pos) && world.setBlock(pos,state,2);
    }
}
