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

public final class CelestialGroveBlocks {
    public static final DeferredHolder<Block,Block> STONE=add("grove_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> POROUS=add("porous_grove_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> OVERGROWN=add("overgrown_grove_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> MOSS=add("luminous_grove_moss",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).lightLevel(s->2)));
    public static final DeferredHolder<Block,Block> ROOT=add("grove_roots",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final DeferredHolder<Block,Block> LOG=add("grove_log",()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final DeferredHolder<Block,Block> PLANKS=add("grove_planks",()->new Block(wood()));
    public static final DeferredHolder<Block,Block> SLAB=add("grove_slab",()->new SlabBlock(wood()));
    public static final DeferredHolder<Block,Block> STAIRS=add("grove_stairs",()->new StairBlock(PLANKS.get().defaultBlockState(),wood()));
    public static final DeferredHolder<Block,Block> FENCE=add("grove_fence",()->new FenceBlock(wood()));
    public static final DeferredHolder<Block,Block> GIANT_LEAVES=add("celestial_giant_leaves",()->new LeavesBlock(leaves(3)));
    public static final DeferredHolder<Block,Block> WILLOW_LEAVES=add("azure_willow_leaves",()->new LeavesBlock(leaves(2)));
    public static final DeferredHolder<Block,Block> SPIRE_LEAVES=add("star_conifer_leaves",()->new LeavesBlock(leaves(1)));
    public static final DeferredHolder<Block,Block> FERN=add("grove_fern",()->new SilentFloraBlock(plant()));
    public static final DeferredHolder<Block,Block> GRASS=add("celestial_grass",()->new SilentFloraBlock(plant().lightLevel(s->2)));
    public static final DeferredHolder<Block,Block> FLOWER=add("grove_flower",()->new SilentFloraBlock(plant().lightLevel(s->5)));

    public static boolean substrate(BlockState state) {
        return state.is(STONE.get())||state.is(POROUS.get())||state.is(OVERGROWN.get())||state.is(MOSS.get());
    }
    private static BlockBehaviour.Properties stone() { return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE); }
    private static BlockBehaviour.Properties wood() { return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS); }
    private static BlockBehaviour.Properties leaves(int light) { return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).lightLevel(s->light); }
    private static BlockBehaviour.Properties plant() { return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak(); }
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory) {
        var block=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
        return block;
    }
    public static void init() {}
    private CelestialGroveBlocks() {}
}
