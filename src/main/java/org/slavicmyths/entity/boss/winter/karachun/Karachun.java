package org.slavicmyths.entity.boss.winter.karachun;

import org.slavicmyths.karachun.NightConfig;
import org.slavicmyths.karachun.NightContent;
import org.slavicmyths.karachun.NightEffects;
import org.slavicmyths.karachun.NightLedger;
import org.slavicmyths.karachun.NightOwners;
import org.slavicmyths.karachun.NightRules;
import org.slavicmyths.karachun.NightStatus;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.morozko.FrostWorld;
public final class Karachun extends PathfinderMob implements Enemy {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Karachun.class,EntityDataSerializers.INT),ACTION=SynchedEntityData.defineId(Karachun.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Karachun.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> MAX=SynchedEntityData.defineId(Karachun.class,EntityDataSerializers.FLOAT);
 public UUID session,owner;public Vec3 anchor=Vec3.ZERO;private final KarachunEncounter encounter=new KarachunEncounter(this);
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,NightContent.text("boss"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),net.minecraft.world.BossEvent.BossBarColor.PURPLE),net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);
 public Karachun(EntityType<? extends Karachun> t,net.minecraft.world.level.Level w){super(t,w);setPersistenceRequired();xpReward=0;}
 public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.karachun(); }
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,0);b.define(ACTION,0);b.define(AGE,0);b.define(MAX,1200f);}
 /** Like the existing Poloz, own health ceiling avoids vanilla's 1024 attribute clamp. */
 @Override public float getMaxHealth(){return entityData==null?1200:entityData.get(MAX);}
 public void configureHealth(float health){entityData.set(MAX,health);setHealth(health);}
 public int phase(){return entityData.get(PHASE);}public int action(){return entityData.get(ACTION);}public int age(){return entityData.get(AGE);}public boolean fighting(){return session!=null&&phase()>=1&&phase()<=3;}
 public boolean candidate(LivingEntity e){return encounter.candidate(e);}
 public void recoverAfterPartyDefeat(){encounter.recover();}
 public void credit(UUID uuid,float damage,boolean attacked){encounter.credit(uuid,damage,attacked);}
 void setAge(int value){entityData.set(AGE,value);}
 void setPhase(int value){entityData.set(PHASE,value);}
 ServerBossEvent trialBar(){return bar;}
 void action(int a){entityData.set(ACTION,a);entityData.set(AGE,0);getNavigation().stop();if(a>0)NightContent.sound(this,switch(a){case 1,2,3->"scythe_windup";case 4->"touch_hunger";case 5->"touch_frost";case 6->"touch_death";case 7->"long_night_cast";case 8->"voice_whisper";case 9->"last_hour_mark";default->"yield";});}
 public void cancelPeacefully(){if(level() instanceof ServerLevel w){if(session!=null){var d=NightLedger.get(w);var row=d.session(session);if(!row.getBoolean("Complete")){row.putBoolean("Cancelled",true);if(row.hasUUID("Owner"))d.player(row.getUUID("Owner")).putLong("TrialReady",d.now(w));d.setDirty();}}cleanup();bar.removeAllPlayers();discard();}}
 @Override public void tick(){super.tick();if(level().isClientSide)return;var w=(ServerLevel)level();if(session==null||NightLedger.get(w).session(session).getBoolean("Cancelled")){discard();return;}encounter.tick(w);}
 public boolean hit(LivingEntity t,float damage,int waning,int fear){return encounter.hit(t,damage,waning,fear);}
 public void yieldTrial(){encounter.yieldTrial();}
 private void cleanup(){encounter.cleanup();}
 @Override public boolean hurt(DamageSource s,float n){if(s.is(DamageTypes.GENERIC_KILL)&&level() instanceof ServerLevel w){if(session!=null){NightLedger.get(w).session(session).putBoolean("Cancelled",true);NightLedger.get(w).setDirty();}discard();return true;}if(!fighting()||s.getEntity() instanceof Karachun||s.getEntity() instanceof NightRaven)return false;return super.hurt(s,n);}
 @Override public void setHealth(float hp){if(session!=null&&phase()<4&&hp<=NightRules.floor(getMaxHealth()))hp=NightRules.floor(getMaxHealth());super.setHealth(hp);}
 @Override public void die(DamageSource s){if(!level().isClientSide)yieldTrial();}
 @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
 @Override public void remove(RemovalReason r){if(!level().isClientSide){cleanup();bar.removeAllPlayers();if(session!=null&&phase()<4){var d=NightLedger.get((ServerLevel)level());d.session(session).putBoolean("Cancelled",true);d.setDirty();}}super.remove(r);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.combat.CreatureHealthBalance.mark(n);org.slavicmyths.entity.boss.winter.karachun.persistence.KarachunSaveData.write(n,getMaxHealth(),session);}
 @Override public void readAdditionalSaveData(CompoundTag n){var loaded=org.slavicmyths.entity.boss.winter.karachun.persistence.KarachunSaveData.prepare(n,()->NightConfig.value("health"));n=loaded.tag();float newMax=loaded.maximum();
  session=null;entityData.set(MAX,newMax);super.readAdditionalSaveData(n);if(org.slavicmyths.entity.boss.winter.karachun.persistence.KarachunSaveData.hasSession(n)){session=org.slavicmyths.entity.boss.winter.karachun.persistence.KarachunSaveData.session(n);if(level() instanceof ServerLevel w){NightLedger.get(w).session(session).putBoolean("Cancelled",true);NightLedger.get(w).setDirty();}}}
}
