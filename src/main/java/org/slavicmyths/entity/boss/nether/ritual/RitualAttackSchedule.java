package org.slavicmyths.entity.boss.nether.ritual;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.netherboss.NetherBossCombat;
import org.slavicmyths.netherboss.NetherBossSounds;

/** Authoritative persisted cast countdown, aim and resolution guard. Damage remains in NetherBossCombat. */
final class RitualAttackSchedule {
    private final NetherSummonBoss owner;
    private final NetherBossCombat combat;
    private int actionTicks=0,actionCooldown=80;
    private boolean actionResolved;
    private Vec3 attackAim=new Vec3(0,0,1);
    RitualAttackSchedule(NetherSummonBoss owner,NetherBossCombat combat){this.owner=owner;this.combat=combat;}
    int actionTicks(){return actionTicks;}
    void tick(int next){
        if(owner.transitionTicks()>0&&actionTicks==0){owner.getNavigation().stop();return;}
        if(actionTicks>0){
            owner.getNavigation().stop();
            actionTicks--;owner.advanceFrame();
            if(actionTicks==12&&!actionResolved){actionResolved=true;resolveAction();}
            if(actionTicks==0)owner.setAction(0);
            return;
        }
        if(actionCooldown>0){actionCooldown--;if(owner.getTarget()!=null&&owner.action()==0)owner.getNavigation().moveTo(owner.getTarget(),1.0);return;}
        LivingEntity victim=owner.getTarget();
        if(victim==null||!victim.isAlive()||!owner.canAttack(victim)){owner.setTarget(null);actionCooldown=15;return;}
        if(owner.distanceToSqr(victim)>144||!owner.hasLineOfSight(victim)){owner.getNavigation().moveTo(victim,1.15);actionCooldown=10;return;}
        owner.getNavigation().stop();
        owner.getLookControl().setLookAt(victim,30,30);
        owner.setAction(combat.choose());owner.resetFrame();
        attackAim=victim.position().subtract(owner.position()).multiply(1,0,1).normalize();owner.setAim(attackAim);
        actionResolved=false;actionTicks=owner.action()==NetherBossCombat.SPLIT?48:42;actionCooldown=next==3?44:next==2?60:80;
        owner.playSound(NetherBossSounds.cue(owner.isMorova(),"windup"),1.3F,1F);
    }
    private void resolveAction(){combat.resolve(owner.action(),attackAim);}

    void writeTiming(CompoundTag tag){
        tag.putInt("NetherBossActionTicks",actionTicks);
        tag.putInt("NetherBossCooldown",actionCooldown);tag.putBoolean("NetherBossResolved",actionResolved);
    }
    void writeAim(CompoundTag tag){tag.putDouble("AttackAimX",attackAim.x);tag.putDouble("AttackAimZ",attackAim.z);}
    void readTiming(CompoundTag tag){
        actionTicks=Math.clamp(tag.getInt("NetherBossActionTicks"),0,48);
        actionCooldown=Math.clamp(tag.getInt("NetherBossCooldown"),0,80);actionResolved=tag.getBoolean("NetherBossResolved");
    }
    int readAction(CompoundTag tag){return actionTicks>0?Math.clamp(tag.getInt("NetherBossAction"),0,12):0;}
    void readAim(CompoundTag tag){attackAim=new Vec3(tag.getDouble("AttackAimX"),0,tag.getDouble("AttackAimZ")).normalize();owner.setAim(attackAim);}
}
