package org.slavicmyths.entity.boss.winter.icequeen;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;
import org.slavicmyths.icequeen.QueenContent;
import org.slavicmyths.icequeen.QueenRules;
import org.slavicmyths.icequeen.QueenSounds;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.morozko.*;
import org.slavicmyths.icequeen.QueenSounds.Cue;
import static org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.*;

/** Owns trial clocks, participants, shield/attack execution, minions and storm viewers. */
final class QueenEncounter {
 private final IceQueen queen;
 QueenEncounter(IceQueen queen){this.queen=queen;}
 private long readyAt,nextAttack,nextSummon,nextStorm,nextGuard,nextCopy,stormUntil;
 private final Set<UUID> children=new HashSet<>(), participants=new HashSet<>(), stormViewers=new HashSet<>(), blockedShots=new HashSet<>();
 private Vec3 anchor; private int absent;
 private boolean inTrial;

 boolean inTrial(){return inTrial;}
 void restore(long value){readyAt=value;inTrial=false;}
 public boolean valid(Player p){return p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==queen.level()&&anchor!=null&&p.position().distanceToSqr(anchor)<=QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS;}
 public boolean participant(Player p){return valid(p)&&participants.contains(p.getUUID());}
 public Player victim(){return queen.getTarget() instanceof Player p&&participant(p)?p:null;}
 InteractionResult interact(Player p,InteractionHand h){
  if(queen.level().isClientSide)return InteractionResult.SUCCESS;
  if(!(p instanceof ServerPlayer)||p.isSpectator()||p.isCreative())return InteractionResult.PASS;
  if(queen.active()){if(valid(p))participants.add(p.getUUID());return InteractionResult.CONSUME;}
  long now=System.currentTimeMillis();
  if(!QueenRules.ready(now,readyAt)){p.displayClientMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.cooldown","Новое испытание доступно через %s мин.",Math.max(1,(readyAt-now+59999)/60000)),true);return InteractionResult.CONSUME;}
  if(queen.action()==YIELD)return InteractionResult.CONSUME;
  startTrial(p);
  p.sendSystemMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.start","Докажи свою силу. Испытание началось!"));QueenSounds.play(queen,Cue.TRIAL_START);return InteractionResult.CONSUME;
 }
 void startTrial(Player p){anchor=queen.position();participants.clear();blockedShots.clear();participants.add(p.getUUID());inTrial=true;queen.setActive(true);queen.phase(1);queen.setHealth(queen.getMaxHealth());queen.setTarget(p);long t=queen.level().getGameTime();nextAttack=t+30;nextSummon=t;nextStorm=t+200;nextGuard=t;nextCopy=t;absent=0;}
 long readyAt(){return readyAt;}
 private void begin(int a){queen.setAction(a);queen.setFrame(0);queen.getNavigation().stop();
  switch(a){
   case SHOT,VOLLEY,THRUST,SWEEP,SPIN,COMBO -> QueenSounds.play(queen,Cue.ATTACK_CHARGE);
   case SUMMON -> QueenSounds.play(queen,Cue.SUMMON);
   case STORM -> QueenSounds.play(queen,Cue.STORM_START);
   case GUARD -> QueenSounds.play(queen,Cue.GUARD);
   case TRANSFORM -> QueenSounds.play(queen,Cue.PHASE_TRANSITION);
   case YIELD -> QueenSounds.play(queen,Cue.YIELD);
  }}

 boolean hurt(DamageSource source,float amount){
  if(!(queen.level() instanceof ServerLevel w)||!queen.active()||amount<=0||source.is(DamageTypeTags.IS_FREEZING)||source.getEntity() instanceof QueenMinion)return false;
  Player p=source.getEntity() instanceof Player player?player:null;
  if(p==null&&source.getEntity() instanceof LivingEntity caster){UUID owner=CombatTargeting.affiliation(caster);if(owner!=null)p=w.getServer().getPlayerList().getPlayer(owner);}
  if(!valid(p))return false;
  participants.add(p.getUUID());
  if(queen.action()==TRANSFORM)return false;
  Projectile incoming=source.getDirectEntity() instanceof Projectile shot?shot:null;
  if(incoming!=null&&blockedShots.contains(incoming.getUUID()))return false;
  if(queen.shields()>0){if(incoming!=null)blockedShots.add(incoming.getUUID());queen.setShield(QueenRules.consumeShield(queen.shields()));QueenSounds.play(queen,Cue.GUARD_HIT);FrostVisuals.burst(w,queen.getEyePosition(),16);return false;}
  if(queen.phase()==2&&(source.getDirectEntity() instanceof Projectile||source.is(DamageTypeTags.IS_PROJECTILE))&&QueenRules.blocksProjectile(queen.getRandom().nextFloat())){
   if(incoming!=null)blockedShots.add(incoming.getUUID());
   Vec3 from=source.getSourcePosition();if(from==null)from=p.position();Vec3 d=incoming!=null&&incoming.getDeltaMovement().lengthSqr()>.0001?incoming.getDeltaMovement().scale(-1):from.subtract(queen.position());
   queen.setImpactYaw((float)Math.toDegrees(Math.atan2(-d.x,d.z)));queen.setReactive(8);QueenSounds.play(queen,Cue.GUARD_HIT);FrostVisuals.burst(w,queen.getEyePosition(),8);return false;
  }
  boolean hit=queen.nativeHurt(source,amount);
  if(queen.getHealth()<=QueenRules.VICTORY&&queen.phase()==2){win(w);return true;}
  if(queen.getHealth()<=QueenRules.PHASE_TWO&&queen.phase()==1){queen.setHealth(QueenRules.PHASE_TWO);cleanup(w);queen.phase(2);begin(TRANSFORM);nextCopy=w.getGameTime()+65;nextGuard=w.getGameTime()+100;nextAttack=w.getGameTime()+65;}
  return hit;
 }
 private void cleanup(ServerLevel w){for(UUID id:children){Entity e=w.getEntity(id);if(e instanceof QueenMinion m&&m.ownedBy(queen)){FrostVisuals.burst(w,e.position().add(0,.8,0),12);e.discard();}}children.clear();queen.setShield(0);queen.setReactive(0);stormUntil=0;restoreStorm(w);blockedShots.clear();}
 private void win(ServerLevel w){if(!queen.active())return;queen.setHealth(QueenRules.VICTORY);inTrial=false;queen.setActive(false);readyAt=QueenRules.nextTrial(System.currentTimeMillis());cleanup(w);queen.setTarget(null);begin(YIELD);org.slavicmyths.winter.WinterPalace.reward(w,queen);for(UUID id:participants){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null){FrostCold.stop(p);if(p.serverLevel()==w&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)&&w.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)){org.slavicmyths.content.runes.SoulRewards.give(p,org.slavicmyths.content.runes.SoulRewards.soul(4,1));org.slavicmyths.content.runes.SoulRewards.give(p,org.slavicmyths.content.runes.SoulRewards.fragment(4,5));}org.slavicmyths.content.accessories.winter.WinterAccessories.queenVictory(p);org.slavicmyths.progression.RegionalAdvancements.complete(p,"ice_queen");p.sendSystemMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.victory","Ты доказал свою силу. Испытание завершено."));}}participants.clear();}
 void removed(ServerLevel w){restoreStorm(w);}
 private void restoreStorm(ServerLevel w){for(UUID id:stormViewers){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null)restoreTime(p);}stormViewers.clear();}
 private static void restoreTime(ServerPlayer p){var level=p.serverLevel();p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(level.getGameTime(),level.getDayTime(),level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)));}
 private void updateStorm(ServerLevel w,long now){
  if(stormUntil<=now||queen.phase()!=1||anchor==null){if(!stormViewers.isEmpty())restoreStorm(w);return;}
  if(queen.tickCount%5!=0)return;var present=new HashSet<UUID>();
  for(ServerPlayer v:w.getPlayers(p->p.isAlive()&&!p.isSpectator()&&p.position().distanceToSqr(anchor)<=QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS)){present.add(v.getUUID());v.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(now,18000,false));if(queen.tickCount%10==0){w.sendParticles(v,ParticleTypes.SNOWFLAKE,false,v.getX(),v.getY()+3,v.getZ(),60,7,4,7,.1);if(participant(v))FrostCold.add(v,1.0);}}
  for(UUID id:stormViewers)if(!present.contains(id)){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null)restoreTime(p);}stormViewers.clear();stormViewers.addAll(present);
  if(queen.tickCount%80==0)QueenSounds.play(queen,Cue.STORM_LOOP);
 }
 void abort(ServerLevel w){cleanup(w);inTrial=false;queen.setActive(false);queen.phase(1);queen.setHealth(queen.getMaxHealth());queen.setTarget(null);begin(IDLE);participants.clear();}
 private List<ServerPlayer> players(ServerLevel w){return w.getPlayers(this::participant);}
 private void face(Player p){queen.getLookControl().setLookAt(p,45,45);Vec3 d=p.position().subtract(queen.position());float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));queen.setYRot(yaw);queen.setYBodyRot(yaw);queen.setYHeadRot(yaw);}
 private void launch(Player p,int count){Vec3 aim=p.getEyePosition();Vec3 side=p.position().subtract(queen.position()).multiply(1,0,1).normalize().yRot((float)Math.PI/2);
  float scale=queen.phase()==2?1.48F:1F;Vec3 forward=p.position().subtract(queen.position()).multiply(1,0,1).normalize();Vec3 origin=queen.position().add(0,1.47F*scale,0).add(forward.scale(1.05F*scale)).add(side.scale(.36F*scale));
  for(int i=0;i<count;i++)FrostShard.launchAt(queen,origin,aim.add(side.scale((i-(count-1)/2F)*1.8)),count==1?(queen.phase()==1?10:14):(queen.phase()==1?7:9),queen.phase()==1?6:8);
  QueenSounds.play(queen,Cue.MAGIC_CAST);FrostVisuals.burst((ServerLevel)queen.level(),queen.getEyePosition(),12);
 }
 private void melee(ServerLevel w,float damage,double reach,double angle){boolean hit=false;for(ServerPlayer p:players(w)){if(FrostWorld.cone(queen,p,reach,angle)&&p.hurt(queen.damageSources().mobAttack(queen),damage)){FrostCold.add(p,8);hit=true;}}if(hit)QueenSounds.play(queen,Cue.ATTACK_HIT);else queen.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.0F,.85F);FrostVisuals.ring(w,queen.position(),reach,.7,18);}
 private void summon(ServerLevel w,boolean copies){
  children.removeIf(id->!(w.getEntity(id) instanceof QueenMinion m)||!m.isAlive());
  int cap=copies?QueenRules.MAX_COPIES:QueenRules.MAX_MINIONS;
  QueenContent.Kind kind=copies?QueenContent.Kind.MELEE_COPY:QueenContent.Kind.values()[QueenRules.summonKind(queen.getRandom().nextInt(100))];
  if(kind==QueenContent.Kind.LARGE_GOLEM&&children.stream().anyMatch(id->w.getEntity(id) instanceof QueenMinion m&&m.kind()==kind))return;
  int count=copies?2+queen.getRandom().nextInt(2):kind==QueenContent.Kind.LARGE_GOLEM?1:2;
  for(int i=0;i<count&&children.size()<cap;i++){
   QueenContent.Kind k=copies?(i%2==0?QueenContent.Kind.MELEE_COPY:QueenContent.Kind.RANGED_COPY):kind;
   double a=queen.getRandom().nextDouble()*Math.PI*2;Vec3 at=FrostWorld.safe(w,queen.position().add(Math.cos(a)*4,0,Math.sin(a)*4),k.width,k.height,4);if(at==null)continue;
   QueenMinion m=QueenContent.MINIONS.get(k).get().create(w);if(m==null)continue;m.bind(queen.getUUID());m.moveTo(at);if(w.addFreshEntity(m)){children.add(m.getUUID());FrostVisuals.burst(w,at.add(0,1,0),24);QueenSounds.play(m,Cue.MINION_ARRIVAL);}
  }
 }
 void tick(ServerLevel w,long now){
  if(queen.tickCount%240==0&&queen.action()==IDLE)QueenSounds.play(queen,Cue.AMBIENT);
  if(!queen.active()){queen.getNavigation().stop();if(queen.action()==YIELD){queen.setFrame(queen.frame()+1);if(queen.frame()>=50){queen.phase(1);begin(IDLE);}}return;}
  if(anchor==null||queen.position().distanceToSqr(anchor)>QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS){abort(w);return;}
  Player p=victim();if(p==null){p=players(w).stream().min(Comparator.comparingDouble(queen::distanceToSqr)).orElse(null);queen.setTarget(p);}
  if(p==null){updateStorm(w,now);if(++absent>=200&&!org.slavicmyths.entity.boss.shared.RegionalBossRecovery.hasAttempt(queen))abort(w);return;}absent=0;face(p);
  updateStorm(w,now);
  if(queen.action()!=IDLE){
   int f=queen.frame()+1;queen.setFrame(f);int a=queen.action();
   if(f==12){switch(a){case SHOT->launch(p,1);case VOLLEY->launch(p,queen.phase()==1?5:7);case SUMMON->summon(w,queen.phase()==2);case STORM->{stormUntil=now+1000;FrostVisuals.ring(w,queen.position(),6,.1,32);}case GUARD->{queen.setShield(QueenRules.SHIELDS);}case THRUST->melee(w,24,5,30);case SWEEP->melee(w,20,5.5,95);case SPIN->melee(w,22,5.5,180);case COMBO->melee(w,12,5,45);}}
   if(a==COMBO&&(f==22||f==32))melee(w,12,5,45);
   if(a==TRANSFORM&&f%5==0)FrostVisuals.burst(w,queen.getEyePosition(),20);
   if(f>=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.duration(a))begin(IDLE);
   return;
  }
  if(queen.phase()==1&&now>=nextSummon){nextSummon=now+QueenRules.SUMMON_INTERVAL;begin(SUMMON);return;}
  if(queen.phase()==1&&now>=nextStorm){nextStorm=now+1800;begin(STORM);return;}
  if(queen.phase()==2&&now>=nextGuard&&queen.shields()==0){nextGuard=now+600;begin(GUARD);return;}
  if(queen.phase()==2&&now>=nextCopy){nextCopy=now+900;begin(SUMMON);return;}
  if(now>=nextAttack){double d=queen.distanceToSqr(p);int a=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.choose(queen.phase(),d,queen.getRandom()::nextInt);
   nextAttack=now+org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.cooldown(a);begin(a);return;}
  if(queen.phase()==2&&queen.distanceToSqr(p)>16)queen.getNavigation().moveTo(p,1.1);else if(queen.phase()==1&&queen.distanceToSqr(p)<25){Vec3 away=queen.position().subtract(p.position()).multiply(1,0,1).normalize().scale(4);queen.getNavigation().moveTo(queen.getX()+away.x,queen.getY(),queen.getZ()+away.z,1);}else queen.getNavigation().stop();
 }

}
