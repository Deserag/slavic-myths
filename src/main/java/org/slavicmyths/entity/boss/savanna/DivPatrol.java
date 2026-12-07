package org.slavicmyths.entity.boss.savanna;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Transient idle flight patrol and ground roaming, independent of combat aim. */
final class DivPatrol {
    private final Div owner;
    private long roamAt,patrolUntil;
    private Vec3 patrolPoint;
    DivPatrol(Div owner){this.owner=owner;}
    void clear(){patrolPoint=null;}
    void interrupt(){
        if(patrolPoint!=null){patrolPoint=null;owner.setNoGravity(false);owner.patrolFlying(false);}
    }
    void idle(ServerLevel w,long now){
            if(patrolPoint!=null){if(now>=patrolUntil||owner.position().distanceToSqr(patrolPoint)<2){patrolPoint=null;owner.setNoGravity(false);owner.patrolFlying(false);owner.setDeltaMovement(Vec3.ZERO);}else{owner.face(patrolPoint);owner.fly(patrolPoint,.38);}return;}
            if(now>=roamAt){roamAt=now+240;BlockPos p=owner.blockPosition().offset(owner.getRandom().nextInt(41)-20,0,owner.getRandom().nextInt(41)-20);if(w.hasChunkAt(p)){p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p);if(owner.getRandom().nextBoolean()&&w.canSeeSky(owner.blockPosition())){patrolPoint=Vec3.atBottomCenterOf(p).add(0,10,0);patrolUntil=now+100;}else owner.getNavigation().moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,1);}}return;
    }
}
