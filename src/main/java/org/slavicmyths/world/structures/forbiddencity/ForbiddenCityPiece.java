package org.slavicmyths.world.structures.forbiddencity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Native structure piece; every write stays in the current chunk clip. */
public final class ForbiddenCityPiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final int water;
    private final ForbiddenCityPlan plan;
    public ForbiddenCityPiece(BlockPos origin,long seed,int water){this(origin,seed,water,origin.getY()-18);}
    public ForbiddenCityPiece(BlockPos origin,long seed,int water,int minY){
        super(ForbiddenCityStructure.PIECE.get(),0,new BoundingBox(origin.getX()-120,minY,origin.getZ()-120,
            origin.getX()+120,origin.getY()+ForbiddenCityPlan.topFor(water,ForbiddenCityPlan.VERSION),origin.getZ()+120));
        this.origin=origin;this.seed=seed;this.water=water;plan=new ForbiddenCityPlan(seed,water);
    }
    public ForbiddenCityPiece(CompoundTag tag){
        super(ForbiddenCityStructure.PIECE.get(),tag);
        origin=BlockPos.of(tag.getLong("Origin"));seed=tag.getLong("Seed");water=tag.getInt("Water");plan=new ForbiddenCityPlan(seed,water,tag.contains("PlanVersion")?tag.getInt("PlanVersion"):1);
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        tag.putLong("Origin",origin.asLong());tag.putLong("Seed",seed);tag.putInt("Water",water);tag.putInt("PlanVersion",plan.version());
    }
    private static BlockState state(ForbiddenCityPlan.Material m,boolean submerged){return switch(m){
        case ROCK->Blocks.PRISMARINE.defaultBlockState();
        case BRICK->Blocks.PRISMARINE_BRICKS.defaultBlockState();
        case DARK->Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        case TRIM->Blocks.DARK_PRISMARINE.defaultBlockState();
        case COPPER->Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState();
        case GLASS->Blocks.CYAN_STAINED_GLASS.defaultBlockState();
        case LIGHT->Blocks.SEA_LANTERN.defaultBlockState();
        case WATER->Blocks.WATER.defaultBlockState();
        case AIR->Blocks.AIR.defaultBlockState();
        case WOOD->Blocks.WARPED_PLANKS.defaultBlockState();
        case BOOK->Blocks.BOOKSHELF.defaultBlockState();
        case TABLE->Blocks.CRAFTING_TABLE.defaultBlockState();
        case STAIR->Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
        case BARREL->Blocks.BARREL.defaultBlockState();
        case FURNACE->Blocks.FURNACE.defaultBlockState();
        case BENCH->Blocks.DARK_PRISMARINE.defaultBlockState();
        case RUG->Blocks.CYAN_WOOL.defaultBlockState();
        case SHELF->Blocks.WARPED_PLANKS.defaultBlockState();
        case BED_BASE->Blocks.CYAN_WOOL.defaultBlockState();
        case BED_TOP->Blocks.WHITE_WOOL.defaultBlockState();
        case CHAIN->Blocks.CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,submerged);
        case SOUL_LIGHT->Blocks.SEA_LANTERN.defaultBlockState();
        case CRACKED->Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        case LADDER->Blocks.DARK_PRISMARINE.defaultBlockState();
        case LADDER_EAST, LADDER_WEST->Blocks.LADDER.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LadderBlock.FACING,m==ForbiddenCityPlan.Material.LADDER_EAST?net.minecraft.core.Direction.EAST:net.minecraft.core.Direction.WEST)
            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,submerged);
    };}
    public boolean foundation(int x,int z){return plan.foundation(x-origin.getX(),z-origin.getZ());}
    public java.util.function.IntFunction<BlockState> manualColumn(int x,int z,int floor){
        int dx=x-origin.getX(),dz=z-origin.getZ();
        boolean support=plan.foundation(dx,dz);
        return y->{
            int dy=y-origin.getY();
            var m=plan.material(dx,dy,dz);
            if(m==null&&support&&dy<0&&y>=floor)m=ForbiddenCityPlan.Material.ROCK;
            // Cut protruding seabed within the module footprint, never outside it.
            if(m==null&&support&&dy>0&&dy<water&&y<floor)m=ForbiddenCityPlan.Material.WATER;
            return m==null?null:state(m,dy<water);
        };
    }
    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.OVERWORLD))return;
        var box=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        var palette=new java.util.EnumMap<ForbiddenCityPlan.Material,BlockState>(ForbiddenCityPlan.Material.class);
        var submerged=new java.util.EnumMap<ForbiddenCityPlan.Material,BlockState>(ForbiddenCityPlan.Material.class);
        for(var m:ForbiddenCityPlan.Material.values()){palette.put(m,state(m,false));submerged.put(m,state(m,true));}
        for(int x=Math.max(box.minX(),clip.minX());x<=Math.min(box.maxX(),clip.maxX());x++)
            for(int z=Math.max(box.minZ(),clip.minZ());z<=Math.min(box.maxZ(),clip.maxZ());z++){
                int dx=x-origin.getX(),dz=z-origin.getZ();
                int floor=world.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,x,z);
                boolean support=plan.foundation(dx,dz);
                for(int y=Math.max(Math.max(box.minY(),clip.minY()),world.getMinBuildHeight());y<=Math.min(Math.min(box.maxY(),clip.maxY()),world.getMaxBuildHeight()-1);y++){
                    int dy=y-origin.getY();
                    var m=plan.material(dx,dy,dz);
                    if(m==null&&support&&dy<0&&y>=floor)m=ForbiddenCityPlan.Material.ROCK;
                    if(m==null&&support&&dy>0&&dy<water&&y<floor)m=ForbiddenCityPlan.Material.WATER;
                    if(m==null)continue;
                    p.set(x,y,z);
                    if(!world.ensureCanWrite(p))continue;
                    var old=world.getBlockState(p);
                    if(old.hasBlockEntity()||old.is(Blocks.BEDROCK)||old.is(Blocks.END_PORTAL)||old.is(Blocks.NETHER_PORTAL))continue;
                    world.setBlock(p,(dy<water?submerged:palette).get(m),2);
                    if(m==ForbiddenCityPlan.Material.WATER)world.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
        org.slavicmyths.marine.forbiddencity.MorCityGuards.populate(world,origin,clip);
    }
}
