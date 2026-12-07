package org.slavicmyths.entity.boss.savanna;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.savanna.Polkan.*;

/** Native guard formation, owner membership and charge/strike execution. */
final class PolkanGuardExecution {
    private PolkanGuardExecution(){}
    static void tick(SavannaAnimal g,ServerLevel w){
        if(g.polkanCooldown>0)g.polkanCooldown--;
        if(g.polkanReleased||g.polkanOwner==null||PolkanHerd.get(w).ended(g.polkanOwner)){if(!g.polkanReleased)g.releasePolkan();if(g.tickCount%80==0)g.getNavigation().moveTo(g.getX()+g.getRandom().nextInt(15)-7,g.getY(),g.getZ()+g.getRandom().nextInt(15)-7,1);return;}
        if(!PolkanHerd.get(w).member(g.polkanOwner,g.getUUID(),g.polkanSlot)){g.releasePolkan();return;}
        if(!(w.getEntity(g.polkanOwner) instanceof Polkan leader)||!leader.isAlive()){g.setTarget(null);g.getNavigation().stop();return;}
        List<LivingEntity> xs=leader.candidates(w);
        if(xs.isEmpty()||leader.action()==GUARD){g.setTarget(null);g.polkanStrike(0,false);if((g.tickCount+g.polkanSlot)%12==0){double angle=g.polkanSlot*Math.PI/4,r=leader.action()==GUARD?3:6;g.getNavigation().moveTo(leader.getX()+Math.cos(angle)*r,leader.getY(),leader.getZ()+Math.sin(angle)*r,1.25);}return;}
        if(g.distanceToSqr(leader)>48*48){g.setTarget(null);g.getNavigation().moveTo(leader,1.65);return;}
        LivingEntity t=xs.get(Math.floorMod(g.polkanSlot,xs.size()));g.setTarget(t);g.getLookControl().setLookAt(t,30,30);
        int ticks=g.strikeTicks();if(ticks>0){boolean charge=g.charging();if(ticks==6&&g.distanceToSqr(t)<=9&&g.hasLineOfSight(t)&&leader.hostileTo(t)){if(t.hurt(g.damageSources().mobAttack(g),14+(w.getGameTime()<leader.commandDeadline()?3:0)))t.knockback(charge?1.4:.8,g.getX()-t.getX(),g.getZ()-t.getZ());}if(charge&&ticks>6&&g.onGround()&&!g.horizontalCollision){Vec3 d=flat(t.position().subtract(g.position()));g.setDeltaMovement(d.x*.62,g.getDeltaMovement().y,d.z*.62);}g.polkanStrike(ticks-1,charge&&ticks>1);if(ticks==1)g.polkanCooldown=35;return;}
        double d=g.distanceToSqr(t);if(g.polkanCooldown==0&&g.hasLineOfSight(t)&&(d<9||d<49&&(w.getGameTime()+g.polkanSlot*5)%(w.getGameTime()<leader.commandDeadline()?20:60)==0)){g.getNavigation().stop();g.polkanStrike(12,d>=9);return;}if(g.tickCount%5==0)g.getNavigation().moveTo(t,1.6);
    }
}
