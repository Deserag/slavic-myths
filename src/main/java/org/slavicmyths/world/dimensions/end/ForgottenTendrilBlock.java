package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Static hanging plant. A chain stays attached only to a ceiling or another segment. */
public final class ForgottenTendrilBlock extends Block {
    public ForgottenTendrilBlock(Properties properties) { super(properties); }

    @Override public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState support = world.getBlockState(above);
        return support.is(this) || support.isFaceSturdy(world, above, Direction.DOWN);
    }

    @Override protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                             LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.UP && !state.canSurvive(world, pos)
            ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbor, world, pos, neighborPos);
    }
}
