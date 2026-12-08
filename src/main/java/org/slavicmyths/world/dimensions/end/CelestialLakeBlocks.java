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

public final class CelestialLakeBlocks {
    public static final DeferredHolder<Block,Block> STONE=add("lake_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> SEDIMENT=add("lake_sediment",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY)));
    public static final DeferredHolder<Block,Block> MOSS=add("lake_moss",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block,Block> REED=add("lake_reed",()->new SilentFloraBlock(plant()));
    public static final DeferredHolder<Block,Block> FLOWER=add("lake_flower",()->new SilentFloraBlock(plant().lightLevel(s->3)));
    public static final DeferredHolder<Block,Block> WATERGRASS=add("lake_watergrass",()->new LakeWatergrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SEAGRASS).lightLevel(s->4)));
    public static final DeferredHolder<Block,Block> SLAB=add("lake_stone_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> STAIRS=add("lake_stone_stairs",()->new StairBlock(STONE.get().defaultBlockState(),stone()));
    public static final DeferredHolder<Block,Block> WALL=add("lake_stone_wall",()->new WallBlock(stone()));
    public static boolean substrate(BlockState state) {
        return state.is(STONE.get())||state.is(SEDIMENT.get())||state.is(MOSS.get());
    }
    private static BlockBehaviour.Properties stone() { return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE); }
    private static BlockBehaviour.Properties plant() { return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak(); }
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory) {
        var block=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
        return block;
    }
    public static void init() {}
    private CelestialLakeBlocks() {}
}
