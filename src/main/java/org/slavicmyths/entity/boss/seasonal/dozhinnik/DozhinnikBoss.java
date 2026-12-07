package org.slavicmyths.entity.boss.seasonal.dozhinnik;

import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.dozhinnik.DozhinnikTerrain;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.wolf.WolfBleeding;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

/** Server-authoritative encounter with two real collision sizes and a distinct action set per phase. */
public final class DozhinnikBoss extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Integer> GROW=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.dozhinnik","Дожинник — Хранитель последнего снопа"),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS);
 private Vec3 anchor,origin,aim=new Vec3(0,0,1);
 private final List<Vec3> marks=new ArrayList<>();
 private final Set<UUID> waveHits=new HashSet<>();
 private UUID locked;
 private final DozhinnikAttackExecution combat=new DozhinnikAttackExecution(this,()->origin,()->aim,value->aim=value,this::face,()->locked,this::players,this::resolve,marks,waveHits);
 private int cooldown=25,moveDelay,phaseCursor,lastSkill,noTargetTicks;
 public DozhinnikBoss(EntityType<? extends DozhinnikBoss> t,Level w){super(t,w);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.seasonal.rules.SeasonalAttributes.dozhinnik();}
 @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ATTACK,0);b.define(START,0L);b.define(GROW,0);b.define(ACTIVE,false);}
 public int form(){return entityData.get(PHASE);}
 public Skill skill(){return Skill.byId(entityData.get(ATTACK));}
 public boolean active(){return entityData.get(ACTIVE);}
 public int growth(){return entityData.get(GROW);}
 public double age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 public float deathAge(float partial){return deathTime+partial;}
 public Vec3 arenaCenter(){return anchor==null?position():anchor;}
 @Override protected EntityDimensions getDefaultDimensions(Pose p){if(form()>1)return EntityDimensions.scalable(4.3F,7.5F).withEyeHeight(6.6F);float t=Math.clamp((growth()-20)/40F,0,1);t=t*t*(3-2*t);return EntityDimensions.scalable(1.05F+3.25F*t,1.5F+6F*t).withEyeHeight(1.23F+5.37F*t);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(PHASE)||key.equals(GROW))refreshDimensions();}
 @Override protected Component getTypeName(){return Component.translatableWithFallback("entity.slavicmyths.dozhinnik","Дожинник — Хранитель последнего снопа");}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){if(level() instanceof ServerLevel w)DozhinnikTerrain.get(w).end(w,getUUID());bar.removeAllPlayers();super.onRemovedFromLevel();}
 public boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA)&&distanceToSqr(p)<=TARGET_RANGE*TARGET_RANGE&&p.position().distanceToSqr(arenaCenter())<=ARENA_RANGE*ARENA_RANGE;}
 private List<Player> players(){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(TARGET_RANGE),this::eligible);}
 private Player resolve(UUID id){return id!=null&&level() instanceof ServerLevel w&&w.getEntity(id) instanceof Player p&&eligible(p)?p:null;}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private void face(Vec3 v){Vec3 d=flat(v).normalize();if(d.lengthSqr()<.001)return;aim=d;float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 private void clear(){entityData.set(ATTACK,0);locked=null;marks.clear();waveHits.clear();getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private void stats(){getAttribute(Attributes.ARMOR).setBaseValue(form()==1?8:form()==2?20:24);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(form()==1?.34:form()==2?.22:.27);}
 private boolean fullSizeSpace(ServerLevel w,Vec3 p){
  if(p.y+7.5>=w.getMaxBuildHeight())return false;
  AABB box=new AABB(p.x-2.15,p.y,p.z-2.15,p.x+2.15,p.y+7.5,p.z+2.15);
  for(double x:new double[]{box.minX,box.maxX})for(double z:new double[]{box.minZ,box.maxZ}){
   BlockPos cell=BlockPos.containing(x,p.y,z);if(!w.hasChunkAt(cell)||!w.getWorldBorder().isWithinBounds(cell))return false;
  }
  return w.noCollision(this,box)&&w.getEntitiesOfClass(LivingEntity.class,box,e->e!=this&&e.isAlive()&&!e.isSpectator()).isEmpty();
 }
 private boolean seekClearance(ServerLevel w){
  for(int radius=2;radius<=12;radius+=2)for(int i=0;i<8;i++){
   double a=i*Math.PI/4;BlockPos ground=DozhinnikTerrain.ground(w,getX()+Math.cos(a)*radius,getZ()+Math.sin(a)*radius,getY()+2,5);
   if(ground==null)continue;Vec3 p=Vec3.atBottomCenterOf(ground);
   if(p.distanceToSqr(arenaCenter())>ARENA_RANGE*ARENA_RANGE||!fullSizeSpace(w,p))continue;
   var path=getNavigation().createPath(ground,0);if(path!=null&&path.canReach()){getNavigation().moveTo(path,1.15);return true;}
  }return false;
 }
 private void transform(ServerLevel w){
  int g=growth();
  if(g==0&&skill()!=Skill.NONE)clear();
  if(!fullSizeSpace(w,position())){
   if(g>0){entityData.set(GROW,0);DozhinnikTerrain.get(w).end(w,getUUID());}
   // Do not stop a previously accepted path each tick. No wall destruction or forced teleport.
   if(tickCount%10==0)seekClearance(w);
   return;
  }
  getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);
  if(g==0){clear();DozhinnikTerrain.get(w).end(w,getUUID());entityData.set(GROW,1);return;}
  if(g<TRANSFORM){entityData.set(GROW,g+1);if(g%5==0){w.sendParticles(ParticleTypes.POOF,getX(),getY()+g*.08,getZ(),24,1.2,1.1,1.2,.055);if(g%15==0)playSound(SoundEvents.WOOD_BREAK,1.4F,.7F);}return;}
  entityData.set(PHASE,2);entityData.set(GROW,0);stats();phaseCursor=0;cooldown=28;playSound(SoundEvents.STONE_BREAK,2.4F,.5F);
  w.sendParticles(ParticleTypes.POOF,getX(),getY()+3,getZ(),70,2,2.3,2,.07);
 }
 private Skill choose(Player p){
  return org.slavicmyths.entity.boss.seasonal.dozhinnik.ai.DozhinnikAttackSelection.choose(this,p,this::form,lastSkill,()->phaseCursor++,random::nextInt);
 }
 private void begin(ServerLevel w,Skill a,Player p){
  origin=position();face(p.position().subtract(origin));locked=p.getUUID();lastSkill=a.id;marks.clear();waveHits.clear();
  if(a==Skill.ROOT_DOMINION||a==Skill.SKY_HARVEST||a==Skill.WOOD_MAZE||a==Skill.FINAL_REAP){
   players().stream().filter(q->distanceTo(q)<=a.reach&&(a!=Skill.SKY_HARVEST||air(q.getY()-getY(),q.isFallFlying()||q.getAbilities().flying))).sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(a==Skill.SKY_HARVEST?4:5).forEach(q->marks.add(q.position()));
  }
  if(marks.isEmpty())marks.add(p.position());
  getNavigation().stop();entityData.set(ATTACK,a.id);entityData.set(START,w.getGameTime());
  playSound(a==Skill.LOG_WALL||a==Skill.WOOD_MAZE||a==Skill.WOOD_AMBUSH?SoundEvents.WOOD_PLACE:SoundEvents.PLAYER_ATTACK_SWEEP,1.3F,form()==1?1.2F:.65F);
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(anchor==null)anchor=position();
  bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0F,1F));
  bar.setName(CreatureBossBar.healthLabel(getTypeName(),getHealth(),getMaxHealth()).copy().append(" • ").append(Component.translatableWithFallback("dozhinnik.phase."+form(),"Фаза "+form())));
  Player current=getTarget() instanceof Player p&&eligible(p)?p:null;
  if(current==null){current=players().stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(current);}
  entityData.set(ACTIVE,current!=null);
  if(current==null){
   if(noTargetTicks++==0){clear();entityData.set(GROW,0);DozhinnikTerrain.get(w).end(w,getUUID());}
   if(position().distanceToSqr(arenaCenter())>16){if(tickCount%15==0)getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else getNavigation().stop();
   return;
  }
  noTargetTicks=0;
  if(form()==1&&DozhinnikRules.phase(getHealth())>1){transform(w);return;}
  if(form()==2&&DozhinnikRules.phase(getHealth())==3&&skill()==Skill.NONE&&cooldown<=0){clear();entityData.set(PHASE,3);stats();phaseCursor=0;cooldown=24;}
  Skill a=skill();
  if(a!=Skill.NONE){
   int t=(int)age(0);if(t>=a.duration){clear();cooldown=DozhinnikRules.cooldown(form());return;}
   perform(w,a,t);return;
  }
  getLookControl().setLookAt(current,35,30);if(cooldown>0)cooldown--;
  if(--moveDelay<=0){moveDelay=7;double d=flat(current.position().subtract(position())).length();
   if(d>(form()==1?2.3:6.5)){if(air(current.getY()-getY(),current.isFallFlying()))getNavigation().moveTo(current.getX(),getY(),current.getZ(),form()==1?1.25:1);else getNavigation().moveTo(current,form()==1?1.25:1);}else getNavigation().stop();}
  if(cooldown==0&&getSensing().hasLineOfSight(current)){Skill s=choose(current);if(s!=Skill.NONE)begin(w,s,current);}
 }
 private void perform(ServerLevel w,Skill a,int t){combat.perform(w,a,t);}
 @Override public boolean hurt(DamageSource source,float amount){if(source.is(DamageTypes.FALL))return false;return super.hurt(source,amount);}
 @Override public void die(DamageSource source){if(dead)return;if(level() instanceof ServerLevel w)DozhinnikTerrain.get(w).end(w,getUUID());clear();entityData.set(ACTIVE,false);bar.removeAllPlayers();super.die(source);}
 @Override protected void tickDeath(){deathTime++;setDeltaMovement(0,getDeltaMovement().y,0);if(level() instanceof ServerLevel w){if(deathTime%4==0)w.sendParticles(ParticleTypes.POOF,getX(),getY()+getBbHeight()*.45,getZ(),12,getBbWidth()*.4,getBbHeight()*.3,getBbWidth()*.4,.04);if(deathTime>=60)remove(RemovalReason.KILLED);}}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("DozhinnikPhase",form());n.putInt("DozhinnikGrowth",growth());if(anchor!=null){n.putDouble("AnchorX",anchor.x);n.putDouble("AnchorY",anchor.y);n.putDouble("AnchorZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PHASE,Math.clamp(n.getInt("DozhinnikPhase"),1,3));entityData.set(GROW,Math.clamp(n.getInt("DozhinnikGrowth"),0,TRANSFORM));if(n.contains("AnchorX"))anchor=new Vec3(n.getDouble("AnchorX"),n.getDouble("AnchorY"),n.getDouble("AnchorZ"));stats();clear();}
}
