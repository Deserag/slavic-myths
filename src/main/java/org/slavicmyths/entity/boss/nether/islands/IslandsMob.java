package org.slavicmyths.entity.boss.nether.islands;

import org.slavicmyths.burningislands.IslandsSounds;
import org.slavicmyths.burningislands.MagmaCombat;
import org.slavicmyths.burningislands.MagmaEncounters;
import org.slavicmyths.burningislands.MagmaRewards;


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
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.burningislands.IslandsContent.Kind;
import org.slavicmyths.burningislands.MagmaCombat.Action;

/** Neutral until actually hurt. Entity-local, server-owned casts; no terrain editing or summons. */
public final class IslandsMob extends PathfinderMob {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(IslandsMob.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(IslandsMob.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> SECOND=SynchedEntityData.defineId(IslandsMob.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Integer> EXPOSED=SynchedEntityData.defineId(IslandsMob.class,EntityDataSerializers.INT);
 public final Kind kind;
 private int cooldown,anger,alarmCooldown,sequence;
 private final MagmaAttackExecution combat=new MagmaAttackExecution(this);
 private UUID provoker,lastPlayer;
 private BlockPos home;
 private final Set<UUID> participants=new HashSet<>();
 private boolean rewarded,journalChecked;
 public void bindNatural(net.minecraft.core.BlockPos at){home=at.immutable();setPersistenceRequired();}
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,net.minecraft.network.chat.Component.translatable("entity.slavicmyths.magma_lord"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
 public IslandsMob(EntityType<? extends IslandsMob> type,Level level,Kind kind){super(type,level);this.kind=kind;xpReward=kind==Kind.MAGMA_LORD?60:kind==Kind.VENT_GOLEM?15:5;}
 public static AttributeSupplier.Builder attributes(Kind k){return org.slavicmyths.entity.boss.nether.rules.NetherEntityAttributes.islands(k);}
 public boolean boss(){return kind==Kind.MAGMA_LORD;}
 @Override protected boolean shouldDespawnInPeaceful(){return boss();}
 /** Category alone does not remove a PathfinderMob. Keep ordinary neutral island fauna. */
 private boolean peacefulBoss(){return boss()&&level().getDifficulty()==Difficulty.PEACEFUL;}
 @Override public void remove(Entity.RemovalReason reason){
  // Includes discard/checkDespawn, unload, dimension removal and the normal death path.
  if(!level().isClientSide)bar.removeAllPlayers();
  super.remove(reason);
 }
 @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)):super.getAttributeValue(a);}
 public boolean second(){return entityData.get(SECOND);}
 public boolean exposed(){return entityData.get(EXPOSED)>0;}
 public Action action(){return Action.values()[Math.clamp(entityData.get(ACTION),0,Action.values().length-1)];}
 public float actionTime(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 /** Future natural-arena generator must bind this before adding the entity. No command creates terrain. */
 public void bindArena(BlockPos at){home=at.immutable();setPersistenceRequired();}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(START,0L);b.define(SECOND,false);b.define(EXPOSED,0);}
 @Override protected void registerGoals(){
  goalSelector.addGoal(0,new Goal(){
   {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
   @Override public boolean canUse(){return action()!=Action.IDLE||getTarget()!=null;}
   @Override public void tick(){if(getTarget()!=null)getLookControl().setLookAt(getTarget(),25,25);if(action()!=Action.IDLE)navigation.stop();}
  });
  goalSelector.addGoal(1,new FloatGoal(this));
  goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));
  goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,10));
  goalSelector.addGoal(7,new RandomLookAroundGoal(this));
 }
 @Override public boolean canAttack(LivingEntity e){return !(e instanceof IslandsMob)&&!e.getType().is(org.slavicmyths.combat.CombatTargeting.PROTECTED)&&!(e instanceof Player p&&(p.isCreative()||p.isSpectator()))&&super.canAttack(e);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof IslandsMob||super.isAlliedTo(e);}
 private void remember(LivingEntity attacker){provoker=attacker.getUUID();anger=600;if(participants.size()<16)participants.add(provoker);setTarget(attacker);}
 @Override public boolean hurt(DamageSource source,float amount){
  if(!level().isClientSide&&peacefulBoss()){discard();return false;}
  // Chest is a real spatial weak zone: projectile impact or adjacent melee eye ray through core height.
  if(boss()&&exposed()&&source.getEntity() instanceof LivingEntity a&&coreHit(source,a))amount*=1.35F;
  boolean hit=super.hurt(source,amount);
  if(!hit||level().isClientSide||!isAlive()||!(source.getEntity() instanceof LivingEntity attacker)||!canAttack(attacker)||isAlliedTo(attacker))return hit;
  boolean first=anger==0;remember(attacker);if(attacker instanceof ServerPlayer player)lastPlayer=player.getUUID();
  if(first&&action()==Action.IDLE)begin(boss()?Action.WAKE:kind==Kind.VENT_GOLEM?Action.IDLE:Action.WARN);
  if((kind==Kind.HEAT_SALAMANDER||kind==Kind.SLAG_CRAB)&&alarmCooldown==0){
   alarmCooldown=200;
   // A loaded-entity query only. Recipients never call hurt()/alarm: no recursive cascade.
   int accepted=0;
   for(var neighbor:level().getEntitiesOfClass(IslandsMob.class,getBoundingBox().inflate(16),m->m!=this&&m.getType()==getType()&&m.isAlive()&&m.distanceToSqr(this)<=256&&m.canAttack(attacker)&&!m.isAlliedTo(attacker))){
    if(accepted++>=32)break;
    if(neighbor.anger==0){neighbor.remember(attacker);neighbor.alarmCooldown=200;neighbor.begin(Action.WARN);}
   }
  }
  return hit;
 }
 private boolean coreHit(DamageSource source,LivingEntity attacker){
  if(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile p){Vec3 v=p.position().subtract(position());return v.y>2.5&&v.y<3.6&&Math.abs(v.x)<.7&&Math.abs(v.z)<.7;}
  Vec3 start=attacker.getEyePosition(),end=start.add(attacker.getLookAngle().scale(4.5));return new AABB(getX()-.65,getY()+2.5,getZ()-.65,getX()+.65,getY()+3.6,getZ()+.65).clip(start,end).isPresent();
 }
 private void begin(Action a){if(boss()){
   String cue=a==Action.PHASE?"phase":a==Action.WAKE||a==Action.WARN?"wake":a==Action.IDLE?null:a.name().toLowerCase(java.util.Locale.ROOT)+"_charge";
   if(cue!=null)playSound(IslandsSounds.get(cue),.65F,a==Action.PHASE?.8F:1F);
  }entityData.set(ACTION,a.ordinal());entityData.set(START,level().getGameTime());combat.begin();navigation.stop();}
 @Override public void tick(){
  // Run before super.tick(): no goal, cast, phase, encounter registration or death loot in Peaceful.
  if(!level().isClientSide&&peacefulBoss()){discard();return;}
  super.tick();if(level().isClientSide||!isAlive())return;
  if(alarmCooldown>0)alarmCooldown--;if(cooldown>0)cooldown--;
  if(entityData.get(EXPOSED)>0)entityData.set(EXPOSED,entityData.get(EXPOSED)-1);
  if(boss()){
   // A spawned debug entity has a stable spawn anchor; this does not create or claim a natural arena.
   if(home==null)bindArena(blockPosition());
   bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
   if(home!=null&&!journalChecked&&level() instanceof ServerLevel s){journalChecked=true;if(!MagmaEncounters.get(s).register(home.asLong(),getUUID())){discard();return;}}
   if(!second()&&getHealth()<=getMaxHealth()*.5F&&isAlive()){entityData.set(SECOND,true);begin(Action.PHASE);}
  }
  if(anger>0)anger--;
  if(boss()&&anger>0&&getTarget()!=null&&getTarget().isAlive()&&canAttack(getTarget())&&distanceToSqr(getTarget())<=128*128&&loadedSight(getTarget()))anger=Math.max(anger,100);
  if(anger==0){setTarget(null);provoker=null;participants.clear();}
  if(getTarget()==null&&anger>0&&provoker!=null&&level() instanceof ServerLevel s&&s.getEntity(provoker) instanceof LivingEntity a&&a.isAlive()&&distanceToSqr(a)<=(boss()?128*128:32*32)&&canAttack(a))setTarget(a);
  var target=getTarget();
  if(target!=null&&(!target.isAlive()||!canAttack(target)||distanceToSqr(target)>(boss()?128*128:32*32))){setTarget(null);target=null;}
  if(home!=null&&distanceToSqr(Vec3.atCenterOf(home))>32*32){setTarget(null);cancelCast();if(tickCount%20==0)navigation.moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1);return;}
  if(action()!=Action.IDLE){
   combat.tick(target);
   return;
  }
  if(target==null)return;
  if(tickCount%10==0&&(!boss()||distanceToSqr(target)<=32*32))navigation.moveTo(target,1);
  if(boss()&&distanceToSqr(target)>32*32)navigation.stop();
  if(cooldown>0||!loadedSight(target))return;
  double distance=distanceTo(target);
  if(boss()&&distance<=128)begin(MagmaCombat.choose(sequence++,second(),distance));
  else if(!boss()&&distance<=getBbWidth()+target.getBbWidth()+1)begin(Action.CLAWS);
 }
 @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return boss()?IslandsSounds.get("idle"):null;}
 @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return boss()?IslandsSounds.get("hurt"):super.getHurtSound(source);}
 @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return boss()?IslandsSounds.get("death"):super.getDeathSound();}
 @Override public int getAmbientSoundInterval(){return 240;}
 void cancelCast(){entityData.set(ACTION,0);combat.clear();}
 void finishCast(boolean heavy){cooldown=boss()?(second()?24:30):30;if(boss()&&second()&&heavy)entityData.set(EXPOSED,60);}
 Iterable<UUID> participantIds(){return participants;}
 boolean castVictim(LivingEntity e){return e!=this&&e.isAlive()&&participants.contains(e.getUUID())&&canAttack(e)&&!isAlliedTo(e)&&loadedSight(e);}
 private boolean loadedSight(LivingEntity target){
  double distance=distanceTo(target);if(distance>128)return false;
  // Conservative loaded rectangle includes every ray voxel, including diagonal chunk corners.
  for(int cx=net.minecraft.util.Mth.floor(Math.min(getX(),target.getX()))>>4;cx<=(net.minecraft.util.Mth.floor(Math.max(getX(),target.getX()))>>4);cx++)
   for(int cz=net.minecraft.util.Mth.floor(Math.min(getZ(),target.getZ()))>>4;cz<=(net.minecraft.util.Mth.floor(Math.max(getZ(),target.getZ()))>>4);cz++)if(!level().hasChunk(cx,cz))return false;
  return hasLineOfSight(target);
 }
 @Override protected void tickDeath(){
  if(!boss()){super.tickDeath();return;}
  deathTime++;if(!level().isClientSide)bar.removeAllPlayers();
  if(deathTime>=80&&!level().isClientSide){if(lastPlayer!=null&&level() instanceof ServerLevel s){var winner=s.getServer().getPlayerList().getPlayer(lastPlayer);if(winner!=null)MagmaRewards.reconcile(winner);}level().broadcastEntityEvent(this,(byte)60);remove(Entity.RemovalReason.KILLED);}
 }
 @Override public boolean doHurtTarget(Entity target){return false;}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(boss()&&!peacefulBoss()&&!isRemoved())bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override protected void dropCustomDeathLoot(ServerLevel s,DamageSource source,boolean recentlyHit){
  super.dropCustomDeathLoot(s,source,recentlyHit);
  if(!boss()||rewarded||home==null)return;
  UUID winner=source.getEntity() instanceof ServerPlayer p?p.getUUID():lastPlayer;
  if(winner==null||!MagmaEncounters.get(s).canClaim(home.asLong(),getUUID()))return;
  var pin=org.slavicmyths.losthalls.BossRewardInbox.prepare(s.getServer(),s.dimension().location()+":"+home.asLong(),"magma",winner,4+random.nextInt(3),s.getServer().overworld().getGameTime()+80);
  if(pin==null||!MagmaEncounters.get(s).claim(home.asLong(),getUUID(),pin.recipient(),pin.cores(),s.getGameTime()+80))return;winner=pin.recipient();
  rewarded=true;lastPlayer=winner;
  var player=s.getServer().getPlayerList().getPlayer(winner);if(player!=null)MagmaRewards.expect(player);
 }
 @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putBoolean("MagmaSecond",second());t.putBoolean("MagmaRewarded",rewarded);t.putInt("MagmaAnger",anger);t.putInt("MagmaAlarm",alarmCooldown);t.putInt("MagmaSequence",sequence);t.putInt("MagmaCooldown",cooldown);if(provoker!=null)t.putUUID("MagmaProvoker",provoker);if(lastPlayer!=null)t.putUUID("MagmaLastPlayer",lastPlayer);if(home!=null)t.putLong("MagmaHome",home.asLong());}
 @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(boss()){var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==850D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(1400D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}var ar=getAttribute(Attributes.ARMOR);if(ar!=null&&ar.getBaseValue()==0D)ar.setBaseValue(14D);var dmg=getAttribute(Attributes.ATTACK_DAMAGE);if(dmg!=null&&dmg.getBaseValue()==14D)dmg.setBaseValue(17.5D);}entityData.set(SECOND,t.getBoolean("MagmaSecond")||boss()&&getHealth()<=getMaxHealth()*.5F);rewarded=t.getBoolean("MagmaRewarded");anger=Math.clamp(t.getInt("MagmaAnger"),0,600);alarmCooldown=Math.clamp(t.getInt("MagmaAlarm"),0,200);sequence=Math.max(0,t.getInt("MagmaSequence"));cooldown=Math.max(40,Math.clamp(t.getInt("MagmaCooldown"),0,200));lastPlayer=t.hasUUID("MagmaLastPlayer")?t.getUUID("MagmaLastPlayer"):null;provoker=t.hasUUID("MagmaProvoker")?t.getUUID("MagmaProvoker"):null;if(provoker!=null)participants.add(provoker);home=t.contains("MagmaHome")?BlockPos.of(t.getLong("MagmaHome")):null;cancelCast();entityData.set(EXPOSED,0);journalChecked=false;}
}
