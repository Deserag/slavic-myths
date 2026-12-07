package org.slavicmyths.entity.boss.bogatyr.skim;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.skim.SkimAction;

/** Native saber/bow/dodge/taunt impacts and accuracy budget. */
final class AlyoshaAttackExecution {
    private final AlyoshaEntity hero;
    private Vec3 dodge;
    private long daringUntil,lastHit;
    private int accurate;
    AlyoshaAttackExecution(AlyoshaEntity hero){this.hero=hero;}
    long daringUntil(){return daringUntil;}
    void restoreDaring(long until){daringUntil=until;}
    void resetAccuracy(){accurate=0;}
    void incomingHit(){accurate=0;daringUntil=0;}
 boolean planDodge(ServerLevel w){var side=new Vec3(hero.heading().z,0,-hero.heading().x);for(int sign:new int[]{hero.getRandom().nextBoolean()?1:-1,1,-1}){boolean safe=true;for(int i=1;i<=6;i++){var shift=side.scale(sign*i*.45);var q=net.minecraft.core.BlockPos.containing(hero.position().add(shift));if(!w.hasChunkAt(q)||!org.slavicmyths.sivka.SivkaWhistle.safeFloor(w,q.below())||!w.noCollision(hero,hero.getBoundingBox().move(shift))){safe=false;break;}}if(safe){dodge=side.scale(sign*.45);return true;}}return false;}
 private void strike(float raw,SkimBeastEntity b){var t=hero.getTarget();if(t!=null&&t.isAlive()&&hero.cone(t,2.5,100)&&hero.hasLineOfSight(t)){t.invulnerableTime=0;if(t instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz poloz?org.slavicmyths.poloz.PolozAim.strike(hero,poloz,raw):t.hurt(hero.damageSources().mobAttack(hero),raw)){hero.cue("alyosha.saber_hit_1");if(hero.level().getGameTime()-lastHit>120)accurate=0;lastHit=hero.level().getGameTime();if(++accurate>=3&&hero.ready("daring")){hero.cooldown("daring",400);daringUntil=hero.level().getGameTime()+80;accurate=0;}}}if(b!=null&&b.held()!=null&&b.held()!=hero&&hero.cone(b,2.5,100)&&hero.hasLineOfSight(b)&&(hero.frame(6)||hero.frame(11)))b.rescue(8);}
 void step(ServerLevel w,SkimBeastEntity b){int t=hero.age();switch(hero.action()){
 case TAUNT->{if(t==11){var k=org.slavicmyths.kalin.KalinParty.commander(hero);if(k!=null&&hero.distanceToSqr(k)<196&&hero.hasLineOfSight(k)){k.getPersistentData().putUUID("AlyoshaTaunt",hero.getUUID());k.getPersistentData().putLong("AlyoshaTauntUntil",w.getGameTime()+90);k.setTarget(hero);}if(b!=null)b.taunt(hero);int count=0;for(var m:w.getEntitiesOfClass(Monster.class,hero.getBoundingBox().inflate(14),e->e.isAlive()&&!hero.isAlliedTo(e)&&hero.hasLineOfSight(e)&&(e.getTarget()==hero||e.getTarget()==w.getServer().getPlayerList().getPlayer(hero.owner)))){if(count++>=6)break;m.getPersistentData().putUUID("AlyoshaTaunt",hero.getUUID());m.getPersistentData().putLong("AlyoshaTauntUntil",w.getGameTime()+90);m.setTarget(hero);}hero.cue("alyosha.taunt_"+(hero.getRandom().nextBoolean()?1:2));}}
 case DODGE->{if(t>=2&&t<=7&&dodge!=null&&w.noCollision(hero,hero.getBoundingBox().move(dodge)))hero.move(MoverType.SELF,dodge);}
 case SABER->{if(hero.frame(3)||hero.frame(9)||hero.frame(14)||hero.frame(18))hero.cue("alyosha.saber_swing_"+(hero.getRandom().nextBoolean()?1:2));if(hero.frame(6)||hero.frame(11))strike(2,b);if(hero.frame(16))strike(2.4F,b);if(hero.frame(19))strike(2.6F,b);}
 case FEINT->{if(t==14){if(b==null||b.action()==SkimAction.RECOVER||b.action()==SkimAction.EXHAUSTED){strike(4,b);if(b!=null)b.fatigue(12);}}}
 case COUNTER->{if(hero.frame(8)){strike(4,b);if(b!=null)b.fatigue(12);hero.cue("alyosha.counter");}}
 case BOW->{if((t==11||t==17||t==23)&&hero.getTarget()!=null&&hero.hasLineOfSight(hero.getTarget())&&hero.edge(hero.getTarget())<=18){var arrow=new AlyoshaArrow(w,hero);var at=(hero.getTarget() instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz?org.slavicmyths.poloz.PolozAim.point(hero,hero.getTarget()):hero.getTarget().getEyePosition()).subtract(arrow.position());arrow.shoot(at.x,at.y+at.horizontalDistance()*.04,at.z,2,1);arrow.pickup=net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;w.addFreshEntity(arrow);hero.cue("alyosha.arrow_release");}}
 default->{}
 }}
}
