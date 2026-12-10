package org.slavicmyths.woodcarving;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class WoodcarvingBenchBlock extends HorizontalDirectionalBlock {
    private static final MapCodec<WoodcarvingBenchBlock> CODEC = simpleCodec(WoodcarvingBenchBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(box(0,9,0,16,12,16), box(1,0,1,4,9,4),
            box(12,0,1,15,9,4), box(1,0,12,4,9,15), box(12,0,12,15,9,15),
            box(2,4,2,14,5,14), box(1,12,1,15,16,15));
    public WoodcarvingBenchBlock() { this(Properties.ofFullCopy(Blocks.CRAFTING_TABLE).noOcclusion()); }
    private WoodcarvingBenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }
    @Override protected MapCodec<WoodcarvingBenchBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING,rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return rotate(state,mirror.getRotation(state.getValue(FACING))); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    private InteractionResult open(Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server)
            server.openMenu(new SimpleMenuProvider((id, inventory, p) -> new WoodcarvingMenu(id, inventory, pos),
                    Component.translatable("block.slavicmyths.woodcarving_bench")), buffer -> buffer.writeBlockPos(pos));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return open(level,pos,player);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        open(level,pos,player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
