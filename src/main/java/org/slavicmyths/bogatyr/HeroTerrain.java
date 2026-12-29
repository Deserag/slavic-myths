package org.slavicmyths.bogatyr;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.slavicmyths.marinka.YardBlueprint;

/** Only fill dry gaps on gentle slopes. Never excavate to flatten a hill.
 * The authored yard handles its own basement after a separate preflight. */
final class HeroTerrain {
    static boolean clear(ServerLevel w,BlockPos q){
        var b=w.getBlockState(q);
        return (b.isAir()||b.is(Blocks.SHORT_GRASS)||b.is(Blocks.TALL_GRASS)||b.is(Blocks.SNOW)
            ||b.is(Blocks.FERN)||b.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS))
            &&w.getFluidState(q).isEmpty()&&w.getBlockEntity(q)==null;
    }
    static boolean allowed(ServerPlayer p,BlockPos q){
        var w=p.serverLevel();
        return w.hasChunkAt(q)&&w.getWorldBorder().isWithinBounds(q)&&w.mayInteract(p,q)
            &&w.getBlockEntity(q)==null&&w.getFluidState(q).isEmpty()
            &&!NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(w,q,w.getBlockState(q),p)).isCanceled();
    }
    private static boolean ground(ServerLevel w,BlockPos q){
        var b=w.getBlockState(q);
        return b.is(Blocks.GRASS_BLOCK)||b.is(Blocks.DIRT)||b.is(Blocks.STONE)||b.is(Blocks.ANDESITE);
    }
    static boolean inside(int kind,int x,int z){
        return switch(kind){
            case 0 -> x*x+z*z<=900;
            case 1 -> x>=-30&&x<30&&z>=-30&&z<30;
            case 2 -> z>=-32||Math.abs(x)<=7;
            default -> true;
        };
    }
    static int radius(int kind){return kind==3?16:32;}
    static HeroSites.Site survey(ServerPlayer p,int kind,BlockPos at){
        var w=p.serverLevel();
        int r=radius(kind),north=kind==2?50:r;
        int low=Integer.MAX_VALUE,high=Integer.MIN_VALUE;
        List<BlockPos> floors=new ArrayList<>();
        for(int x=-r;x<=r;x++)for(int z=-north;z<=r;z++){
            if(!inside(kind,x,z))continue;
            var col=at.offset(x,0,z);
            if(!w.hasChunkAt(col)||!w.getWorldBorder().isWithinBounds(col))return null;
            int y=w.getHeight(Heightmap.Types.MOTION_BLOCKING,col.getX(),col.getZ())-1;
            var floor=new BlockPos(col.getX(),y,col.getZ());
            if(y<w.getMinBuildHeight()+13||y+20>=w.getMaxBuildHeight()||!ground(w,floor)
                ||!w.mayInteract(p,floor)||w.getBlockEntity(floor)!=null)return null;
            low=Math.min(low,y);high=Math.max(high,y);
            if(high-low>6)return null;
            floors.add(floor);
        }
        var c=new BlockPos(at.getX(),high,at.getZ());
        if(!w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
            new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(c.offset(-r,-8,-north)),
                net.minecraft.world.phys.Vec3.atLowerCornerOf(c.offset(r+1,17,r+1))),
            e->e instanceof net.minecraft.world.entity.player.Player||e.hasCustomName()
                ||e instanceof net.minecraft.world.entity.TamableAnimal a&&a.isTame()).isEmpty())return null;
        var site=new HeroSites.Site(kind,c,p.getUUID());
        for(var floor:floors){
            // Reject player blocks, liquids, overhangs and vegetation taller than grass.
            for(int y=floor.getY()+1;y<=high+16;y++){
                var q=floor.above(y-floor.getY());
                if(!clear(w,q))return null;
                if(y<=high)site.fill.add(q);
                else if(!w.getBlockState(q).isAir())site.clear.add(q);
            }
            if(kind==1||kind==2){
                for(int d=1;d<=(kind==1?3:2);d++){
                    var q=new BlockPos(floor.getX(),high-d,floor.getZ());
                    if(q.getY()<=floor.getY()&&!ground(w,q))return null;
                }
            }
        }
        if(kind==1)for(var cell:YardBlueprint.plan()){
            if(cell.local().getY()>=-2)continue;
            var q=c.offset(cell.local());
            if(!ground(w,q)&&!clear(w,q))return null;
            if(!allowed(p,q))return null;
        }
        for(var q:site.fill)if(!allowed(p,q))return null;
        for(var q:site.clear)if(!allowed(p,q))return null;
        if(kind==0)for(var q:site.court.keySet())if(!allowed(p,q))return null;
        return site;
    }
    private HeroTerrain(){}
}
