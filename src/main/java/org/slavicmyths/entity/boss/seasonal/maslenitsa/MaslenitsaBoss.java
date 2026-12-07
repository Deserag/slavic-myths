package org.slavicmyths.entity.boss.seasonal.maslenitsa;

import org.slavicmyths.maslenitsa.MaslenitsaRules;
import org.slavicmyths.maslenitsa.MaslenitsaScore;
import org.slavicmyths.maslenitsa.MaslenitsaSounds;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.combat.CreatureHealthBalance;
import static org.slavicmyths.maslenitsa.MaslenitsaRules.Skill;

/** Summon-only, server-authoritative phase and telegraph state. */
public final class MaslenitsaBoss extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.maslenitsa","Владычица Пепельного Чучела"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
 private final Set<UUID> ringHits=new HashSet<>();
 private final List<Vec3> marks=new ArrayList<>();
 private Vec3 anchor,origin,aim=new Vec3(0,0,1),skyOrigin,skyAim;
 private UUID aerialTarget;
 private final MaslenitsaAttackExecution combat=new MaslenitsaAttackExecution(this,()->origin,()->aim,()->skyOrigin,()->skyAim,value->skyAim=value,()->aerialTarget,this::players,this::eligible,marks,ringHits);
 private int thirdIndex;
 private static final double MAX_TARGET_RANGE=52;
 private int cooldown=24,transition=0,moveDelay=0,lastSkill=0;
 public MaslenitsaBoss(EntityType<? extends MaslenitsaBoss> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.seasonal.rules.SeasonalAttributes.maslenitsa();}
 @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?MaslenitsaRules.MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ATTACK,0);b.define(START,0L);b.define(ACTIVE,false);}
 public int form(){return entityData.get(PHASE);}
 public Skill skill(){return Skill.byId(entityData.get(ATTACK));}
 public boolean active(){return entityData.get(ACTIVE);}
 public double age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 @Override protected Component getTypeName(){return Component.translatableWithFallback("entity.slavicmyths.maslenitsa","Владычица Пепельного Чучела");}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}
 @Override protected void registerGoals(){
  goalSelector.addGoal(0,new FloatGoal(this));
  targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,10,true,false,p->p instanceof Player player&&!player.isCreative()&&!player.isSpectator()));
 }
 private boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);}
 private List<Player> players(double r){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(r,48,r),p->eligible(p)&&horizontal(position(),p.position())<=r&&distanceToSqr(p)<=MAX_TARGET_RANGE*MAX_TARGET_RANGE);}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private void clearAttack(){entityData.set(ATTACK,0);marks.clear();ringHits.clear();aerialTarget=null;skyOrigin=null;skyAim=null;}
 private void begin(Skill a,Player target){
  origin=position();aim=flat(target.position().subtract(origin)).normalize();if(aim.lengthSqr()<.01)aim=flat(getLookAngle()).normalize();
  if(aim.lengthSqr()<.01)aim=new Vec3(0,0,1);
  entityData.set(ATTACK,a.id);entityData.set(START,level().getGameTime());lastSkill=a.id;marks.clear();ringHits.clear();
  aerialTarget=target.getUUID();skyOrigin=position().add(0,3.8,0);skyAim=target.getBoundingBox().getCenter().subtract(skyOrigin).normalize();if(skyAim.lengthSqr()<.01)skyAim=aim;
  if(a==Skill.DANCE||a==Skill.FINALE||a==Skill.ASH_CAGE||a==Skill.ECHO_STORM){for(Player p:players(a==Skill.DANCE?30:48).stream().sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(6).toList()){Vec3 center=a==Skill.DANCE?p.position():p.getBoundingBox().getCenter();marks.add(center);if(a==Skill.FINALE)marks.add(center.add(aim.scale(3)));}}
  if(!a.musical()){faceAim();playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.3F,.7F);}
  else if(level() instanceof ServerLevel w)playCue(w,a,0);
 }
 private void faceAim(){float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 private Skill choose(Player target){
  return org.slavicmyths.entity.boss.seasonal.maslenitsa.ai.MaslenitsaAttackSelection.choose(this,target,this::form,lastSkill,()->thirdIndex++,random::nextInt);
 }
 private void retreat(Player target){
  Vec3 away=flat(position().subtract(target.position())).normalize();if(away.lengthSqr()<.01)away=new Vec3(1,0,0);
  for(int i=0;i<5;i++){
   double a=(i==0?0:((i%2==0?1:-1)*((i+1)/2)*.65));
   Vec3 v=new Vec3(away.x*Math.cos(a)-away.z*Math.sin(a),0,away.x*Math.sin(a)+away.z*Math.cos(a));
   Vec3 p=position().add(v.scale(7));if(anchor!=null&&horizontal(anchor,p)>35)continue;
   var path=getNavigation().createPath(BlockPos.containing(p),0);
   if(path!=null&&path.canReach()){getNavigation().moveTo(path,form()==3?1.55:1.35);return;}
  }
  // No teleport through walls: if trapped, keep the player-facing cast instead.
  getNavigation().stop();
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
  if(anchor==null)anchor=position();
  int p=Math.max(form(),MaslenitsaRules.phase(getHealth()));
  if(p!=form()){entityData.set(PHASE,p);clearAttack();thirdIndex=0;transition=18;cooldown=4;playSound(SoundEvents.FIRECHARGE_USE,2,.65F);}
  bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0F,1F));
  bar.setName(CreatureBossBar.healthLabel(getTypeName(),getHealth(),getMaxHealth()).copy().append(" • ").append(Component.translatableWithFallback("maslenitsa.phase."+form(),"Фаза "+form())));
  LivingEntity current=getTarget();Player target=current instanceof Player q&&eligible(q)&&horizontal(q.position(),anchor)<=45&&distanceToSqr(q)<=MAX_TARGET_RANGE*MAX_TARGET_RANGE?q:null;
  if(target==null){target=players(48).stream().filter(q->horizontal(q.position(),anchor)<=45).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(target);}
  entityData.set(ACTIVE,target!=null);
  if(target==null){clearAttack();if(horizontal(anchor,position())>4){if(tickCount%20==0)getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else getNavigation().stop();return;}
  getLookControl().setLookAt(target,40F,30F);
  setYBodyRot(getYRot());
  double distance=horizontal(position(),target.position());
  if(transition>0){transition--;getNavigation().stop();w.sendParticles(ParticleTypes.FLAME,getX(),getY()+3,getZ(),8,1.2,2,1.2,.03);return;}
  Skill a=skill();
  if(a!=Skill.NONE){
   int t=(int)age(0);
   if(t>=a.duration){clearAttack();cooldown=MaslenitsaRules.cooldown(form());return;}
   if(form()>1){if(distance<9){if(--moveDelay<=0){retreat(target);moveDelay=6;}}else getNavigation().stop();}
   else {getNavigation().stop();faceAim();}
   perform(w,a,t);return;
  }
  if(cooldown>0)cooldown--;
  if(--moveDelay<=0){moveDelay=7;if(MaslenitsaRules.retreat(form(),distance))retreat(target);else if(distance>(form()==1?5:MaslenitsaRules.preferred(form()))){if(MaslenitsaRules.airTarget(target.getY()-getY(),target.isFallFlying()||target.getAbilities().flying))getNavigation().moveTo(target.getX(),getY(),target.getZ(),form()==1?1.2:1.05);else getNavigation().moveTo(target,form()==1?1.2:1.05);}else getNavigation().stop();}
  if(cooldown==0&&getSensing().hasLineOfSight(target)){
   Skill s=choose(target);if(s!=Skill.NONE)begin(s,target);
  }
 }
 private void perform(ServerLevel w,Skill a,int t){combat.perform(w,a,t);}
 private void playCue(ServerLevel w,Skill a,int t){combat.playCue(w,a,t);}
 @Override public void die(net.minecraft.world.damagesource.DamageSource source){
  if(dead)return;clearAttack();entityData.set(ACTIVE,false);getNavigation().stop();setTarget(null);bar.setProgress(0);bar.setName(CreatureBossBar.healthLabel(getTypeName(),0,getMaxHealth()));bar.removeAllPlayers();playSound(net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,2,.55F);super.die(source);
 }
 public float deathAge(float partial){return deathTime+partial;}
 @Override protected void tickDeath(){
  deathTime++;setDeltaMovement(0,getDeltaMovement().y,0);
  if(level() instanceof ServerLevel w){
   if(deathTime>=14&&deathTime%3==0){double spread=deathTime/84.0;w.sendParticles(ParticleTypes.ASH,getX(),getY()+3*(1-spread)+.5,getZ(),20,1.2,1.0,1.2,.06);if(deathTime>48)w.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,getX(),getY()+.8,getZ(),8,1,.45,1,.035);}
   if(deathTime>=MaslenitsaRules.DEATH_TICKS)remove(RemovalReason.KILLED);
  }
 }
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("MaslenitsaPhase",form());n.putInt("ThirdIndex",thirdIndex);if(anchor!=null){n.putDouble("RitualX",anchor.x);n.putDouble("RitualY",anchor.y);n.putDouble("RitualZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PHASE,Math.max(MaslenitsaRules.phase(getHealth()),Math.clamp(n.getInt("MaslenitsaPhase"),1,3)));clearAttack();cooldown=30;thirdIndex=Math.floorMod(n.getInt("ThirdIndex"),4);if(n.contains("RitualX"))anchor=new Vec3(n.getDouble("RitualX"),n.getDouble("RitualY"),n.getDouble("RitualZ"));}
}
