package org.slavicmyths.world.dimensions.end;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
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

/** Native per-chunk placement. No entity spawning, loot containers or block entities in this stage. */
public final class DragonMotherIslandPiece extends StructurePiece {
    private final BlockPos origin;
    private final long seed;
    private final DragonMotherIslandPlan plan;
    private final Map<Long,BlockState> crystals;
    private record Crystal(int stage,int part,Direction tip){}
    private final Map<Long,Crystal> crystalCells;
    public DragonMotherIslandPiece(BlockPos origin,long seed){
        super(DragonMotherIslandStructure.PIECE.get(),0,new BoundingBox(origin.getX()-DragonMotherIslandPlan.RADIUS,
            origin.getY()+DragonMotherIslandPlan.BOTTOM,origin.getZ()-DragonMotherIslandPlan.RADIUS,
            origin.getX()+DragonMotherIslandPlan.RADIUS,origin.getY()+DragonMotherIslandPlan.TOP,origin.getZ()+DragonMotherIslandPlan.RADIUS));
        this.origin=origin.immutable();this.seed=seed;plan=new DragonMotherIslandPlan(seed);
        crystalCells=crystalPlan();crystals=crystalStates();
    }
    public DragonMotherIslandPiece(CompoundTag tag){
        super(DragonMotherIslandStructure.PIECE.get(),tag);
        origin=BlockPos.of(tag.getLong("Origin"));seed=tag.getLong("Seed");plan=new DragonMotherIslandPlan(seed,tag.getInt("PlanVersion"));
        crystalCells=crystalPlan();crystals=crystalStates();
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        tag.putLong("Origin",origin.asLong());tag.putLong("Seed",seed);tag.putInt("PlanVersion",plan.version());
    }
    public BlockPos origin(){return origin;}
    public int formationCount(){return (int)crystalCells.values().stream().filter(c->c.part==0).count();}
    public record CrystalPlacement(BlockPos root,int stage,Direction tip){}
    public java.util.List<CrystalPlacement> crystalPlacements(){
        return crystalCells.entrySet().stream().filter(e->e.getValue().part==0)
            .map(e->new CrystalPlacement(origin.offset(BlockPos.of(e.getKey())),e.getValue().stage,e.getValue().tip))
            .sorted(java.util.Comparator.comparingLong(c->c.root().asLong())).toList();
    }
    /** All support blocks must already be present. Manual generation writes a whole formation per call. */

