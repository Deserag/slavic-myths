package org.slavicmyths.trophy;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Propagate the actual harvesting decision to an anchor removed by another trophy cell. */
public final class TrophyHarvest {
 private record Harvest(Player player, ItemStack tool, boolean allowed) {}
 private static final ThreadLocal<Harvest> CURRENT = new ThreadLocal<>();
 private TrophyHarvest() {}
 public static boolean duringPlayerBreak(Player player, boolean willHarvest, BooleanSupplier remove) {
  Harvest previous = CURRENT.get();
  CURRENT.set(new Harvest(player, player == null ? ItemStack.EMPTY : player.getMainHandItem().copy(), player != null && !player.isCreative() && willHarvest));
  try { return remove.getAsBoolean(); }
  finally { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
 }
 public static void removeAnchor(Level world, BlockPos pos) {
  Harvest harvest = CURRENT.get();
  if (harvest == null) { world.destroyBlock(pos,true); return; }
  var state = world.getBlockState(pos);
  var tile = world.getBlockEntity(pos);
  if (world.destroyBlock(pos,false) && harvest.allowed() && harvest.tool().isCorrectToolForDrops(state))
   Block.dropResources(state,world,pos,tile,harvest.player(),harvest.tool());
 }
}
