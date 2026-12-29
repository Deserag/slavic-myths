package org.slavicmyths.entity.boss.winter.karachun;

import org.slavicmyths.karachun.NightConfig;
import org.slavicmyths.karachun.NightContent;
import org.slavicmyths.karachun.NightEffects;
import org.slavicmyths.karachun.NightLedger;
import org.slavicmyths.karachun.NightOwners;
import org.slavicmyths.karachun.NightRules;
import org.slavicmyths.karachun.NightStatus;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.morozko.FrostWorld;

/** Native trial state, admission, status aura, attacks, marker and raven lifecycle. */
final class KarachunEncounter {
 private final Karachun boss;
 KarachunEncounter(Karachun boss){this.boss=boss;}
 void recover(){cleanup();absent=stageAge=battleTicks=markerAge=combo=0;Arrays.fill(ready,0);boss.action(0);boss.setPhase(0);boss.trialBar().setProgress(1);}
 private int absent,stageAge,battleTicks,nightTicks;private final long[] ready=new long[10];private final Set<UUID> birds=new HashSet<>(),affected=new HashSet<>();private Vec3 marker;private int markerAge;private int combo;
 public boolean candidate(LivingEntity e){return boss.fighting()&&e.isAlive()&&(NightOwners.owner(e)!=null||org.slavicmyths.combat.BossRetaliation.recent(boss,e))&&e.position().distanceToSqr(boss.anchor)<=Math.pow(NightConfig.value("arena"),2)&&(!(e instanceof ServerPlayer p)||!p.isSpectator()&&!p.isCreative())&&(!(e instanceof Mob)||org.slavicmyths.combat.BossRetaliation.recent(boss,e)||e instanceof org.slavicmyths.entity.boss.winter.morozko.PlayerDouble||e instanceof org.slavicmyths.quest185.WolfSupport||e instanceof net.minecraft.world.entity.TamableAnimal||org.slavicmyths.bogatyr.HeroThreats.availableHero(e));}
 private List<LivingEntity> targets(){return boss.level().getEntitiesOfClass(LivingEntity.class,new AABB(boss.anchor,boss.anchor).inflate(NightConfig.value("arena")),this::candidate);}
 public void credit(UUID uuid,float damage,boolean attacked){if(uuid==null||boss.session==null||!(boss.level() instanceof ServerLevel w))return;var d=NightLedger.get(w);var s=d.session(boss.session);var parts=s.getCompound("Participants");var n=parts.getCompound(uuid.toString());n.putDouble("Damage",n.getDouble("Damage")+damage);if(attacked)n.putBoolean("Attacked",true);parts.put(uuid.toString(),n);s.put("Participants",parts);d.setDirty();}
 void tick(ServerLevel w){boss.setAge(boss.age()+1);stageAge++;
  if(boss.phase()==0){if(stageAge==20)ravens();if(stageAge>=60){boss.setPhase(1);stageAge=0;}return;}
  if(boss.phase()>=4){if(stageAge==40)NightLedger.get(w).complete(w,boss.session);if(stageAge>=80)boss.discard();return;}
  if(boss.getHealth()<=NightRules.floor(boss.getMaxHealth())+.001){yieldTrial();return;}boss.setPhase(NightRules.phase(boss.getHealth(),boss.getMaxHealth()));battleTicks++;boss.trialBar().setName(NightContent.text("boss_phase",boss.phase()));boss.trialBar().setProgress(boss.getHealth()/boss.getMaxHealth());if(nightTicks>0)nightTicks--;
  if(boss.tickCount%4==0){var ts=targets();boolean present=false;var d=NightLedger.get(w);var parts=d.session(boss.session).getCompound("Participants");for(var t:ts){affected.add(t.getUUID());if(t instanceof ServerPlayer p){present=true;boss.trialBar().addPlayer(p);var row=parts.getCompound(p.getUUID().toString());row.putInt("Active",row.getInt("Active")+4);parts.put(p.getUUID().toString(),row);}double distance=Math.sqrt(FrostWorld.bboxDistance(boss.position().add(0,1,0),t.getBoundingBox()));double radius=NightConfig.value("aura"),rate=distance<4?NightConfig.value("nearGain"):distance<7?NightConfig.value("midGain"):distance<=radius?NightConfig.value("farGain"):0;if(rate>0&&boss.hasLineOfSight(t))NightStatus.add(t,boss.session,rate/5*(t instanceof ServerPlayer?1:.5)*(nightTicks>0?1.4:1),rate/5*.6+(nightTicks>0?.6:boss.phase()==3?.2:0),nightTicks>0);else if(nightTicks>0)NightStatus.add(t,boss.session,0,.6,true);}
   d.session(boss.session).put("Participants",parts);d.setDirty();for(var p:new ArrayList<>(boss.trialBar().getPlayers()))if(!candidate(p))boss.trialBar().removePlayer(p);absent=present?0:absent+4;if(absent>=600&&!org.slavicmyths.entity.boss.shared.RegionalBossRecovery.hasAttempt(boss)){d.session(boss.session).putBoolean("Cancelled",true);d.setDirty();boss.discard();return;}boss.setTarget(ts.stream().filter(boss::hasLineOfSight).min(Comparator.comparingDouble(boss::distanceToSqr)).orElse(null));}
  if(marker!=null){markerAge++;if(markerAge%20==0)ring(marker,3,24);if(markerAge==40||markerAge==80)NightContent.sound(boss,"last_hour_mark");if(markerAge>=NightConfig.ticks("hourWindup")){NightContent.sound(boss,"last_hour_impact");for(var t:targets())if(FrostWorld.bboxDistance(marker,t.getBoundingBox())<=9&&boss.hasLineOfSight(t))hit(t,16,10,10);burst(marker,40);marker=null;}}
  if(boss.tickCount%40==0){ring(boss.position(),NightConfig.value("aura"),18);if(nightTicks>0)NightContent.sound(boss,"dark_frost");}if(boss.tickCount%240==0)NightContent.sound(boss,"ambient_low_wind");
  birds.removeIf(id->!(w.getEntity(id) instanceof NightRaven r)||!r.isAlive());long now=w.getGameTime();if(birds.size()<4&&now>=ready[0]){ravens();ready[0]=now+NightConfig.ticks("resummonCooldown");}
  if(boss.action()!=0){castTick();return;}var t=boss.getTarget();if(t==null)return;boss.getLookControl().setLookAt(t,12,12);if(boss.tickCount%4!=0)return;
  switch(org.slavicmyths.entity.boss.winter.karachun.rules.KarachunAttackRules.select(battleTicks,marker==null,nightTicks,now,ready,()->boss.distanceToSqr(t))){
   case 9->{marker=t.position();markerAge=0;boss.action(9);ready[9]=now+NightConfig.ticks("hourCooldown");}
   case 7->{boss.action(7);ready[7]=now+NightConfig.ticks("nightCooldown");}
   case 8->{boss.action(8);ready[8]=now+NightConfig.ticks("fearCooldown");}
   case 4->{boss.action(4);ready[4]=now+NightConfig.ticks("hungerCooldown");}
   case 5->{boss.action(5);ready[5]=now+NightConfig.ticks("frostCooldown");}
   case 6->{boss.action(6);ready[6]=now+NightConfig.ticks("deathCooldown");}
   case 1->{boss.action(1+combo++%3);ready[1]=now+NightConfig.ticks("sweepCooldown")/(boss.phase()==3?2:1);}
   default->{if(boss.distanceToSqr(t)>9&&boss.position().distanceToSqr(boss.anchor)<Math.pow(NightConfig.value("arena")-5,2))boss.getNavigation().moveTo(t,1);}
  }
 }
 private void castTick(){int a=boss.action(),age=boss.age();var t=boss.getTarget();if(a<=3&&age==(a==3?14:10)){for(var e:targets())if(FrostWorld.cone(boss,e,4,70)){hit(e,12,4,6);e.knockback(.6,Math.sin(Math.toRadians(boss.getYRot())), -Math.cos(Math.toRadians(boss.getYRot())));}NightContent.sound(boss,"scythe_hit");}
  if(a==4&&age==16&&t!=null)NightBlade.hunger(boss,t.getBoundingBox().getCenter());
  if(a==5&&age==20){for(var e:targets())if(FrostWorld.cone(boss,e,8,30)){hit(e,6,20,4);NightEffects.add(e,boss.session,MobEffects.WEAKNESS,80,0);}ring(boss.position(),8,32);}
  if(a==6&&age==16)for(var e:targets())if(FrostWorld.cone(boss,e,3.5,40)){if(hit(e,8,10,10))NightEffects.add(e,boss.session,MobEffects.WITHER,100,1);}
  if(a==7&&age==24)nightTicks=NightConfig.ticks("nightDuration");
  if(a==8&&age==24)for(var e:targets()){affected.add(e.getUUID());NightStatus.add(e,boss.session,0,30,false);}
  if(age>=org.slavicmyths.entity.boss.winter.karachun.rules.KarachunAttackRules.duration(a))boss.action(0);
 }
 public boolean hit(LivingEntity t,float damage,int waning,int fear){if(!candidate(t))return false;boolean success=t.hurt(boss.damageSources().mobAttack(boss),damage);if(success){affected.add(t.getUUID());NightStatus.add(t,boss.session,waning*(t instanceof ServerPlayer?1:.5),fear,false);credit(NightOwners.owner(t),0,true);}return success;}
 private void ravens(){var w=(ServerLevel)boss.level();for(int i=0;i<4&&birds.size()<4;i++){var r=NightContent.RAVEN.get().create(w);if(r==null)continue;double angle=i*Math.PI/2;var at=boss.position().add(Math.cos(angle)*2,Math.min(4,2+i*.4),Math.sin(angle)*2);if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(at))||!w.noCollision(r.getBoundingBox().move(at.subtract(r.position()))))continue;r.configure(boss,i);r.setPos(at);if(w.addFreshEntity(r))birds.add(r.getUUID());}}
 public void yieldTrial(){if(!boss.fighting())return;boss.setPhase(4);boss.setHealth(NightRules.floor(boss.getMaxHealth()));boss.action(10);stageAge=0;cleanup();boss.getRandom().nextFloat();/* Preserve the duplicate cue pitch draw; boss.action(10) already plays yield. */for(var p:boss.trialBar().getPlayers())p.sendSystemMessage(NightContent.text("success"));boss.trialBar().setName(NightContent.text("success"));boss.trialBar().setProgress(.05f);}
 void cleanup(){nightTicks=0;marker=null;if(boss.level() instanceof ServerLevel w){for(UUID id:birds){var r=w.getEntity(id);if(r!=null)r.discard();}birds.clear();for(UUID id:affected){var t=w.getEntity(id);if(t instanceof LivingEntity l){NightStatus.clear(l,boss.session);NightEffects.clear(l,boss.session);if(l instanceof ServerPlayer p)org.slavicmyths.karachun.NightNetwork.send(p);}}affected.clear();for(var e:w.getEntitiesOfClass(NightBlade.class,boss.getBoundingBox().inflate(NightConfig.value("arena")+10),b->Objects.equals(b.session,boss.session)))e.discard();}}
 private void ring(Vec3 at,double radius,int count){var w=(ServerLevel)boss.level();for(int i=0;i<count;i++){double a=i*Math.PI*2/count;w.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.3f,.18f,.48f),.8f),at.x+Math.cos(a)*radius,at.y+.1,at.z+Math.sin(a)*radius,1,0,.05,0,0);}}
 private void burst(Vec3 at,int count){((ServerLevel)boss.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,at.x,at.y+.5,at.z,count,1,.5,1,.05);}

}
