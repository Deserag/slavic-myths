package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class CelestialGroveNatureFeature extends Feature<NoneFeatureConfiguration> {
    public CelestialGroveNatureFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area=EndNaturePlacement.area(context,EndRegionLayout.Kind.CELESTIAL_GROVE);
        if(area==null||!(area.plan() instanceof CelestialGroveProfile.Plan plan)) return false;
        var world=area.world();
        boolean placed=false;
        var trees=CelestialTreeLayout.forChunk(plan,area.x(),area.z());
        for(var tree:trees) {
            // Clip writes to this chunk; do not load or mutate an adjacent chunk.
            for(int x=Math.max(area.x(),tree.x()-tree.radius());x<=Math.min(area.x()+15,tree.x()+tree.radius());x++) {
                for(int z=Math.max(area.z(),tree.z()-tree.radius());z<=Math.min(area.z()+15,tree.z()+tree.radius());z++) {
                    if(!plan.region().contains(x,z)) continue;
                    var col=plan.columnAt(x,z).orElse(null);
                    for(int y=tree.y()+tree.height()+5;y>=tree.y();y--) {
                        if(col!=null&&col.solid(y)) continue;
                        var part=tree.partAt(x,y,z);
                        if(part==CelestialTreeLayout.Part.ROOT && (col==null || y!=col.topY()+1)) continue;
                        var state=treeState(tree,part);
                        if(state!=null) placed|=EndNaturePlacement.placeIfAir(world,new BlockPos(x,y,z),state);
                    }
                }
            }
        }
        long seed=plan.region().seed();
        for(int x=area.x();x<area.x()+16;x++) for(int z=area.z();z<area.z()+16;z++) {
            var c=plan.columnAt(x,z).orElse(null);
            if(c==null) continue;
            var top=new BlockPos(x,c.topY(),z);
            if(CelestialGroveBlocks.substrate(world.getBlockState(top))) {
                double n=DeterministicNoise.sample(seed^0x498E12L,x,z,1);
                BlockState state=n>0.91D?CelestialGroveBlocks.FLOWER.get().defaultBlockState():
                    n>0.65D?CelestialGroveBlocks.FERN.get().defaultBlockState():
                    n>0.05D?CelestialGroveBlocks.GRASS.get().defaultBlockState():
                    n< -0.94D?ForgottenLandBlocks.MUSHROOM.get().defaultBlockState():null;
                if(state!=null) placed|=EndNaturePlacement.placeIfAir(world,top.above(),state);
            }
            var bottom=new BlockPos(x,c.bottomY(),z);
            if(CelestialGroveBlocks.substrate(world.getBlockState(bottom))) {
                double n=DeterministicNoise.sample(seed^0x96B7E2L,x,z,1);
                int length=n>0.93D?3+Math.floorMod(x+z,6):0;
                for(int i=1;i<=length;i++) {
                    if(!EndNaturePlacement.placeIfAir(world,bottom.below(i),ForgottenLandBlocks.VINE.get().defaultBlockState())) break;
                    placed=true;
                }
            }
        }
        return placed;
    }
    private static BlockState treeState(CelestialTreeLayout.Tree tree,CelestialTreeLayout.Part part) {
        return switch(part) {
            case NONE -> null;
            case LOG -> CelestialGroveBlocks.LOG.get().defaultBlockState();
            case BRANCH_X -> CelestialGroveBlocks.LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X);
            case BRANCH_Z -> CelestialGroveBlocks.LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);
            case ROOT -> CelestialGroveBlocks.ROOT.get().defaultBlockState();
            case TENDRIL -> ForgottenLandBlocks.VINE.get().defaultBlockState();
            case LEAF -> (switch(tree.species()) {
                case GIANT -> CelestialGroveBlocks.GIANT_LEAVES;
                case WILLOW -> CelestialGroveBlocks.WILLOW_LEAVES;
                case SPIRE -> CelestialGroveBlocks.SPIRE_LEAVES;
            }).get().defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
        };
    }
}
