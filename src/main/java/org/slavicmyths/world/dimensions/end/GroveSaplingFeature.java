package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Native TreeGrower callback: preflight all cells before writing any tree blocks. */
public final class GroveSaplingFeature extends Feature<NoneFeatureConfiguration> {
    private final CelestialTreeLayout.Species species;
    public GroveSaplingFeature(CelestialTreeLayout.Species species) {
        super(NoneFeatureConfiguration.CODEC); this.species=species;
    }
    private record Cell(BlockPos pos,BlockState state) {}
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var world=context.level();
        var origin=context.origin();
        var soil=world.getBlockState(origin.below());
        if(!CelestialGroveBlocks.substrate(soil)&&!soil.is(BlockTags.DIRT)&&!soil.is(net.minecraft.world.level.block.Blocks.FARMLAND)) return false;
        var tree=CelestialTreeLayout.createTree(origin.getX(),origin.getY(),origin.getZ(),species,new SplittableRandom(context.random().nextLong()));
        var cells=new ArrayList<Cell>();
        for(int x=-tree.radius();x<=tree.radius();x++) for(int z=-tree.radius();z<=tree.radius();z++) {
            for(int y=0;y<=tree.height()+5;y++) {
                var pos=origin.offset(x,y,z);
                var part=tree.partAt(pos.getX(),pos.getY(),pos.getZ());
                if(part==CelestialTreeLayout.Part.NONE) continue;
                if(world.isOutsideBuildHeight(pos)||!world.hasChunkAt(pos)) return false;
                if(part==CelestialTreeLayout.Part.ROOT) {
                    if(y!=0||!world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),net.minecraft.core.Direction.UP)) continue;
                }
                if(part==CelestialTreeLayout.Part.LOG&&y==0&&!world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),net.minecraft.core.Direction.UP)) return false;
                if(!world.getBlockState(pos).isAir()) return false;
                cells.add(new Cell(pos,GroveTreeStates.state(tree,part)));
            }
        }
        for(var cell:cells) world.setBlock(cell.pos(),cell.state(),3);
        return !cells.isEmpty();
    }
}
