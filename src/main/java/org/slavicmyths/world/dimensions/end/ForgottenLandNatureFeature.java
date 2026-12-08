package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ForgottenLandNatureFeature extends Feature<NoneFeatureConfiguration> {
    public ForgottenLandNatureFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area = EndNaturePlacement.area(context, EndRegionLayout.Kind.FORGOTTEN_LANDS);
        if (area == null || !(area.plan() instanceof ForgottenLandProfile.Plan plan)) return false;
        WorldGenLevel world = area.world();
        long seed = plan.region().seed();
        boolean placed = false;
        for (int x = area.x(); x < area.x() + 16; x++) {
            for (int z = area.z(); z < area.z() + 16; z++) {
                var column = plan.columnAt(x, z).orElse(null);
                if (column == null) continue;
                int top = column.topY();
                var ground = ForgottenLandRules.material(seed, true, x, top, z);
                BlockPos surface = new BlockPos(x, top, z);
                if (world.getBlockState(surface).is(ForgottenLandBlocks.material(ground).getBlock())) {
                    BlockState state = switch (ForgottenLandRules.decoration(seed, x, z, ground)) {
                        case GRASS -> ForgottenLandBlocks.GRASS.get().defaultBlockState();
                        case FLOWER -> ForgottenLandBlocks.FLOWER.get().defaultBlockState();
                        case MUSHROOM -> ForgottenLandBlocks.MUSHROOM.get().defaultBlockState();
                        case GROWTH -> ForgottenLandBlocks.GROWTH.get().defaultBlockState();
                        case NONE -> null;
                    };
                    if (state != null) placed |= EndNaturePlacement.placeIfAir(world, surface.above(), state);
                }
                for (int y = column.bottomY(); y < top; y++) {
                    if (!column.solid(y)) continue;
                    boolean floor = !column.solid(y + 1);
                    boolean ceiling = !column.solid(y - 1);
                    if (!floor && !ceiling) continue;
                    BlockPos support = new BlockPos(x, y, z);
                    var material = ForgottenLandRules.material(seed, false, x, y, z);
                    if (!world.getBlockState(support).is(ForgottenLandBlocks.material(material).getBlock())) continue;
                    if (floor && ForgottenLandRules.caveGrowth(seed, x, y, z)) {
                        placed |= EndNaturePlacement.placeIfAir(world, support.above(),
                            ForgottenLandBlocks.GROWTH.get().defaultBlockState());
                    }
                    if (ceiling) {
                        int length = ForgottenLandRules.vineLength(seed, x, y, z);
                        for (int i = 1; i <= length; i++) {
                            if (column.solid(y - i) || !EndNaturePlacement.placeIfAir(world, support.below(i),
                                ForgottenLandBlocks.VINE.get().defaultBlockState())) break;
                            placed = true;
                        }
                        if (length == 0 && ForgottenLandRules.caveGrowth(seed, x, y, z)) {
                            placed |= EndNaturePlacement.placeIfAir(world, support.below(),
                                ForgottenLandBlocks.GROWTH.get().defaultBlockState()
                                    .setValue(SilentStoneGrowthBlock.TIP, Direction.DOWN));
                        }
                    }
                }
            }
        }
        return placed;
    }
}
