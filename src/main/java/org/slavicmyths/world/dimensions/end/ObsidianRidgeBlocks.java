package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

/** Natural ridge materials and the four approved construction forms. */
public final class ObsidianRidgeBlocks {
    public static final DeferredHolder<Block, Block> CRYSTAL_STONE = add("ridge_crystal_stone",
        () -> new Block(crystalStone()));
    public static final DeferredHolder<Block, Block> GROWTH = add("ridge_crystal_growth",
        () -> new SilentStoneGrowthBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
            .noOcclusion().strength(1.5F).lightLevel(state -> 9)));
    public static final DeferredHolder<Block, Block> MOSS = add("ridge_moss",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block, Block> GRASS = add("shadowgrass",
        () -> new SilentFloraBlock(plant().lightLevel(state -> 2)));
    public static final DeferredHolder<Block, Block> FLOWER = add("ridge_flower",
        () -> new SilentFloraBlock(plant().lightLevel(state -> 5)));
    public static final DeferredHolder<Block, Block> SLAB = add("ridge_crystal_stone_slab",
        () -> new SlabBlock(crystalStone()));
    public static final DeferredHolder<Block, Block> STAIRS = add("ridge_crystal_stone_stairs",
        () -> new StairBlock(CRYSTAL_STONE.get().defaultBlockState(), crystalStone()));
    public static final DeferredHolder<Block, Block> WALL = add("ridge_crystal_stone_wall",
        () -> new WallBlock(crystalStone()));
    public static final DeferredHolder<Block, Block> COLUMN = add("ridge_crystal_stone_column",
        () -> new RotatedPillarBlock(crystalStone()));

    private static BlockBehaviour.Properties crystalStone() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE)
            .strength(3F, 6F).requiresCorrectToolForDrops().lightLevel(state -> 6);
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS)
            .noCollission().noOcclusion().instabreak();
    }

    private static DeferredHolder<Block, Block> add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static void init() {}
    private ObsidianRidgeBlocks() {}
}
