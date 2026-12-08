package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;

public final class DeadBogFloraBlock extends Block {
    public enum Kind { HANGING, GHOST, THORN, FLOWER, REED, MOSS;
        boolean hanging() { return this != FLOWER && this != REED; }
    }
    private static final int MAX_VINE_LENGTH = 8;
    private static final VoxelShape HANGING_SHAPE = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape PLANT_SHAPE = Block.box(2, 0, 2, 14, 14, 14);
    private final Kind kind;

    public DeadBogFloraBlock(Kind kind) {
        super(BlockBehaviour.Properties.of().noCollission().noOcclusion().instabreak()
            .sound(SoundType.VINE).lightLevel(s -> kind == Kind.GHOST ? 8 : kind == Kind.FLOWER ? 5 : 0)
            .randomTicks());
        this.kind = kind;
    }
    @Override public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        if (kind.hanging()) {
            var abovePos = pos.above();
            var above = world.getBlockState(abovePos);
            return above.is(this) || above.is(BlockTags.LOGS) || above.is(BlockTags.LEAVES)
                || above.isFaceSturdy(world, abovePos, Direction.DOWN);
        }
        var below = world.getBlockState(pos.below());
        return below.is(BlockTags.DIRT) || below.is(Blocks.MUD)
            || below.is(DeadBogContent.get("deadbog_moss"));
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState();
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }
    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
            LevelAccessor world, BlockPos pos, BlockPos other) {
        if (!canSurvive(state, world, pos)) world.scheduleTick(pos, this, 1);
        return super.updateShape(state, direction, neighbor, world, pos, other);
    }
    @Override public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, world, pos)) world.destroyBlock(pos, true);
    }
    @Override public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, world, pos)) { world.destroyBlock(pos, true); return; }
        if (!kind.hanging() || random.nextInt(8) != 0 || !world.isEmptyBlock(pos.below())
                || world.isOutsideBuildHeight(pos.below())) return;
        int length = 1;
        while (length < MAX_VINE_LENGTH && world.getBlockState(pos.above(length)).is(this)) length++;
        if (length < MAX_VINE_LENGTH) world.setBlockAndUpdate(pos.below(), state);
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        return kind.hanging() ? HANGING_SHAPE : PLANT_SHAPE;
    }
    @Override protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (kind == Kind.THORN && entity instanceof LivingEntity living) {
            living.makeStuckInBlock(state, new Vec3(.65, .9, .65));
            if (!world.isClientSide) living.hurt(world.damageSources().cactus(), 1);
        }
    }
}
