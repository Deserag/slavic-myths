package org.slavicmyths.entity.boss.savanna;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.savanna.Div.*;

/** Native attack timeline and its transient aim/capture state. */
final class DivAttackExecution {
    private final Div owner;
    private UUID grabbed;
    private Vec3 aim=Vec3.ZERO,flightOrigin=Vec3.ZERO;
    DivAttackExecution(Div owner){this.owner=owner;}
    void begin(int a,LivingEntity t){aim=t.position();flightOrigin=owner.position();if(a!=TAIL)owner.face(aim);}
    void clearCapture(){grabbed=null;}
    void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){int a=owner.action(),n=owner.actionAge()+1;owner.attackAge(n);if(t==null){owner.finish();return;}if(n<=8&&a!=TAIL&&a!=FATE){aim=t.position();owner.face(aim);}switch(a){
        case CLAW->{if(n==13)owner.area(xs,7,.2,1,24,false,.8);}
        case DOUBLE->{if(n==13||n==26)owner.area(xs,7,.1,1,16,false,.4);}
        case WING->{if(n==18)owner.area(xs,10,-.3,1,28,false,2);}
        case TAIL->{if(n==15)owner.area(xs,9,-1,-.15,30,false,1.5);}
        case CURSED_CLAW->{if(n==15)owner.area(xs,7,.1,1,26,true,1);}
        case FEATHER->{if(n==15&&owner.hasLineOfSight(t))owner.shoot(t,1,20,true);}
        case FAN->{if(n==19&&owner.hasLineOfSight(t))owner.shoot(t,7,14,false);}
        case SCREAM->{if(n>=18&&n<=32&&n%4==2)owner.ring(w,owner.position().add(0,2,0),(n-14)*1.25);if(n==24)owner.area(xs,24,.25,1,24,true,1);}
        case GAZE->{if(n>=12&&n<28&&n%4==0)owner.particleLine(w,owner.mouth(),aim.add(0,1,0));if(n==28){Vec3 origin=owner.mouth(),end=aim.add(0,1,0);HitResult block=w.clip(new ClipContext(origin,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));Vec3 limit=block.getType()==HitResult.Type.MISS?end:block.getLocation();owner.particleLine(w,origin,limit);for(LivingEntity x:xs)if(owner.inRange(x,42)&&x.getBoundingBox().inflate(.6).clip(origin,limit).isPresent())owner.hit(x,28,false,0);}}
        case GROUND->{if(n==18){owner.groundAttack(w,aim);}}
        case GRAB->{if(n==20&&owner.inRange(t,6)&&owner.hasLineOfSight(t))grabbed=t.getUUID();if(grabbed!=null&&n>=20&&n<48){owner.fly(flightOrigin.add(0,3,0),.35);Vec3 p=owner.position().add(owner.front().scale(2.4)).add(0,3.8,0);if(w.noCollision(t,t.getBoundingBox().move(p.subtract(t.position())))){t.teleportTo(p.x,p.y,p.z);t.setDeltaMovement(Vec3.ZERO);t.fallDistance=0;}else grabbed=null;}if(n==48&&grabbed!=null){owner.hit(t,28,false,0);t.setDeltaMovement(owner.front().scale(1.15).add(0,.35,0));t.hurtMarked=true;grabbed=null;}if(n>=48)owner.fly(flightOrigin,.45);}
        case DIVE->{if(n<=28)owner.fly(flightOrigin.add(0,7,0),.55);if(n==28){aim=t.position();owner.face(aim);}if(n>=29&&n<=55){owner.fly(aim,.95);if(n==55||owner.position().distanceToSqr(aim)<2.25){owner.area(xs,8,-1,1,32,false,1.5);owner.ring(w,owner.position(),5);owner.attackAge(56);}}if(n>=56){BlockPos p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,owner.blockPosition());owner.fly(Vec3.atBottomCenterOf(p),.5);}}
        default->{}
    }if(n>=duration(a))owner.finish();}
}
