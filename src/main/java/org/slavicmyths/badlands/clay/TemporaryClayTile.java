package org.slavicmyths.badlands.clay;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
/** Persistent ownership and absolute expiry; never restores or overwrites player blocks. */
public final class TemporaryClayTile extends BlockEntity {
 private UUID owner;
 private long expires;
 public TemporaryClayTile(BlockPos p,BlockState s){super(ClayContent.TILE.get(),p,s);}
 public void bind(UUID id,long end){owner=id;expires=end;setChanged();}
 public boolean belongs(UUID id){return id.equals(owner);}
 public void tick(ServerLevel w){
  if(owner==null||w.getGameTime()>=expires||!(w.getEntity(owner) instanceof ClayIvanushka boss)||!boss.isAlive()){
   if(w.getBlockEntity(worldPosition)==this)w.removeBlock(worldPosition,false);
  }
 }
 @Override protected void saveAdditional(CompoundTag n,HolderLookup.Provider lookup){super.saveAdditional(n,lookup);if(owner!=null)n.putUUID("ClayOwner",owner);n.putLong("Expires",expires);}
 @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider lookup){super.loadAdditional(n,lookup);owner=n.hasUUID("ClayOwner")?n.getUUID("ClayOwner"):null;expires=n.getLong("Expires");}
}
