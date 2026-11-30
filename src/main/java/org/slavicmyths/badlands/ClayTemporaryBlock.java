package org.slavicmyths.badlands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
/** No loot; scheduled ticks survive a chunk save. */
public final class ClayTemporaryBlock extends Block {
 public ClayTemporaryBlock(Properties props){super(props);}
 @Override protected void tick(BlockState state,ServerLevel world,BlockPos pos,RandomSource random){if(world.getBlockState(pos).is(this))world.removeBlock(pos,false);}
}
