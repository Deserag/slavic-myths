package org.slavicmyths.badlands.clay;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
public final class TemporaryClayBlock extends Block implements EntityBlock {
 public TemporaryClayBlock(){super(Properties.ofFullCopy(Blocks.TERRACOTTA).strength(.8F,2F).noLootTable());}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new TemporaryClayTile(pos,state);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
  if(level.isClientSide||type!=ClayContent.TILE.get())return null;
  return (w,p,s,t)->{if(w instanceof ServerLevel server&&t instanceof TemporaryClayTile clay)clay.tick(server);};
 }
}
