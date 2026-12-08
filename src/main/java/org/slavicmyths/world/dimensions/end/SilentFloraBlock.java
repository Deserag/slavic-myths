package org.slavicmyths.world.dimensions.end;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SilentFloraBlock extends BushBlock {
    public static final MapCodec<SilentFloraBlock> CODEC = simpleCodec(SilentFloraBlock::new);
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 10, 13);

    public SilentFloraBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<? extends BushBlock> codec() { return CODEC; }
    @Override protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
        return SilentIslandBlocks.substrate(state) || state.is(ObsidianRidgeBlocks.MOSS.get())
            || state.is(ForgottenLandBlocks.MOSS.get()) || state.is(ForgottenLandBlocks.OVERGROWN.get())
            || StarWastelandBlocks.substrate(state) || CelestialGroveBlocks.substrate(state) || CelestialLakeBlocks.substrate(state) || CrimsonIslandBlocks.substrate(state) || DeepIslandBlocks.substrate(state) || super.mayPlaceOn(state, world, pos);
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
