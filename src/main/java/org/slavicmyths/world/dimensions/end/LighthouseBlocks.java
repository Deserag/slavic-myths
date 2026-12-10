package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

/** Shared End construction palette and the natural crystal resource (#570). */
public final class LighthouseBlocks {
    public static final DeferredHolder<Block, Block> LUMINOUS_STONE = add("lighthouse_luminous_stone",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS).lightLevel(s -> 12)));
    public static final DeferredHolder<Block, Block> RUNIC_BLOCK = add("lighthouse_runic_block",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE_BRICKS).lightLevel(s -> 3)));
    public static final DeferredHolder<Block, Block> LUMINOUS_GLASS = add("lighthouse_luminous_glass",
        () -> new StainedGlassBlock(net.minecraft.world.item.DyeColor.PURPLE, BlockBehaviour.Properties.ofFullCopy(Blocks.PURPLE_STAINED_GLASS).noOcclusion().lightLevel(s -> 12)));
    public static final DeferredHolder<Block, Block> LANTERN = add("lighthouse_lantern",
        () -> new LanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).lightLevel(s -> 14)));
    public static final DeferredHolder<Block, Block> CORE = add("great_lighthouse_core",
        () -> new LighthouseCoreBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(5F, 12F).requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> 15)));
    public static final DeferredHolder<Block, Block> CRYSTALS = add("end_crystal_block",
        () -> new GrowingEndCrystalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
            .noOcclusion().strength(2F, 4F).requiresCorrectToolForDrops().randomTicks()
            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).lightLevel(GrowingEndCrystalBlock::light)));
    public static final DeferredHolder<Item, Item> SHARD = ModItems.ITEMS.register("end_crystal_shard",
        () -> new Item(new Item.Properties()));

    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<LighthouseCoreBlock.Tile>> CORE_TILE =
        org.slavicmyths.registry.ModTiles.TILES.register("great_lighthouse_core",
            () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(LighthouseCoreBlock.Tile::new, CORE.get()).build(null));

    private static DeferredHolder<Block, Block> add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
    public static void init() {}
    private LighthouseBlocks() {}
}
