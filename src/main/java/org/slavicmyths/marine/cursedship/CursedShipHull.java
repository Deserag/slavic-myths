package org.slavicmyths.marine.cursedship;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.ships.*;

/** Encounter-only decoration of the two-deck brigantine; identical on client and server. */
public final class CursedShipHull {
    private static final ShipBuildConfiguration CONFIG = ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.LARGE)
            .resize(0, 1).withDecks(1).withSail(0, 2).withSail(1, 2)
            .withWood("minecraft:dark_oak_planks")
            .withSails(new ShipSailAppearance(DyeColor.GRAY.getId(), 0, List.of()));
    public static ShipBuildConfiguration configuration() { return CONFIG; }

    public static Map<BlockPos, BlockState> decorate(ShipBuildConfiguration config, Map<BlockPos, BlockState> source) {
        var result = new LinkedHashMap<>(source);
        // Keep old medium configurations safe if one is still being rendered during a reload.
        if (config.shipClass() != ShipSectionPlan.ShipClass.LARGE) return result;
        var plan = config.structure();
        int end = config.length()/2;
        for (var entry : source.entrySet()) {
            BlockPos p = entry.getKey();
            BlockState s = entry.getValue();
            int y = p.getY(), z = p.getZ(), x = p.getX();
            int side = ShipHullVoxelLayout.halfBeam(plan,z)-1;
            if (s.getBlock() instanceof LanternBlock) {
                result.put(p, Blocks.SOUL_LANTERN.defaultBlockState()
                        .setValue(LanternBlock.HANGING,s.getValue(LanternBlock.HANGING)));
            } else if (s.getBlock() instanceof FenceBlock) {
                // A detached hull cannot ask the actual world to connect fences.
                // Solid timber bulwarks avoid disconnected and floating posts.
                result.put(p, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            } else if (s.is(Blocks.GLASS)) {
                result.put(p,Blocks.CYAN_STAINED_GLASS.defaultBlockState());
            } else if (side >= 2 && Math.abs(x) == side && y >= 2 && y <= 11
                    && s.is(Blocks.DARK_OAK_PLANKS)) {
                if (y == 6 || y == 9) result.put(p,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                else if (Math.floorMod(z,6)==0) result.put(p,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
                else if (y <= 4 && Math.floorMod(z*7+x*3+y,11)==0)
                    result.put(p,Blocks.DARK_PRISMARINE.defaultBlockState());
            }
        }
        // Layered ribs and dark metal gunport trim, attached to real hull cells.
        for(int z=-end+5;z<=end-5;z++) {
            int side=ShipHullVoxelLayout.halfBeam(plan,z)-1;
            if(side<3)continue;
            for(int sign:new int[]{-1,1}) {
                int x=sign*side;
                if(Math.floorMod(z,6)==0) {
                    for(int y=3;y<=9;y++) if(source.containsKey(new BlockPos(x,y,z)))
                        result.putIfAbsent(new BlockPos(x+sign,y,z),y==6||y==9
                                ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                                : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
                    if(source.containsKey(new BlockPos(x,11,z)))
                        result.putIfAbsent(new BlockPos(x,12,z),Blocks.SOUL_LANTERN.defaultBlockState());
                }
                if(Math.floorMod(z,9)==2 && source.containsKey(new BlockPos(x,4,z))) {
                    var vine=Blocks.VINE.defaultBlockState().setValue(sign>0?VineBlock.WEST:VineBlock.EAST,true);
                    result.putIfAbsent(new BlockPos(x+sign,4,z),vine);
                    if(source.containsKey(new BlockPos(x,3,z)))result.putIfAbsent(new BlockPos(x+sign,3,z),vine);
                }
                // Boarding gaps in the weather-deck bulwark, not arbitrary fences.
                if(Math.abs(z)==8 && source.containsKey(new BlockPos(x,10,z))) {
                    result.remove(new BlockPos(x,11,z));
                    for(int y=2;y<=10;y++)
                        result.putIfAbsent(new BlockPos(x+sign,y,z),Blocks.LADDER.defaultBlockState()
                                .setValue(LadderBlock.FACING,sign>0?Direction.EAST:Direction.WEST));
                }
            }
        }
        // A bone figurehead below the existing bowsprit and paired soul lights.
        for(int z=end-4;z<=end+3;z++) {
            if(source.containsKey(new BlockPos(0,9,z)))
                result.putIfAbsent(new BlockPos(0,10,z),Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z));
        }
        for(int sign:new int[]{-1,1}) {
            BlockPos p=new BlockPos(sign,8,end);
            if(source.containsKey(new BlockPos(0,8,end)))result.putIfAbsent(p,Blocks.BONE_BLOCK.defaultBlockState());
        }
        BlockPos tip=new BlockPos(0,8,end+5);
        if(source.containsKey(tip)) {
            result.putIfAbsent(tip.below(),Blocks.CHAIN.defaultBlockState());
            result.putIfAbsent(tip.below(2),Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        }
        // Dark pennants rooted in the existing masts; no floating fence stubs.
        for(int mast=0;mast<plan.mastPositions().size();mast++){
            int z=plan.mastPositions().get(mast), y=ShipHullVoxelLayout.sailTop(plan,plan.sailTiers().get(mast))+1;
            result.putIfAbsent(new BlockPos(0,y,z),Blocks.DARK_OAK_LOG.defaultBlockState());
            for(int i=1;i<=3;i++)result.putIfAbsent(new BlockPos(0,y,z-i),Blocks.BLACK_WOOL.defaultBlockState());
            result.putIfAbsent(new BlockPos(0,y-1,z-1),Blocks.GRAY_WOOL.defaultBlockState());
        }
        result.entrySet().removeIf(e->e.getValue().getBlock() instanceof DoorBlock);
        return result;
    }

    private CursedShipHull() {}
}
