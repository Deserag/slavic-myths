package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class GroveTreeStates {
    public static BlockState state(CelestialTreeLayout.Tree tree,CelestialTreeLayout.Part part) {
        return switch(part) {
            case NONE -> null;
            case LOG -> CelestialGroveBlocks.LOG.get().defaultBlockState();
            case BRANCH_X -> CelestialGroveBlocks.LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X);
            case BRANCH_Z -> CelestialGroveBlocks.LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);
            case ROOT -> CelestialGroveBlocks.ROOT.get().defaultBlockState();
            case TENDRIL -> CelestialGroveBlocks.WILLOW_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
            case LEAF -> (switch(tree.species()) {
                case GIANT -> CelestialGroveBlocks.GIANT_LEAVES;
                case WILLOW -> CelestialGroveBlocks.WILLOW_LEAVES;
                case SPIRE -> CelestialGroveBlocks.SPIRE_LEAVES;
            }).get().defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
        };
    }
    private GroveTreeStates() {}
}
