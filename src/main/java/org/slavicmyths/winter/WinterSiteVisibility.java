package org.slavicmyths.winter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Natural encounters must not create isolated remote map tiles through build tickets.
 * Explicit commands and interrupted saved jobs keep their existing preparation path. */
final class WinterSiteVisibility {
    static boolean ready(ServerLevel world,BlockPos origin,int x0,int x1,int z0,int z1){
        int minX=(origin.getX()+x0)>>4,maxX=(origin.getX()+x1)>>4;
        int minZ=(origin.getZ()+z0)>>4,maxZ=(origin.getZ()+z1)>>4;
        int radius=Math.max(2,world.getServer().getPlayerList().getViewDistance()-1);
        boolean near=false;
        for(var player:world.players()){
            if(player.isSpectator())continue;
            var at=player.chunkPosition();
            if(Math.max(Math.abs(at.x-minX),Math.abs(at.x-maxX))<=radius&&
               Math.max(Math.abs(at.z-minZ),Math.abs(at.z-maxZ))<=radius){near=true;break;}
        }
        if(!near)return false;
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)
            if(world.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private WinterSiteVisibility(){}
}
