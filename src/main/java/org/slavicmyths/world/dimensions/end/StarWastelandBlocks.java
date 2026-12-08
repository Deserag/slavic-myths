package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

public final class StarWastelandBlocks {
    public static final DeferredHolder<Block,Block> SAND=add("star_sand",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).lightLevel(s->1)));
    public static final DeferredHolder<Block,Block> COMPACT=add("compacted_star_sand",()->new Block(stone().lightLevel(s->1)));
    public static final DeferredHolder<Block,Block> STONE=add("star_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> SLATE=add("crystal_slate",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> ORE=add("star_ore",()->new Block(stone().lightLevel(s->5)));
    public static final DeferredHolder<Block,Block> GRASS=add("star_grass",()->new SilentFloraBlock(plant().lightLevel(s->2)));
    public static final DeferredHolder<Block,Block> FLOWER=add("shining_flower",()->new SilentFloraBlock(plant().lightLevel(s->5)));
    public static final DeferredHolder<Block,Block> GROWTH=add("star_crystal_growth",()->new SilentStoneGrowthBlock(stone().noOcclusion().lightLevel(s->8)));
    public static final DeferredHolder<Block,Block> SLAB=add("star_stone_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> STAIRS=add("star_stone_stairs",()->new StairBlock(STONE.get().defaultBlockState(),stone()));
    public static final DeferredHolder<Block,Block> WALL=add("star_stone_wall",()->new WallBlock(stone()));

    public static boolean substrate(BlockState state) {
        return state.is(SAND.get()) || state.is(COMPACT.get()) || state.is(STONE.get()) || state.is(SLATE.get());
    }
    public static BlockState material(StarWastelandRules.Material m) {
        return switch(m) {
            case SAND -> SAND.get().defaultBlockState();
            case COMPACT -> COMPACT.get().defaultBlockState();
            case STONE -> STONE.get().defaultBlockState();
            case SLATE -> SLATE.get().defaultBlockState();
            case ORE -> ORE.get().defaultBlockState();
            case AMETHYST -> Blocks.AMETHYST_BLOCK.defaultBlockState();
            case CALCITE -> Blocks.CALCITE.defaultBlockState();
        };
    }
    private static BlockBehaviour.Properties stone() { return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).strength(2.5F,6F).requiresCorrectToolForDrops(); }
    private static BlockBehaviour.Properties plant() { return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak(); }
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory) {
        var block=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
        return block;
    }
    public static void init() {}
    private StarWastelandBlocks() {}
}
