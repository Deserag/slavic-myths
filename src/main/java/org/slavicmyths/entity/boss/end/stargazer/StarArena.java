package org.slavicmyths.entity.boss.end.stargazer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Bounded, loaded, walkable destinations. Never forces chunk loads or chooses void positions. */
public final class StarArena {
    public static boolean safe(ServerLevel w,Entity e,Vec3 p,BlockPos center){
        Vec3 d=p.subtract(Vec3.atBottomCenterOf(center));if(d.horizontalDistanceSqr()>17*17||Math.abs(d.y)>1.1)return false;
        var box=e.getBoundingBox().move(p.subtract(e.position()));
        var lo=BlockPos.containing(box.minX,box.minY-1,box.minZ);var hi=BlockPos.containing(box.maxX,box.maxY,box.maxZ);
        for(int x=lo.getX();x<=hi.getX();x++)for(int z=lo.getZ();z<=hi.getZ();z++){
            var below=new BlockPos(x,lo.getY(),z);
            if(!w.hasChunkAt(below)||!w.getBlockState(below).isFaceSturdy(w,below,Direction.UP))return false;
        }
        return w.getWorldBorder().isWithinBounds(BlockPos.containing(p))&&w.noCollision(e,box);
    }
    private StarArena(){}
}
