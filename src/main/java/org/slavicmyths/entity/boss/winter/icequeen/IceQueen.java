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

public final class IceQueen extends net.minecraft.world.entity.monster.Monster {
 public static final int IDLE=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.IDLE,SHOT=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SHOT,VOLLEY=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.VOLLEY,SUMMON=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SUMMON,STORM=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.STORM,THRUST=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.THRUST,SWEEP=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SWEEP,SPIN=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SPIN,COMBO=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.COMBO,GUARD=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.GUARD,TRANSFORM=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.TRANSFORM,YIELD=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.YIELD;
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), ACTION=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), FRAME=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), SHIELD=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), REACTIVE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> IMPACT_YAW=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.FLOAT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.ice_queen","Ледяная королева"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.NOTCHED_20);
 private long readyAt,nextAttack,nextSummon,nextStorm,nextGuard,nextCopy,stormUntil;
 private final Set<UUID> children=new HashSet<>(), participants=new HashSet<>(), stormViewers=new HashSet<>(), blockedShots=new HashSet<>();
 private Vec3 anchor; private int absent;
 private boolean inTrial;
 public IceQueen(EntityType<? extends IceQueen> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());bar.setColor(BossEvent.BossBarColor.WHITE);xpReward=0;}
 public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.queen(); }
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ACTION,IDLE);b.define(FRAME,0);b.define(SHIELD,0);b.define(REACTIVE,0);b.define(ACTIVE,false);b.define(IMPACT_YAW,0F);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 public int phase(){return entityData.get(PHASE);} public int action(){return entityData.get(ACTION);} public int frame(){return entityData.get(FRAME);} public int shields(){return entityData.get(SHIELD);} public int reactive(){return entityData.get(REACTIVE);} public float impactYaw(){return entityData.get(IMPACT_YAW);} public boolean active(){return entityData.get(ACTIVE);}
 @Override protected EntityDimensions getDefaultDimensions(Pose pose){return super.getDefaultDimensions(pose).scale(entityData!=null&&phase()==2?1.48F:1F,entityData!=null&&phase()==2?1.58F:1F);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(PHASE.equals(key))refreshDimensions();}
 private void phase(int p){entityData.set(PHASE,p);getAttribute(Attributes.ARMOR).setBaseValue(p==2?18:10);getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(p==2?6:4);getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(p==2?1:.8);refreshDimensions();}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean canFreeze(){return false;}
 @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){QueenSounds.play(this,Cue.STEP);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof QueenMinion m&&m.ownedBy(this)||super.isAlliedTo(e);}
 public boolean valid(Player p){return p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()&&anchor!=null&&p.position().distanceToSqr(anchor)<=QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS;}
 public boolean participant(Player p){return valid(p)&&participants.contains(p.getUUID());}
 public Player victim(){return getTarget() instanceof Player p&&participant(p)?p:null;}
 @Override protected InteractionResult mobInteract(Player p,InteractionHand h){
  if(level().isClientSide)return InteractionResult.SUCCESS;
  if(!(p instanceof ServerPlayer)||p.isSpectator()||p.isCreative())return InteractionResult.PASS;
  if(active()){if(valid(p))participants.add(p.getUUID());return InteractionResult.CONSUME;}
  long now=System.currentTimeMillis();
  if(!QueenRules.ready(now,readyAt)){p.displayClientMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.cooldown","Новое испытание доступно через %s мин.",Math.max(1,(readyAt-now+59999)/60000)),true);return InteractionResult.CONSUME;}
  if(action()==YIELD)return InteractionResult.CONSUME;
  startTrial(p);
  p.sendSystemMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.start","Докажи свою силу. Испытание началось!"));QueenSounds.play(this,Cue.TRIAL_START);return InteractionResult.CONSUME;
 }
 void startTrial(Player p){anchor=position();participants.clear();blockedShots.clear();participants.add(p.getUUID());inTrial=true;entityData.set(ACTIVE,true);phase(1);setHealth(getMaxHealth());setTarget(p);long t=level().getGameTime();nextAttack=t+30;nextSummon=t;nextStorm=t+200;nextGuard=t;nextCopy=t;absent=0;}
 long readyAt(){return readyAt;}
 private void begin(int a){entityData.set(ACTION,a);entityData.set(FRAME,0);getNavigation().stop();
  switch(a){
   case SHOT,VOLLEY,THRUST,SWEEP,SPIN,COMBO -> QueenSounds.play(this,Cue.ATTACK_CHARGE);
   case SUMMON -> QueenSounds.play(this,Cue.SUMMON);
   case STORM -> QueenSounds.play(this,Cue.STORM_START);
   case GUARD -> QueenSounds.play(this,Cue.GUARD);
   case TRANSFORM -> QueenSounds.play(this,Cue.PHASE_TRANSITION);
   case YIELD -> QueenSounds.play(this,Cue.YIELD);
  }}
 @Override public void setHealth(float hp){super.setHealth(inTrial?Math.max(QueenRules.VICTORY,hp):hp);}
 @Override public boolean hurt(DamageSource source,float amount){
  if(!(level() instanceof ServerLevel w)||!active()||amount<=0||source.is(DamageTypeTags.IS_FREEZING)||source.getEntity() instanceof QueenMinion)return false;
  Player p=source.getEntity() instanceof Player player?player:null;
  if(p==null&&source.getEntity() instanceof LivingEntity caster){UUID owner=CombatTargeting.affiliation(caster);if(owner!=null)p=w.getServer().getPlayerList().getPlayer(owner);}
  if(!valid(p))return false;
  participants.add(p.getUUID());
  if(action()==TRANSFORM)return false;
  Projectile incoming=source.getDirectEntity() instanceof Projectile shot?shot:null;
  if(incoming!=null&&blockedShots.contains(incoming.getUUID()))return false;
  if(shields()>0){if(incoming!=null)blockedShots.add(incoming.getUUID());entityData.set(SHIELD,QueenRules.consumeShield(shields()));QueenSounds.play(this,Cue.GUARD_HIT);FrostVisuals.burst(w,getEyePosition(),16);return false;}
  if(phase()==2&&(source.getDirectEntity() instanceof Projectile||source.is(DamageTypeTags.IS_PROJECTILE))&&QueenRules.blocksProjectile(random.nextFloat())){
   if(incoming!=null)blockedShots.add(incoming.getUUID());
   Vec3 from=source.getSourcePosition();if(from==null)from=p.position();Vec3 d=incoming!=null&&incoming.getDeltaMovement().lengthSqr()>.0001?incoming.getDeltaMovement().scale(-1):from.subtract(position());
   entityData.set(IMPACT_YAW,(float)Math.toDegrees(Math.atan2(-d.x,d.z)));entityData.set(REACTIVE,8);QueenSounds.play(this,Cue.GUARD_HIT);FrostVisuals.burst(w,getEyePosition(),8);return false;
  }
  boolean hit=super.hurt(source,amount);
  if(getHealth()<=QueenRules.VICTORY&&phase()==2){win(w);return true;}
  if(getHealth()<=QueenRules.PHASE_TWO&&phase()==1){setHealth(QueenRules.PHASE_TWO);cleanup(w);phase(2);begin(TRANSFORM);nextCopy=w.getGameTime()+65;nextGuard=w.getGameTime()+100;nextAttack=w.getGameTime()+65;}
  return hit;
 }
 private void cleanup(ServerLevel w){for(UUID id:children){Entity e=w.getEntity(id);if(e instanceof QueenMinion m&&m.ownedBy(this)){FrostVisuals.burst(w,e.position().add(0,.8,0),12);e.discard();}}children.clear();entityData.set(SHIELD,0);entityData.set(REACTIVE,0);stormUntil=0;restoreStorm(w);blockedShots.clear();}
 private void win(ServerLevel w){if(!active())return;setHealth(QueenRules.VICTORY);inTrial=false;entityData.set(ACTIVE,false);readyAt=QueenRules.nextTrial(System.currentTimeMillis());cleanup(w);setTarget(null);begin(YIELD);org.slavicmyths.winter.WinterPalace.reward(w,this);for(UUID id:participants){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null){FrostCold.stop(p);org.slavicmyths.content.accessories.winter.WinterAccessories.queenVictory(p);p.sendSystemMessage(Component.translatableWithFallback("message.slavicmyths.ice_queen.victory","Ты доказал свою силу. Испытание завершено."));}}participants.clear();}
 private void restoreStorm(ServerLevel w){for(UUID id:stormViewers){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null)restoreTime(p);}stormViewers.clear();}
 private static void restoreTime(ServerPlayer p){var level=p.serverLevel();p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(level.getGameTime(),level.getDayTime(),level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)));}
 private void updateStorm(ServerLevel w,long now){
  if(stormUntil<=now||phase()!=1||anchor==null){if(!stormViewers.isEmpty())restoreStorm(w);return;}
  if(tickCount%5!=0)return;var present=new HashSet<UUID>();
  for(ServerPlayer v:w.getPlayers(p->p.position().distanceToSqr(anchor)<=QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS)){present.add(v.getUUID());v.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(now,18000,false));if(tickCount%10==0){w.sendParticles(v,ParticleTypes.SNOWFLAKE,false,v.getX(),v.getY()+3,v.getZ(),60,7,4,7,.1);if(participant(v))FrostCold.add(v,1.0);}}
  for(UUID id:stormViewers)if(!present.contains(id)){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null)restoreTime(p);}stormViewers.clear();stormViewers.addAll(present);
  if(tickCount%80==0)QueenSounds.play(this,Cue.STORM_LOOP);
 }
 private void abort(ServerLevel w){cleanup(w);inTrial=false;entityData.set(ACTIVE,false);phase(1);setHealth(getMaxHealth());setTarget(null);begin(IDLE);participants.clear();}
 private List<ServerPlayer> players(ServerLevel w){return w.getPlayers(this::participant);}
 private void face(Player p){getLookControl().setLookAt(p,45,45);Vec3 d=p.position().subtract(position());float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 private void launch(Player p,int count){Vec3 aim=p.getEyePosition();Vec3 side=p.position().subtract(position()).multiply(1,0,1).normalize().yRot((float)Math.PI/2);
  float scale=phase()==2?1.48F:1F;Vec3 forward=p.position().subtract(position()).multiply(1,0,1).normalize();Vec3 origin=position().add(0,1.47F*scale,0).add(forward.scale(1.05F*scale)).add(side.scale(.36F*scale));
  for(int i=0;i<count;i++)FrostShard.launchAt(this,origin,aim.add(side.scale((i-(count-1)/2F)*1.8)),count==1?(phase()==1?10:14):(phase()==1?7:9),phase()==1?6:8);
  QueenSounds.play(this,Cue.MAGIC_CAST);FrostVisuals.burst((ServerLevel)level(),getEyePosition(),12);
 }
 private void melee(ServerLevel w,float damage,double reach,double angle){boolean hit=false;for(ServerPlayer p:players(w)){if(FrostWorld.cone(this,p,reach,angle)&&p.hurt(damageSources().mobAttack(this),damage)){FrostCold.add(p,8);hit=true;}}if(hit)QueenSounds.play(this,Cue.ATTACK_HIT);else playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.0F,.85F);FrostVisuals.ring(w,position(),reach,.7,18);}
 private void summon(ServerLevel w,boolean copies){
  children.removeIf(id->!(w.getEntity(id) instanceof QueenMinion m)||!m.isAlive());
  int cap=copies?QueenRules.MAX_COPIES:QueenRules.MAX_MINIONS;
  QueenContent.Kind kind=copies?QueenContent.Kind.MELEE_COPY:QueenContent.Kind.values()[QueenRules.summonKind(random.nextInt(100))];
  if(kind==QueenContent.Kind.LARGE_GOLEM&&children.stream().anyMatch(id->w.getEntity(id) instanceof QueenMinion m&&m.kind()==kind))return;
  int count=copies?2+random.nextInt(2):kind==QueenContent.Kind.LARGE_GOLEM?1:2;
  for(int i=0;i<count&&children.size()<cap;i++){
   QueenContent.Kind k=copies?(i%2==0?QueenContent.Kind.MELEE_COPY:QueenContent.Kind.RANGED_COPY):kind;
   double a=random.nextDouble()*Math.PI*2;Vec3 at=FrostWorld.safe(w,position().add(Math.cos(a)*4,0,Math.sin(a)*4),k.width,k.height,4);if(at==null)continue;
   QueenMinion m=QueenContent.MINIONS.get(k).get().create(w);if(m==null)continue;m.bind(getUUID());m.moveTo(at);if(w.addFreshEntity(m)){children.add(m.getUUID());FrostVisuals.burst(w,at.add(0,1,0),24);QueenSounds.play(m,Cue.MINION_ARRIVAL);}
  }
 }
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w))return;long now=w.getGameTime();bar.setProgress(getHealth()/getMaxHealth());if(reactive()>0)entityData.set(REACTIVE,reactive()-1);
  if(tickCount%240==0&&action()==IDLE)QueenSounds.play(this,Cue.AMBIENT);
  if(!active()){getNavigation().stop();if(action()==YIELD){entityData.set(FRAME,frame()+1);if(frame()>=50){phase(1);begin(IDLE);}}return;}
  if(anchor==null||position().distanceToSqr(anchor)>QueenRules.ARENA_RADIUS*QueenRules.ARENA_RADIUS){abort(w);return;}
  Player p=victim();if(p==null){p=players(w).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(p);}
  if(p==null){updateStorm(w,now);if(++absent>=200)abort(w);return;}absent=0;face(p);
  updateStorm(w,now);
  if(action()!=IDLE){
   int f=frame()+1;entityData.set(FRAME,f);int a=action();
   if(f==12){switch(a){case SHOT->launch(p,1);case VOLLEY->launch(p,phase()==1?5:7);case SUMMON->summon(w,phase()==2);case STORM->{stormUntil=now+1000;FrostVisuals.ring(w,position(),6,.1,32);}case GUARD->{entityData.set(SHIELD,QueenRules.SHIELDS);}case THRUST->melee(w,24,5,30);case SWEEP->melee(w,20,5.5,95);case SPIN->melee(w,22,5.5,180);case COMBO->melee(w,12,5,45);}}
   if(a==COMBO&&(f==22||f==32))melee(w,12,5,45);
   if(a==TRANSFORM&&f%5==0)FrostVisuals.burst(w,getEyePosition(),20);
   if(f>=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.duration(a))begin(IDLE);
   return;
  }
  if(phase()==1&&now>=nextSummon){nextSummon=now+QueenRules.SUMMON_INTERVAL;begin(SUMMON);return;}
  if(phase()==1&&now>=nextStorm){nextStorm=now+1800;begin(STORM);return;}
  if(phase()==2&&now>=nextGuard&&shields()==0){nextGuard=now+600;begin(GUARD);return;}
  if(phase()==2&&now>=nextCopy){nextCopy=now+900;begin(SUMMON);return;}
  if(now>=nextAttack){double d=distanceToSqr(p);int a=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.choose(phase(),d,random::nextInt);
   nextAttack=now+org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.cooldown(a);begin(a);return;}
  if(phase()==2&&distanceToSqr(p)>16)getNavigation().moveTo(p,1.1);else if(phase()==1&&distanceToSqr(p)<25){Vec3 away=position().subtract(p.position()).multiply(1,0,1).normalize().scale(4);getNavigation().moveTo(getX()+away.x,getY(),getZ()+away.z,1);}else getNavigation().stop();
 }
 @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return QueenSounds.event(Cue.HURT);}
 @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return QueenSounds.event(Cue.DEATH);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeQueen(n,readyAt,active());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var balanceHp=getAttribute(Attributes.MAX_HEALTH);if(balanceHp!=null&&(balanceHp.getBaseValue()==3000D||balanceHp.getBaseValue()==1800D)){float previousHealth=getHealth(),previousMax=getMaxHealth();balanceHp.setBaseValue(QueenRules.HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(previousHealth,previousMax,getMaxHealth()));}readyAt=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.queenReadyAt(n);inTrial=false;entityData.set(ACTIVE,false);phase(1);if(org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.queenInterrupted(n))setHealth(getMaxHealth());}
}
