package org.slavicmyths.entity.boss.nether.cinder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.slavicmyths.blackcinder.CinderContent.Kind;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob.Action;
import net.minecraft.world.phys.Vec3;

/** Original spatial admission checks; no changes to chunk bounds or floor search. */
final class CinderMovement {
 private CinderMovement(){}
 static boolean safe(CinderMob owner,Vec3 p,boolean ground){var b=BlockPos.containing(p);var box=owner.getBoundingBox().move(p.subtract(owner.position()));for(int cx=net.minecraft.util.Mth.floor(box.minX)>>4;cx<=(net.minecraft.util.Mth.floor(box.maxX)>>4);cx++)for(int cz=net.minecraft.util.Mth.floor(box.minZ)>>4;cz<=(net.minecraft.util.Mth.floor(box.maxZ)>>4);cz++)if(!owner.level().hasChunk(cx,cz))return false;return owner.level().getWorldBorder().isWithinBounds(b)&&owner.level().getFluidState(b).isEmpty()&&owner.level().noCollision(owner,box)&&(!ground||owner.level().getBlockState(b.below()).isFaceSturdy(owner.level(),b.below(),Direction.UP));}
 static double floorY(CinderMob owner,BlockPos home){var base=owner.blockPosition();for(int d=0;d<12;d++){var q=base.below(d);if(owner.level().getBlockState(q.below()).isFaceSturdy(owner.level(),q.below(),Direction.UP))return q.getY();}return home!=null?home.getY():owner.getY();}
 static boolean pathClear(CinderMob owner,Vec3 p){for(int step=1;step<=10;step++)if(!safe(owner,owner.position().lerp(p,step/10.0),false))return false;return true;}
 static void idleFlight(CinderMob owner,BlockPos home){
  if(owner.flying()){
   owner.setNoGravity(true);
   if(owner.action()==Action.IDLE && owner.getTarget()==null&&owner.tickCount%60==0){var p=owner.position().add(owner.getRandom().nextDouble()*6-3,owner.getRandom().nextDouble()*2-1,owner.getRandom().nextDouble()*6-3);if(safe(owner,p,false))owner.getMoveControl().setWantedPosition(p.x,p.y,p.z,.5);}
   // A boss remains close to the arena floor rather than drifting out of reach.
   if(owner.kind==Kind.ZHARENITSA&&home!=null&&owner.getY()>home.getY()+3)owner.setDeltaMovement(owner.getDeltaMovement().add(0,-.08,0));
  }
 }
}
