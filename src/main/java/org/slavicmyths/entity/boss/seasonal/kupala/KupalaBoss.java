package org.slavicmyths.entity.boss.seasonal.kupala;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.kupala.KupalaElements;
import org.slavicmyths.kupala.KupalaRules;


import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.*;
import static org.slavicmyths.kupala.KupalaRules.*;

/** Server-authoritative duelist. Registration and the approved V2 renderer are a separate integration step. */
public final class KupalaBoss extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(KupalaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(KupalaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(KupalaBoss.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(KupalaBoss.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.kupala","Иван Купала"),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
 private final KupalaAttackExecution combat=new KupalaAttackExecution(this,()->this.anchor,()->this.aim,this::face,this::eligible);
 private final KupalaThreat threat=new KupalaThreat(this,this::eligible,this::candidates);
 private Vec3 anchor,aim=new Vec3(0,0,1);
 private UUID locked;
 private int cooldown=24,transition,moveDelay,thirdIndex,lastSkill,parryCooldown;
 private long lastTargetCheck=-1000;
 private boolean parried;
 public KupalaBoss(EntityType<? extends KupalaBoss> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.seasonal.rules.SeasonalAttributes.kupala();}
 @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ATTACK,0);b.define(START,0L);b.define(ACTIVE,false);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 public int form(){return entityData.get(PHASE);}
 public Skill skill(){return Skill.byId(entityData.get(ATTACK));}
 public boolean active(){return entityData.get(ACTIVE);}
 public double age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 @Override protected Component getTypeName(){return Component.translatableWithFallback("entity.slavicmyths.kupala","Иван Купала — Владыка купальской ночи");}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}
 private boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA)&&distanceToSqr(p)<=TARGET_RANGE*TARGET_RANGE&&(anchor==null||p.position().distanceToSqr(anchor)<=ARENA_RANGE*ARENA_RANGE);}
 private List<Player> candidates(){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(TARGET_RANGE),this::eligible);}
 private Player resolve(UUID id){return id!=null&&level() instanceof ServerLevel w&&w.getEntity(id) instanceof Player p&&eligible(p)?p:null;}
 private void recordThreat(Player p,float damage,boolean ranged){threat.recordThreat(p,damage,ranged);}
 private boolean rangedRecently(Player p){return threat.rangedRecently(p);}
 private Player select(Player current){return threat.select(current);}
 @Override public boolean hurt(DamageSource source,float amount){
  if(!(level() instanceof ServerLevel)||!isAlive())return super.hurt(source,amount);
  Player attacker=source.getEntity() instanceof Player p?p:null;
  boolean ranged=source.is(DamageTypeTags.IS_PROJECTILE)||attacker!=null&&distanceTo(attacker)>9;
  if(source.is(net.minecraft.world.damagesource.DamageTypes.FALL))return false;
  if(attacker!=null&&eligible(attacker)&&!parried&&guardWindow(skill(),(int)age(0))&&source.getDirectEntity() instanceof AbstractArrow arrow){
   Vec3 toward=flat(arrow.position().subtract(position())).normalize();
   if(toward.dot(aim)>.25){parried=true;arrow.discard();recordThreat(attacker,2,true);return false;}
  }
  // One frontal melee block during the dedicated counter stance, never global immunity.
  if(attacker!=null&&eligible(attacker)&&skill()==Skill.WATER_COUNTER&&!parried&&!ranged&&guardWindow(skill(),(int)age(0))&&flat(attacker.position().subtract(position())).normalize().dot(aim)>.45){
   parried=true;recordThreat(attacker,2,false);return false;
  }
  float before=getHealth();boolean applied=super.hurt(source,amount);
  if(applied&&attacker!=null&&before>getHealth())recordThreat(attacker,before-getHealth(),ranged);
  return applied;
 }
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private void face(Vec3 direction){
  Vec3 d=flat(direction).normalize();if(d.lengthSqr()<.001)return;
  aim=d;float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);
 }
 private void clear(){entityData.set(ATTACK,0);locked=null;parried=false;if(!level().isClientSide)setDeltaMovement(0,getDeltaMovement().y,0);}
 private void begin(Skill a,Player target){
  face(target.position().subtract(position()));locked=target.getUUID();lastSkill=a.id;parried=false;
  getNavigation().stop();entityData.set(ATTACK,a.id);entityData.set(START,level().getGameTime());
  if(a.guard)parryCooldown=100;
  if(a.aerial)playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,1F,.7F);
  else if(a.guard)playSound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,1F,.85F);
 }
 private Skill choose(Player p){
  return org.slavicmyths.entity.boss.seasonal.kupala.ai.KupalaAttackSelection.choose(this,p,this::form,lastSkill,parryCooldown,this::rangedRecently,random::nextFloat,()->thirdIndex++,random::nextInt);
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
  if(anchor==null)anchor=position();
  if(parryCooldown>0)parryCooldown--;
  int phase=Math.max(form(),KupalaRules.phase(getHealth()));
  if(phase!=form()){entityData.set(PHASE,phase);clear();transition=18;thirdIndex=0;cooldown=10;}
  bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0F,1F));
  bar.setName(CreatureBossBar.healthLabel(getTypeName(),getHealth(),getMaxHealth()).copy().append(" • ").append(Component.translatableWithFallback("kupala.phase."+form(),"Фаза "+form())));
  if(transition>0){transition--;getNavigation().stop();return;}
  Skill a=skill();
  if(a!=Skill.NONE){
   Player p=resolve(locked);if(p==null){clear();cooldown=10;return;}
   int t=(int)age(0);if(t>=a.duration){clear();cooldown=KupalaRules.cooldown(form());return;}
   perform(w,a,p,t);return;
  }
  Player current=getTarget() instanceof Player p&&eligible(p)?p:null;
  long now=w.getGameTime();
  if(current==null||now-lastTargetCheck>=Math.max(20,50-form()*10)){current=select(current);setTarget(current);lastTargetCheck=now;}
  entityData.set(ACTIVE,current!=null);
  if(current==null){if(skill()!=Skill.NONE)clear();if(position().distanceToSqr(anchor)>16){if(tickCount%15==0)getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else getNavigation().stop();return;}
  if(cooldown>0)cooldown--;
  boolean air=airTarget(current.getY()-getY(),current.isFallFlying()||current.getAbilities().flying);
  getLookControl().setLookAt(current,45F,45F);
  if(--moveDelay<=0){
   moveDelay=5;
   if(distanceTo(current)>3.7){if(air)getNavigation().moveTo(current.getX(),getY(),current.getZ(),speed(form()));else getNavigation().moveTo(current,speed(form()));}
   else getNavigation().stop();
  }
  if(cooldown==0&&getSensing().hasLineOfSight(current)){Skill selected=choose(current);if(selected!=Skill.NONE)begin(selected,current);}
 }
 private void perform(ServerLevel w,Skill a,Player p,int t){combat.perform(w,a,p,t);}
 @Override public void die(DamageSource source){if(dead)return;clear();entityData.set(ACTIVE,false);getNavigation().stop();setTarget(null);bar.setProgress(0);bar.removeAllPlayers();super.die(source);}
 public float deathAge(float partial){return deathTime+partial;}
 @Override protected void tickDeath(){
  deathTime++;setDeltaMovement(0,getDeltaMovement().y,0);
  if(level() instanceof ServerLevel w){
   if(deathTime>=14&&deathTime%4==0){w.sendParticles(ParticleTypes.CLOUD,getX(),getY()+1.6,getZ(),12,.7,1,.7,.04);w.sendParticles(ParticleTypes.SPLASH,getX(),getY()+.5,getZ(),8,.6,.35,.6,.04);}
   if(deathTime>=60)remove(RemovalReason.KILLED);
  }
 }
 @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("KupalaPhase",form());if(anchor!=null){tag.putDouble("KupalaAnchorX",anchor.x);tag.putDouble("KupalaAnchorY",anchor.y);tag.putDouble("KupalaAnchorZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(PHASE,Math.max(KupalaRules.phase(getHealth()),Math.clamp(tag.getInt("KupalaPhase"),1,3)));if(tag.contains("KupalaAnchorX"))anchor=new Vec3(tag.getDouble("KupalaAnchorX"),tag.getDouble("KupalaAnchorY"),tag.getDouble("KupalaAnchorZ"));clear();}
}
