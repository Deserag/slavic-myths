package org.slavicmyths.entity.boss.nether.cinder;

import org.slavicmyths.blackcinder.CinderBlocks;
import org.slavicmyths.blackcinder.CinderConfig;
import org.slavicmyths.blackcinder.CinderContent;
import org.slavicmyths.blackcinder.CinderDamage;
import org.slavicmyths.blackcinder.CinderEncounters;
import org.slavicmyths.blackcinder.CinderSounds;
import org.slavicmyths.blackcinder.CinderWorldgen;
import org.slavicmyths.blackcinder.ZharenitsaSeals;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.blackcinder.CinderContent.Kind;

/** Authoritative finite attacks; entity-local work, never world/chunk searches. */
public final class CinderMob extends PathfinderMob {
 public enum Action { IDLE,BITE,CLAW,COAL,SMOKE,PULSE,RING,SPIKES,SHIFT,VORTEX,PHASE }
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(CinderMob.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(CinderMob.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> PHASE=SynchedEntityData.defineId(CinderMob.class,EntityDataSerializers.BOOLEAN);
 public final Kind kind;
 private int cooldown,anger,sequence;
 private final CinderAttackExecution combat=new CinderAttackExecution(this);
 private BlockPos home;
 private boolean rewarded;
 private UUID provoker;
 private boolean journalRegistered;
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,net.minecraft.network.chat.Component.translatable("entity.slavicmyths.zharenitsa"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
 public CinderMob(EntityType<? extends CinderMob> type,Level level,Kind kind){
  super(type,level);this.kind=kind;xpReward=kind==Kind.SPARKLING?0:kind==Kind.ZHARENITSA?60:12;
  getAttribute(Attributes.MAX_HEALTH).setBaseValue(CinderConfig.health(kind));setHealth(getMaxHealth());
  if(flying()){setNoGravity(true);moveControl=new FlyingMoveControl(this,15,true);navigation=new FlyingPathNavigation(this,level);}
 }
 public static AttributeSupplier.Builder attributes(Kind k){return org.slavicmyths.entity.boss.nether.rules.NetherEntityAttributes.cinder(k);}
 @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)):super.getAttributeValue(a);}
 public boolean flying(){return kind==Kind.ASH_SPIRIT||kind==Kind.SPARKLING||kind==Kind.ZHARENITSA;}
 public boolean second(){return entityData.get(PHASE);}
 public Action action(){return Action.values()[Math.clamp(entityData.get(ACTION),0,Action.values().length-1)];}
 public float actionTime(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 public void home(BlockPos pos){home=pos.immutable();setPersistenceRequired();}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(START,0L);b.define(PHASE,false);}
 @Override protected void registerGoals(){
  goalSelector.addGoal(1,new FloatGoal(this));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12));goalSelector.addGoal(7,new RandomLookAroundGoal(this));
  goalSelector.addGoal(0,new Goal(){
   {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
   @Override public boolean canUse(){return kind!=Kind.SPARKLING&&getTarget()!=null&&getTarget().isAlive();}
   @Override public void tick(){var target=getTarget();if(target!=null)getLookControl().setLookAt(target,25,25);if(action()!=Action.IDLE)navigation.stop();}
  });
  targetSelector.addGoal(1,new HurtByTargetGoal(this));
  targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,10,true,false,p->kind!=Kind.SPARKLING&&kind!=Kind.ASH_SPIRIT));
 }
 @Override public void setTarget(LivingEntity target){super.setTarget(kind==Kind.SPARKLING?null:target);}
 @Override public boolean canAttack(LivingEntity target){return kind!=Kind.SPARKLING&&!(target instanceof CinderMob)&&!target.getType().is(org.slavicmyths.combat.CombatTargeting.PROTECTED)&&super.canAttack(target);}
 @Override public boolean isAlliedTo(Entity entity){return entity instanceof CinderMob||super.isAlliedTo(entity);}
 @Override public boolean hurt(DamageSource source,float amount){boolean result=super.hurt(source,amount);if(result&&!level().isClientSide&&kind==Kind.ASH_SPIRIT&&source.getEntity() instanceof LivingEntity attacker&&canAttack(attacker)){anger=400;provoker=attacker.getUUID();setTarget(attacker);}return result;}
 public static int windup(Action a){return org.slavicmyths.entity.boss.nether.cinder.rules.CinderActionRules.windup(a);}
 boolean runeSilenceBlocks(Action a){return kind!=Kind.ZHARENITSA&&(a==Action.SMOKE||a==Action.PULSE||a==Action.COAL)&&org.slavicmyths.content.runes.sisters.SisterRunes.silenced(this);}
 private void begin(Action a){if(runeSilenceBlocks(a))return;entityData.set(ACTION,a.ordinal());entityData.set(START,level().getGameTime());combat.begin(a);navigation.stop();playSound(CinderSounds.get(switch(a){case RING->"ring";case SPIKES->"spikes";case VORTEX->"vortex";case SHIFT,SMOKE->"shift";case PHASE->"phase";default->kind==Kind.COAL_CRAWLER?"crawler_warn":kind==Kind.ASH_SPIRIT?"spirit_warn":"pekelnik_warn";}),.65F,1);}
 @Override public void tick(){
  super.tick();if(level().isClientSide){if(kind==Kind.SPARKLING&&tickCount%6==0)level().addParticle(ParticleTypes.SMALL_FLAME,getX()+(random.nextDouble()-.5)*.5,getY()+.3,getZ()+(random.nextDouble()-.5)*.5,0,.015,0);return;}
  if(kind==Kind.ZHARENITSA&&home!=null&&!journalRegistered&&level() instanceof ServerLevel server){journalRegistered=true;if(!CinderEncounters.get(server).register(home.asLong(),getUUID())){discard();return;}}
  if(kind==Kind.SPARKLING){setTarget(null);if(tickCount%80==0&&random.nextInt(4)==0)playSound(CinderSounds.get("spark_idle"),.12F,1);}
  if(kind==Kind.ASH_SPIRIT&&anger>0&&--anger==0)setTarget(null);
  if(kind==Kind.ASH_SPIRIT&&anger==0)setTarget(null);
  if(kind==Kind.ASH_SPIRIT&&anger>0&&getTarget()==null&&provoker!=null&&level() instanceof ServerLevel server&&server.getEntity(provoker) instanceof LivingEntity attacker&&attacker.isAlive()&&distanceToSqr(attacker)<32*32&&canAttack(attacker))setTarget(attacker);
  if(flying()){
   setNoGravity(true);
   if(action()==Action.IDLE && getTarget()==null&&tickCount%60==0){var p=position().add(random.nextDouble()*6-3,random.nextDouble()*2-1,random.nextDouble()*6-3);if(safe(p,false))moveControl.setWantedPosition(p.x,p.y,p.z,.5);}
   // A boss remains close to the arena floor rather than drifting out of reach.
   if(kind==Kind.ZHARENITSA&&home!=null&&getY()>home.getY()+3)setDeltaMovement(getDeltaMovement().add(0,-.08,0));
  }
  if(kind==Kind.ZHARENITSA){bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));if(!second()&&getHealth()<=getMaxHealth()*.5F&&isAlive()){entityData.set(PHASE,true);begin(Action.PHASE);}if(home!=null&&distanceToSqr(Vec3.atCenterOf(home))>48*48){setTarget(null);navigation.moveTo(home.getX()+.5,home.getY()+1,home.getZ()+.5,1);}}
  if(cooldown>0)cooldown--;
  if(action()!=Action.IDLE){
   combat.tick();
   return;
  }
  var target=getTarget();if(target==null||!target.isAlive()||!canAttack(target)){setTarget(null);return;}
  if(target instanceof Player p&&(p.isCreative()||p.isSpectator())){setTarget(null);return;}
  getLookControl().setLookAt(target,25,25);
  double d=distanceToSqr(target);if(tickCount%10==0)navigation.moveTo(target,1.05);
  if(cooldown>0||!hasLineOfSight(target)||d>32*32)return;
  Action selected=org.slavicmyths.entity.boss.nether.cinder.rules.CinderActionRules.select(kind,d,target,this::floorY,this::second,()->sequence++);
  if(selected!=null)begin(selected);
 }
 boolean safe(Vec3 p,boolean ground){return CinderMovement.safe(this,p,ground);}
 double floorY(){return CinderMovement.floorY(this,home);}
 boolean pathClear(Vec3 p){return CinderMovement.pathClear(this,p);}
 BlockPos homePosition(){return home;}
 void completeAttack(){entityData.set(ACTION,0);cooldown=kind==Kind.ZHARENITSA?(second()?18:28):40;}
 @Override public boolean doHurtTarget(Entity entity){return false;}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(kind==Kind.ZHARENITSA)bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s){return CinderSounds.get("hurt");}
 @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return CinderSounds.get("death");}
 @Override protected void dropCustomDeathLoot(ServerLevel level,DamageSource source,boolean hit){
  super.dropCustomDeathLoot(level,source,hit);if(rewarded||kind==Kind.SPARKLING)return;rewarded=true;
  if(kind==Kind.ZHARENITSA){if(home==null||!CinderEncounters.get(level).canClaim(home.asLong(),getUUID())){
    if(source.getEntity() instanceof ServerPlayer player)player.displayClientMessage(net.minecraft.network.chat.Component.translatable("cinder.boss.no_arena_reward"),false);
    return;
   }
   ServerPlayer winner=source.getEntity() instanceof ServerPlayer p?p:getKillCredit() instanceof ServerPlayer p?p:null;
   if(winner!=null){var pin=org.slavicmyths.losthalls.BossRewardInbox.prepare(level.getServer(),"zharenitsa:"+level.dimension().location()+":"+home.asLong(),"zharenitsa_head",winner.getUUID(),0,level.getServer().overworld().getGameTime());if(pin==null)return;}
   if(!CinderEncounters.get(level).claim(home.asLong(),getUUID()))return;if(winner==null)spawnAtLocation(CinderBlocks.get("zharenitsa_head").asItem());spawnAtLocation(new ItemStack(ZharenitsaSeals.SEAL.get(),4+random.nextInt(3)));spawnAtLocation(CinderContent.RUNE.get());
   var soul=new ItemStack(org.slavicmyths.content.runes.RuneFoundation.item("soul"));var tag=new CompoundTag();tag.putBoolean("slavicmyths_infected_medium",true);soul.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));soul.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.translatable("item.slavicmyths.infected_medium_soul"));spawnAtLocation(soul);
  }
 }
 @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putBoolean("CinderSecond",second());t.putBoolean("CinderRewarded",rewarded);t.putInt("CinderSequence",sequence);t.putInt("CinderAnger",anger);if(provoker!=null)t.putUUID("CinderProvoker",provoker);if(home!=null)t.putLong("CinderHome",home.asLong());}
 @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(kind==Kind.ZHARENITSA){var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==750D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(1200D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}var armor=getAttribute(Attributes.ARMOR);if(armor!=null&&armor.getBaseValue()==0D)armor.setBaseValue(6D);var damage=getAttribute(Attributes.ATTACK_DAMAGE);if(damage!=null&&damage.getBaseValue()==14D)damage.setBaseValue(17.5D);}entityData.set(PHASE,t.getBoolean("CinderSecond")||kind==Kind.ZHARENITSA&&getHealth()<=getMaxHealth()*.5F);rewarded=t.getBoolean("CinderRewarded");sequence=Math.max(0,t.getInt("CinderSequence"));anger=Math.clamp(t.getInt("CinderAnger"),0,400);provoker=t.hasUUID("CinderProvoker")?t.getUUID("CinderProvoker"):null;if(t.contains("CinderHome"))home=BlockPos.of(t.getLong("CinderHome"));entityData.set(ACTION,0);setDeltaMovement(Vec3.ZERO);combat.clearSmoke();cooldown=40;}
}
