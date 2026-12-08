package org.slavicmyths.world.regions.deadbog;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.slavicmyths.world.structures.StructureRegistry;

/** Sparse authored voxel plan. No rectangular terrain clearing, no entities or loot. */
public final class DeadBogSitePiece extends StructurePiece {
    private final BlockPos origin;
    private final boolean shrine;
    private final long seed;
    private boolean placed, cleansed;

    public DeadBogSitePiece(BlockPos origin, boolean shrine, long seed) {
        super(StructureRegistry.DEADBOG_PIECE.get(), 0, new BoundingBox(origin.getX()-6, origin.getY()-5,
            origin.getZ()-6, origin.getX()+6, origin.getY()+7, origin.getZ()+6));
        this.origin = origin; this.shrine = shrine; this.seed = seed;
    }
    public DeadBogSitePiece(CompoundTag tag) {
        super(StructureRegistry.DEADBOG_PIECE.get(), tag);
        origin = BlockPos.of(tag.getLong("Origin"));
        shrine = tag.getBoolean("Shrine"); seed = tag.getLong("Seed");
        placed = tag.getBoolean("Placed"); cleansed = tag.getBoolean("Cleansed");
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putLong("Origin", origin.asLong()); tag.putBoolean("Shrine", shrine); tag.putLong("Seed", seed);
        tag.putBoolean("Placed", placed); tag.putBoolean("Cleansed", cleansed);
    }
    public boolean isShrine() { return shrine; }
    public boolean isPlaced() { return placed; }
    public boolean isCleansed() { return cleansed; }
    public void markCleansed() { cleansed = true; }
    public BlockPos altar() { return origin.above(); }

    private static BlockState block(String id) { return DeadBogContent.get("deadbog_" + id).defaultBlockState(); }
    private void cell(Map<BlockPos,BlockState> map, int x, int y, int z, String id) {
        map.put(origin.offset(x,y,z), block(id));
    }
    private void beam(Map<BlockPos,BlockState> map, int x, int z, Direction.Axis axis) {
        map.put(origin.offset(x,5,z), block("rotten_log").setValue(RotatedPillarBlock.AXIS,axis));
    }
    private void floor(Map<BlockPos,BlockState> map, int x, int z, RandomSource random) {
        cell(map,x,0,z,random.nextInt(5)==0?"black_slate_cracked_bricks":"black_slate_bricks");
    }
    private Map<BlockPos,BlockState> plan() {
        Map<BlockPos,BlockState> map = new LinkedHashMap<>();
        RandomSource random = RandomSource.create(seed);
        if (shrine) {
            for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
                int radius=x*x+z*z;
                if (radius<=36 && (radius<=25 || random.nextInt(4)!=0)) floor(map,x,z,random);
            }
            cell(map,0,1,0,"vined_carved");
            for (int x : new int[]{-4,4}) for (int z : new int[]{-4,4}) {
                floor(map,x,z,random);
                cell(map,x,1,z,"stone_mossy_bricks");
                for (int y=2;y<=4;y++) cell(map,x,y,z,"vined_pillar");
                cell(map,x,5,z,"stone_carved");
            }
            for (int x=-4;x<=4;x++) {
                beam(map,x,-4,Direction.Axis.X);
                if (Math.abs(x)==4 || random.nextBoolean()) beam(map,x,4,Direction.Axis.X);
            }
            for (int z=-3;z<=3;z++) {
                beam(map,-4,z,Direction.Axis.Z);
                if(z<=0) beam(map,4,z,Direction.Axis.Z);
            }
            for (int x : new int[]{-3,-1,1,3}) cell(map,x,4,-4,"tangled_roots");
            for (int z : new int[]{-2,0,2}) cell(map,-4,4,z,"tangled_roots");
            for (int x : new int[]{-3,3}) for (int z : new int[]{-2,2}) cell(map,x,1,z,"glowing_cave_mushroom");
            for (int x : new int[]{-2,2}) {
                cell(map,x,1,-5,"black_slate_wall");
                cell(map,x,1,5,"black_slate_wall");
            }
        } else {
            for(int x=-5;x<=5;x++) for(int z=-4;z<=4;z++)
                if(Math.abs(x)<=2 || Math.abs(z)<=1 || random.nextInt(3)==0) floor(map,x,z,random);
            for (int side : new int[]{-1,1}) {
                int x = side*4;
                for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++) floor(map,x+dx,dz,random);
                for (int y=1;y<=(side<0?6:5);y++) {
                    cell(map,x,y,0,y%2==0?"black_slate_bricks":"black_slate_mossy_bricks");
                    if(y<=3) cell(map,x+side,y,0,"black_slate_cracked_bricks");
                }
                cell(map,x,1,-1,"stone_carved");
                cell(map,x,1,1,"stone_carved");
                cell(map,side*3,5,0,"vined_bricks");
                cell(map,side*3,6,0,"black_slate_bricks");
                cell(map,side*2,6,0,"vined_bricks");
                cell(map,side*3,4,0,"tangled_roots");
            }
            cell(map,-1,7,0,"black_slate_cracked_bricks");
            cell(map,-2,7,0,"black_slate_bricks");
            cell(map,2,7,0,"black_slate_bricks");
            cell(map,2,5,0,"tangled_roots");
            cell(map,-4,1,-3,"glowing_cave_mushroom");
            floor(map,-4,-3,random);
            cell(map,4,1,3,"glowing_cave_mushroom");
            floor(map,4,3,random);
        }
        return map;
    }

    @Override public void postProcess(WorldGenLevel world, StructureManager manager, ChunkGenerator generator,
            RandomSource random, BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        if (placed || !clip.isInside(origin) || !clip.isInside(origin.offset(-6,-5,-6))
                || !clip.isInside(origin.offset(6,7,6))) return;
        Map<BlockPos,BlockState> cells = plan();
        Map<BlockPos,BlockState> supports = new LinkedHashMap<>();
        // Complete preflight before writing. Leave other structures, ores and terrain intact.
        for (var entry : cells.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!world.ensureCanWrite(pos) || !world.getBiome(pos).is(org.slavicmyths.world.biomes.OverworldBiomeCatalog.DEAD_BOG)) return;
            var old = world.getBlockState(pos);
            if (!old.isAir() && !old.is(Blocks.WATER)) return;
            if (pos.getY()!=origin.getY()) continue;
            boolean found = false;
            for (int depth=1;depth<=5;depth++) {
                BlockPos below = pos.below(depth);
                if (!world.ensureCanWrite(below) || !world.getBiome(below).is(org.slavicmyths.world.biomes.OverworldBiomeCatalog.DEAD_BOG)) return;
                var state = world.getBlockState(below);
                if (state.isFaceSturdy(world,below,net.minecraft.core.Direction.UP)) { found = true; break; }
                if (!state.isAir() && !state.is(Blocks.WATER)) return;
                supports.put(below, block("stone_mossy_bricks"));
            }
            if (!found) return;
        }
        supports.forEach((pos,state)->world.setBlock(pos,state,2));
        // Structural blocks first; hanging/floor flora require their support to exist.
        for(var e:cells.entrySet()) if (!(e.getValue().getBlock() instanceof DeadBogCaveDecorationBlock))
            world.setBlock(e.getKey(),e.getValue(),2);
        for(var e:cells.entrySet()) if (e.getValue().getBlock() instanceof DeadBogCaveDecorationBlock
                && e.getValue().canSurvive(world,e.getKey())) world.setBlock(e.getKey(),e.getValue(),2);
        placed = true;
    }
}
