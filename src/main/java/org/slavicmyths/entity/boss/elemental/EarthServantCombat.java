package org.slavicmyths.entity.boss.elemental;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.earth.EarthArena;
import org.slavicmyths.earth.EarthRules;

/** Per-servant attack recovery and idle cue clocks; native collapse state stays on servant. */
final class EarthServantCombat {
    private final EarthServant owner;
    private int attackIn=32,idleIn=260;
    EarthServantCombat(EarthServant owner){this.owner=owner;}
    void resetAfterLoad(){attackIn=32;}
    void tick(ServerLevel w){
        attackIn=Math.max(0,attackIn-1);if(owner.state()==2){owner.getNavigation().stop();if(owner.age(0)>=9&&owner.age(0)<10&&owner.getTarget() instanceof Player p&&owner.valid(p)&&owner.distanceToSqr(p)<2.6*2.6&&owner.hasLineOfSight(p)){p.hurt(owner.damageSources().mobAttack(owner),EarthRules.SERVANT_RAW);EarthArena.cue(w,owner.blockPosition(),"servant_hit",.4F);}if(owner.age(0)>=21)owner.setCombatState(1);}else if(attackIn==0&&owner.getTarget()!=null&&owner.distanceToSqr(owner.getTarget())<2.6*2.6&&owner.hasLineOfSight(owner.getTarget())){owner.startCombatState(2,w.getGameTime());attackIn=32;}
        if(--idleIn<=0){EarthArena.cue(w,owner.blockPosition(),"servant_idle",.35F);idleIn=260+owner.getRandom().nextInt(140);}
    }
}
