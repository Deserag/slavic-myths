package org.slavicmyths.world.structures.koschei;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Vanilla architecture plus two dedicated red emissive construction materials. */
public final class KoscheiCastlePalette {
    public static BlockState state(KoscheiCastlePlan.Material m){
        return switch(m){
            case AIR -> Blocks.AIR.defaultBlockState();
            case DARK -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case TILE -> Blocks.DEEPSLATE_TILES.defaultBlockState();
            case BLACK -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case BONE -> Blocks.BONE_BLOCK.defaultBlockState();
            case IVORY -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
            case RED -> Blocks.RED_NETHER_BRICKS.defaultBlockState();
            case RED_GLASS -> Blocks.RED_STAINED_GLASS.defaultBlockState();
            case LIGHT -> Blocks.SHROOMLIGHT.defaultBlockState();
            case REDSTONE -> Blocks.REDSTONE_BLOCK.defaultBlockState();
            case CRIMSON -> KoscheiCastleBlocks.CRIMSON.get().defaultBlockState();
            case GLOW_GLASS -> KoscheiCastleBlocks.GLASS.get().defaultBlockState();
            case GOLD -> Blocks.CUT_SANDSTONE.defaultBlockState();
            case TABLE -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case TABLE_LEG -> Blocks.DARK_OAK_FENCE.defaultBlockState();
            case TABLE_TOP -> Blocks.DARK_OAK_SLAB.defaultBlockState();
            case CHAIR_EAST -> Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
            case CHAIR_WEST -> Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST);
            case CHAIN -> Blocks.CHAIN.defaultBlockState();
            case WORKBENCH -> Blocks.CRAFTING_TABLE.defaultBlockState();
            case CHEST_SUPPLY, CHEST_ARCHIVE, CHEST_ARMORY, CHEST_TREASURE -> Blocks.CHEST.defaultBlockState();
            case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
            case WOOD -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case CARPET -> Blocks.RED_CARPET.defaultBlockState();
            case RAIL -> Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();
            case LANTERN -> Blocks.LANTERN.defaultBlockState();
            case STEP_NORTH -> step(Direction.NORTH);
            case STEP_SOUTH -> step(Direction.SOUTH);
            case STEP_WEST -> step(Direction.WEST);
            case STEP_EAST -> step(Direction.EAST);
        };
    }
    private static BlockState step(Direction d){
        return Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,d);
    }
    private KoscheiCastlePalette(){}
}
