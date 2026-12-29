package org.slavicmyths.entity.boss.winter.icequeen;
import org.slavicmyths.combat.NativeEncounterCombatIntent;
import org.slavicmyths.combat.CombatTargeting.Intent;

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

public final class IceQueen extends net.minecraft.world.entity.monster.Monster implements NativeEncounterCombatIntent {
    @Override public Intent encounterCombatIntent() {
        return active()?Intent.HOSTILE:Intent.NEUTRAL;
    }

 public static final int IDLE=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.IDLE,SHOT=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SHOT,VOLLEY=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.VOLLEY,SUMMON=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SUMMON,STORM=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.STORM,THRUST=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.THRUST,SWEEP=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SWEEP,SPIN=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.SPIN,COMBO=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.COMBO,GUARD=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.GUARD,TRANSFORM=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.TRANSFORM,YIELD=org.slavicmyths.entity.boss.winter.icequeen.rules.QueenCombatRules.YIELD;
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), ACTION=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), FRAME=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), SHIELD=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT), REACTIVE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> IMPACT_YAW=SynchedEntityData.defineId(IceQueen.class,EntityDataSerializers.FLOAT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.ice_queen","Ледяная королева"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.NOTCHED_20);
 @Override public void remove(RemovalReason reason){
  if(level() instanceof net.minecraft.server.level.ServerLevel w)encounter.removed(w);
  super.remove(reason);
 }
 private final QueenEncounter encounter=new QueenEncounter(this);
 public IceQueen(EntityType<? extends IceQueen> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());bar.setColor(BossEvent.BossBarColor.WHITE);xpReward=0;}
 public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.queen(); }
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ACTION,IDLE);b.define(FRAME,0);b.define(SHIELD,0);b.define(REACTIVE,0);b.define(ACTIVE,false);b.define(IMPACT_YAW,0F);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 public int phase(){return entityData.get(PHASE);} public int action(){return entityData.get(ACTION);} public int frame(){return entityData.get(FRAME);} public int shields(){return entityData.get(SHIELD);} public int reactive(){return entityData.get(REACTIVE);} public float impactYaw(){return entityData.get(IMPACT_YAW);} public boolean active(){return entityData.get(ACTIVE);}
 @Override protected EntityDimensions getDefaultDimensions(Pose pose){return super.getDefaultDimensions(pose).scale(entityData!=null&&phase()==2?1.48F:1F,entityData!=null&&phase()==2?1.58F:1F);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(PHASE.equals(key))refreshDimensions();}
 void phase(int p){entityData.set(PHASE,p);getAttribute(Attributes.ARMOR).setBaseValue(p==2?18:10);getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(p==2?6:4);getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(p==2?1:.8);refreshDimensions();}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean canFreeze(){return false;}
 @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){QueenSounds.play(this,Cue.STEP);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof QueenMinion m&&m.ownedBy(this)||super.isAlliedTo(e);}
 public boolean valid(Player p){return encounter.valid(p);}
 public boolean participant(Player p){return encounter.participant(p);}
 public void recoverAfterPartyDefeat(){if(level() instanceof ServerLevel w)encounter.abort(w);}
 public Player victim(){return encounter.victim();}
 @Override protected InteractionResult mobInteract(Player p,InteractionHand h){return encounter.interact(p,h);}
 void startTrial(Player p){encounter.startTrial(p);}
 long readyAt(){return encounter.readyAt();}
 void setAction(int a){entityData.set(ACTION,a);}
 void setFrame(int f){entityData.set(FRAME,f);}
 void setShield(int count){entityData.set(SHIELD,count);}
 void setReactive(int ticks){entityData.set(REACTIVE,ticks);}
 void setActive(boolean active){entityData.set(ACTIVE,active);}
 void setImpactYaw(float yaw){entityData.set(IMPACT_YAW,yaw);}
 @Override public void setHealth(float hp){super.setHealth(encounter!=null&&encounter.inTrial()?Math.max(QueenRules.VICTORY,hp):hp);}
 @Override public boolean hurt(DamageSource source,float amount){return encounter.hurt(source,amount);}
 boolean nativeHurt(DamageSource source,float amount){return super.hurt(source,amount);}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w))return;long now=w.getGameTime();bar.setProgress(getHealth()/getMaxHealth());if(reactive()>0)entityData.set(REACTIVE,reactive()-1);encounter.tick(w,now);}
 @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return QueenSounds.event(Cue.HURT);}
 @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return QueenSounds.event(Cue.DEATH);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeQueen(n,encounter.readyAt(),active());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var balanceHp=getAttribute(Attributes.MAX_HEALTH);if(balanceHp!=null&&(balanceHp.getBaseValue()==3000D||balanceHp.getBaseValue()==1800D)){float previousHealth=getHealth(),previousMax=getMaxHealth();balanceHp.setBaseValue(QueenRules.HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(previousHealth,previousMax,getMaxHealth()));}encounter.restore(org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.queenReadyAt(n));entityData.set(ACTIVE,false);phase(1);if(org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.queenInterrupted(n))setHealth(getMaxHealth());}
}
