package org.slavicmyths.world.regions.deadbog;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

public final class DeadBogContent {
    private static final Map<String, DeferredHolder<Block, Block>> BLOCKS = new LinkedHashMap<>();
    static {
        add("deadbog_peat_soil", () -> new Block(props(Blocks.MUD)));
        add("deadbog_peat", () -> new Block(props(Blocks.DIRT)));
        add("deadbog_mire", () -> new MireBlock(props(Blocks.MUD).noCollission().noOcclusion()));
        add("deadbog_moss", () -> new Block(props(Blocks.MOSS_BLOCK)));
        add("deadbog_moss_carpet", () -> new CarpetBlock(props(Blocks.MOSS_CARPET)));
        add("deadbog_stone", () -> new Block(props(Blocks.STONE)));
        add("deadbog_black_slate", () -> new Block(props(Blocks.DEEPSLATE)));
        add("deadbog_rooted_stone", () -> new Block(props(Blocks.STONE)));
        add("deadbog_rotten_log", () -> new RotatedPillarBlock(props(Blocks.DARK_OAK_LOG)));
        add("deadbog_rotten_planks", () -> new Block(props(Blocks.DARK_OAK_PLANKS)));
        add("deadbog_vined_bricks", () -> new Block(props(Blocks.STONE_BRICKS)));
        add("deadbog_vined_planks", () -> new Block(props(Blocks.DARK_OAK_PLANKS)));
        add("deadbog_vined_carved", () -> new Block(props(Blocks.CHISELED_STONE_BRICKS)));
        add("deadbog_vined_pillar", () -> new RotatedPillarBlock(props(Blocks.STONE)));
        ModFeatures.FEATURES.register("deadbog_surface", DeadBogSurface::new);
    }
    private static BlockBehaviour.Properties props(Block template) { return BlockBehaviour.Properties.ofFullCopy(template); }
    private static void add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        BLOCKS.put(id, block);
        ModItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    public static Block get(String id) { return Objects.requireNonNull(BLOCKS.get(id), id).get(); }
    public static void init() {}
    private DeadBogContent() {}

    private static final class MireBlock extends Block {
        MireBlock(BlockBehaviour.Properties properties) { super(properties); }
        @Override protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            entity.makeStuckInBlock(state, new Vec3(.48, .72, .48));
        }
    }
}
