package org.slavicmyths.entity.boss.sisters.combat;

import java.util.UUID;
import java.util.function.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.ViyBoss;

/** Transient held-player owner; preserves acquisition, forced look, release and hit order. */
public final class ViyHold {
    private UUID heldPlayer;
    @FunctionalInterface public interface Facing {boolean test(LivingEntity target,double reach);}
    public boolean holds(UUID id){return heldPlayer!=null&&heldPlayer.equals(id);}
    public boolean holding(){return heldPlayer!=null;}
    public void clear(){if(heldPlayer!=null)heldPlayer=null;}
    public void reachAndHold(ViyBoss boss,ServerLevel world,Predicate<LivingEntity> valid,Facing facing){
        if(heldPlayer!=null)return;
        for(ServerPlayer p:world.getEntitiesOfClass(ServerPlayer.class,boss.getBoundingBox().inflate(5,3,5),valid::test)){
            if(!facing.test(p,5)||p.isBlocking()||!boss.getSensing().hasLineOfSight(p)||!org.slavicmyths.combat.CombatTargeting.canControl(boss,p))continue;
            heldPlayer=p.getUUID();
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,76,6,false,false,false));
            break;
        }
    }
    public ServerPlayer captive(ServerLevel world,Predicate<LivingEntity> valid){
        if(heldPlayer==null)return null;
        ServerPlayer p=world.getServer().getPlayerList().getPlayer(heldPlayer);
        return p!=null&&p.level()==world&&valid.test(p)?p:null;
    }
    public void maintainHold(ViyBoss boss,ServerLevel world,int frame,Predicate<LivingEntity> valid,Consumer<ServerPlayer> curse){
        ServerPlayer p=captive(world,valid);
        if(p==null){heldPlayer=null;return;}
        Vec3 forward=Vec3.directionFromRotation(0,boss.getYRot()).multiply(1,0,1).normalize();
        Vec3 place=boss.position().add(forward.scale(3.2)).add(0,.2,0);
        Vec3 toEye=ViyGaze.faceCenter(boss).subtract(place.add(0,p.getEyeHeight(),0));
        float yaw=(float)(-Math.toDegrees(Math.atan2(toEye.x,toEye.z)));
        float pitch=(float)(-Math.toDegrees(Math.atan2(toEye.y,Math.sqrt(toEye.x*toEye.x+toEye.z*toEye.z))));
        if(!world.hasChunkAt(net.minecraft.core.BlockPos.containing(place))||!world.noCollision(p,p.getBoundingBox().move(place.subtract(p.position())))||!boss.getSensing().hasLineOfSight(p)){heldPlayer=null;return;}
        if(frame%5==0)p.connection.teleport(place.x,place.y,place.z,yaw,pitch);
        p.setDeltaMovement(Vec3.ZERO);
        if(frame==64)curse.accept(p);
        if(frame==76){
            p.hurt(boss.damageSources().mobAttack(boss),14F);
            p.push(forward.x*.85,.28,forward.z*.85);
            heldPlayer=null;
        }
    }
}
