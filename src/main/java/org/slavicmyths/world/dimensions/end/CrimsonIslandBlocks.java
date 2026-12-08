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

public final class CrimsonIslandBlocks {
    public static final DeferredHolder<Block,Block> STONE=add("crimson_island_stone",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> SOIL=add("crimson_island_soil",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final DeferredHolder<Block,Block> MOSS=add("crimson_island_moss",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block,Block> STEM=add("crimson_bloom_stem",()->new Block(plantMass()));
    public static final DeferredHolder<Block,Block> PETAL=add("crimson_bloom_petal",()->new Block(plantMass()));
    public static final DeferredHolder<Block,Block> HEART=add("crimson_bloom_heart",()->new Block(plantMass().lightLevel(s->8)));
    public static final DeferredHolder<Block,Block> CORAL=add("crimson_coral_branch",()->new Block(plantMass()));
    public static final DeferredHolder<Block,Block> FLOWER=add("crimson_island_flower",()->new SilentFloraBlock(plant().lightLevel(s->3)));
    public static final DeferredHolder<Block,Block> GRASS=add("crimson_island_grass",()->new SilentFloraBlock(plant()));
    public static final DeferredHolder<Block,Block> SLAB=add("crimson_island_stone_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> STAIRS=add("crimson_island_stone_stairs",()->new StairBlock(STONE.get().defaultBlockState(),stone()));
    public static final DeferredHolder<Block,Block> WALL=add("crimson_island_stone_wall",()->new WallBlock(stone()));
    public static boolean substrate(BlockState state) {return state.is(STONE.get())||state.is(SOIL.get())||state.is(MOSS.get());}
    private static BlockBehaviour.Properties stone() {return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE);}
    private static BlockBehaviour.Properties plantMass() {return BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_WART_BLOCK).strength(0.7F);}
    private static BlockBehaviour.Properties plant() {return BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).noCollission().noOcclusion().instabreak();}
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory) {
        var block=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
        return block;
    }
    public static void init() {}
    private CrimsonIslandBlocks() {}
}