    public static boolean placeCrystal(net.minecraft.server.level.ServerLevel world,CrystalPlacement placement){
        var block=(GrowingEndCrystalBlock)LighthouseBlocks.CRYSTALS.get();
        BlockPos at=placement.root();
        var state=block.defaultBlockState().setValue(GrowingEndCrystalBlock.TIP,placement.tip());
        if(!state.canSurvive(world,at))return false;
        for(int i=0;i<EndCrystalGeometry.count(placement.stage());i++){
            var cell=at.offset(EndCrystalGeometry.offset(i,placement.tip()));
            if(!world.hasChunkAt(cell)||!world.getBlockState(cell).isAir())return false;
        }
        if(!world.setBlock(at,state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE))return false;
        if(placement.stage()==1||block.growTo(world,at,placement.stage(),null))return true;
        world.removeBlock(at,false);return false;
    }
    private Map<Long,Crystal> crystalPlan(){
        Map<Long,Crystal> result=new HashMap<>();
        for(var site:plan.crystals()){
            Direction tip=site.down()?Direction.DOWN:Direction.UP;
            BlockPos local=new BlockPos(site.x(),site.y(),site.z());
            var support=local.relative(tip.getOpposite());
            var supportMaterial=plan.material(plan.column(support.getX(),support.getZ()),support.getY());
            if(supportMaterial==null||supportMaterial==DragonMotherIslandPlan.Material.ROOT||supportMaterial==DragonMotherIslandPlan.Material.ASCENDING_STEP)continue;
            for(int stage=site.stage();stage>=1;stage--){
                boolean fits=true;
                for(int i=0;i<EndCrystalGeometry.count(stage);i++){
                    var p=local.offset(EndCrystalGeometry.offset(i,tip));
                    if(p.getY()<DragonMotherIslandPlan.BOTTOM||p.getY()>DragonMotherIslandPlan.TOP||Math.abs(p.getX())>DragonMotherIslandPlan.RADIUS||Math.abs(p.getZ())>DragonMotherIslandPlan.RADIUS
                        ||plan.material(plan.column(p.getX(),p.getZ()),p.getY())!=null||result.containsKey(p.asLong())){
                        fits=false;break;
                    }
                    // Native generation operates chunk-by-chunk. Keep every formation and its anchor
                    // in the same chunk to prevent partial formations at generation boundaries.
                    var abs=origin.offset(p);var base=origin.offset(local);
                    if((abs.getX()>>4)!=(base.getX()>>4)||(abs.getZ()>>4)!=(base.getZ()>>4)){fits=false;break;}
                }
                if(!fits)continue;
                for(int i=0;i<EndCrystalGeometry.count(stage);i++){
                    var p=local.offset(EndCrystalGeometry.offset(i,tip));
                    result.put(p.asLong(),new Crystal(stage,i,tip));
                }
                break;
            }
        }
        return Map.copyOf(result);
    }
    private Map<Long,BlockState> crystalStates(){
        Map<Long,BlockState> result=new HashMap<>();
        var block=LighthouseBlocks.CRYSTALS.get().defaultBlockState();
        crystalCells.forEach((key,cell)->result.put(key,block.setValue(GrowingEndCrystalBlock.TIP,cell.tip)
            .setValue(GrowingEndCrystalBlock.STAGE,cell.stage).setValue(GrowingEndCrystalBlock.PART,cell.part)));
        return Map.copyOf(result);
    }
    private static BlockState state(DragonMotherIslandPlan.Material m){return switch(m){
        case LAND->Blocks.END_STONE.defaultBlockState();
        case OBSIDIAN->Blocks.OBSIDIAN.defaultBlockState();
        case BASALT->Blocks.BASALT.defaultBlockState();
        case DARK_ROCK->ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
        case BRICK->Blocks.END_STONE_BRICKS.defaultBlockState();
        case COLUMN->Blocks.PURPUR_PILLAR.defaultBlockState();
        case BONE->Blocks.BONE_BLOCK.defaultBlockState();
        case ROOT->CelestialGroveBlocks.ROOT.get().defaultBlockState();
        case WOOD->Blocks.DARK_OAK_LOG.defaultBlockState();
        case DARK_BRICK->Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        case ASCENDING_STEP->Blocks.END_STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
    };}
    private final EnumMap<DragonMotherIslandPlan.Material,BlockState> palette=new EnumMap<>(DragonMotherIslandPlan.Material.class);
    public DragonMotherIslandPlan.Column manualColumn(int x,int z){return plan.column(x-origin.getX(),z-origin.getZ());}
    /** Manual mode preserves exterior air; intended hollow volume is explicitly cleared. */
    public BlockState manualState(DragonMotherIslandPlan.Column col,int y){
        int h=y-origin.getY();
        var crystal=crystals.get(BlockPos.asLong(col.x(),h,col.z()));if(crystal!=null)return crystal;
        var m=plan.material(col,h);
        if(m!=null)return palette.computeIfAbsent(m,DragonMotherIslandPiece::state);
        if(h>=plan.bottomAt(col)&&h<=col.top()&&(col.r()<=1.12||col.arenaR()<=DragonMotherIslandPlan.ARENA_RADIUS+3))
            return Blocks.AIR.defaultBlockState();
        if(col.mainPath()>-100&&h>col.mainPath()&&h<=col.mainPath()+8)return Blocks.AIR.defaultBlockState();
        if(col.galleryPath()>-100&&h>col.galleryPath()&&h<=col.galleryPath()+5)return Blocks.AIR.defaultBlockState();
        if(col.lowerPath()>-100&&h>col.lowerPath()&&h<=col.lowerPath()+6)return Blocks.AIR.defaultBlockState();
        if(col.arenaR()<=DragonMotherIslandPlan.ARENA_RADIUS&&h>DragonMotherIslandPlan.ARENA_Y&&h<=DragonMotherIslandPlan.ARENA_Y+20)return Blocks.AIR.defaultBlockState();
        if(((Math.abs(col.z())<=7&&Math.abs(col.x())<=83)||(Math.abs(col.x())<=7&&Math.abs(col.z())<=69))&&h>=1&&h<=12)return Blocks.AIR.defaultBlockState();
        return null;
    }
    @Override public void postProcess(WorldGenLevel world,StructureManager manager,ChunkGenerator generator,RandomSource random,BoundingBox clip,ChunkPos chunk,BlockPos pivot){
        if(!world.getLevel().dimension().equals(Level.END))return;
        var b=getBoundingBox();var p=new BlockPos.MutableBlockPos();
        var states=new EnumMap<DragonMotherIslandPlan.Material,BlockState>(DragonMotherIslandPlan.Material.class);
        for(var m:DragonMotherIslandPlan.Material.values())states.put(m,state(m));
        int lo=Math.max(Math.max(b.minY(),clip.minY()),world.getMinBuildHeight());
        int hi=Math.min(Math.min(b.maxY(),clip.maxY()),world.getMaxBuildHeight()-1);
        // First terrain and constructions, then complete crystal formations over the finished support.
        for(int x=Math.max(b.minX(),clip.minX());x<=Math.min(b.maxX(),clip.maxX());x++)
            for(int z=Math.max(b.minZ(),clip.minZ());z<=Math.min(b.maxZ(),clip.maxZ());z++){
                var col=manualColumn(x,z);
                int start=Math.max(lo,origin.getY()+plan.bottomAt(col));
                for(int y=start;y<=Math.min(hi,origin.getY()+plan.topAt(col));y++){
                    var m=plan.material(col,y-origin.getY());if(m==null)continue;p.set(x,y,z);
                    if(world.ensureCanWrite(p)&&world.getBlockState(p).isAir())world.setBlock(p,states.get(m),Block.UPDATE_CLIENTS);
                }
            }
        crystals.forEach((key,s)->{
            BlockPos at=origin.offset(BlockPos.of(key));
            if(clip.isInside(at)&&world.ensureCanWrite(at)&&world.getBlockState(at).isAir())
                world.setBlock(at,s,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        });
    }
}
