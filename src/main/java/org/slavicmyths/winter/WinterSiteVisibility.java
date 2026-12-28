package org.slavicmyths.winter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Natural encounters must not create isolated remote map tiles through build tickets.
 * Explicit commands and interrupted saved jobs keep their existing preparation path. */
final class WinterSiteVisibility {
    static boolean ready(ServerLevel world,BlockPos origin,int x0,int x1,int z0,int z1){
        int minX=(origin.getX()+x0)>>4,maxX=(origin.getX()+x1)>>4;
        int minZ=(origin.getZ()+z0)>>4,maxZ=(origin.getZ()+z1)>>4;
        boolean near=false;
        players: for(var player:world.players()){
            if(player.isSpectator())continue;
            // A server-wide square includes corners and chunks outside a client's view.
            // One player must track the entire site, even when several players are nearby.
            var view=player.getChunkTrackingView();
            for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)
                if(!view.contains(x,z))continue players;
            near=true;
            break;
        }
        if(!near)return false;
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)
            if(world.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private WinterSiteVisibility(){}
}
