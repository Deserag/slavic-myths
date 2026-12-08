package org.slavicmyths.world.dimensions.end;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SilentRubbleBlock extends BushBlock {
    public static final MapCodec<SilentRubbleBlock> CODEC = simpleCodec(SilentRubbleBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(box(4, 0, 4, 11, 4, 10),
        box(1, 0, 11, 5, 2, 15), box(11, 0, 2, 15, 3, 6), box(10, 0, 12, 14, 2, 15));

    public SilentRubbleBlock(Properties properties) { super(properties); }
    @Override protected MapCodec<? extends BushBlock> codec() { return CODEC; }
    @Override protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
        return state.isFaceSturdy(world, pos, Direction.UP);
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
