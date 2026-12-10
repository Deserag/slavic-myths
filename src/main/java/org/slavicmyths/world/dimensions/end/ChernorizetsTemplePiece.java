package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.slavicmyths.worldgen.LighthouseGenerationJobs;

public final class ChernorizetsTemplePiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final ChernorizetsTemplePlan plan;
    private final EnumMap<ChernorizetsTemplePlan.Material,BlockState> states=new EnumMap<>(ChernorizetsTemplePlan.Material.class);
    public ChernorizetsTemplePiece(BlockPos origin,long seed){this(origin,seed,origin.getY()-18);}
    public ChernorizetsTemplePiece(BlockPos origin,long seed,int minimumY){
        super(ChernorizetsTempleStructure.PIECE.get(),0,new BoundingBox(origin.getX()-50,Math.max(origin.getY()-18,minimumY),origin.getZ()-50,origin.getX()+50,origin.getY()+42,origin.getZ()+50));
        this.origin=origin.immutable();this.seed=seed;plan=new ChernorizetsTemplePlan(seed);initStates();
    }
    public ChernorizetsTemplePiece(CompoundTag n){
        super(ChernorizetsTempleStructure.PIECE.get(),n);
        origin=BlockPos.of(n.getLong("Origin"));seed=n.getLong("Seed");plan=new ChernorizetsTemplePlan(seed,n.getInt("PlanVersion"));initStates();
    }
    private void initStates(){for(var m:ChernorizetsTemplePlan.Material.values())states.put(m,state(m));}
    public BlockPos origin(){return origin;}
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag n){
        n.putLong("Origin",origin.asLong());n.putLong("Seed",seed);n.putInt("PlanVersion",plan.version());
    }
    private static BlockState stairs(Block block,Direction dir){return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,dir);}
    private static BlockState state(ChernorizetsTemplePlan.Material m){return switch(m){
        case AIR->Blocks.AIR.defaultBlockState();case RIDGE->ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
        case OBSIDIAN->Blocks.OBSIDIAN.defaultBlockState();case STONE->Blocks.STONE.defaultBlockState();
        case COBBLE->Blocks.COBBLESTONE.defaultBlockState();case MOSSY_COBBLE->Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        case ANDESITE->Blocks.ANDESITE.defaultBlockState();case STONE_BRICK->Blocks.STONE_BRICKS.defaultBlockState();
        case CRACKED_BRICK->Blocks.CRACKED_STONE_BRICKS.defaultBlockState();case MOSSY_BRICK->Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        case CHISELED_BRICK->Blocks.CHISELED_STONE_BRICKS.defaultBlockState();case CLAY_BRICK->Blocks.BRICKS.defaultBlockState();
        case BLACKSTONE->Blocks.BLACKSTONE.defaultBlockState();case BLACK_BRICK->Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        case DARK_LOG->Blocks.DARK_OAK_LOG.defaultBlockState();case SPRUCE->Blocks.SPRUCE_PLANKS.defaultBlockState();
        case OAK->Blocks.OAK_PLANKS.defaultBlockState();case STRIPPED_DARK->Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        case STRIPPED_OAK->Blocks.STRIPPED_OAK_LOG.defaultBlockState();case SANDSTONE->Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        case AMETHYST->Blocks.AMETHYST_BLOCK.defaultBlockState();
        case CRYSTAL->LighthouseBlocks.CRYSTALS.get().defaultBlockState();
        case LIGHT->ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
        case ROOF_N->stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.NORTH);
        case ROOF_S->stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.SOUTH);
        case ROOF_E->stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.EAST);
        case ROOF_W->stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.WEST);
        case STEP_N->stairs(Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
        case BENCH_N->stairs(Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
        case BENCH_S->stairs(Blocks.DARK_OAK_STAIRS,Direction.NORTH);
        case BENCH_E->stairs(Blocks.DARK_OAK_STAIRS,Direction.WEST);
        case BENCH_W->stairs(Blocks.DARK_OAK_STAIRS,Direction.EAST);
        case WOOD_SLAB->Blocks.SPRUCE_SLAB.defaultBlockState();case DARK_SLAB->Blocks.DARK_OAK_SLAB.defaultBlockState();
        case STONE_SLAB->Blocks.STONE_BRICK_SLAB.defaultBlockState();case FENCE->Blocks.DARK_OAK_FENCE.defaultBlockState();
        case PURPLE_CARPET->Blocks.PURPLE_CARPET.defaultBlockState();case RED_CARPET->Blocks.RED_CARPET.defaultBlockState();
        case TABLE->Blocks.SPRUCE_PLANKS.defaultBlockState();case CAULDRON->Blocks.CAULDRON.defaultBlockState();
        case BOOKS->Blocks.BOOKSHELF.defaultBlockState();case BARREL->Blocks.BARREL.defaultBlockState();
        case LANTERN->Blocks.LANTERN.defaultBlockState();
        case CHAIN->Blocks.CHAIN.defaultBlockState();
        case SOUL_LANTERN->Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true);
        case PURPLE_GLASS->Blocks.PURPLE_STAINED_GLASS.defaultBlockState();case GOLD_BLOCK->Blocks.GOLD_BLOCK.defaultBlockState();
        case DARK_TRAPDOOR->Blocks.DARK_OAK_TRAPDOOR.defaultBlockState();case WALL->Blocks.STONE_BRICK_WALL.defaultBlockState();
    };}
    public java.util.function.IntFunction<BlockState> manualColumn(int x,int z){
        var col=plan.column(x-origin.getX(),z-origin.getZ());
        return y->{var m=plan.material(col,y-origin.getY());return m==null?null:states.get(m);};
    }
    /** Natural ridge geology includes reused Nether rock outside the generic End whitelist.
     * Only the native temple footprint may use this extra permission; never replace protected blocks.
     */
    public static boolean canReplaceNativeTerrain(BlockState state){
        if(state.hasBlockEntity()||state.is(Blocks.BEDROCK)||state.is(Blocks.END_PORTAL)
            ||state.is(Blocks.END_GATEWAY)||state.is(Blocks.NETHER_PORTAL)||state.is(Blocks.BARRIER))return false;
        if(LighthouseGenerationJobs.replaceable(state,false))return true;
        for(var material:ObsidianRidgeRules.Material.values())
            if(state.is(ObsidianRidgeMaterials.state(material).getBlock()))return true;
        return false;
    }
    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.END))return;
        var b=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        for(int x=Math.max(b.minX(),clip.minX());x<=Math.min(b.maxX(),clip.maxX());x++)
            for(int z=Math.max(b.minZ(),clip.minZ());z<=Math.min(b.maxZ(),clip.maxZ());z++){
                if(!ChernorizetsTemplePlan.footprint(x-origin.getX(),z-origin.getZ()))continue;
                var column=manualColumn(x,z);
                for(int y=Math.max(b.minY(),clip.minY());y<=Math.min(b.maxY(),clip.maxY());y++){
                    var desired=column.apply(y);if(desired==null)continue;p.set(x,y,z);
                    if(!world.ensureCanWrite(p))continue;
                    var old=world.getBlockState(p);
                    // Preserve existing deep native rock; fill only gaps beneath the foundation.
                    if(y<origin.getY()-3&&!old.isAir()&&!desired.isAir())continue;
                    if(!old.equals(desired)&&canReplaceNativeTerrain(old))
                        world.setBlock(p,desired,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
                }
            }
    }
}
