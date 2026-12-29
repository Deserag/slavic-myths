package org.slavicmyths.entity.boss.winter.morozko;

import org.slavicmyths.morozko.FrostCold;
import org.slavicmyths.morozko.FrostContent;
import org.slavicmyths.morozko.FrostLedger;
import org.slavicmyths.morozko.FrostRules;
import org.slavicmyths.morozko.FrostVisuals;
import org.slavicmyths.morozko.FrostWorld;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;

/** Native trial execution; IceDouble still uses inherited virtual action/target/credit hooks. */
final class MorozkoEncounter {
 private final Morozko boss;
 MorozkoEncounter(Morozko boss){this.boss=boss;}
 private int stageAge;
 private boolean finalStorm;
 private int stormTicks,enhancedTicks;
 private Vec3 stormCenter;
 private final Set<UUID> children=new HashSet<>();
 void recover(){cleanup();stageAge=stormTicks=enhancedTicks=0;finalStorm=false;stormCenter=null;boss.battleTicks=boss.absent=0;Arrays.fill(boss.ready,0);boss.action(0);boss.setPhase(0);boss.trialBar().setProgress(1);}
 void tick(ServerLevel w){
 if(boss.tickCount%12==0&&boss.getDeltaMovement().horizontalDistanceSqr()>.0005&&boss.onGround())FrostContent.sound(boss,"step");
 boss.setAge(boss.age()+1);stageAge++;
 if(boss.phase()==0){if(boss.tickCount%4==0)FrostVisuals.ring(w,boss.anchor,1.8,.05,12);if(stageAge>=60){boss.setPhase(1);stageAge=0;}return;}
 if(boss.phase()>=4){boss.getNavigation().stop();boss.setTarget(null);if(boss.phase()==4&&stageAge>=110){boss.setPhase(5);FrostLedger.get(w).complete(w,boss.session);stageAge=0;}else if(boss.phase()==5){boss.setPhase(6);stageAge=0;}else if(boss.phase()==6){FrostVisuals.burst(w,boss.position().add(0,1.5,0),6);if(stageAge>=26){boss.cleanup();boss.discard();}}return;}
 if(boss.getHealth()<=FrostRules.floor(boss.getMaxHealth())+.001){boss.yieldTrial();return;}
 boss.battleTicks++;int next=FrostRules.phase(boss.getHealth(),boss.getMaxHealth());boss.setPhase(next);boss.trialBar().setProgress(boss.getHealth()/boss.getMaxHealth());
 if(boss.tickCount%20==0)FrostVisuals.ring(w,boss.position(),8,.08,16);
 if(boss.tickCount%4==0){var targets=boss.targets();var d=FrostLedger.get(w);var parts=d.session(boss.session).getCompound("Participants");boolean present=false;for(var e:targets){if(e instanceof ServerPlayer p){present=true;boss.trialBar().addPlayer(p);var row=parts.getCompound(p.getUUID().toString());row.putInt("Active",row.getInt("Active")+4);parts.put(p.getUUID().toString(),row);}double distance=Math.sqrt(FrostWorld.bboxDistance(boss.position().add(0,1,0),e.getBoundingBox()));double rate=FrostRules.rate(distance)*(enhancedTicks>0?1.5:1)*(e instanceof ServerPlayer?1:.5);if(rate>0)FrostCold.aura(e,rate*(boss.hasLineOfSight(e)?1:.5)/5,boss);if(stormTicks>0&&e.position().distanceToSqr(stormCenter)<=144&&boss.hasLineOfSight(e))FrostCold.aura(e,(e instanceof ServerPlayer?.4:.2),boss);}
 d.session(boss.session).put("Participants",parts);d.setDirty();for(var p:new ArrayList<>(boss.trialBar().getPlayers()))if(!boss.candidate(p))boss.trialBar().removePlayer(p);if(present)boss.absent=0;else boss.absent+=4;if(boss.absent>600&&!org.slavicmyths.entity.boss.shared.RegionalBossRecovery.hasAttempt(boss)){for(var p:boss.trialBar().getPlayers())p.sendSystemMessage(FrostContent.text("cancel"));FrostLedger.get(w).session(boss.session).putBoolean("Cancelled",true);boss.cleanup();boss.discard();return;}
 var t=targets.stream().filter(boss::hasLineOfSight).min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null);boss.setTarget(t);}
 if(enhancedTicks>0)enhancedTicks--;
 if(stormTicks>0){stormTicks--;if(boss.tickCount%4==0)FrostVisuals.storm(w,stormCenter,12);if(stormTicks%80==0)FrostContent.sound(boss,"blizzard_loop");}
 if(boss.action()!=0){boss.castTick();return;}
 if(next==3&&!finalStorm){finalStorm=true;boss.action(8);return;}
 var t=boss.getTarget();if(t==null)return;boss.getLookControl().setLookAt(t,8,8);if(boss.tickCount%4!=0)return;
 long now=w.getGameTime();children.removeIf(id->!(w.getEntity(id) instanceof IceDouble c)||!c.isAlive());
 int selected=org.slavicmyths.entity.boss.winter.morozko.rules.MorozkoAttackRules.select(boss.battleTicks,children.size(),stormTicks,now,boss.ready,()->boss.distanceToSqr(t));
 if(selected!=0){boss.action(selected);boss.ready[selected]=now+org.slavicmyths.entity.boss.winter.morozko.rules.MorozkoAttackRules.cooldown(selected,next);}
 else if(boss.distanceToSqr(t)>9&&boss.position().distanceToSqr(boss.anchor)<35*35)boss.getNavigation().moveTo(t,1);
 if(boss.tickCount%220==0)FrostContent.sound(boss,"ambient");}
 void executeCast(){var w=(ServerLevel)boss.level();int a=boss.action(),age=boss.age();var t=boss.getTarget();if(a==1&&age==10){FrostContent.sound(boss,"staff_hit");for(var e:boss.targets())if(FrostWorld.cone(boss,e,3.5,55))boss.hit(e,FrostRules.MELEE,8);}
 if(a==2&&age==13&&t!=null&&boss.hasLineOfSight(t)){FrostContent.sound(boss,"ice_bolt");FrostShard.launch(boss,t.getBoundingBox().getCenter(),FrostRules.BOLT,10,boss.session);}
 if(a==3&&age==50){stormTicks=240;stormCenter=boss.position();FrostContent.sound(boss,"blizzard_loop");}
 if(a==4&&age==5){var spots=new ArrayList<Vec3>();for(var e:boss.targets()){if(spots.size()>=5)break;var p=FrostWorld.safe(w,e.position(),.8f,2.5f,1);if(p!=null)spots.add(p);}for(int i=0;spots.size()<3&&i<8;i++){double theta=i*Math.PI/4;var p=FrostWorld.safe(w,boss.position().add(Math.cos(theta)*5,0,Math.sin(theta)*5),.8f,2.5f,1);if(p!=null&&spots.stream().noneMatch(v->v.distanceToSqr(p)<1))spots.add(p);}for(var p:spots)FrostHazard.spike(boss,p,18,7,12,boss.session);}
 if(a==5&&age>=16&&age<=56&&(age-16)%14==0){for(var e:boss.targets())if(FrostWorld.cone(boss,e,9,25))boss.hit(e,4,15);FrostVisuals.cone(w,boss,9);}
 if(a==6&&age==24)FrostHazard.wave(boss,7,5,8,boss.session);
 if(a==7&&age==7){for(int i=0;i<3&&children.size()<3;i++){double theta=i*Math.PI*2/3;var p=FrostWorld.safe(w,boss.position().add(Math.cos(theta)*4,0,Math.sin(theta)*4),1.35f,3.15f,2);if(p==null)continue;var c=FrostContent.DOUBLE.get().create(w);if(c!=null){c.session=boss.session;c.owner=boss.getUUID();c.anchor=boss.anchor;c.setPos(p);w.addFreshEntity(c);children.add(c.getUUID());}}var list=new ListTag();for(var id:children)list.add(StringTag.valueOf(id.toString()));FrostLedger.get(w).session(boss.session).put("Clones",list);FrostLedger.get(w).setDirty();}
 if(a==8&&age==48){enhancedTicks=160;stormTicks=160;stormCenter=boss.position();FrostContent.sound(boss,"blizzard_loop");}
 int duration=org.slavicmyths.entity.boss.winter.morozko.rules.MorozkoAttackRules.duration(a);if(age>=duration)boss.action(0);}
 void cleanup(){if(boss.phase()<4||boss.phase()>=6||boss.isRemoved())boss.trialBar().removeAllPlayers();if(boss.level() instanceof ServerLevel w){for(var id:children){var e=w.getEntity(id);if(e instanceof IceDouble c)c.dissolve();else if(e!=null)e.discard();}children.clear();for(var e:w.getEntitiesOfClass(Entity.class,boss.getBoundingBox().inflate(80),e->e instanceof FrostShard s&&Objects.equals(s.session,boss.session)||e instanceof FrostHazard h&&Objects.equals(h.session,boss.session)||e instanceof IceDouble c&&Objects.equals(c.session,boss.session))){if(e instanceof IceDouble c)c.dissolve();else e.discard();}for(var e:w.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(40),e->(FrostWorld.owner(e)!=null||org.slavicmyths.combat.BossRetaliation.recent(boss,e))))FrostCold.stop(e);}}
 void yieldTrial(){if(!boss.fighting()||boss instanceof IceDouble)return;boss.setHealth(FrostRules.floor(boss.getMaxHealth()));boss.setPhase(4);stageAge=0;boss.action(9);boss.trialBar().setProgress(.05f);stormTicks=0;boss.cleanup();var w=(ServerLevel)boss.level();var parts=FrostLedger.get(w).session(boss.session).getCompound("Participants");for(String key:parts.getAllKeys()){var p=w.getServer().getPlayerList().getPlayer(UUID.fromString(key));if(p!=null){FrostCold.stop(p);p.sendSystemMessage(FrostContent.text("success"));}}}
 boolean candidate(LivingEntity e){return boss.fighting()&&e.isAlive()&&!(e instanceof Morozko)&&(FrostWorld.owner(e)!=null||org.slavicmyths.combat.BossRetaliation.recent(boss,e))&&e.position().distanceToSqr(boss.anchor)<=1600&&(!(e instanceof ServerPlayer p)||!p.isSpectator()&&!p.isCreative())&&(!(e instanceof Mob)||org.slavicmyths.combat.BossRetaliation.recent(boss,e)||e instanceof PlayerDouble||org.slavicmyths.bogatyr.HeroThreats.availableHero(e));}
 void credit(UUID id,float damage){if(id==null||!(boss.level() instanceof ServerLevel w)||boss.session==null)return;var d=FrostLedger.get(w);var s=d.session(boss.session);var n=s.getCompound("Participants");var row=n.getCompound(id.toString());row.putDouble("Damage",row.getDouble("Damage")+damage);n.put(id.toString(),row);s.put("Participants",n);d.setDirty();}
 void attacked(LivingEntity e){UUID id=FrostWorld.owner(e);if(id==null||boss.session==null)return;var d=FrostLedger.get((ServerLevel)boss.level());var s=d.session(boss.session);var n=s.getCompound("Participants");var row=n.getCompound(id.toString());row.putBoolean("Attacked",true);n.put(id.toString(),row);s.put("Participants",n);d.setDirty();}
 List<LivingEntity> targets(){return boss.level().getEntitiesOfClass(LivingEntity.class,new net.minecraft.world.phys.AABB(boss.anchor,boss.anchor).inflate(40),boss::candidate);}

}
