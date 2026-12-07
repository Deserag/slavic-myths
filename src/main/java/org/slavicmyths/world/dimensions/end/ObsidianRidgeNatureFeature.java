package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Chunk-local crystals on real generated rock and vegetation on ridge moss. */
public final class ObsidianRidgeNatureFeature extends Feature<NoneFeatureConfiguration> {
    public ObsidianRidgeNatureFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area = EndNaturePlacement.area(context, EndRegionLayout.Kind.OBSIDIAN_RIDGES);
        if (area == null || !(area.plan() instanceof ObsidianRidgeProfile.Plan plan)) return false;
        var world = area.world();
        long seed = plan.region().seed();
        boolean placed = false;
        for (int x = area.x(); x < area.x() + 16; x++) {
            for (int z = area.z(); z < area.z() + 16; z++) {
                var column = plan.columnAt(x, z).orElse(null);
                if (column == null) continue;
                int top = column.topY();
                var ground = ObsidianRidgeRules.material(seed, true, x, top, z);
                BlockPos surface = new BlockPos(x, top, z);
                if (world.getBlockState(surface).is(ObsidianRidgeMaterials.state(ground).getBlock())) {
                    BlockState state = switch (ObsidianRidgeRules.surfaceDecoration(seed, x, z, ground)) {
                        case GRASS -> ObsidianRidgeBlocks.GRASS.get().defaultBlockState();
                        case FLOWER -> ObsidianRidgeBlocks.FLOWER.get().defaultBlockState();
                        case CRYSTAL -> ObsidianRidgeBlocks.GROWTH.get().defaultBlockState();
                        case NONE -> null;
                    };
                    if (state != null) placed |= EndNaturePlacement.placeIfAir(world, surface.above(), state);
                }

                // Check only actual solid/air boundaries. Includes ceilings of arches and caves.
                for (int y = column.bottomY(); y < top; y++) {
                    if (!column.solid(y)) continue;
                    boolean floor = !column.solid(y + 1);
                    boolean ceiling = !column.solid(y - 1);
                    if (!floor && !ceiling) continue;
                    var material = ObsidianRidgeRules.material(seed, false, x, y, z);
                    BlockPos support = new BlockPos(x, y, z);
                    if (!world.getBlockState(support).is(ObsidianRidgeMaterials.state(material).getBlock())) continue;
                    if (floor && ObsidianRidgeRules.caveCrystal(seed, x, y, z, false, material)) {
                        placed |= crystal(world, support.above(), Direction.UP);
                    }
                    if (ceiling && ObsidianRidgeRules.caveCrystal(seed, x, y, z, true, material)) {
                        placed |= crystal(world, support.below(), Direction.DOWN);
                    }
                }
            }
        }
        return placed;
    }

    private static boolean crystal(WorldGenLevel world, BlockPos pos, Direction tip) {
        return EndNaturePlacement.placeIfAir(world, pos, ObsidianRidgeBlocks.GROWTH.get()
            .defaultBlockState().setValue(SilentStoneGrowthBlock.TIP, tip));
    }
}
