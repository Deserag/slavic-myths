package org.slavicmyths.badlands;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
/** Regional decorative materials; copper finishes are static. */
public final class BadlandsBlocks {
    public static final Map<String, DeferredHolder<Block,Block>> ALL=new LinkedHashMap<>();
    static {
        family("terracotta_bricks",Blocks.TERRACOTTA);
        family("cracked_terracotta_bricks",Blocks.TERRACOTTA);
        family("polished_terracotta",Blocks.TERRACOTTA);
        solid("carved_terracotta",Blocks.TERRACOTTA);
        family("copper_bricks",Blocks.COPPER_BLOCK);
        family("oxidized_copper_bricks",Blocks.OXIDIZED_COPPER);
        solid("malachite_block",Blocks.STONE);
        family("polished_malachite",Blocks.STONE);
        solid("jasper_block",Blocks.STONE);
        solid("agate_block",Blocks.STONE);
        solid("terracotta_mosaic",Blocks.TERRACOTTA);
        solid("copper_inlaid_stone",Blocks.STONE);
        solid("terracotta_pillar",Blocks.TERRACOTTA);
        solid("copper_pillar",Blocks.COPPER_BLOCK);
        solid("oxidized_copper_pillar",Blocks.OXIDIZED_COPPER);
        solid("malachite_pillar",Blocks.STONE);
    }
    private static BlockBehaviour.Properties props(Block b){return BlockBehaviour.Properties.ofFullCopy(b).requiresCorrectToolForDrops();}
    private static void add(String id,Supplier<Block> factory){
        var holder=ModBlocks.BLOCKS.register(id,factory);ALL.put(id,holder);
        ModItems.ITEMS.register(id,()->new BlockItem(holder.get(),new Item.Properties()));
    }
    private static void solid(String id,Block b){add(id,()->new Block(props(b)));}
    private static void family(String id,Block b){
        solid(id,b);
        add(id+"_stairs",()->new StairBlock(ALL.get(id).get().defaultBlockState(),props(b)));
        add(id+"_slab",()->new SlabBlock(props(b)));
        add(id+"_wall",()->new WallBlock(props(b)));
    }
    public static Block get(String id){return Objects.requireNonNull(ALL.get(id),id).get();}
    public static void init(){}
    private BadlandsBlocks(){}
}
