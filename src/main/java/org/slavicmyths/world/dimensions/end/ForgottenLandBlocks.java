package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

public final class ForgottenLandBlocks {
    public static final DeferredHolder<Block, Block> STONE = add("forgotten_stone", () -> new Block(stone()));
    public static final DeferredHolder<Block, Block> RUNIC = add("forgotten_runic_stone", () -> new Block(stone()));
    public static final DeferredHolder<Block, Block> WEATHERED = add("forgotten_weathered_stone", () -> new Block(stone()));
    public static final DeferredHolder<Block, Block> OVERGROWN = add("forgotten_overgrown_stone", () -> new Block(stone()));
    public static final DeferredHolder<Block, Block> MOSS = add("forgotten_moss", () -> new Block(
        BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block, Block> MUSHROOM = add("forgotten_mushroom", () -> new SilentFloraBlock(plant().lightLevel(s -> 3)));
    public static final DeferredHolder<Block, Block> GRASS = add("memory_grass", () -> new SilentFloraBlock(plant()));
    public static final DeferredHolder<Block, Block> FLOWER = add("forgotten_flower", () -> new SilentFloraBlock(plant().lightLevel(s -> 5)));
    public static final DeferredHolder<Block, Block> VINE = add("glowing_tendril", () -> new ForgottenTendrilBlock(plant().lightLevel(s -> 4)));
    public static final DeferredHolder<Block, Block> GROWTH = add("forgotten_growth", () -> new SilentStoneGrowthBlock(
        stone().noOcclusion().strength(1.3F).lightLevel(s -> 5)));
    public static final DeferredHolder<Block, Block> SLAB = add("forgotten_stone_slab", () -> new SlabBlock(stone()));
    public static final DeferredHolder<Block, Block> STAIRS = add("forgotten_stone_stairs", () -> new StairBlock(STONE.get().defaultBlockState(), stone()));
    public static final DeferredHolder<Block, Block> WALL = add("forgotten_stone_wall", () -> new WallBlock(stone()));

    public static BlockState material(ForgottenLandRules.Material material) {
        return switch (material) {
            case STONE -> STONE.get().defaultBlockState();
            case RUNIC -> RUNIC.get().defaultBlockState();
            case WEATHERED -> WEATHERED.get().defaultBlockState();
            case OVERGROWN -> OVERGROWN.get().defaultBlockState();
            case MOSS -> MOSS.get().defaultBlockState();
        };
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).strength(2.5F, 6F).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak();
    }

    private static DeferredHolder<Block, Block> add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
    public static void init() {}
    private ForgottenLandBlocks() {}
}
