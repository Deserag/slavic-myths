package org.slavicmyths.badlands;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.slavicmyths.badlands.light.BadlandsLights;

public final class StructureBossSpawn {
    public static boolean air(ServerLevel w,BlockPos p){
        var s=w.getBlockState(p);
        return (s.isAir()||s.is(BadlandsLights.NODE.get()))&&w.getFluidState(p).isEmpty();
    }
    public static boolean place(ServerLevel w,Mob mob,BlockPos center,int radius){
        for(int r=0;r<=radius;r+=2)for(int dx=-r;dx<=r;dx+=2)for(int dz=-r;dz<=r;dz+=2){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            BlockPos p=center.offset(dx,0,dz);
            mob.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,180,0);
            AABB b=mob.getBoundingBox();
            if(b.minY<w.getMinBuildHeight()||b.maxY>=w.getMaxBuildHeight())continue;
            boolean loaded=true;
            for(int x=(int)Math.floor(b.minX)>>4;x<=(int)Math.floor(b.maxX)>>4;x++)
                for(int z=(int)Math.floor(b.minZ)>>4;z<=(int)Math.floor(b.maxZ)>>4;z++)
                    if(!w.hasChunk(x,z))loaded=false;
            if(!loaded||!air(w,p)||!air(w,p.above())||!w.getBlockState(p.below()).isSolidRender(w,p.below()))continue;
            if(w.noCollision(mob))return true;
        }
        return false;
    }
    private StructureBossSpawn(){}
}
