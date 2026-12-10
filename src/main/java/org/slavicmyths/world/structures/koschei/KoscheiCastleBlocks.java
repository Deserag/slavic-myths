package org.slavicmyths.world.structures.koschei;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

/** Static light-emitting ornament blocks. No ticking or block entities. */
public final class KoscheiCastleBlocks {
    public static final DeferredHolder<Block,Block> CRIMSON=add("koschei_crimson_carved_stone",
        ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS).lightLevel(s->15)));
    public static final DeferredHolder<Block,Block> GLASS=add("koschei_crimson_luminous_glass",
        ()->new StainedGlassBlock(DyeColor.RED,BlockBehaviour.Properties.ofFullCopy(Blocks.RED_STAINED_GLASS).noOcclusion().lightLevel(s->15)));
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory){
        var holder=ModBlocks.BLOCKS.register(id,factory);
        ModItems.ITEMS.register(id,()->new BlockItem(holder.get(),new Item.Properties()));
        return holder;
    }
    public static void init(){}
    private KoscheiCastleBlocks(){}
}
