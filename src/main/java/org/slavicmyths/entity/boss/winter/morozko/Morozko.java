package org.slavicmyths.entity.boss.winter.morozko;

import org.slavicmyths.morozko.FrostCold;
import org.slavicmyths.morozko.FrostContent;
import org.slavicmyths.morozko.FrostLedger;
import org.slavicmyths.morozko.FrostRules;
import org.slavicmyths.morozko.FrostVisuals;
import org.slavicmyths.morozko.FrostWorld;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
public class Morozko extends PathfinderMob implements Enemy {
 protected static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Morozko.class,EntityDataSerializers.INT),ACTION=SynchedEntityData.defineId(Morozko.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Morozko.class,EntityDataSerializers.INT);
 public UUID session,owner;public Vec3 anchor=Vec3.ZERO;protected int battleTicks,absent;protected final long[] ready=new long[10];
 private final MorozkoEncounter encounter=new MorozkoEncounter(this);
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,FrostContent.text("boss"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.BLUE),BossEvent.BossBarOverlay.PROGRESS);
 public Morozko(EntityType<? extends Morozko> t,net.minecraft.world.level.Level w){super(t,w);setPersistenceRequired();xpReward=0;}
 public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.morozko(); }
 /** Species-local ceiling; IceDouble retains vanilla capped attributes. No new wire fields. */
 @Override public float getMaxHealth(){return this instanceof IceDouble?super.getMaxHealth():(float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> attribute){return !(this instanceof IceDouble)&&attribute.equals(Attributes.MAX_HEALTH)?org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(attribute)):super.getAttributeValue(attribute);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,0);b.define(ACTION,0);b.define(AGE,0);}
 public int phase(){return entityData.get(PHASE);}public int action(){return entityData.get(ACTION);}public int age(){return entityData.get(AGE);}
 protected void action(int a){entityData.set(ACTION,a);entityData.set(AGE,0);getNavigation().stop();if(a>0){String cue=switch(a){case 1,2->null;case 3->"blizzard_start";case 4->"spike_telegraph";case 5->"breath";case 6->"wave";case 7->"clone_spawn";case 8->"blizzard_start";default->"yield";};if(cue!=null)FrostContent.sound(this,cue);}}
 public boolean fighting(){return phase()>=1&&phase()<=3&&session!=null;}
 public void recoverAfterPartyDefeat(){encounter.recover();}
 public boolean candidate(LivingEntity e){return encounter.candidate(e);}
 public void credit(UUID id,float damage){encounter.credit(id,damage);}
 public void attacked(LivingEntity e){encounter.attacked(e);}
 protected List<LivingEntity> targets(){return encounter.targets();}
 void setAge(int value){entityData.set(AGE,value);}
 void setPhase(int value){entityData.set(PHASE,value);}
 ServerBossEvent trialBar(){return bar;}
 public void cancelPeacefully(){
  if(level() instanceof ServerLevel w){if(session!=null){var d=FrostLedger.get(w);var row=d.session(session);if(!row.getBoolean("Complete")){row.putBoolean("Cancelled",true);if(row.hasUUID("Owner"))d.player(row.getUUID("Owner")).putLong("TrialReady",d.now(w));d.setDirty();}}cleanup();bar.removeAllPlayers();discard();}
 }
 @Override public void tick(){super.tick();if(level().isClientSide)return;var w=(ServerLevel)level();if(session==null||FrostLedger.get(w).session(session).getBoolean("Cancelled")){cleanup();discard();return;}
 if(this instanceof IceDouble){doubleTick();return;}
 encounter.tick(w);}
 protected void castTick(){encounter.executeCast();}
 protected void doubleTick(){throw new IllegalStateException("Only IceDouble uses this controller");}
 protected void hit(LivingEntity e,float damage,int cold){if(!candidate(e))return;if(e.hurt(org.slavicmyths.combat.MythDamageSources.caused("morozko_frost",this),damage)){FrostCold.add(e,cold);attacked(e);}}
 public void yieldTrial(){encounter.yieldTrial();}
 protected void cleanup(){encounter.cleanup();}
 @Override public boolean hurt(DamageSource source,float amount){if(!(this instanceof IceDouble)&&source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)&&level() instanceof ServerLevel w){if(session!=null){FrostLedger.get(w).session(session).putBoolean("Cancelled",true);FrostLedger.get(w).setDirty();}discard();return true;}if(!(this instanceof IceDouble)&&!fighting()||source.getEntity() instanceof Morozko||source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING))return false;return super.hurt(source,amount);}
 @Override public boolean canFreeze(){return false;}
 /** Last line of defence after other damage subscribers; vanilla never sees lethal health. */
 @Override public void setHealth(float hp){if(!(this instanceof IceDouble)&&session!=null&&phase()>0&&phase()<6)hp=Math.max(hp,FrostRules.floor(getMaxHealth()));super.setHealth(hp);}
 @Override public void remove(RemovalReason r){if(!level().isClientSide&&!(this instanceof IceDouble)){bar.removeAllPlayers();cleanup();}super.remove(r);}
 @Override public void die(DamageSource s){if(this instanceof IceDouble){FrostContent.sound(this,"clone_break");super.die(s);}else if(level() instanceof ServerLevel)yieldTrial();}
 @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(!(this instanceof IceDouble))org.slavicmyths.combat.CreatureHealthBalance.mark(n);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeFrost(n,session,owner,anchor);}
 @Override public void readAdditionalSaveData(CompoundTag n){if(!(this instanceof IceDouble)){double oldBase=org.slavicmyths.combat.CreatureHealthBalance.savedBase(n,1000);n=org.slavicmyths.combat.CreatureHealthBalance.prepare(n,oldBase==1000?FrostRules.BOSS_HP:oldBase,1000,true);}super.readAdditionalSaveData(n);if(!(this instanceof IceDouble)){var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==1400D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(FrostRules.BOSS_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}}session=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.frostSession(n,session);owner=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.frostOwner(n,owner);anchor=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.frostAnchor(n);if(level() instanceof ServerLevel w&&session!=null){FrostLedger.get(w).session(session).putBoolean("Cancelled",true);FrostLedger.get(w).setDirty();}}
}
