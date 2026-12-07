package org.slavicmyths.entity.boss.winter;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.winter.morozko.FrostHazard;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;


import org.slavicmyths.owl.WinterOwlContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.morozko.*;

public final class WinterOwl extends Monster {
 public static final int ORBIT=org.slavicmyths.entity.boss.winter.rules.OwlRules.ORBIT,LOW=org.slavicmyths.entity.boss.winter.rules.OwlRules.LOW,LAND=org.slavicmyths.entity.boss.winter.rules.OwlRules.LAND,GROUND=org.slavicmyths.entity.boss.winter.rules.OwlRules.GROUND,TAKEOFF=org.slavicmyths.entity.boss.winter.rules.OwlRules.TAKEOFF,TRAIL=org.slavicmyths.entity.boss.winter.rules.OwlRules.TRAIL,ICICLES=org.slavicmyths.entity.boss.winter.rules.OwlRules.ICICLES,DIVE=org.slavicmyths.entity.boss.winter.rules.OwlRules.DIVE,FEATHERS=org.slavicmyths.entity.boss.winter.rules.OwlRules.FEATHERS,GUST=org.slavicmyths.entity.boss.winter.rules.OwlRules.GUST,RUNES=org.slavicmyths.entity.boss.winter.rules.OwlRules.RUNES,SCREAM=org.slavicmyths.entity.boss.winter.rules.OwlRules.SCREAM,GRAB=org.slavicmyths.entity.boss.winter.rules.OwlRules.GRAB,BLIZZARD=org.slavicmyths.entity.boss.winter.rules.OwlRules.BLIZZARD,SUMMON=org.slavicmyths.entity.boss.winter.rules.OwlRules.SUMMON,TORNADO=org.slavicmyths.entity.boss.winter.rules.OwlRules.TORNADO,MULTI_DIVE=org.slavicmyths.entity.boss.winter.rules.OwlRules.MULTI_DIVE,AWAKEN=org.slavicmyths.entity.boss.winter.rules.OwlRules.AWAKEN;
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.INT),FRAME=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> SECOND_PHASE=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> BANK=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.FLOAT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.winter_owl"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
 
 private final OwlEncounter encounter=new OwlEncounter(this);
 public WinterOwl(EntityType<? extends WinterOwl> type,Level level){super(type,level);setPersistenceRequired();setNoGravity(true);setHealth(getMaxHealth());xpReward=0;}
 public static AttributeSupplier.Builder attributes(boolean spirit) { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.owl(spirit); }
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 public boolean spirit(){return getType()==WinterOwlContent.SPIRIT.get();}
 public boolean secondPhase(){return !spirit()&&(entityData.get(SECOND_PHASE)||org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()));}
 public int action(){return entityData.get(ACTION);}
 public int frame(){return entityData.get(FRAME);}
 public float bank(){return entityData.get(BANK);}
 public int belly(){return action()==TRAIL?1:action()==ICICLES?2:0;}
 public static int attackAt(boolean phase,int index){return org.slavicmyths.entity.boss.winter.rules.OwlRules.attackAt(phase,index);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,ORBIT);b.define(FRAME,0);b.define(BANK,0F);b.define(SECOND_PHASE,false);}
 @Override protected void registerGoals(){}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(!spirit())bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){bar.removeAllPlayers();release();cleanup();super.onRemovedFromLevel();}
 @Override public void die(DamageSource s){release();cleanup();bar.removeAllPlayers();super.die(s);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof WinterOwl||super.isAlliedTo(e);}
 void begin(int a,LivingEntity p){encounter.begin(a,p);}
 void bindSpirit(UUID id){encounter.bindSpirit(id);}
 void setActionFrame(int a,int f){entityData.set(ACTION,a);entityData.set(FRAME,f);}
 void setFrame(int f){entityData.set(FRAME,f);}
 void setBank(float bank){entityData.set(BANK,bank);}
 private void release(){encounter.release();}
 @Override protected void positionRider(Entity passenger,Entity.MoveFunction move){
  if(!hasPassenger(passenger))return;
  Vec3 ahead=getLookAngle().multiply(1,0,1).normalize().scale(.8);
  double drop=Mth.clamp((frame()-24)/12F,0,1)*1.6;
  Vec3 at=position().add(ahead).add(0,.25-drop,0);
  if(!level().noCollision(passenger,passenger.getBoundingBox().move(at.subtract(passenger.position()))))at=position().add(ahead.scale(1.5)).add(0,.4,0);
  move.accept(passenger,at.x,at.y,at.z);
 }
 @Override protected boolean canAddPassenger(Entity passenger){return action()==GRAB&&getPassengers().isEmpty()&&passenger instanceof Player;}
 private void cleanup(){encounter.cleanup();}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(!spirit()&&org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()))entityData.set(SECOND_PHASE,true);if(isNoAi()){setDeltaMovement(Vec3.ZERO);return;}if(spirit()){encounter.spiritTick(w);return;}bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));encounter.tick(w);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeOwl(n,encounter.cursor(),secondPhase());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var balanceHp=getAttribute(Attributes.MAX_HEALTH);if(!spirit()&&balanceHp!=null&&(balanceHp.getBaseValue()==2000D||balanceHp.getBaseValue()==1000D)){float previousHealth=getHealth(),previousMax=getMaxHealth();balanceHp.setBaseValue(org.slavicmyths.entity.boss.winter.rules.OwlRules.BOSS_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(previousHealth,previousMax,getMaxHealth()));}encounter.cursor(org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.owlCursor(n));entityData.set(SECOND_PHASE,org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.owlPhase(n)||org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()));}
}