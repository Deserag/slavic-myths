package org.slavicmyths.badlands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.registry.ModTiles;
/** No drops; persistent ownership and expiry prevent one boss from removing another's clay. */
public final class ClayTemporaryBlock extends Block implements EntityBlock {
 public ClayTemporaryBlock(Properties props){super(props);}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ClayTemporaryTile(pos,state);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level w,BlockState state,BlockEntityType<T> type){
  if(w.isClientSide||type!=ModTiles.CLAY_GOLEM_TEMP.get())return null;
  return (level,pos,s,t)->{if(level instanceof ServerLevel server&&t instanceof ClayTemporaryTile clay)clay.expire(server);};
 }
 @Override protected void tick(BlockState state,ServerLevel world,BlockPos pos,RandomSource random){
  if(world.getBlockEntity(pos) instanceof ClayTemporaryTile clay)clay.expire(world);
  else if(world.getBlockState(pos).is(this))world.removeBlock(pos,false);
 }
}
