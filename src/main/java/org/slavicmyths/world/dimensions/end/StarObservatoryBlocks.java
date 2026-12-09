package org.slavicmyths.world.dimensions.end;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.registry.ModTiles;

/** Observatory-only decorative palette. Existing End rock/glass/light families remain reusable. */
public final class StarObservatoryBlocks {
    public static final DeferredHolder<Block,Block> BRASS=add("observatory_brass",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> BRASS_FENCE=add("observatory_brass_fence",()->new FenceBlock(stone()));
    public static final DeferredHolder<Block,Block> COLUMN=add("observatory_limestone_column",()->new RotatedPillarBlock(stone()));
    public static final DeferredHolder<Block,Block> TILE=add("observatory_star_tile",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> PURPLE=add("observatory_astral_bricks",()->new Block(stone()));
    public static final DeferredHolder<Block,Block> BRASS_SLAB=add("observatory_brass_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> PURPLE_SLAB=add("observatory_astral_bricks_slab",()->new SlabBlock(stone()));
    public static final DeferredHolder<Block,Block> PURPLE_STAIRS=add("observatory_astral_bricks_stairs",()->new StairBlock(PURPLE.get().defaultBlockState(),stone()));
    public static final DeferredHolder<Block,Block> PURPLE_WALL=add("observatory_astral_bricks_wall",()->new WallBlock(stone()));
    public static final DeferredHolder<Block,Block> CYAN_GLASS=add("observatory_cyan_glass",()->new StainedGlassBlock(net.minecraft.world.item.DyeColor.CYAN,BlockBehaviour.Properties.ofFullCopy(Blocks.CYAN_STAINED_GLASS).noOcclusion().lightLevel(s->9)));
    public static final DeferredHolder<Block,Block> PROJECTOR=add("observatory_projector",()->new ObservatoryProjectorBlock(stone().lightLevel(s->s.getValue(ObservatoryProjectorBlock.ACTIVE)?12:3)));
    public static final DeferredHolder<Block,Block> GATE=add("observatory_vault_gate",()->new Block(stone().strength(-1,3600000)));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<ObservatoryProjectorBlock.Tile>> PROJECTOR_TILE=
        ModTiles.TILES.register("observatory_projector",()->BlockEntityType.Builder.of(ObservatoryProjectorBlock.Tile::new,PROJECTOR.get()).build(null));
    private static BlockBehaviour.Properties stone(){return BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE_BRICKS);}
    private static DeferredHolder<Block,Block> add(String id,Supplier<Block> factory){
        var b=ModBlocks.BLOCKS.register(id,factory);ModItems.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));return b;
    }
    public static void init(){}
    private StarObservatoryBlocks(){}
}
