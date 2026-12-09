package org.slavicmyths.entity.boss.underground;

import org.slavicmyths.underground.EncounterPopulation;
import org.slavicmyths.combat.NativeIdleNeutralIntent;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.industry.ChudPerson;
/** Local, server authoritative attack phases. No terrain edits, world scans or client hits. */
public abstract class EncounterMob extends Monster implements NativeIdleNeutralIntent {
 public enum Action {IDLE,ALERT,MELEE,MINER_HEAVY,LUNGE,BURROW,THROW,SPIKES,COIN_WAVE,TREMOR,HEAVY,CHARGE,RAGE,RECOVER}
 private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(EncounterMob.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(EncounterMob.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> RAGED=SynchedEntityData.defineId(EncounterMob.class,EntityDataSerializers.BOOLEAN);
 protected int elapsed,duration;protected Vec3 aim=Vec3.ZERO;protected final Map<Action,Integer> cooldowns=new EnumMap<>(Action.class);protected BlockPos home;protected String encounterKey="";
 public EncounterMob(EntityType<? extends Monster> t,Level l){super(t,l);setPersistenceRequired();getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1);}
 public static AttributeSupplier.Builder attributes(double hp,double speed,double damage,double range,double kb){return org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.create(hp,speed,damage,range,kb);}
 protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(STATE,0);b.define(START,0L);b.define(RAGED,false);}
 public Action action(){return Action.values()[entityData.get(STATE)];}public float age(float partial){return (float)(level().getGameTime()-entityData.get(START))+partial;}public boolean raged(){return entityData.get(RAGED);}protected void rage(){entityData.set(RAGED,true);}
 public void bind(BlockPos p,String key){home=p.immutable();encounterKey=key;restrictTo(home,leash());}
 protected int leash(){return 22;}
 protected boolean neutral(){return false;}
 public boolean combatNeutral(){return neutral();}
 @Override public boolean hasIdleNeutralIntent(){return combatNeutral()&&getTarget()==null;}
 public boolean isAlliedTo(Entity e){return e instanceof EncounterMob||super.isAlliedTo(e);}
 protected void registerGoals(){org.slavicmyths.entity.boss.underground.ai.UndergroundGoals.install(this,goalSelector,targetSelector,this::neutral,this::validTarget);}
 protected boolean validTarget(LivingEntity t){return org.slavicmyths.entity.boss.underground.ai.UndergroundTargeting.valid(this,t,()->home,this::leash);}
 protected boolean ready(Action a){return cooldowns.getOrDefault(a,0)<=0;}
 protected void begin(Action a,int ticks){entityData.set(STATE,a.ordinal());entityData.set(START,level().getGameTime());elapsed=0;duration=ticks;var t=getTarget();aim=t==null?position().add(getLookAngle().scale(3)):t.position();getNavigation().stop();}
 protected void finish(Action a,int cd,int recovery){cooldowns.put(a,cd);begin(Action.RECOVER,recovery);}
 public void aiStep(){super.aiStep();if(level().isClientSide||!isAlive())return;if(home==null)bind(blockPosition(),encounterKey);cooldowns.replaceAll((a,n)->Math.max(0,n-1));if(!validTarget(getTarget())){setTarget(null);if(action()!=Action.IDLE&&action()!=Action.RECOVER)cancel();}
  if(action()==Action.IDLE){if(validTarget(getTarget())&&hasLineOfSight(getTarget()))choose();}else{elapsed++;step();if(elapsed>=duration&&action()!=Action.IDLE){if(action()==Action.RECOVER||action()==Action.ALERT||action()==Action.RAGE)begin(Action.IDLE,0);else finish(action(),40,20);}}
 }
 protected abstract void choose();protected abstract void step();
 protected void cancel(){noPhysics=false;setInvisible(false);finish(action(),200,20);}
 protected void melee(float damage,double reach){org.slavicmyths.entity.boss.underground.combat.UndergroundCombat.melee(this,this::validTarget,damage,reach);}
 protected List<LivingEntity> victims(Vec3 center,double radius){return org.slavicmyths.entity.boss.underground.combat.UndergroundCombat.victims(this,this::validTarget,center,radius);}
 protected void ring(double radius,int count){org.slavicmyths.entity.boss.underground.combat.UndergroundCombat.ring(this,radius,count);}
 protected void dust(Vec3 p,int n){org.slavicmyths.entity.boss.underground.combat.UndergroundCombat.dust(this,p,n);}
 protected boolean safe(BlockPos p){return org.slavicmyths.entity.boss.underground.encounter.UndergroundPositioning.safe(this,p,()->home,this::leash);}
 public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence.write(n,home,encounterKey,this::raged,cooldowns,this::action);}
 public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence.read(n,this::bind,v->entityData.set(RAGED,v),cooldowns);noPhysics=false;setInvisible(false);begin(Action.RECOVER,20);}
 public void die(net.minecraft.world.damagesource.DamageSource d){boolean advancementWasDead=dead,advancementEncounter=level() instanceof ServerLevel world&&this instanceof RoomBoss&&!encounterKey.isEmpty()&&EncounterPopulation.data(world).ownsSpawn(encounterKey,getUUID());cancel();if(level() instanceof ServerLevel w&&!encounterKey.isEmpty())EncounterPopulation.data(w).defeat(encounterKey);super.die(d);if(!advancementWasDead&&dead&&advancementEncounter){org.slavicmyths.progression.EncounterMilestoneCredit.victory(this,d,"depth_champions");String type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();if(type.equals("kladovik")||type.equals("large_podzemnik"))org.slavicmyths.progression.EncounterMilestoneCredit.victory(this,d,"victory_"+type);}}
}
