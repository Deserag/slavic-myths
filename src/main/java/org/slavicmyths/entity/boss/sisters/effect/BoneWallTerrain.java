package org.slavicmyths.entity.boss.sisters.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Three-block placement transaction and loaded-only cleanup. Native barrier owns timers/removal. */
public final class BoneWallTerrain {
    private BoneWallTerrain(){}
    public static boolean place(ServerLevel world,BlockPos base) {
        for (int y = 0; y < 3; y++) {
            BlockPos pos = base.above(y);
            if (world.isOutsideBuildHeight(pos) || !world.hasChunkAt(pos) || !world.getBlockState(pos).isAir()) return false;
            if (!world.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(.12), LivingEntity::isAlive).isEmpty()) return false;
        }
        for (int y = 0; y < 3; y++) {
            if (!world.setBlock(base.above(y), Blocks.BONE_BLOCK.defaultBlockState(), 3)) {
                for (int undo = 0; undo < y; undo++) world.removeBlock(base.above(undo), false);
                return false;
            }
        }
        return true;
    }
    public static void clear(ServerLevel world,BlockPos base){
        for (int y = 0; y < 3; y++) {
            BlockPos pos = base.above(y);
            if (world.hasChunkAt(pos) && world.getBlockState(pos).is(Blocks.BONE_BLOCK)) world.removeBlock(pos, false);
        }
    }
}
