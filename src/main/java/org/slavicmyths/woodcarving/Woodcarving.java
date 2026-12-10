package org.slavicmyths.woodcarving;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;

/** Decorative carving, deliberately independent of equipment runes. */
public final class Woodcarving {
    public static final List<String> PATTERNS = List.of("sun", "thunder", "tree", "water", "earth", "guardian", "perun", "veles", "svarog", "mokosh", "dazhdbog", "morana", "braid", "vine", "diamond", "border");
    private static final String[][] WOODS = {
        {"oak", "minecraft:oak_log", "minecraft:oak_planks"},
        {"birch", "minecraft:birch_log", "minecraft:birch_planks"},
        {"spruce", "minecraft:spruce_log", "minecraft:spruce_planks"},
        {"jungle", "minecraft:jungle_log", "minecraft:jungle_planks"},
        {"acacia", "minecraft:acacia_log", "minecraft:acacia_planks"},
        {"dark_oak", "minecraft:dark_oak_log", "minecraft:dark_oak_planks"},
        {"mangrove", "minecraft:mangrove_log", "minecraft:mangrove_planks"},
        {"cherry", "minecraft:cherry_log", "minecraft:cherry_planks"},
        {"bamboo", "minecraft:bamboo_block", "minecraft:bamboo_planks"},
        {"crimson", "minecraft:crimson_stem", "minecraft:crimson_planks"},
        {"warped", "minecraft:warped_stem", "minecraft:warped_planks"},
        {"pine", "slavicmyths:pine_log", "slavicmyths:pine_planks"},
        {"linden", "slavicmyths:linden_log", "slavicmyths:linden_planks"},
        {"apple", "slavicmyths:apple_log", "slavicmyths:apple_planks"},
        {"rowan", "slavicmyths:rowan_log", "slavicmyths:rowan_planks"},
        {"willow", "slavicmyths:willow_log", "slavicmyths:willow_planks"},
        {"darkened", "slavicmyths:darkened_log", "slavicmyths:darkened_planks"},
        {"mor_oak", "slavicmyths:mor_oak_log", "slavicmyths:mor_oak_planks"},
        {"navya", "slavicmyths:navya_log", "slavicmyths:navya_planks"},
        {"blackwood", "slavicmyths:blackwood_log", "slavicmyths:blackwood_planks"},
        {"grove", "slavicmyths:grove_log", "slavicmyths:grove_planks"},
        {"deadbog_rotten", "slavicmyths:deadbog_rotten_log", "slavicmyths:deadbog_rotten_planks"},
        {"deadbog_vined", "", "slavicmyths:deadbog_vined_planks"}
    };
    public static final DeferredHolder<Block, Block> BENCH = add("woodcarving_bench", WoodcarvingBenchBlock::new);
    private static final Map<String, List<DeferredHolder<Item, Item>>> OUTPUTS = new LinkedHashMap<>();
    static {
        for (String[] wood : WOODS) {
            for (int kind = 1; kind <= 2; kind++) {
                if (wood[kind].isEmpty()) continue;
                boolean log = kind == 1;
                boolean nether = wood[0].equals("crimson") || wood[0].equals("warped");
                boolean warped = wood[0].equals("warped");
                List<DeferredHolder<Item, Item>> outputs = new ArrayList<>();
                for (String sign : PATTERNS) {
                    String id = "carved_" + wood[0] + (log ? "_log_" : "_planks_") + sign;
                    var block = add(id, () -> log
                            ? new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(nether ? (warped ? Blocks.WARPED_STEM : Blocks.CRIMSON_STEM) : Blocks.OAK_LOG))
                            : new Block(BlockBehaviour.Properties.ofFullCopy(nether ? (warped ? Blocks.WARPED_PLANKS : Blocks.CRIMSON_PLANKS) : Blocks.OAK_PLANKS)));
                    outputs.add(ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties())));
                }
                if (OUTPUTS.put(wood[kind], List.copyOf(outputs)) != null)
                    throw new IllegalStateException("Duplicate carving input: " + wood[kind]);
            }
        }
        ModItems.ITEMS.register("woodcarving_bench", () -> new BlockItem(BENCH.get(), new Item.Properties()));
    }

    private static DeferredHolder<Block, Block> add(String id, java.util.function.Supplier<Block> factory) {
        return ModBlocks.BLOCKS.register(id, factory);
    }
    public static boolean accepts(ItemStack input) {
        return !input.isEmpty() && OUTPUTS.containsKey(BuiltInRegistries.ITEM.getKey(input.getItem()).toString());
    }
    public static ItemStack result(ItemStack input, int pattern) {
        if (input.isEmpty() || pattern < 0 || pattern >= PATTERNS.size()) return ItemStack.EMPTY;
        var options = OUTPUTS.get(BuiltInRegistries.ITEM.getKey(input.getItem()).toString());
        return options == null ? ItemStack.EMPTY : new ItemStack(options.get(pattern).get());
    }
    public static void init() { WoodcarvingMenu.register(); }
    private Woodcarving() {}
}
