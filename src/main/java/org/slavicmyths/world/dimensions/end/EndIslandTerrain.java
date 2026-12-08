package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Overlay on native End noise; all three consumers share the identical voxel merge rule. */
public final class EndIslandTerrain {
    public static final int MIN_Y=0,MAX_Y_EXCLUSIVE=128;

    public static NoiseColumn mergeColumn(EndTerrainProfile plan,int x,int z,LevelHeightAccessor height,NoiseColumn nativeColumn) {
        var column=plan.columnAt(x,z).orElse(null);
        if(column==null) return nativeColumn;
        int bottom=Math.max(MIN_Y,height.getMinBuildHeight());
        int top=Math.min(MAX_Y_EXCLUSIVE,height.getMaxBuildHeight());
        if(top<=bottom) return nativeColumn;
        var states=new BlockState[top-bottom];
        for(int y=bottom;y<top;y++) states[y-bottom]=mergeState(plan,column,x,y,z,nativeColumn.getBlock(y));
        return new NoiseColumn(bottom,states);
    }

    /** Height queries see the same merged column as native noise fill (including carved shafts). */
    public static int mergedHeight(NoiseColumn column,LevelHeightAccessor height,Heightmap.Types type) {
        int bottom=Math.max(MIN_Y,height.getMinBuildHeight()),top=Math.min(MAX_Y_EXCLUSIVE,height.getMaxBuildHeight());
        for(int y=top-1;y>=bottom;y--) if(type.isOpaque().test(column.getBlock(y))) return y+1;
        return height.getMinBuildHeight();
    }

    /** Called at RETURN of vanilla doFill, inside the existing chunk section locks. */
    public static void overlay(EndTerrainProfile plan,ChunkAccess chunk) {
        var surface=chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var floor=chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        int startX=chunk.getPos().getMinBlockX(),startZ=chunk.getPos().getMinBlockZ();
        int bottom=Math.max(MIN_Y,chunk.getMinBuildHeight()),top=Math.min(MAX_Y_EXCLUSIVE,chunk.getMaxBuildHeight());
        var pos=new BlockPos.MutableBlockPos();
        for(int x=0;x<16;x++) for(int z=0;z<16;z++) {
            var c=plan.columnAt(startX+x,startZ+z).orElse(null);
            if(c==null) continue; // Absolutely no writes in unowned columns.
            for(int y=Math.max(bottom,c.bottomY());y<Math.min(top,EndTerrainMerge.highest(c)+1);y++) {
                pos.set(startX+x,y,startZ+z);
                var nativeState=chunk.getBlockState(pos);
                var merged=mergeState(plan,c,startX+x,y,startZ+z,nativeState);
                if(merged!=nativeState) {
                    chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x,y&15,z,merged,false);
                    surface.update(x,y,z,merged);
                    floor.update(x,y,z,merged);
                }
                if(c instanceof CelestialLakesProfile.Column lake&&y==lake.lakeLevel()&&(lake.spillLip()||lake.cascade())&&!merged.getFluidState().isEmpty())
                    chunk.markPosForPostprocessing(pos.immutable());
            }
        }
    }

    private static BlockState mergeState(EndTerrainProfile plan,EndTerrainProfile.Column c,int x,int y,int z,BlockState nativeState) {
        return switch(EndTerrainMerge.action(c,y)) {
            case KEEP_NATIVE -> nativeState;
            case CUSTOM_SOLID -> material(plan,c,x,y,z);
            case CARVE_INTERIOR -> Blocks.AIR.defaultBlockState();
            case LAKE_WATER -> Blocks.WATER.defaultBlockState();
            case CASCADE_IF_AIR -> nativeState.isAir()
                ? Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,y==((CelestialLakesProfile.Column)c).lakeLevel()?1:8)
                : nativeState;
        };
    }

    private static BlockState material(EndTerrainProfile plan, EndTerrainProfile.Column column, int x, int y, int z) {
        if (plan.region().kind() == EndRegionLayout.Kind.OBSIDIAN_RIDGES) {
            return ObsidianRidgeMaterials.state(plan.region().seed(), column, x, y, z);
        }
        if (plan.region().kind() == EndRegionLayout.Kind.FORGOTTEN_LANDS) {
            return ForgottenLandBlocks.material(ForgottenLandRules.material(plan.region().seed(), y == column.topY(), x, y, z));
        }
        if (plan.region().kind() == EndRegionLayout.Kind.STAR_WASTELAND) {
            return StarWastelandBlocks.material(StarWastelandRules.material(plan.region().seed(), column.topY()-y, x,y,z));
        }
        if (plan.region().kind() == EndRegionLayout.Kind.CELESTIAL_GROVE) {
            return CelestialGroveMaterials.state(plan.region().seed(), column.topY()-y, x,y,z);
        }
        if (plan.region().kind() == EndRegionLayout.Kind.CELESTIAL_LAKES) {
            var lake=(CelestialLakesProfile.Column)column;
            int depth=lake.topY()-y;
            if(lake.hasLake() && depth<=1) return CelestialLakeBlocks.SEDIMENT.get().defaultBlockState();
            if(depth==0 && !lake.hasLake() && org.slavicmyths.world.terrain.DeterministicNoise.sample(plan.region().seed()^0x1C89D7L,x,z,13)>0.04D) return CelestialLakeBlocks.MOSS.get().defaultBlockState();
            return CelestialLakeBlocks.STONE.get().defaultBlockState();
        }
        if (plan.region().kind() == EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO) {
            int depth=column.topY()-y;
            if(depth==0 && org.slavicmyths.world.terrain.DeterministicNoise.sample(plan.region().seed()^0x93BA4DL,x,z,17)>0.18D) return CrimsonIslandBlocks.MOSS.get().defaultBlockState();
            if(depth<=2) return CrimsonIslandBlocks.SOIL.get().defaultBlockState();
            return CrimsonIslandBlocks.STONE.get().defaultBlockState();
        }
        if (plan.region().kind() == EndRegionLayout.Kind.DEEP_ISLANDS) {
            return DeepIslandMaterials.state(plan.region().seed(),(DeepIslandProfile.Column)column,x,y,z);
        }
        if (y != column.topY()) return SilentIslandBlocks.STONE.get().defaultBlockState();
        return switch (SilentIslandMaterials.surface(plan.region().seed(), x, z)) {
            case STONE -> SilentIslandBlocks.STONE.get().defaultBlockState();
            case SCREE -> SilentIslandBlocks.SCREE.get().defaultBlockState();
            case MOSS -> SilentIslandBlocks.MOSS.get().defaultBlockState();
        };
    }

    private EndIslandTerrain() {}
}
