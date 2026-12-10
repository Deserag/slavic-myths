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
    private static final VoxelShape SHAPE = Shapes.or(box(0,12,0,16,15,16), box(2,0,2,5,12,5),
            box(11,0,2,14,12,5), box(2,0,11,5,12,14), box(11,0,11,14,12,14), box(2,15,2,14,16,14));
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
