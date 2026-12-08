package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Static, harvestable cave decorations; no ticking or block entities. */
public final class DeadBogCaveDecorationBlock extends Block {
    public enum Kind { ROOTS, STALACTITE, MUSHROOM }
    private final Kind kind;
    private static final VoxelShape ROOTS = shape(box(2, 13, 2, 14, 16, 5),
        box(2, 13, 11, 14, 16, 14),
        box(2, 13, 5, 5, 16, 11),
        box(11, 13, 5, 14, 16, 11),
        box(2, 4, 2, 5, 13, 5),
        box(11, 2, 2, 14, 13, 5),
        box(2, 2, 11, 5, 13, 14),
        box(11, 5, 11, 14, 13, 14),
        box(2, 6, 5, 5, 9, 11),
        box(11, 8, 5, 14, 11, 11),
        box(5, 4, 2, 11, 7, 5),
        box(5, 5, 11, 11, 8, 14),
        box(5, 1, 6, 8, 7, 9),
        box(8, 7, 6, 11, 13, 9),
        box(4, 1, 11, 7, 4, 14),
        box(9, 1, 2, 12, 4, 5));
    private static final VoxelShape STALACTITE = shape(box(1, 13, 1, 15, 16, 15),
        box(3, 10, 3, 13, 13, 13),
        box(5, 6, 5, 11, 10, 11),
        box(6, 2, 6, 10, 6, 10),
        box(7, 0, 7, 9, 2, 9));
    private static final VoxelShape MUSHROOM = shape(box(6, 0, 6, 10, 7, 10),
        box(4, 6, 4, 12, 8, 12),
        box(2, 8, 2, 14, 10, 14),
        box(4, 10, 4, 12, 12, 12),
        box(6, 12, 6, 10, 13, 10));

    public DeadBogCaveDecorationBlock(Kind kind) {
        super(properties(kind));
        this.kind = kind;
    }

    private static BlockBehaviour.Properties properties(Kind kind) {
        return switch (kind) {
            case ROOTS -> BlockBehaviour.Properties.of().strength(0.7F).sound(SoundType.WOOD)
                .noCollission().noOcclusion();
            case STALACTITE -> BlockBehaviour.Properties.of().strength(1.5F, 4.0F).sound(SoundType.STONE)
                .requiresCorrectToolForDrops().noOcclusion();
            case MUSHROOM -> BlockBehaviour.Properties.of().instabreak().sound(SoundType.GRASS)
                .noCollission().noOcclusion().lightLevel(state -> 7);
        };
    }

    private static VoxelShape shape(VoxelShape... pieces) {
        VoxelShape result = Shapes.empty();
        for (VoxelShape piece : pieces) result = Shapes.or(result, piece);
        return result.optimize();
    }

    private static boolean support(LevelReader level, BlockPos pos, Direction direction) {
        BlockPos neighbor = pos.relative(direction);
        return level.getBlockState(neighbor).isFaceSturdy(level, neighbor, direction.getOpposite());
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (kind == Kind.MUSHROOM) return support(level, pos, Direction.DOWN);
        if (support(level, pos, Direction.UP)) return true;
        if (kind == Kind.ROOTS) {
            for (Direction side : Direction.Plane.HORIZONTAL) if (support(level, pos, side)) return true;
        }
        return false;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
            LevelAccessor level, BlockPos pos, BlockPos other) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (kind) {
            case ROOTS -> ROOTS;
            case STALACTITE -> STALACTITE;
            case MUSHROOM -> MUSHROOM;
        };
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return kind == Kind.STALACTITE ? STALACTITE : Shapes.empty();
    }
}
