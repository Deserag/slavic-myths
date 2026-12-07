package org.slavicmyths.dungeon;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Material selection only. Legacy palette flag and region remain independent in the builder. */
final class DungeonPalettes {
    record Palette(BlockState wall,BlockState floor,BlockState trim,BlockState column,BlockState stairs,BlockState cracked,BlockState accent,BlockState mosaic) {}
    private static final Palette DESERT=new Palette(Blocks.SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState(),Blocks.CHISELED_SANDSTONE.defaultBlockState(),Blocks.CUT_SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState(),Blocks.SANDSTONE.defaultBlockState(),Blocks.CHISELED_SANDSTONE.defaultBlockState(),Blocks.SMOOTH_SANDSTONE.defaultBlockState());
    private static BlockState regional(String id){return org.slavicmyths.badlands.BadlandsBlocks.get(id).defaultBlockState();}
    static Palette palette(boolean badlands){return badlands?new Palette(regional("terracotta_bricks"),regional("polished_terracotta"),regional("carved_terracotta"),regional("terracotta_pillar"),regional("polished_terracotta_stairs"),regional("cracked_terracotta_bricks"),regional("copper_inlaid_stone"),regional("terracotta_mosaic")):DESERT;}
    static Palette palette(String region){return switch(region){
        case "badlands"->palette(true);
        case "winter"->new Palette(Blocks.STONE_BRICKS.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),Blocks.BLUE_ICE.defaultBlockState(),Blocks.STONE_BRICK_STAIRS.defaultBlockState(),Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),Blocks.BLUE_ICE.defaultBlockState(),Blocks.POLISHED_DIORITE.defaultBlockState());
        case "savanna"->new Palette(Blocks.STONE_BRICKS.defaultBlockState(),Blocks.ACACIA_PLANKS.defaultBlockState(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),Blocks.STRIPPED_ACACIA_LOG.defaultBlockState(),Blocks.ACACIA_STAIRS.defaultBlockState(),Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),Blocks.ACACIA_WOOD.defaultBlockState(),Blocks.POLISHED_ANDESITE.defaultBlockState());
        default->DESERT;
    };}

    private DungeonPalettes() {}
}
