package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Chunk-clipped rendering from the serialized immutable plan. No neighboring chunk writes or tick tasks. */
public final class GreatLighthousePiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final LighthousePlan plan;
    public GreatLighthousePiece(BlockPos origin,long seed){
        super(GreatLighthouseStructure.PIECE.get(),0,new BoundingBox(
            origin.getX()-LighthousePlan.RADIUS,origin.getY()+LighthousePlan.BOTTOM,origin.getZ()-LighthousePlan.RADIUS,
            origin.getX()+LighthousePlan.RADIUS,origin.getY()+LighthousePlan.TOP,origin.getZ()+LighthousePlan.RADIUS));
        this.origin=origin;this.seed=seed;this.plan=new LighthousePlan(seed);
    }
    public GreatLighthousePiece(CompoundTag tag){
        super(GreatLighthouseStructure.PIECE.get(),tag);
        origin=BlockPos.of(tag.getLong("Origin"));seed=tag.getLong("Seed");plan=new LighthousePlan(seed,tag.getInt("PlanVersion"));
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c,CompoundTag tag){
        tag.putLong("Origin",origin.asLong());tag.putLong("Seed",seed);tag.putInt("PlanVersion",plan.version());
    }
    private BlockState state(LighthousePlan.Material m){
        return switch(m){
            case LAND -> Blocks.END_STONE.defaultBlockState();
            case DARK_ROCK -> ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
            case BRICK -> Blocks.END_STONE_BRICKS.defaultBlockState();
            case DARK_BRICK -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case PURPUR -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case RUNIC -> LighthouseBlocks.RUNIC_BLOCK.get().defaultBlockState();
            case GLOW -> LighthouseBlocks.LUMINOUS_STONE.get().defaultBlockState();
            case GLASS -> LighthouseBlocks.LUMINOUS_GLASS.get().defaultBlockState();
            case LANTERN -> LighthouseBlocks.LANTERN.get().defaultBlockState();
            case CORE -> LighthouseBlocks.CORE.get().defaultBlockState().setValue(LighthouseCoreBlock.MONUMENT,plan.version()>=2);
            case AUX_CORE -> LighthouseBlocks.CORE.get().defaultBlockState().setValue(LighthouseCoreBlock.SATELLITE,true);
            case CRYSTAL_UP -> LighthouseBlocks.CRYSTALS.get().defaultBlockState().setValue(SilentStoneGrowthBlock.TIP,Direction.UP);
            case CRYSTAL_DOWN -> LighthouseBlocks.CRYSTALS.get().defaultBlockState().setValue(SilentStoneGrowthBlock.TIP,Direction.DOWN);
        };
    }
    /** Only the manual command can replace terrain or clear the planned walkable interior. */
    public LighthousePlan.Column manualColumn(int x,int z){return plan.column(x-origin.getX(),z-origin.getZ());}
    public boolean manualAffects(LighthousePlan.Column c,int y){
        int dy=y-origin.getY();
        if(plan.material(c,dy)!=null)return true;
        if(plan.version()>=4&&LighthousePlan.crownRamp(c.x(),c.z())&&dy>=94&&dy<=104)return true;
        if(dy>=1&&dy<=123&&c.r()< (dy<=12?22-dy*.5:dy<=99?16:21))return true;
        if(dy>=1&&dy<=11&&c.x()>0&&c.x()<=27&&Math.abs(c.z())<=4)return true;
        if(dy>=82&&dy<=92&&c.bridge()&&Math.abs(c.z())<=4)return true;
        return c.spiralY()>=0&&dy>c.spiralY()&&dy<=c.spiralY()+4&&Math.abs(c.spiralOffset())<5;
    }
    public BlockState manualState(LighthousePlan.Column c,int y){
        var material=plan.material(c,y-origin.getY());
        return material==null?Blocks.AIR.defaultBlockState():state(material);
    }

    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,
                                     RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.END))return;
        var bounds=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        var palette=new java.util.EnumMap<LighthousePlan.Material,BlockState>(LighthousePlan.Material.class);
        for(var m:LighthousePlan.Material.values())palette.put(m,state(m));
        int lo=Math.max(Math.max(bounds.minY(),clip.minY()),world.getMinBuildHeight());
        int hi=Math.min(Math.min(bounds.maxY(),clip.maxY()),world.getMaxBuildHeight()-1);
        for(int x=Math.max(bounds.minX(),clip.minX());x<=Math.min(bounds.maxX(),clip.maxX());x++)
            for(int z=Math.max(bounds.minZ(),clip.minZ());z<=Math.min(bounds.maxZ(),clip.maxZ());z++){
                var column=plan.column(x-origin.getX(),z-origin.getZ());
                if(column.r()>LighthousePlan.RADIUS)continue;
                for(int y=lo;y<=hi;y++){
                    var material=plan.material(column,y-origin.getY());
                    if(material==null)continue;
                    p.set(x,y,z);
                    if(!world.ensureCanWrite(p)||!world.getBlockState(p).isAir())continue;
                    world.setBlock(p,palette.get(material),2);
                    if(material==LighthousePlan.Material.LANTERN||material==LighthousePlan.Material.CRYSTAL_UP||material==LighthousePlan.Material.CRYSTAL_DOWN)
                        world.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
    }
}
