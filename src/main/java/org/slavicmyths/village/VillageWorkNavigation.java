package org.slavicmyths.village;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.CropBlock;

/** Native bounded work target scan, path probes and line-of-sight admission.
 * The behavior retains task selection and storage/workstation transaction ownership.
 */
final class VillageWorkNavigation {
    private BlockPos approach,lastReachable;
    BlockPos approach(){return approach;}
    boolean lastReachable(BlockPos p){return p.equals(lastReachable);}
    static boolean close(Villager v,BlockPos p){if(v.distanceToSqr(p.getCenter())>WorkLimits.INTERACTION_DISTANCE_SQUARED)return false;
        var hit=v.level().clip(new net.minecraft.world.level.ClipContext(v.getEyePosition(),p.getCenter(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,v));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||hit.getBlockPos().equals(p);
    }
    boolean reachable(Villager v,BlockPos p){VillageWork.state(v).pathRequests++;var path=v.getNavigation().createPath(p,v.level().getBlockState(p).getBlock() instanceof CropBlock?0:1);boolean valid=path!=null&&path.canReach()&&path.getEndNode()!=null;if(valid){lastReachable=p;approach=path.getEndNode().asBlockPos();}return valid;}
    static boolean validJob(ServerLevel level,Villager v,BlockPos anchor){if(!level.hasChunkAt(anchor))return false;var poi=level.getPoiManager().getType(anchor);return poi.isPresent()&&v.getVillagerData().getProfession().heldJobSite().test(poi.get());}
    interface BlockTest {boolean test(BlockPos p,net.minecraft.world.level.block.state.BlockState s);}
    /** Bounded slice of anchored field/shore; 768 loaded positions per cooled attempt, staggered by UUID. */
    BlockPos findBlock(ServerLevel level,Villager v,BlockPos anchor,int radius,BlockTest predicate){WorkState s=VillageWork.state(v);s.searches++;int side=radius*2+1,total=side*side*3;
        for(BlockPos p:BlockPos.betweenClosed(v.blockPosition().offset(-3,-1,-3),v.blockPosition().offset(3,1,3)))if(p.distSqr(anchor)<=radius*radius&&level.hasChunkAt(p)&&predicate.test(p,level.getBlockState(p))&&reachable(v,p))return p.immutable();
        if(s.scanCursor==0)s.scanCursor=Math.floorMod(v.getUUID().hashCode(),total);
        for(int n=0;n<768;n++){int i=s.scanCursor++%total;BlockPos p=anchor.offset(i%side-radius,i/(side*side)-1,i/side%side-radius);
            if(level.hasChunkAt(p)&&predicate.test(p,level.getBlockState(p))&&reachable(v,p))return p;}return null;
    }
    static boolean fishingSpot(ServerLevel level,BlockPos p){if(!level.getBlockState(p).isAir()||!level.getBlockState(p.below()).isSolid())return false;for(Direction d:Direction.Plane.HORIZONTAL){BlockPos q=p.relative(d);if(level.hasChunkAt(q)&&(level.getFluidState(q).is(FluidTags.WATER)||level.getFluidState(q.below()).is(FluidTags.WATER)))return true;}return false;}
}
