package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

public final class SilentIslandBlocks {
    public static final DeferredHolder<Block, Block> STONE = add("silent_stone", () -> new Block(stone()));
    public static final DeferredHolder<Block, Block> SCREE = add("silver_scree", () -> new Block(
        BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredHolder<Block, Block> MOSS = add("silent_moss", () -> new Block(
        BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredHolder<Block, Block> GRASS = add("silvergrass", () -> new SilentFloraBlock(plant()));
    public static final DeferredHolder<Block, Block> FLOWER = add("moon_flower", () -> new SilentFloraBlock(plant().lightLevel(s -> 4)));
    public static final DeferredHolder<Block, Block> RUBBLE = add("silent_stone_rubble",
        () -> new SilentRubbleBlock(stone().noOcclusion().strength(0.7F)));
    public static final DeferredHolder<Block, Block> GROWTH = add("silent_stone_growth",
        () -> new SilentStoneGrowthBlock(stone().noOcclusion().strength(1F)));
    public static final DeferredHolder<Block, Block> SLAB = add("silent_stone_slab", () -> new SlabBlock(stone()));
    public static final DeferredHolder<Block, Block> STAIRS = add("silent_stone_stairs",
        () -> new StairBlock(STONE.get().defaultBlockState(), stone()));
    public static final DeferredHolder<Block, Block> WALL = add("silent_stone_wall", () -> new WallBlock(stone()));

    public static boolean substrate(BlockState state) {
        return state.is(STONE.get()) || state.is(SCREE.get()) || state.is(MOSS.get());
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.COLOR_LIGHT_GRAY);
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS)
            .noCollission().noOcclusion().instabreak().lightLevel(state -> 0);
    }

    private static DeferredHolder<Block, Block> add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static void init() {}
    private SilentIslandBlocks() {}
}
