package org.slavicmyths.entity.creatures.wildlife;

import org.slavicmyths.entity.spawn.WildlifeFamilyPlan;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.*;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.BuiltInRegistries;
/** All combat timing and target decisions live on the server. Render interpolation is per entity. */
public final class WildlifeEntity extends PathfinderMob {
 public enum Kind { BEAR,CUB,WOLF,BOAR,STAG,DOE }
 public static final int IDLE=0,WALK=1,TROT=2,RUN=3,ALERT=4,ATTACK=5,STAND=6,SWIM=7,WINDUP=8,CHARGE=9,STUN=10,FLEE=11;
 private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> LENGTH=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> STYLE=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> MOTHER=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Boolean> FAWN=SynchedEntityData.defineId(WildlifeEntity.class,EntityDataSerializers.BOOLEAN);
 private final net.minecraft.server.level.ServerBossEvent motherBar=new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.translatable("entity.slavicmyths.mother_bear"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),net.minecraft.world.BossEvent.BossBarColor.RED),net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);
 private final WildlifeFamily familyState=new WildlifeFamily(this);
 private final WildlifeEncounter encounter=new WildlifeEncounter(this);
 WildlifeEncounter encounter(){return encounter;}
 WildlifeFamily familyState(){return familyState;}
 void setTerritory(net.minecraft.core.BlockPos pos){encounter.setTerritory(pos);}
 void markMother(){entityData.set(MOTHER,true);}
 private final Kind kind;
 public float visualMove,visualMoveOld,visualRun,visualRunOld,visualStand,visualStandOld;
 public WildlifeEntity(EntityType<? extends WildlifeEntity> type,Level world,Kind kind){
  super(type,world);this.kind=kind;installGoals();motherBar.setVisible(false);getAttribute(Attributes.STEP_HEIGHT).setBaseValue(kind==Kind.BEAR?.9F:.6F);
 }
 public Kind kind(){return kind;}
 @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor world,net.minecraft.world.DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
  SpawnGroupData result=super.finalizeSpawn(world,difficulty,reason,data);
  return familyState.finalizeSpawn(reason,data,result);
 }
 public boolean isMother(){return entityData.get(MOTHER);}
 public boolean isFawn(){return entityData.get(FAWN);}
 public UUID parentId(){return familyState.parentId();}
 @Override public boolean isBaby(){return kind==Kind.CUB||isFawn();}
 public void fawn(UUID mother){familyState.setParent(mother);entityData.set(FAWN,true);getAttribute(Attributes.MAX_HEALTH).setBaseValue(12);getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0);setHealth(12);refreshDimensions();}
 @Override protected EntityDimensions getDefaultDimensions(Pose pose){var size=super.getDefaultDimensions(pose);return isFawn()?size.scale(.55F):size;}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(FAWN.equals(key))refreshDimensions();}
 /** Prepare every child before adding any. Failed insertion rolls back every child. */
 public boolean family(int count){return familyState.spawnFamily(count);}
 public int motion(){return entityData.get(STATE);}
 public int attackStyle(){return entityData.get(STYLE);}
 public float actionProgress(float partial){int elapsed=(int)level().getGameTime()-entityData.get(CLOCK);return net.minecraft.util.Mth.clamp((elapsed+partial)/Math.max(1,entityData.get(LENGTH)),0,1);}
 @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(STATE,0);builder.define(CLOCK,0);builder.define(LENGTH,20);builder.define(STYLE,0);builder.define(MOTHER,false);builder.define(FAWN,false);}
 @Override protected void registerGoals(){} // Mob's constructor runs before kind is initialized.
 private void installGoals(){
  goalSelector.addGoal(0,new FloatGoal(this));
  goalSelector.addGoal(1,new EncounterGoal());
  goalSelector.addGoal(3,new Goal(){ {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}public boolean canUse(){return getPersistentData().getBoolean("GreyPackAlly")&&getTarget()==null&&ringOwner()!=null;}public boolean requiresUpdateEveryTick(){return true;}public void tick(){var p=ringOwner();if(p!=null&&tickCount%10==0){getLookControl().setLookAt(p,20,20);if(distanceToSqr(p)>25)getNavigation().moveTo(p,distanceToSqr(p)>64?1.3:1);else getNavigation().stop();}}});
  goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,kind==Kind.WOLF?1:.72));
  goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,10));
  goalSelector.addGoal(7,new RandomLookAroundGoal(this));
 }
 public static AttributeSupplier.Builder attributes(Kind k){
  return createMobAttributes().add(Attributes.MAX_HEALTH,k==Kind.BEAR?50:k==Kind.CUB?12:k==Kind.WOLF?30:k==Kind.BOAR?36:k==Kind.STAG?26:22)
   .add(Attributes.MOVEMENT_SPEED,k==Kind.BEAR?.25:k==Kind.CUB?.29:k==Kind.WOLF?.32:k==Kind.BOAR?.28:.34)
   .add(Attributes.ARMOR,k==Kind.BEAR?3:k==Kind.WOLF?1:k==Kind.BOAR?2:0)
   .add(Attributes.ATTACK_DAMAGE,k==Kind.BEAR?7:k==Kind.WOLF?5:k==Kind.BOAR?4:k==Kind.STAG?4:0).add(Attributes.FOLLOW_RANGE,k==Kind.BOAR?20:24);
 }
 void state(int s){if(motion()!=s){entityData.set(STATE,s);entityData.set(CLOCK,(int)level().getGameTime());}}
 void syncAction(int ticks){entityData.set(CLOCK,(int)level().getGameTime());entityData.set(LENGTH,ticks);}
 void setAttackStyle(int style){entityData.set(STYLE,style);}
 @Override public boolean hurt(DamageSource source,float amount){
  boolean hit=super.hurt(source,amount);
  if(hit)encounter.onHurt(source);return hit;
 }
 @Override public void aiStep(){
  super.aiStep();
  if(level().isClientSide){
   visualMoveOld=visualMove;visualRunOld=visualRun;visualStandOld=visualStand;
   float target=Math.min(1,walkAnimation.speed()*2);
   visualMove+=(target-visualMove)*.18F;
   visualRun+=((motion()==RUN||motion()==CHARGE||motion()==FLEE?1:0)-visualRun)*.14F;
   visualStand+=((motion()==STAND?1:0)-visualStand)*.1F;
   return;
  }
  if(encounter.ringControl()||encounter.greyWolfControl())return;
  encounter.ensureTerritory();
  familyState.spawnPending();
  if(isMother()){
   motherBar.setVisible(getTarget()!=null);motherBar.setProgress(getHealth()/getMaxHealth());
   if(getHealth()<getMaxHealth()*.5F)encounter.enrage();
  }
  encounter.tickNative();
 }
 public ServerPlayer ringOwner(){return level() instanceof ServerLevel w&&getPersistentData().hasUUID("GreyPackOwner")?(ServerPlayer)w.getPlayerByUUID(getPersistentData().getUUID("GreyPackOwner")):null;}
 private class EncounterGoal extends Goal {
  EncounterGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
  @Override public boolean requiresUpdateEveryTick(){return true;}
  @Override public boolean canUse(){return encounter.active();}
  @Override public boolean canContinueToUse(){return canUse();}
  @Override public void tick(){encounter.tickGoal();}
 }
 @Override protected int getBaseExperienceReward(){return kind==Kind.CUB||isFawn()?0:isMother()?45:kind==Kind.BEAR?8:kind==Kind.WOLF?5:2;}
 @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.addAdditionalSaveData(tag);familyState.writeIdentity(tag);tag.putBoolean("MotherBear",isMother());tag.putBoolean("DeerFawn",isFawn());tag.putBoolean("DefensiveRage",encounter.rage());familyState.writeParent(tag);if(encounter.territory()!=null)tag.putLong("WildlifeHome",encounter.territory().asLong());familyState.writePending(tag);}
 @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.readAdditionalSaveData(tag);familyState.readIdentity(tag);entityData.set(MOTHER,tag.getBoolean("MotherBear"));entityData.set(FAWN,tag.getBoolean("DeerFawn"));boolean savedRage=tag.getBoolean("DefensiveRage");familyState.readParent(tag);encounter.restore(savedRage,tag.contains("WildlifeHome")?net.minecraft.core.BlockPos.of(tag.getLong("WildlifeHome")):null);familyState.readPending(tag);encounter.resetAfterLoad();setTarget(null);state(IDLE);}
 @Override public void startSeenByPlayer(ServerPlayer player){super.startSeenByPlayer(player);motherBar.addPlayer(player);}
 @Override public void stopSeenByPlayer(ServerPlayer player){super.stopSeenByPlayer(player);motherBar.removePlayer(player);}
 @Override public void remove(RemovalReason reason){motherBar.removeAllPlayers();super.remove(reason);}
 private SoundEvent sound(String suffix){return net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",kind.name().toLowerCase(java.util.Locale.ROOT)+"_"+suffix));}
 void voice(String suffix,float volume){SoundEvent s=sound(suffix);if(s!=null)playSound(s,volume,1);}
 @Override protected SoundEvent getAmbientSound(){return sound("ambient");}
 @Override protected SoundEvent getHurtSound(DamageSource source){return sound("hurt");}
 @Override protected SoundEvent getDeathSound(){return sound("death");}
 @Override public int getAmbientSoundInterval(){return kind==Kind.STAG||kind==Kind.DOE?700:500;}
 @Override protected float getSoundVolume(){return .45F;}
 @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState block){if(!isInWater())voice("step",kind==Kind.BEAR?.12F:.055F);}
 @Override protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable(){return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("slavicmyths","entities/"+(isFawn()?"cub":isMother()?"mother_bear":kind.name().toLowerCase(java.util.Locale.ROOT))));}
 @Override public int getMaxSpawnClusterSize(){return kind==Kind.WOLF?4:kind==Kind.STAG||kind==Kind.DOE?5:kind==Kind.CUB?1:3;}
 @Override public boolean canBeLeashed(){return false;}
}
