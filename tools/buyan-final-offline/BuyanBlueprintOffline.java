package org.slavicmyths.buyan;

import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.fml.loading.LoadingModList;

/** Native blueprint parsing and voxel collision only. No level or game loop. */
public final class BuyanBlueprintOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
        var plan = BuyanGateTemple.blueprint();
        need(plan.size() >= 6000, "complete blueprint");
        for (var entry : plan.entrySet()) {
            BlockPos pos = entry.getKey();
            need(BuyanGateTemple.inside(pos.getX(), pos.getZ()), "footprint");
            need(pos.getY() >= 0 && pos.getY() <= 33, "vertical bounds");
            need(!entry.getValue().isAir(), "authored solid material");
        }
        int accessible = 0;
        for (int x = -2; x <= 2; x++) for (int y = 2; y <= 7; y++) {
            var body = Shapes.create(new AABB(x + .2, y, .2, x + .8, y + 1.8, .8));
            boolean clear = true;
            for (var entry : plan.entrySet()) {
                BlockPos pos = entry.getKey();
                if (pos.getX() < x - 1 || pos.getX() > x + 1 || pos.getZ() < -1 || pos.getZ() > 1
                        || pos.getY() < y - 1 || pos.getY() > y + 2) continue;
                var collision = entry.getValue().getCollisionShape(EmptyBlockGetter.INSTANCE, pos)
                        .move(pos.getX(), pos.getY(), pos.getZ());
                if (Shapes.joinIsNotEmpty(body, collision, BooleanOp.AND)) { clear = false; break; }
            }
            var floor = plan.get(new BlockPos(x, y - 1, 0));
            if (clear && floor != null && !floor.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) accessible++;
        }
        need(accessible > 0, "gate trigger volume has a standing-space entrance");
        need(!BuyanGateTemple.plaza(0, 0).isAir(), "saved plaza center");
        System.out.println("Buyan native blueprint offline PASS: " + checks + " assertions, "
                + plan.size() + " blocks, " + accessible + " gate positions; worlds launched: 0");
    }
}
