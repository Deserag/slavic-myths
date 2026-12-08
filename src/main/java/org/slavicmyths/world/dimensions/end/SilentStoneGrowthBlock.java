package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SilentStoneGrowthBlock extends Block {
    public static final EnumProperty<Direction> TIP = EnumProperty.create("tip_direction", Direction.class, Direction.UP, Direction.DOWN);
    private static final VoxelShape UP = Shapes.or(box(5,0,5,11,6,11), box(6,6,6,10,11,10),
        box(7,11,7,9,15,9), box(1,0,3,5,5,7), box(11,0,10,15,7,14));
    private static final VoxelShape DOWN = Shapes.or(box(5,10,5,11,16,11), box(6,5,6,10,10,10),
        box(7,1,7,9,5,9), box(1,11,9,5,16,13), box(11,9,2,15,16,6));

    public SilentStoneGrowthBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TIP, Direction.UP));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(TIP); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState().setValue(TIP, context.getClickedFace() == Direction.DOWN ? Direction.DOWN : Direction.UP);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }
    @Override public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        Direction tip = state.getValue(TIP);
        BlockPos support = pos.relative(tip.getOpposite());
        return world.getBlockState(support).isFaceSturdy(world, support, tip);
    }
    @Override protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                             LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        return direction == state.getValue(TIP).getOpposite() && !state.canSurvive(world, pos)
            ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbor, world, pos, neighborPos);
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return state.getValue(TIP) == Direction.UP ? UP : DOWN;
    }
}
