package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.wood.WoodlandGrower;

public final class GroveSaplingBlock extends SaplingBlock {
    public GroveSaplingBlock(String species) {
        super(WoodlandGrower.create(species),BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING));
    }
    @Override protected boolean mayPlaceOn(BlockState state,BlockGetter world,BlockPos pos) {
        return CelestialGroveBlocks.substrate(state)||super.mayPlaceOn(state,world,pos);
    }
    @Override protected void randomTick(BlockState state,ServerLevel world,BlockPos pos,RandomSource random) {
        if(world.dimension().equals(Level.END)&&CelestialGroveBlocks.substrate(world.getBlockState(pos.below()))) {
            if(random.nextInt(7)==0) advanceTree(world,pos,state,random);
        } else super.randomTick(state,world,pos,random);
    }
}
