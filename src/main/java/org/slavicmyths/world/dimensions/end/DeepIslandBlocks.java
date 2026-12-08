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

public final class DeepIslandBlocks {
    public static final DeferredHolder<Block,Block> STONE=add("deep_island_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> SLATE=add("deep_island_slate",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> MOSS=add("deep_island_moss",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block,Block> MINERAL=add("deep_island_mineral",()->new Block(stone().lightLevel(s->7)));
    public static final DeferredHolder<Block,Block> CRYSTAL=add("deep_island_crystal",()->new SilentStoneGrowthBlock(stone().noOcclusion().strength(0.8F).lightLevel(s->10)));
    public static final DeferredHolder<Block,Block> BLOOM=add("deep_island_bloom",()->new SilentFloraBlock(plant().lightLevel(s->5)));
    public static final DeferredHolder<Block,Block> TENDRIL=add("deep_island_tendril",()->new ForgottenTendrilBlock(plant().lightLevel(s->4)));
    public static final DeferredHolder<Block,Block> SLAB=add("deep_island_stone_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> STAIRS=add("deep_island_stone_stairs",()->new StairBlock(STONE.get().defaultBlockState(),stone()));
    public static final DeferredHolder<Block,Block> WALL=add("deep_island_stone_wall",()->new WallBlock(stone()));
    public static boolean substrate(BlockState state) {return state.is(STONE.get())||state.is(SLATE.get())||state.is(MOSS.get())||state.is(MINERAL.get());}
    private static BlockBehaviour.Properties stone() {return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE);}
    private static BlockBehaviour.Properties plant() {return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak();}
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory) {
        var block=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
        return block;
    }
    public static void init() {}
    private DeepIslandBlocks() {}
}
