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
 private record Aggro(double score,long tick,long rangedTick){}
 private final Map<UUID,Aggro> aggro=new HashMap<>();
 private Vec3 anchor,aim=new Vec3(0,0,1);
 private UUID locked;
 private int cooldown=24,transition,moveDelay,thirdIndex,lastSkill,parryCooldown;
 private long lastTargetCheck=-1000;
 private boolean parried;
 public KupalaBoss(EntityType<? extends KupalaBoss> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,MAX_HP).add(Attributes.ARMOR,12).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.FOLLOW_RANGE,TARGET_RANGE).add(Attributes.KNOCKBACK_RESISTANCE,1);}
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
 private void recordThreat(Player p,float damage,boolean ranged){
  if(!eligible(p))return;long now=level().getGameTime();Aggro old=aggro.get(p.getUUID());double prev=old==null?0:decay(old.score,now-old.tick);
  aggro.put(p.getUUID(),new Aggro(threat(prev,damage,distanceTo(p),ranged),now,ranged?now:old==null?-10000:old.rangedTick));
 }
 private double score(Player p,Player current,long now){Aggro a=aggro.get(p.getUUID());return priority(a==null?0:decay(a.score,now-a.tick),distanceTo(p),p==current);}
 private boolean rangedRecently(Player p){Aggro a=aggro.get(p.getUUID());return a!=null&&level().getGameTime()-a.rangedTick<=120;}
 private Player select(Player current){
  long now=level().getGameTime();aggro.entrySet().removeIf(e->now-e.getValue().tick>600||decay(e.getValue().score,now-e.getValue().tick)<.1);
  return candidates().stream().max(Comparator.comparingDouble(p->score(p,current,now))).orElse(null);
 }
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
 private static final Skill[] THIRD={Skill.WHIRLWIND,Skill.SIX_BLADES,Skill.DUAL_FALL,Skill.UNITY};
 private Skill choose(Player p){
  double dist=distanceTo(p);boolean air=airTarget(p.getY()-getY(),p.isFallFlying()||p.getAbilities().flying);
  if(air&&dist<=TARGET_RANGE)return form()==3?Skill.SKY_PURSUIT:Skill.SKY_CUT;
  if(!air&&rangedRecently(p)&&dist>=8&&dist<=20&&parryCooldown==0&&random.nextFloat()<.24F)return Skill.PARRY;
  if(!air&&rangedRecently(p)&&dist>6&&dist<=22)return Skill.HUNT;
  if(dist>5.5){
   if(!air&&dist<=12)return form()>=2&&lastSkill!=Skill.DOUBLE_DASH.id?Skill.DOUBLE_DASH:Skill.LUNGE;
   return Skill.NONE;
  }
  if(form()==3)return THIRD[Math.floorMod(thirdIndex++,THIRD.length)];
  List<Skill> choices=new ArrayList<>(List.of(Skill.FIRE_SWEEP,Skill.WATER_LOW,Skill.CROSS,Skill.LUNGE));
  if(form()==2){choices.add(Skill.DANCE);choices.add(Skill.FIRE_WHEEL);if(parryCooldown==0)choices.add(Skill.WATER_COUNTER);choices.add(Skill.DOUBLE_DASH);}
  choices.removeIf(s->s.id==lastSkill);return choices.get(random.nextInt(choices.size()));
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
 private void perform(ServerLevel w,Skill a,Player p,int t){
  getNavigation().stop();
  int first=a.strikes.isEmpty()?17:a.strikes.getFirst().tick();
  if(t<Math.min(8,first-4))face(p.position().subtract(position()));
  // Bounded physical movement; no teleport and no damage before contact.
  if(a.aerial&&a!=Skill.DUAL_FALL&&t>=9&&t<(a==Skill.SKY_PURSUIT?42:first)&&anchor!=null&&position().distanceToSqr(anchor)<ARENA_RANGE*ARENA_RANGE&&getSensing().hasLineOfSight(p)){
   Vec3 delta=p.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter());
   if(delta.length()>3.5){Vec3 velocity=delta.normalize().scale(Math.min(1.25,delta.length()*.22));setDeltaMovement(velocity.x,Math.clamp(velocity.y+.08,-.9,1.15),velocity.z);}
  }else if(!a.aerial&&a.approach>0&&t>=8&&t<first&&distanceTo(p)>3.4&&getSensing().hasLineOfSight(p)){
   Vec3 d=flat(p.position().subtract(position())).normalize();setDeltaMovement(d.x*.88,getDeltaMovement().y,d.z*.88);
  }
  if(a==Skill.DUAL_FALL&&getSensing().hasLineOfSight(p)){
   if(t==9){Vec3 d=flat(p.position().subtract(position())).normalize();setDeltaMovement(d.x*.48,.86,d.z*.48);}
   if(t>=21&&t<32&&!onGround()){Vec3 d=flat(p.position().subtract(position()));Vec3 v=d.length()>2?d.normalize().scale(.45):Vec3.ZERO;setDeltaMovement(v.x,-.9,v.z);}
  }
  // Second physical lunge for the double dash, aim frozen shortly before the second hit.
  if(a==Skill.DOUBLE_DASH&&t>=25&&t<34){if(t<29)face(p.position().subtract(position()));if(distanceTo(p)>3.4&&getSensing().hasLineOfSight(p))setDeltaMovement(aim.x*.95,getDeltaMovement().y,aim.z*.95);}
  if(a==Skill.WHIRLWIND&&t>=10&&t<44&&distanceTo(p)>3.2&&getSensing().hasLineOfSight(p)){Vec3 d=flat(p.position().subtract(position())).normalize();setDeltaMovement(d.x*.42,getDeltaMovement().y,d.z*.42);}
  // Re-orient only between telegraphed hits, not on the impact tick.
  for(Strike s:a.strikes){
   if(t==s.tick()-5)face(p.position().subtract(position()));
   if(t==s.tick()-4||t==s.tick()-2)telegraph(w,s);
   if(t==s.tick()-4)playSound(s.element()==Element.FIRE?net.minecraft.sounds.SoundEvents.FIRECHARGE_USE:s.element()==Element.WATER?net.minecraft.sounds.SoundEvents.PLAYER_SPLASH:net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,.85F,s.element()==Element.BOTH?.6F:1.1F);
   if(t==s.tick()&&(a!=Skill.DUAL_FALL||onGround()))impact(w,s);
  }
  if(a.guard&&guardWindow(a,t)&&t%4==0)w.sendParticles(ParticleTypes.ENCHANT,getX(),getY()+2,getZ(),5,.5,.4,.5,.02);
 }
 private boolean vertical(Strike s,Player p){
  double dy=p.getBoundingBox().getCenter().y-getBoundingBox().getCenter().y;
  return switch(s.arc()){case LOW->dy>=-2.8&&dy<=.8;case UPPER->dy>=-2.3&&dy<=3.5;case SLAM->Math.abs(dy)<=3.4;default->Math.abs(dy)<=2.5;};
 }
 private void telegraph(ServerLevel w,Strike s){
  var particle=s.element()==Element.FIRE?ParticleTypes.FLAME:s.element()==Element.WATER?ParticleTypes.SPLASH:ParticleTypes.CLOUD;
  double heading=Math.atan2(aim.z,aim.x),arc=Math.toRadians(s.angle());
  double y=getY()+(s.arc()==Arc.LOW?.5:s.arc()==Arc.UPPER?3:1.7);
  for(int i=0;i<=18;i++){double a=heading-arc*.5+arc*i/18;w.sendParticles(particle,getX()+Math.cos(a)*s.reach(),y,getZ()+Math.sin(a)*s.reach(),1,.02,.02,.02,0);}
 }
 private void impact(ServerLevel w,Strike s){
  telegraph(w,s);
  playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,1.35F,s.element()==Element.FIRE?.8F:s.element()==Element.WATER?1.2F:.6F);
  for(Player p:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(s.reach(),4,s.reach()),this::eligible)){
   if(!vertical(s,p)||!getSensing().hasLineOfSight(p))continue;
   Vec3 offset=flat(p.position().subtract(position()));
   double distance=offset.length(),dot=distance<.01?1:offset.normalize().dot(aim);
   if(!inArc(distance,dot,s.reach(),s.angle()))continue;
   // Actual 3D blade reach for aerial strikes: no ground-only hit or remote hit.
   if(s.arc()==Arc.UPPER&&getBoundingBox().getCenter().distanceTo(p.getBoundingBox().getCenter())>s.reach()+.5)continue;
   if(p.hurt(MythDamageSources.caused("kupala_blade",this),s.damage()))KupalaElements.apply(this,p,s.element());
  }
 }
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
