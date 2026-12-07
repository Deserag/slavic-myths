package org.slavicmyths.entity.creatures.spirits;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import org.slavicmyths.nochnitsa.NochnitsaRules;
import org.slavicmyths.nochnitsa.NochnitsaRules.State;
import org.slavicmyths.nochnitsa.NochnitsaRules.Event;
import org.slavicmyths.nochnitsa.NochnitsaHorde;

/** Native target memory, scream admission and active Nochnitsa timeline. */
final class NochnitsaCombat {
    private final NochnitsaEntity mob;
    final NochnitsaRules.Clock clock=new NochnitsaRules.Clock();
    private UUID tracked,charging;
    private int seenTicks,lostSight,idleIn=140,ambientIn=320,breathIn=100,clothIn=80;
    NochnitsaCombat(NochnitsaEntity mob){this.mob=mob;}
    void clearCharging(){charging=null;}
    void resetTargets(){tracked=charging=null;}
    void begin(State s){clock.begin(s);mob.sync();if(clock.locked())mob.getNavigation().stop();}
    void tick(){
        var target=mob.getTarget();if(target!=null&&(!mob.valid(target)||mob.distanceToSqr(target)>40*40)){mob.setTarget(null);target=null;mob.debug("target_clear_invalid_or_protected");}
        if(clock.state==State.DAWN){mob.setTarget(null);mob.getNavigation().stop();mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);if(clock.age%3==0)((ServerLevel)mob.level()).sendParticles(ParticleTypes.SMOKE,mob.getX(),mob.getY()+1.1,mob.getZ(),3,.3,.8,.3,.01);if(clock.tick()==Event.DAWN_REMOVE){mob.discard();return;}mob.sync();return;}
        if(clock.state==State.WINDUP&&(target==null||charging==null||!charging.equals(target.getUUID())||!mob.mayScreamAt(target))){clock.abort();charging=null;mob.sync();mob.debug("scream_abort target_invalid_or_protected");}
        if(target!=null){if(mob.hasLineOfSight(target))lostSight=0;else if(++lostSight>120){mob.setTarget(null);target=null;} }
        if(target==null){tracked=null;seenTicks=0;if(!clock.locked()&&clock.state!=State.WANDER)begin(State.WANDER);}else{if(!target.getUUID().equals(tracked)){tracked=target.getUUID();seenTicks=0;if(!clock.locked()){begin(mob.distanceToSqr(target)<=2.15*2.15?State.PURSUE:State.SPOT);if(mob.getRandom().nextFloat()<.35)mob.cue("target_spotted",.65F);mob.cue("breath",.45F);mob.debug("target_acquired");}}seenTicks++;if(!clock.locked()&&clock.state==State.WANDER)begin(State.PURSUE);}
        if(clock.state==State.PURSUE&&target!=null){if(mob.distanceToSqr(target)<=2.15*2.15&&mob.hasLineOfSight(target)&&clock.attackCooldown==0){clock.claw();mob.sync();mob.getNavigation().stop();}else if(clock.mayScream()&&seenTicks>=20&&mob.distanceToSqr(target)>2.5*2.5&&mob.mayScreamAt(target)){charging=target.getUUID();begin(State.WINDUP);mob.debug("scream_start");}}
        if(clock.state==State.WANDER&&--idleIn<=0){idleIn=140+mob.getRandom().nextInt(80);begin(State.HEAD_SNAP);}
        if(--ambientIn<=0){ambientIn=260+mob.getRandom().nextInt(120);if(clock.state==State.WANDER)mob.cue("ambient",.5F);}if(--breathIn<=0){breathIn=100+mob.getRandom().nextInt(100);if(clock.state==State.PURSUE)mob.cue("breath",.42F);}if(--clothIn<=0){clothIn=80+mob.getRandom().nextInt(80);if(clock.state==State.PURSUE)mob.cue("robes_rustle",.3F);}
        if((clock.state==State.CLAW_LEFT||clock.state==State.CLAW_RIGHT)&&clock.age==5)mob.cue("claw_swing",.65F);
        if(clock.state==State.WINDUP&&clock.age>=12&&clock.age%5==0)((ServerLevel)mob.level()).sendParticles(ParticleTypes.SMOKE,mob.getX(),mob.getY()+1.7,mob.getZ(),1,.1,.1,.1,.005);
        State before=clock.state;Event event=clock.tick();if(event==Event.INHALE)mob.cue("scream_inhale",.9F);if(event==Event.HIT&&mob.valid(target)&&mob.distanceToSqr(target)<=2.15*2.15&&mob.hasLineOfSight(target))target.hurt(mob.damageSources().mobAttack(mob),6);
        if(event==Event.SCREAM){if(charging!=null&&target!=null&&charging.equals(target.getUUID())&&mob.mayScreamAt(target)){NochnitsaHorde.release(mob,target);mob.cue("scream_release",2);mob.level().broadcastEntityEvent(mob,(byte)61);}else{clock.cooldown=NochnitsaRules.RETRY;clock.begin(State.PURSUE);}charging=null;}
        if(before!=clock.state||clock.age==0)mob.sync();
    }
}
