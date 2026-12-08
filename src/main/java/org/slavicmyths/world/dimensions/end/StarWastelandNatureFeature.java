package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class StarWastelandNatureFeature extends Feature<NoneFeatureConfiguration> {
    public StarWastelandNatureFeature() { super(NoneFeatureConfiguration.CODEC); }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var area=EndNaturePlacement.area(context,EndRegionLayout.Kind.STAR_WASTELAND);
        if(area==null || !(area.plan() instanceof StarWastelandProfile.Plan plan)) return false;
        var world=area.world();
        long seed=plan.region().seed();
        boolean placed=false;
        for(int x=area.x();x<area.x()+16;x++) for(int z=area.z();z<area.z()+16;z++) {
            var c=plan.columnAt(x,z).orElse(null);
            if(c==null) continue;
            var top=new BlockPos(x,c.topY(),z);
            if(StarWastelandBlocks.substrate(world.getBlockState(top))) {
                var dec=StarWastelandRules.decoration(seed,x,z);
                if(dec==StarWastelandRules.Decoration.CRYSTAL) {
                    var rock=StarWastelandBlocks.SLATE.get().defaultBlockState();
                    int height=StarWastelandRules.crystalHeight(seed,x,z);
                    BlockPos last=top;
                    for(int i=1;i<height;i++) {
                        if(!EndNaturePlacement.placeIfAir(world,top.above(i),rock)) break;
                        last=top.above(i); placed=true;
                    }
                    placed|=EndNaturePlacement.placeIfAir(world,last.above(),StarWastelandBlocks.GROWTH.get().defaultBlockState());
                } else {
                    BlockState state=switch(dec) {
                        case GRASS -> StarWastelandBlocks.GRASS.get().defaultBlockState();
                        case FLOWER -> StarWastelandBlocks.FLOWER.get().defaultBlockState();
                        case MUSHROOM -> ForgottenLandBlocks.MUSHROOM.get().defaultBlockState();
                        default -> null;
                    };
                    if(state!=null) placed|=EndNaturePlacement.placeIfAir(world,top.above(),state);
                }
            }
            for(int y=c.bottomY();y<c.topY();y++) {
                if(!c.solid(y)) continue;
                boolean floor=!c.solid(y+1), ceiling=!c.solid(y-1);
                if(!floor&&!ceiling) continue;
                var support=new BlockPos(x,y,z);
                if(!world.getBlockState(support).is(StarWastelandBlocks.material(StarWastelandRules.material(seed,c.topY()-y,x,y,z)).getBlock())) continue;
                if(floor&&StarWastelandRules.caveCrystal(seed,x,y,z))
                    placed|=EndNaturePlacement.placeIfAir(world,support.above(),StarWastelandBlocks.GROWTH.get().defaultBlockState());
                if(ceiling) {
                    int length=StarWastelandRules.vineLength(seed,x,y,z);
                    for(int i=1;i<=length;i++) {
                        if(c.solid(y-i)||!EndNaturePlacement.placeIfAir(world,support.below(i),ForgottenLandBlocks.VINE.get().defaultBlockState())) break;
                        placed=true;
                    }
                    if(length==0&&StarWastelandRules.caveCrystal(seed,x,y,z))
                        placed|=EndNaturePlacement.placeIfAir(world,support.below(),StarWastelandBlocks.GROWTH.get().defaultBlockState().setValue(SilentStoneGrowthBlock.TIP,Direction.DOWN));
                }
            }
        }
        return placed;
    }
}
