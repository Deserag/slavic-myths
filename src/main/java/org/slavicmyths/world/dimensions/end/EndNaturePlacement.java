package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.structures.WorldgenStructureGuard;

/** Shared dimension, ownership and structure guards for native chunk-local decorations. */
public final class EndNaturePlacement {
    public record Area(WorldGenLevel world, EndTerrainProfile plan, int x, int z) {}

    public static Area area(FeaturePlaceContext<NoneFeatureConfiguration> context, EndRegionLayout.Kind kind) {
        WorldGenLevel world = context.level();
        var level = world.getLevel();
        if (!level.dimension().equals(Level.END)) return null;
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        if (!(source instanceof EndGenerationContext.Access access)) return null;
        var end = access.slavicmyths$endContext();
        if (end == null) return null;
        int x = context.origin().getX() & ~15;
        int z = context.origin().getZ() & ~15;
        var plan = end.planForChunk(x, z).orElse(null);
        if (plan == null || plan.region().kind() != kind
            || WorldgenStructureGuard.hasReferences(world.getChunk(new BlockPos(x, 64, z)))) return null;
        return new Area(world, plan, x, z);
    }

    public static boolean placeIfAir(WorldGenLevel world, BlockPos pos, BlockState state) {
        return !world.isOutsideBuildHeight(pos) && world.ensureCanWrite(pos)
            && world.getBlockState(pos).isAir() && state.canSurvive(world, pos)
            && world.setBlock(pos, state, 2);
    }

    private EndNaturePlacement() {}
}
