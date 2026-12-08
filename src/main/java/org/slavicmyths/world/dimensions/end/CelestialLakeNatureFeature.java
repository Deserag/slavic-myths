package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class CelestialLakeNatureFeature extends Feature<NoneFeatureConfiguration> {
    public CelestialLakeNatureFeature() { super(NoneFeatureConfiguration.CODEC); }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area=EndNaturePlacement.area(context,EndRegionLayout.Kind.CELESTIAL_LAKES);
        if(area==null||!(area.plan() instanceof CelestialLakesProfile.Plan plan)) return false;
        var world=area.world();
        long seed=plan.region().seed();
        boolean placed=false;
        for(int x=area.x();x<area.x()+16;x++) for(int z=area.z();z<area.z()+16;z++) {
            var c=plan.columnAt(x,z).orElse(null);
            if(c==null||c.cascade()||plan.spillwayAt(x,z)) continue;
            var floor=new BlockPos(x,c.topY(),z);
            var pos=floor.above();
            if(!CelestialLakeBlocks.substrate(world.getBlockState(floor))) continue;
            double n=DeterministicNoise.sample(seed^0x5639AC81L,x,z,1);
            if(c.hasLake()) {
                if(c.lakeLevel()-c.topY()<2||n<0.72D) continue;
                var state=CelestialLakeBlocks.WATERGRASS.get().defaultBlockState();
                if(!world.isOutsideBuildHeight(pos)&&world.ensureCanWrite(pos)&&world.getBlockState(pos).is(Blocks.WATER)
                    &&world.getFluidState(pos).isSource()&&state.canSurvive(world,pos)) placed|=world.setBlock(pos,state,2);
            } else {
                if(!world.getBlockState(floor).is(CelestialLakeBlocks.MOSS.get())) continue;
                BlockState state=n>0.85D?CelestialLakeBlocks.FLOWER.get().defaultBlockState():n>0.35D?CelestialLakeBlocks.REED.get().defaultBlockState():null;
                if(state!=null) placed|=EndNaturePlacement.placeIfAir(world,pos,state);
            }
        }
        return placed;
    }
}
