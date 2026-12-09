package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Native chunk-clipped palace piece, using only existing blocks. */
public final class SirinPalacePiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final SirinPalacePlan plan;
    public SirinPalacePiece(BlockPos origin,long seed){
        super(SirinPalaceStructure.PIECE.get(),0,new BoundingBox(origin.getX()-SirinPalacePlan.RADIUS,origin.getY()+SirinPalacePlan.BOTTOM,origin.getZ()-SirinPalacePlan.RADIUS,
            origin.getX()+SirinPalacePlan.RADIUS,origin.getY()+SirinPalacePlan.TOP,origin.getZ()+SirinPalacePlan.RADIUS));
        this.origin=origin.immutable();this.seed=seed;this.plan=new SirinPalacePlan(seed);
    }
    public SirinPalacePiece(CompoundTag tag){
        super(SirinPalaceStructure.PIECE.get(),tag);
        origin=BlockPos.of(tag.getLong("Origin"));seed=tag.getLong("Seed");plan=new SirinPalacePlan(seed,tag.getInt("PlanVersion"));
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag tag){
        tag.putLong("Origin",origin.asLong());tag.putLong("Seed",seed);tag.putInt("PlanVersion",plan.version());
    }
    private static BlockState mod(String id){return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)).defaultBlockState();}
    private static BlockState state(SirinPalacePlan.Material m){
        BlockState s=switch(m){
            case LAND -> Blocks.END_STONE.defaultBlockState();
            case DARK_ROCK -> ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
            case BRICK -> Blocks.QUARTZ_BRICKS.defaultBlockState();
            case QUARTZ -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
            case COLUMN -> Blocks.QUARTZ_PILLAR.defaultBlockState();
            case PURPUR -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case DARK_BRICK -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case GOLD -> Blocks.CUT_SANDSTONE.defaultBlockState(); // golden trim without bulk farmable gold
            case GLOW -> LighthouseBlocks.LUMINOUS_STONE.get().defaultBlockState();
            case GLASS -> Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
            case PINK_GLASS -> Blocks.PINK_STAINED_GLASS.defaultBlockState();
            case ASCENDING_STEP, INTERIOR_STEP_OUT -> Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState();
            case GRASS -> Blocks.GRASS_BLOCK.defaultBlockState();
            case MOSS -> Blocks.MOSS_BLOCK.defaultBlockState();
            case SNOW -> Blocks.SNOW_BLOCK.defaultBlockState();
            case ICE -> Blocks.PACKED_ICE.defaultBlockState();
            case CRIMSON_SOIL -> Blocks.CRIMSON_NYLIUM.defaultBlockState();
            case WARPED_SOIL -> Blocks.WARPED_NYLIUM.defaultBlockState();
            case CRIMSON_STEM -> Blocks.CRIMSON_STEM.defaultBlockState();
            case WARPED_STEM -> Blocks.WARPED_STEM.defaultBlockState();
            case CRIMSON_TOP -> Blocks.NETHER_WART_BLOCK.defaultBlockState();
            case WARPED_TOP -> Blocks.WARPED_WART_BLOCK.defaultBlockState();
            case OAK_LOG -> Blocks.OAK_LOG.defaultBlockState();
            case OAK_LEAVES -> Blocks.OAK_LEAVES.defaultBlockState();
            case CHERRY_LOG -> Blocks.CHERRY_LOG.defaultBlockState();
            case CHERRY_LEAVES -> Blocks.CHERRY_LEAVES.defaultBlockState();
            case SPRUCE_LOG -> Blocks.SPRUCE_LOG.defaultBlockState();
            case SPRUCE_LEAVES -> Blocks.SPRUCE_LEAVES.defaultBlockState();
            case GROVE_LOG -> mod("grove_log");
            case AZURE_LEAVES -> mod("azure_willow_leaves");
            case FROST_LOG -> mod("frost_willow_log");
            case FROST_LEAVES -> mod("frost_willow_leaves");
            case FLOWER -> Blocks.ALLIUM.defaultBlockState();
            case RED_FLOWER -> Blocks.POPPY.defaultBlockState();
            case BLUE_FLOWER -> Blocks.CORNFLOWER.defaultBlockState();
            case SHROOMLIGHT -> Blocks.SHROOMLIGHT.defaultBlockState();
            case WATER -> Blocks.WATER.defaultBlockState();
            case BOOKS -> Blocks.BOOKSHELF.defaultBlockState();
            case PLANKS -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case CARPET -> Blocks.PURPLE_CARPET.defaultBlockState();
            case TABLE -> mod("linden_table");
            case CHAIR -> mod("linden_chair");
            case SHELF -> mod("linden_shelf");
            case BENCH -> mod("linden_bench");
        };
        return s.hasProperty(BlockStateProperties.PERSISTENT)?s.setValue(BlockStateProperties.PERSISTENT,true):s;
    }
    private static BlockState orient(BlockState state,SirinPalacePlan.Material m,SirinPalacePlan.Column c){
        if(m!=SirinPalacePlan.Material.ASCENDING_STEP&&m!=SirinPalacePlan.Material.INTERIOR_STEP_OUT)return state;
        Direction towardCenter=Math.abs(c.x())>=Math.abs(c.z())?(c.x()>0?Direction.WEST:Direction.EAST):(c.z()>0?Direction.NORTH:Direction.SOUTH);
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING,m==SirinPalacePlan.Material.INTERIOR_STEP_OUT?towardCenter.getOpposite():towardCenter);
    }
    private final EnumMap<SirinPalacePlan.Material,BlockState> palette=new EnumMap<>(SirinPalacePlan.Material.class);
    private BlockState block(SirinPalacePlan.Material m){return palette.computeIfAbsent(m,SirinPalacePiece::state);}
    public SirinPalacePlan.Column manualColumn(int x,int z){return plan.column(x-origin.getX(),z-origin.getZ());}
    /** null means preserve; AIR means intentional interior clearance for manual generation only. */
    public BlockState manualState(SirinPalacePlan.Column c,int y){
        int h=y-origin.getY();var m=plan.material(c,h);if(m!=null)return orient(block(m),m,c);
        if(h>=1&&h<=30&&c.r()>=SirinPalacePlan.RING_INNER&&c.r()<=SirinPalacePlan.RING_OUTER)return Blocks.AIR.defaultBlockState();
        if(h>=1&&h<=39&&c.towerR()<12)return Blocks.AIR.defaultBlockState();
        if(h>SirinPalacePlan.ARENA_Y&&h<=104&&c.r()<=SirinPalacePlan.ARENA_RADIUS)return Blocks.AIR.defaultBlockState();
        if(c.v()<=4&&c.u()>=33&&c.u()<=96&&h>SirinPalacePlan.bridgeY(c.u())&&h<=SirinPalacePlan.bridgeY(c.u())+4)return Blocks.AIR.defaultBlockState();
        if(c.r()<87&&h>0&&h<=20)return Blocks.AIR.defaultBlockState();
        return null;
    }
    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.END))return;
        var bounds=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        // Keep palette local: native generation can render different chunk clips concurrently.
        var states=new EnumMap<SirinPalacePlan.Material,BlockState>(SirinPalacePlan.Material.class);
        for(var m:SirinPalacePlan.Material.values())states.put(m,state(m));
        int lo=Math.max(Math.max(bounds.minY(),clip.minY()),world.getMinBuildHeight());
        int hi=Math.min(Math.min(bounds.maxY(),clip.maxY()),world.getMaxBuildHeight()-1);
        for(int x=Math.max(bounds.minX(),clip.minX());x<=Math.min(bounds.maxX(),clip.maxX());x++)
            for(int z=Math.max(bounds.minZ(),clip.minZ());z<=Math.min(bounds.maxZ(),clip.maxZ());z++){
                var column=manualColumn(x,z);if(column.r()>SirinPalacePlan.RADIUS)continue;
                for(int y=lo;y<=hi;y++){
                    var m=plan.material(column,y-origin.getY());if(m==null)continue;p.set(x,y,z);
                    if(!world.ensureCanWrite(p)||!world.getBlockState(p).isAir())continue;
                    world.setBlock(p,orient(states.get(m),m,column),2);
                    if(m==SirinPalacePlan.Material.WATER||m==SirinPalacePlan.Material.FLOWER||m==SirinPalacePlan.Material.CARPET)
                        world.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
    }
}
