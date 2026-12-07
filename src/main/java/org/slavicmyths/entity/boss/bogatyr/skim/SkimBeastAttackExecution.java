package org.slavicmyths.entity.boss.bogatyr.skim;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.skim.SkimAction;

/** Native beast attack timeline, locked leap and flank motion. Capture identity remains native. */
final class SkimBeastAttackExecution {
    private final SkimBeastEntity boss;
    private Vec3 leapFrom,locked,flank;
    SkimBeastAttackExecution(SkimBeastEntity boss){this.boss=boss;}
    void setFlank(Vec3 direction){flank=direction;}
 private void hit(LivingEntity e,String kind,double net){if(!boss.valid(e)||!boss.hasLineOfSight(e))return;e.invulnerableTime=0;e.hurt(boss.damage(kind),SkimBeastEntity.raw(net));}
 private int strike(ServerLevel w,double reach,double angle,String k,double net){int hits=0;for(var e:w.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(reach),boss::valid))if(boss.cone(e,reach,angle)&&boss.hasLineOfSight(e)){hit(e,k,net);hits++;}if(hits>0)boss.cue("skim.claw_hit");return hits;}
 void step(ServerLevel w){int t=boss.age();var target=boss.getTarget();switch(boss.action()){
  case CLAWS->{if(t==5)boss.cue("skim.claw_windup");if(t==11||t==19)strike(w,3.3,125,"claw",2.5);if(t==30){int n=strike(w,3.8,125,"claw",6.1);if(n==0)boss.miss();}}
  case LEAP->{if(t==5)boss.cue("skim.leap_charge");if(t==12&&boss.valid(target)){locked=target.position();leapFrom=boss.position();boss.setLanding(locked);}
   if(t>=13&&t<=28&&locked!=null&&leapFrom!=null){double f=(t-12)/16D;var desired=leapFrom.lerp(locked,f).add(0,Math.sin(Math.PI*f)*3.2,0);var delta=desired.subtract(boss.position());boolean rock=false;var v=boss.valley();if(v!=null)for(int i=1;i<=4;i++){var q=BlockPos.containing(boss.position().add(delta.scale(i/4D)));if(v.rocks.contains(q.asLong())&&!w.getBlockState(q).isAir()){rock=true;break;}}
    if(rock){boss.release();boss.begin(SkimAction.STAGGER);boss.cooldown("stagger",80);boss.cue("skim.stone_collision");return;}boss.move(MoverType.SELF,delta);boss.setDeltaMovement(Vec3.ZERO);boss.fallDistance=0;
   }if(t==29&&locked!=null){int n=0;for(var e:w.getEntitiesOfClass(LivingEntity.class,new AABB(locked.add(-2.2,-1,-2.2),locked.add(2.2,4,2.2)),boss::valid)){double d=e.position().multiply(1,0,1).distanceTo(locked.multiply(1,0,1));if(d<=2.2){hit(e,"leap",d<.9?7:3+(7-3)*(2.2-d)/1.3);n++;}}if(n==0)boss.miss();boss.cue("skim.leap_land");}}
  case WHISTLE->{if(t==9)boss.cue("skim.whistle_charge");if(t==22){for(var e:w.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(18),boss::valid))if(boss.cone(e,18,75)&&boss.hasLineOfSight(e)){hit(e,"whistle",1);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60));e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,30));}boss.cue("skim.whistle_release");}}
  case ROAR->{if(t==26)boss.cue("skim.roar");if(t==28){for(var e:w.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(7),boss::valid))if(boss.hasLineOfSight(e)&&boss.edge(e)<=7){if(boss.cone(e,4,115))hit(e,"roar",6.1);else hit(e,"roar",3);e.knockback(.45,boss.getX()-e.getX(),boss.getZ()-e.getZ());}}}
  case FLANK->{if(t>=11&&t<=22&&flank!=null){if(w.noCollision(boss,boss.getBoundingBox().move(flank)))boss.move(MoverType.SELF,flank);if(boss.valid(target))boss.face(target);}if(t==24&&strike(w,3.8,90,"flank",6.1)==0)boss.miss();}
  case GRIP->{if(t==16&&boss.valid(target)&&!target.isBlocking()&&org.slavicmyths.combat.CombatTargeting.canControl(boss,target)&&boss.cone(target,2.5,70)&&boss.hasLineOfSight(target)){boss.capture(target);boss.cue("skim.grab");}var held=boss.held();if(t>=18&&t<=44&&held!=null){var at=boss.position().add(boss.heading().scale(1.7)).add(0,.55,0);var shift=at.subtract(held.position());if(shift.lengthSqr()>36||!org.slavicmyths.combat.CombatTargeting.canControl(boss,held)||!boss.hasLineOfSight(held)||!w.noCollision(held,held.getBoundingBox().move(shift)))boss.release();else{held.setDeltaMovement(Vec3.ZERO);held.teleportTo(at.x,at.y,at.z);held.fallDistance=0;held.hurtMarked=true;}}if(held!=null&&(t==21||t==31||t==41))hit(held,"grip",t==21?3:2);if(t==30)boss.cue("skim.grip_hold");if(t==45){var e=boss.held();if(e!=null){hit(e,"grip",4);e.setDeltaMovement(boss.heading().scale(.4).add(0,.1,0));e.hurtMarked=true;e.fallDistance=0;}boss.release();boss.cue("skim.throw");}}
  case EXHAUSTED->{if(t==15||t==44)boss.cue("skim.exhausted");}
  default->{}
 }}
}
