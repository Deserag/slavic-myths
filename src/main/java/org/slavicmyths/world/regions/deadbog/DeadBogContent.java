package org.slavicmyths.world.regions.deadbog;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockSetType;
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
        add("deadbog_stone_stairs", () -> new StairBlock(get("deadbog_stone").defaultBlockState(), props(Blocks.STONE_STAIRS)));
        add("deadbog_stone_slab", () -> new SlabBlock(props(Blocks.STONE_SLAB)));
        add("deadbog_stone_wall", () -> new WallBlock(props(Blocks.COBBLESTONE_WALL)));
        add("deadbog_stone_bricks", () -> new Block(props(Blocks.STONE_BRICKS)));
        add("deadbog_stone_brick_stairs", () -> new StairBlock(get("deadbog_stone_bricks").defaultBlockState(), props(Blocks.STONE_STAIRS)));
        add("deadbog_stone_brick_slab", () -> new SlabBlock(props(Blocks.STONE_SLAB)));
        add("deadbog_stone_brick_wall", () -> new WallBlock(props(Blocks.COBBLESTONE_WALL)));
        add("deadbog_stone_cracked_bricks", () -> new Block(props(Blocks.STONE_BRICKS)));
        add("deadbog_stone_mossy_bricks", () -> new Block(props(Blocks.STONE_BRICKS)));
        add("deadbog_stone_carved", () -> new Block(props(Blocks.STONE_BRICKS)));
        add("deadbog_black_slate_stairs", () -> new StairBlock(get("deadbog_black_slate").defaultBlockState(), props(Blocks.STONE_STAIRS)));
        add("deadbog_black_slate_slab", () -> new SlabBlock(props(Blocks.STONE_SLAB)));
        add("deadbog_black_slate_wall", () -> new WallBlock(props(Blocks.COBBLESTONE_WALL)));
        add("deadbog_black_slate_bricks", () -> new Block(props(Blocks.DEEPSLATE_BRICKS)));
        add("deadbog_black_slate_brick_stairs", () -> new StairBlock(get("deadbog_black_slate_bricks").defaultBlockState(), props(Blocks.STONE_STAIRS)));
        add("deadbog_black_slate_brick_slab", () -> new SlabBlock(props(Blocks.STONE_SLAB)));
        add("deadbog_black_slate_brick_wall", () -> new WallBlock(props(Blocks.COBBLESTONE_WALL)));
        add("deadbog_black_slate_cracked_bricks", () -> new Block(props(Blocks.DEEPSLATE_BRICKS)));
        add("deadbog_black_slate_mossy_bricks", () -> new Block(props(Blocks.DEEPSLATE_BRICKS)));
        add("deadbog_black_slate_carved", () -> new Block(props(Blocks.DEEPSLATE_BRICKS)));
        add("deadbog_rotten_stairs", () -> new StairBlock(get("deadbog_rotten_planks").defaultBlockState(), props(Blocks.DARK_OAK_STAIRS)));
        add("deadbog_rotten_slab", () -> new SlabBlock(props(Blocks.DARK_OAK_SLAB)));
        add("deadbog_rotten_door", () -> new DoorBlock(BlockSetType.DARK_OAK, props(Blocks.DARK_OAK_DOOR)));
        add("deadbog_rotten_trapdoor", () -> new TrapDoorBlock(BlockSetType.DARK_OAK, props(Blocks.DARK_OAK_TRAPDOOR)));
        add("deadbog_bog_vine", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.HANGING));
        add("deadbog_ghost_vine", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.GHOST));
        add("deadbog_thorn_vine", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.THORN));
        add("deadbog_lightflower", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.FLOWER));
        add("deadbog_black_reed", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.REED));
        add("deadbog_hanging_moss", () -> new DeadBogFloraBlock(DeadBogFloraBlock.Kind.MOSS));
        add("deadbog_bracket_fungus", () -> new DeadBogBracketBlock());
        add("deadbog_bog_lily", () -> new WaterlilyBlock(props(Blocks.LILY_PAD)));
        add("deadbog_tangled_roots", () -> new DeadBogCaveDecorationBlock(DeadBogCaveDecorationBlock.Kind.ROOTS));
        add("deadbog_stalactite", () -> new DeadBogCaveDecorationBlock(DeadBogCaveDecorationBlock.Kind.STALACTITE));
        add("deadbog_glowing_cave_mushroom", () -> new DeadBogCaveDecorationBlock(DeadBogCaveDecorationBlock.Kind.MUSHROOM));
        ModFeatures.FEATURES.register("deadbog_surface", DeadBogSurface::new);
        ModFeatures.FEATURES.register("deadbog_nature", DeadBogNatureFeature::new);
        ModFeatures.FEATURES.register("deadbog_caves", DeadBogCaveFeature::new);
    }
    private static BlockBehaviour.Properties props(Block template) { return BlockBehaviour.Properties.ofFullCopy(template); }
    private static void add(String id, Supplier<Block> factory) {
        var block = ModBlocks.BLOCKS.register(id, factory);
        BLOCKS.put(id, block);
        ModItems.ITEMS.register(id, () -> id.equals("deadbog_bog_lily") ? new PlaceOnWaterBlockItem(block.get(), new Item.Properties()) : new BlockItem(block.get(), new Item.Properties()));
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
