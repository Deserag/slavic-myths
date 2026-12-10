package org.slavicmyths.marine.cursedship;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.ships.*;

/** Deterministic encounter-only palette: server collision and client visuals use the same blocks. */
public final class CursedShipHull {
    private static final ShipBuildConfiguration CONFIG = ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.MEDIUM)
            .resize(2, 1).withDecks(2).withCabin(true).withSail(0, 1).withSail(1, 1)
            .withWood("minecraft:dark_oak_planks")
            .withSails(new ShipSailAppearance(DyeColor.GREEN.getId(), 0, List.of()));
    public static ShipBuildConfiguration configuration() { return CONFIG; }

    public static Map<BlockPos, BlockState> decorate(ShipBuildConfiguration config, Map<BlockPos, BlockState> source) {
        var result = new LinkedHashMap<>(source);
        for (var entry : source.entrySet()) {
            BlockPos p = entry.getKey();
            BlockState s = entry.getValue();
            if (s.getBlock() instanceof LanternBlock) {
                result.put(p, Blocks.SOUL_LANTERN.defaultBlockState()
                        .setValue(LanternBlock.HANGING, s.getValue(LanternBlock.HANGING)));
            } else if (p.getY() >= 2 && p.getY() <= 3 && s.is(Blocks.DARK_OAK_PLANKS)
                    && Math.floorMod(p.getX()*13+p.getZ()*7+p.getY(), 5)==0) {
                result.put(p, Blocks.GREEN_TERRACOTTA.defaultBlockState());
            }
        }
        var plan = config.structure();
        int end = config.length()/2;
        for (int z=-end+3; z<=end-3; z++) {
            int side=ShipHullVoxelLayout.halfBeam(plan,z);
            if(side<2)continue;
            for(int sign:new int[]{-1,1}) {
                int x=sign*side;
                BlockPos deck=new BlockPos(x,4,z);
                if(!source.containsKey(deck))continue;
                // Leave three boarding gaps per side, keep walkable deck clear.
                if(Math.floorMod(z+2,7)>1) {
                    BlockState rail=Blocks.DARK_OAK_FENCE.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.FenceBlock.NORTH,true)
                        .setValue(net.minecraft.world.level.block.FenceBlock.SOUTH,true);
                    result.putIfAbsent(deck.above(),rail);
                }
                if(Math.floorMod(z,7)==0) {
                    result.putIfAbsent(deck.above(2),Blocks.SOUL_LANTERN.defaultBlockState());
                }
                if(Math.floorMod(z,5)==0) {
                    BlockPos outer=new BlockPos(x+sign,3,z);
                    result.putIfAbsent(outer,Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                }
            }
        }
        // Open cabin entry remains usable without an interactable moving door.
        result.entrySet().removeIf(e->e.getValue().getBlock() instanceof net.minecraft.world.level.block.DoorBlock);
        return result;
    }

    private CursedShipHull() {}
}
