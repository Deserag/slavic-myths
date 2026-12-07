package org.slavicmyths.entity.boss.bogatyr.kalin;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.finist.FalconAction;
import org.slavicmyths.kalin.KalinParty;

/** Native mounted and ground cast timeline, ordered selection and parry/charge state. */
final class KalinAttackExecution {
    private final KalinEntity boss;
    private final KalinLanceExecution lance;
    private Vec3 charge;
    private final Set<UUID> hits=new HashSet<>();
    private LivingEntity committed;
    private int wave,step,waveCycle;
    private boolean parried,burst;
    KalinAttackExecution(KalinEntity boss,KalinLanceExecution lance){this.boss=boss;this.lance=lance;}
    boolean parry(DamageSource s){if(boss.action()==FalconAction.INTERCEPT&&boss.age()>=2&&boss.age()<=8&&!parried&&s.getDirectEntity() instanceof LivingEntity attacker&&boss.enemy(attacker)&&(KalinParty.owner(attacker)!=null||attacker.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)||attacker.getMainHandItem().is(net.minecraft.tags.ItemTags.AXES))&&boss.cone(attacker,4,120)&&!s.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)){parried=true;committed=attacker;boss.sound("kalin_parry");return true;}return false;}
 private void orderArmy(ServerLevel w){for(UUID id:boss.soldiers)if(w.getEntity(id) instanceof KalinSoldier soldier&&soldier.isAlive()){soldier.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,160,0));soldier.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,160,0));soldier.getPersistentData().putLong("KalinOrderUntil",w.getGameTime()+160);}boss.sound("kalin_command_shout_fx");}
 void cast(FalconAction a,String key,int cd){committed=boss.getTarget();if(committed!=null)boss.face(committed);boss.begin(a);burst=false;if(boss.mounted())((WarHorse)boss.getVehicle()).begin(a);boss.cooldown(key,cd);hits.clear();step=0;if(boss.mounted()){var h=(WarHorse)boss.getVehicle();h.setYRot(boss.getYRot());h.yBodyRot=boss.getYRot();}if(a==FalconAction.DASH){charge=boss.heading();boss.sound(boss.mounted()?"horse_gallop_loop":"kalin_sabre_light");}if(a==FalconAction.BANNER)boss.sound(boss.mounted()?"horse_rear":"kalin_sabre_heavy");if(a==FalconAction.SWORD)boss.sound("kalin_sabre_heavy");if(a==FalconAction.WAVE)boss.sound("kalin_spin_attack");if(a==FalconAction.GUARDS||a==FalconAction.INSPIRE){boss.sound("kalin_war_horn");boss.sound("kalin_command_shout_fx");}if(a==FalconAction.MARK||a==FalconAction.DIVE)boss.sound("kalin_sabre_light");if(a==FalconAction.EYE||a==FalconAction.CHAINS)boss.sound("kalin_sabre_heavy");}

    void tick(ServerLevel w,int phase){
 if(boss.action()!=FalconAction.IDLE){boss.getNavigation().stop();int t=boss.age();if((boss.action()==FalconAction.SWORD&&boss.frame(6))||(boss.action()==FalconAction.INTERCEPT&&parried&&boss.frame(8)))boss.swing(net.minecraft.world.InteractionHand.MAIN_HAND);if(boss.action()==FalconAction.SWORD&&boss.frame(12)&&boss.enemy(committed)&&boss.cone(committed,boss.mounted()?4.5:3.6,100))boss.strike(committed,10);
 if(boss.action()==FalconAction.WAVE&&(boss.frame(15)||boss.frame(26)||boss.frame(37))){for(var target:boss.targets())if(boss.distanceToSqr(target)<(boss.mounted()?36:25)&&boss.hasLineOfSight(target)){boss.strike(target,5); }{var mover=boss.mounted()?boss.getVehicle():boss;var d=boss.heading().scale(.12);if(mover.position().add(d).distanceToSqr(boss.origin())<28*28&&w.noCollision(mover,mover.getBoundingBox().move(d)))mover.move(MoverType.SELF,d);if(boss.mounted())boss.setPos(mover.position().add(0,1.4,0));}}
 if(boss.action()==FalconAction.INTERCEPT&&parried&&boss.frame(14)&&boss.enemy(committed)&&boss.cone(committed,4,120))boss.strike(committed,9);
 if(boss.action()==FalconAction.DIVE&&boss.frame(14)&&boss.mounted()){for(var target:boss.targets())if(boss.cone(target,6,42))boss.strike(target,12);}
 if(boss.action()==FalconAction.MARK&&boss.frame(16))lance.launch(w,committed);
 if(boss.action()==FalconAction.CHAINS&&(boss.frame(12)||boss.frame(25)||boss.frame(36))){for(var target:boss.targets())if(boss.cone(target,4,110))boss.strike(target,boss.frame(36)?9:5);}
 if(boss.action()==FalconAction.EYE){if(t<24&&t%4==0){for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,boss.getX()+Math.cos(a)*4.5,boss.getY()+.1,boss.getZ()+Math.sin(a)*4.5,1,0,0,0,0);}}if(boss.frame(25)){boss.sound("horse_stomp");for(var target:boss.targets())if(boss.distanceToSqr(target)<=4.5*4.5&&boss.hasLineOfSight(target)){boss.strike(target,10);target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,30,0));}}}
 if(boss.action()==FalconAction.INSPIRE&&boss.frame(20))orderArmy(w);
 if(boss.action()==FalconAction.GUARDS&&boss.frame(22))boss.summon(wave);
 if(boss.action()==FalconAction.BANNER&&boss.frame(25)){boss.sound("horse_stomp");for(var target:boss.targets())if(boss.distanceToSqr(target)<16)boss.strike(target,8);}
 if(boss.action()==FalconAction.DASH&&t>=(burst?6:8)&&t<=(burst?12:21)&&charge!=null){var mover=boss.mounted()?boss.getVehicle():boss;double speed=boss.mounted()?(burst?.6:.9):.55;var d=charge.scale(speed);var next=mover.position().add(d);if(next.distanceToSqr(boss.origin())>28*28||!w.hasChunkAt(net.minecraft.core.BlockPos.containing(next))||!org.slavicmyths.sivka.SivkaWhistle.safeFloor(w,net.minecraft.core.BlockPos.containing(next).below())||!w.noCollision(mover,mover.getBoundingBox().move(d))){boss.begin(FalconAction.STAGGER,45);boss.sound("horse_rear");return;}mover.move(MoverType.SELF,d);mover.setDeltaMovement(Vec3.ZERO);if(boss.mounted()){boss.setPos(mover.position().add(0,1.4,0));mover.setYRot(boss.getYRot());((WarHorse)mover).yBodyRot=boss.getYRot();}for(var target:boss.targets())if(mover.getBoundingBox().inflate(.7).intersects(target.getBoundingBox())&&hits.add(target.getUUID()))boss.strike(target,boss.mounted()?12:10);}
 if(t>=boss.duration()){boss.begin(FalconAction.IDLE);if(boss.mounted())((WarHorse)boss.getVehicle()).begin(FalconAction.IDLE);boss.cooldown("recovery",phase==4?7:phase==3?12:20);}return;}
 if(!boss.ready("recovery"))return;if(boss.tickCount%10!=0)return;boss.face(boss.getTarget());if(boss.ready("army")&&boss.soldiers.size()<14){wave=phase==1?0:phase==4?2:(waveCycle++%2==0?1:0);cast(FalconAction.GUARDS,"army",phase==1?700:phase==2?560:phase==3?420:340);return;}
 if(boss.ready("lance_throw")&&boss.distanceTo(boss.getTarget())>8&&boss.distanceTo(boss.getTarget())<=32&&boss.hasLineOfSight(boss.getTarget())){cast(FalconAction.MARK,"lance_throw",phase>=3?110:160);return;}
 if(boss.mounted()&&boss.ready("lance_thrust")&&boss.edge(boss.getTarget())>=2&&boss.edge(boss.getTarget())<=6){cast(FalconAction.DIVE,"lance_thrust",90);return;}
 if(phase==2&&boss.ready("sabre_combo")&&boss.edge(boss.getTarget())<4){cast(FalconAction.CHAINS,"sabre_combo",120);return;}
 if(phase>=3&&boss.ready("mace_slam")&&boss.distanceTo(boss.getTarget())<=4.5){cast(FalconAction.EYE,"mace_slam",phase==4?110:150);return;}
 if(phase==4&&boss.ready("order")&&boss.soldiers.size()>=3){cast(FalconAction.INSPIRE,"order",260);return;}
 if(boss.ready("parry")&&boss.edge(boss.getTarget())<4){parried=false;cast(FalconAction.INTERCEPT,"parry",200);return;}
 if(boss.ready("charge")&&boss.edge(boss.getTarget())>5){cast(FalconAction.DASH,"charge",boss.mounted()?120:phase>=3?100:160);return;}
 if(boss.mounted()&&boss.ready("burst")&&boss.edge(boss.getTarget())>3&&boss.edge(boss.getTarget())<7){cast(FalconAction.DASH,"burst",200);burst=true;boss.begin(FalconAction.DASH,20);((WarHorse)boss.getVehicle()).begin(FalconAction.DASH,20);return;}
 if((boss.mounted()||phase>=3)&&boss.ready("stomp")&&boss.edge(boss.getTarget())<2){cast(FalconAction.BANNER,"stomp",240);return;}
 if(boss.ready("spin")&&boss.edge(boss.getTarget())<5){cast(FalconAction.WAVE,"spin",300);return;}if(boss.ready("sabre")&&boss.edge(boss.getTarget())<3.6){cast(FalconAction.SWORD,"sabre",52);return;}var mover=boss.mounted()?(WarHorse)boss.getVehicle():boss;if(boss.tickCount%10==0){var at=boss.getTarget().position();var offset=at.subtract(boss.origin()).multiply(1,0,1);if(offset.lengthSqr()>27*27)at=boss.origin().add(offset.normalize().scale(24));mover.getNavigation().moveTo(at.x,boss.origin().y,at.z,1);}
    }
}
