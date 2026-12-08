package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class DeepIslandNatureFeature extends Feature<NoneFeatureConfiguration> {
    public DeepIslandNatureFeature() {super(NoneFeatureConfiguration.CODEC);}
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area=EndNaturePlacement.area(context,EndRegionLayout.Kind.DEEP_ISLANDS);
        if(area==null||!(area.plan() instanceof DeepIslandProfile.Plan plan)) return false;
        var world=area.world();
        long seed=plan.region().seed();
        boolean placed=false;
        for(int x=area.x();x<area.x()+16;x++) for(int z=area.z();z<area.z()+16;z++) {
            var c=plan.columnAt(x,z).orElse(null);
            if(c==null||c.entrance()) continue;
            for(int y=c.bottomY();y<=c.topY();y++) {
                if(!c.solid(y)) continue;
                boolean floor=!c.solid(y+1),ceiling=!c.solid(y-1);
                if(!floor&&!ceiling) continue;
                var support=new BlockPos(x,y,z);
                if(!DeepIslandBlocks.substrate(world.getBlockState(support))) continue;
                double n=DeterministicNoise.sample(seed^0x5C18A92L,x+y,z-y,1);
                if(floor) {
                    if(n>0.86D) placed|=EndNaturePlacement.placeIfAir(world,support.above(),DeepIslandBlocks.CRYSTAL.get().defaultBlockState());
                    else if(n>0.50D&&y<c.topY()&&c.hasCave()) placed|=EndNaturePlacement.placeIfAir(world,support.above(),DeepIslandBlocks.BLOOM.get().defaultBlockState());
                }
                if(ceiling) {
                    if(n< -0.88D) {
                        int length=2+Math.floorMod(x+z+y,5);
                        for(int i=1;i<=length&&y-i>=1;i++) {
                            if(c.solid(y-i)||!EndNaturePlacement.placeIfAir(world,support.below(i),DeepIslandBlocks.TENDRIL.get().defaultBlockState())) break;
                            placed=true;
                        }
                    } else if(n>0.90D&&y>1) placed|=EndNaturePlacement.placeIfAir(world,support.below(),DeepIslandBlocks.CRYSTAL.get().defaultBlockState().setValue(SilentStoneGrowthBlock.TIP,Direction.DOWN));
                }
            }
        }
        return placed;
    }
}
