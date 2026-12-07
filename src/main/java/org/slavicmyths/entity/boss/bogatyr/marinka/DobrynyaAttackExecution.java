package org.slavicmyths.entity.boss.bogatyr.marinka;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.marinka.WitchAction;

/** Native spear, ward, transformation and recovery action impacts. */
final class DobrynyaAttackExecution {
    private final DobrynyaEntity hero;
    private final Set<UUID> swept=new HashSet<>();
    DobrynyaAttackExecution(DobrynyaEntity hero){this.hero=hero;}
    void clear(){swept.clear();}
 private void strike(float damage,double reach,double angle){var target=hero.getTarget();if(target!=null&&target.isAlive()&&hero.cone(target,reach,angle)&&hero.hasLineOfSight(target)){target.invulnerableTime=0;if(target instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz poloz)org.slavicmyths.poloz.PolozAim.strike(hero,poloz,damage);else target.hurt(hero.damageSources().mobAttack(hero),damage);if(hero.action()==WitchAction.THRUST)target.knockback(target instanceof MarinkaEntity?.08:.45,hero.getX()-target.getX(),hero.getZ()-target.getZ());hero.cue("spear_impact_01");}}
 void step(ServerLevel w,MarinkaEntity b,Vec3 charge,Vec3 cover){int t=hero.age();switch(hero.action()){
 case COMBO->{if((t==10||t==20)&&hero.getTarget()!=null){hero.face(hero.getTarget());Vec3 advance=hero.getTarget().position().subtract(hero.position()).multiply(1,0,1).normalize().scale(.6);if(hero.edge(hero.getTarget())>2.1&&w.noCollision(hero,hero.getBoundingBox().move(advance)))hero.move(MoverType.SELF,advance);}if(t==6)strike(9,2.6,95);if(t==13)strike(10,2.6,95);if(t==23)strike(15,2.6,95);if(t==3||t==10||t==20)hero.cue("spear_swing_01");}
 case THRUST->{if(t==4)hero.cue("spear_swing_01");if(t==8)strike(21,3.6,55);}
 case PARRY->{if(t==10&&hero.parryUsed){strike(13,3.6,95);if(hero.getTarget() instanceof MarinkaEntity m)m.begin(WitchAction.EXHAUSTED,7);else if(hero.getTarget() instanceof net.minecraft.world.entity.Mob mob){mob.getNavigation().stop();mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,12,5));}}}
 case SWEEP->{if(t==4)hero.cue("spear_sweep_01");if(t==9||t==15){int count=0;for(var e:w.getEntitiesOfClass(LivingEntity.class,hero.getBoundingBox().inflate(3.25),e->e instanceof Monster||e instanceof MarinkaEntity||e instanceof TurMinion)){if(count>=5)break;if(!hero.isAlliedTo(e)&&hero.cone(e,3.25,210)&&hero.hasLineOfSight(e)&&swept.add(e.getUUID())){e.hurt(hero.damageSources().mobAttack(hero),15);if(!(e instanceof MarinkaEntity))e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,22));count++;}}}}
 case WARD->{if(t>=6&&t<=13&&hero.ready("reflected")){for(var shot:w.getEntitiesOfClass(WitchBolt.class,hero.getBoundingBox().inflate(2.2),s->s.reflectable&&!s.reflected)){var toward=shot.position().subtract(hero.position()).multiply(1,0,1).normalize();if(toward.dot(hero.heading())>=Math.cos(Math.toRadians(55))&&shot.reflect(hero)){hero.cooldown("reflected",24);hero.cue("magic_deflect_01");hero.bark(4);break;}}}}
 case UNRAVEL->{if(t==13&&b!=null&&b.exposed()&&hero.edge(b)<=3.2&&hero.hasLineOfSight(b)){b.breakWard();hero.cue("unravel_hex_01");}}
 case TRANSFORM->{if(t==29)hero.bull(true);}
 case REVERT->{if(t==15)hero.bull(false);}
 case BULL_CHARGE->{if(t>=9&&t<=20&&charge!=null){if(b!=null&&hero.yard()!=null&&hero.yard().radius(hero.position().add(charge.scale(.5)))<=23&&w.noCollision(hero,hero.getBoundingBox().move(charge.scale(.5))))hero.move(MoverType.SELF,charge.scale(.5));if(t==14&&b!=null&&hero.edge(b)<=3&&hero.hasLineOfSight(b))b.hurt(hero.damageSources().mobAttack(hero),12);}}
 case RETREAT->{if(t>=12&&cover!=null)hero.getNavigation().moveTo(cover.x,cover.y,cover.z,1.2);}
 case DRINK->{if(cover!=null&&hero.distanceToSqr(cover)>2&&t<30)hero.getNavigation().moveTo(cover.x,cover.y,cover.z,1.2);if(t==18)hero.cue("elixir_drink_01");if((t==44||t==60)&&w.getGameTime()-hero.lastHurt>=20){hero.heal(Math.min(36,Math.max(0,106-hero.getHealth())));}}
 case RECOVER->{if(w.getGameTime()-Math.max(hero.recoverySince,hero.lastHurt)>=160){hero.begin(WitchAction.RALLY);org.slavicmyths.skim.HeroCalls.recovered(hero);hero.retreated=false;hero.cue("hero_return_01");hero.bark(7);}}
 default->{}
 }}
 void finish(){switch(hero.action()){case TRANSFORM->hero.begin(WitchAction.AUROCHS);case REVERT->{hero.bull(false);hero.begin(WitchAction.IDLE);}case RETREAT->{hero.begin(WitchAction.DRINK);hero.recoverySince=hero.level().getGameTime();}case DRINK->hero.begin(WitchAction.RECOVER,0);default->hero.begin(hero.bull()?WitchAction.AUROCHS:WitchAction.IDLE);}}
}
