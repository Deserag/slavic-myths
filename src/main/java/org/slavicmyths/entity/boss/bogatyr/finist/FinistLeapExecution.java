package org.slavicmyths.entity.boss.bogatyr.finist;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.finist.FalconAction;
import org.slavicmyths.finist.KartausEncounter;
import org.slavicmyths.skim.HeroCalls;

/** Native leap planning and motion, with original morph/target callbacks. */
final class FinistLeapExecution {
    private final FinistEntity hero;
    private Vec3 leapFrom,leapTo;
    FinistLeapExecution(FinistEntity hero){this.hero=hero;}
 boolean leap(LivingEntity t,boolean morph){if(!(hero.level() instanceof ServerLevel w))return false;var d=t.position().subtract(hero.position()).multiply(1,0,1);if(d.lengthSqr()<.1)return false;double travel=Math.min(6,d.length()+1);var at=KartausEncounter.ground(w,hero.position().add(d.normalize().scale(travel)),.76,2.25);if(at==null)return false;for(int n=1;n<=10;n++){double f=n/10D;var q=hero.position().lerp(at,f).add(0,Math.sin(f*Math.PI)*2.6,0);if(!w.noCollision(hero.getBoundingBox().move(q.subtract(hero.position()))))return false;}leapFrom=hero.position();leapTo=at;hero.setCommitted(t);hero.begin(morph?FalconAction.MORPH:FalconAction.DASH);hero.cue(morph?"entity.finist.transform":"entity.finist.wing_dash");hero.cooldown(morph?"morph":"dash",morph?600:180);if(morph){var b=hero.boss();hero.setMorphPhase(b==null?0:b.phase);hero.bird(5,null);}return true;}
 void leapTick(LivingEntity committed){boolean morph=hero.action()==FalconAction.MORPH;if(morph&&hero.frame(12))hero.setMorph(true);int from=morph?12:4,to=morph?32:21;if(hero.age()>=from&&hero.age()<=to&&leapFrom!=null&&leapTo!=null){double f=(hero.age()-from)/(double)(to-from);var q=leapFrom.lerp(leapTo,f).add(0,Math.sin(f*Math.PI)*2.6,0);var delta=q.subtract(hero.position());if(hero.level().noCollision(hero.getBoundingBox().move(delta)))hero.move(MoverType.SELF,delta);hero.fallDistance=0;hero.setDeltaMovement(Vec3.ZERO);if(hero.frame(to-1)&&hero.allowed(committed)&&hero.edge(committed)<2.7&&hero.hasLineOfSight(committed))committed.hurt(hero.damageSources().mobAttack(hero),morph?7:8);}
 if(morph&&hero.frame(33)){if(hero.level() instanceof ServerLevel w&&!HeroCalls.safeSpot(w,hero.position(),.76,2.25)){var at=KartausEncounter.ground(w,leapFrom,.76,2.25);if(at!=null)hero.setPos(at);}hero.setMorph(false);hero.bird(0,null);}}
}
