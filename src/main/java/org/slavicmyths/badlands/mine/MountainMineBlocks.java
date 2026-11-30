package org.slavicmyths.badlands.mine;

import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

/** Separate from the 34 trial dungeon blocks and the existing silver ore. */
public final class MountainMineBlocks {
    public static final Map<String,DeferredHolder<Block,Block>> ALL=new LinkedHashMap<>();
    static {
        for(String mineral:List.of("malachite","jasper","agate"))ModItems.ITEMS.register(mineral,()->new Item(new Item.Properties()));
        add("layered_mountain_stone",Blocks.STONE,0);
        add("dark_mountain_slate",Blocks.DEEPSLATE,0);
        add("copper_bearing_stone",Blocks.STONE,0);
        add("mineralized_stone",Blocks.CALCITE,0);
        add("luminous_dripstone_base",Blocks.DRIPSTONE_BLOCK,12);
        add("malachite_ore",Blocks.STONE,0);
        add("jasper_ore",Blocks.STONE,0);
        add("agate_ore",Blocks.STONE,0);
        add("mountain_stone_bricks",Blocks.STONE_BRICKS,0);
        add("cracked_mountain_stone_bricks",Blocks.CRACKED_STONE_BRICKS,0);
        add("ore_rubble",Blocks.GRAVEL,0);
    }
    private static void add(String id,Block base,int light){
        var holder=ModBlocks.BLOCKS.register(id,()->new Block(BlockBehaviour.Properties.ofFullCopy(base).requiresCorrectToolForDrops().lightLevel(s->light)));
        ALL.put(id,holder);
        ModItems.ITEMS.register(id,()->new BlockItem(holder.get(),new Item.Properties()));
    }
    public static Block get(String id){return Objects.requireNonNull(ALL.get(id),id).get();}
    public static void init(){}
    private MountainMineBlocks(){}
}
