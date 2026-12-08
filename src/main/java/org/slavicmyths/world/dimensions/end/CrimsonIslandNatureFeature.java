package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class CrimsonIslandNatureFeature extends Feature<NoneFeatureConfiguration> {
    public CrimsonIslandNatureFeature() {super(NoneFeatureConfiguration.CODEC);}
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area=EndNaturePlacement.area(context,EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO);
        if(area==null||!(area.plan() instanceof CrimsonArchipelagoProfile.Plan plan)) return false;
        var world=area.world();
        boolean placed=false;
        for(var p:CrimsonPlantLayout.forChunk(plan,area.x(),area.z())) {
            for(int x=Math.max(area.x(),p.x()-p.radius());x<=Math.min(area.x()+15,p.x()+p.radius());x++)
                for(int z=Math.max(area.z(),p.z()-p.radius());z<=Math.min(area.z()+15,p.z()+p.radius());z++) {
                    var c=plan.columnAt(x,z).orElse(null);
                    if(c==null) continue;
                    // Fill the small slope gap under a wide flower stem, but never replace terrain.
                    if(p.kind()==CrimsonPlantLayout.Kind.BLOOM&&Math.abs(x-p.x())<=1&&Math.abs(z-p.z())<=1&&c.topY()<p.y()-1)
                        for(int y=c.topY()+1;y<p.y();y++) placed|=EndNaturePlacement.placeIfAir(world,new BlockPos(x,y,z),CrimsonIslandBlocks.STEM.get().defaultBlockState());
                    for(int y=Math.max(p.y(),c.topY()+1);y<=p.y()+p.height()+3;y++) {
                        var part=p.partAt(x,y,z);
                        if(part==null) continue;
                        BlockState state=switch(part) {
                            case STEM -> CrimsonIslandBlocks.STEM.get().defaultBlockState();
                            case PETAL -> CrimsonIslandBlocks.PETAL.get().defaultBlockState();
                            case HEART -> CrimsonIslandBlocks.HEART.get().defaultBlockState();
                            case CORAL -> CrimsonIslandBlocks.CORAL.get().defaultBlockState();
                        };
                        placed|=EndNaturePlacement.placeIfAir(world,new BlockPos(x,y,z),state);
                    }
                }
        }
        long seed=plan.region().seed();
        for(int x=area.x();x<area.x()+16;x++) for(int z=area.z();z<area.z()+16;z++) {
            var c=plan.columnAt(x,z).orElse(null);
            if(c==null) continue;
            var floor=new BlockPos(x,c.topY(),z);
            if(!CrimsonIslandBlocks.substrate(world.getBlockState(floor))) continue;
            double n=DeterministicNoise.sample(seed^0x45A1B3L,x,z,1);
            BlockState state=n>0.88D?CrimsonIslandBlocks.FLOWER.get().defaultBlockState():n>0.42D?CrimsonIslandBlocks.GRASS.get().defaultBlockState():null;
            if(state!=null) placed|=EndNaturePlacement.placeIfAir(world,floor.above(),state);
        }
        return placed;
    }
}
