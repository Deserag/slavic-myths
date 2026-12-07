package org.slavicmyths.entity.boss.bogatyr.finist;

import org.slavicmyths.finist.FalconAction;
import org.slavicmyths.finist.FinistContent;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
/** Shared native animation clock. Callbacks are exclusively server-side and cancel on reload. */
public abstract class FalconActor extends PathfinderMob {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(FalconActor.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(FalconActor.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Integer> LENGTH=SynchedEntityData.defineId(FalconActor.class,EntityDataSerializers.INT);
 protected final Map<String,Long> cooldowns=new HashMap<>();
 protected FalconActor(EntityType<? extends PathfinderMob> t,Level w){super(t,w);setPersistenceRequired();}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(START,0L);b.define(LENGTH,0);}
 public FalconAction action(){return FalconAction.values()[Math.clamp(entityData.get(ACTION),0,FalconAction.values().length-1)];}
 public float age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}public int age(){return (int)age(0);}
 public int duration(){return entityData.get(LENGTH);}public float clipAge(float partial){return age(partial)*(duration()>0?action().ticks/(float)duration():1);}
 public boolean frame(int f){double scale=duration()>0?action().ticks/(double)duration():1;return age()*scale>=f&&(age()-1)*scale<f;}
 public void begin(FalconAction a){begin(a,a.ticks);}public void begin(FalconAction a,int ticks){entityData.set(ACTION,a.ordinal());entityData.set(START,level().getGameTime());entityData.set(LENGTH,ticks);getNavigation().stop();}
 public boolean ready(String k){return level().getGameTime()>=cooldowns.getOrDefault(k,0L);}public void cooldown(String k,int t){cooldowns.put(k,level().getGameTime()+t);}
 public Vec3 heading(){double a=Math.toRadians(getYRot());return new Vec3(-Math.sin(a),0,Math.cos(a));}
 public void face(LivingEntity e){setYRot((float)Math.toDegrees(Math.atan2(e.getZ()-getZ(),e.getX()-getX()))-90);yBodyRot=getYRot();getLookControl().setLookAt(e,25,20);}
 public double edge(LivingEntity e){return Math.max(0,Math.sqrt(e.getBoundingBox().distanceToSqr(position()))-getBbWidth()/2);}
 public boolean cone(LivingEntity e,double r,double angle){var d=e.position().subtract(position()).multiply(1,0,1);return edge(e)<=r&&(d.lengthSqr()<.01||d.normalize().dot(heading())>=Math.cos(Math.toRadians(angle/2)));}
 private int swordVoiceVariation;
 public void cue(String k){if(!level().isClientSide){if(k.equals("entity.finist.sword_swing_1"))k="entity.finist.sword_swing_"+((swordVoiceVariation++&1)+1);playSound(FinistContent.sound(k),.8F,.96F+random.nextFloat()*.08F);}}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);var c=new CompoundTag();cooldowns.forEach(c::putLong);n.put("FalconCooldowns",c);n.putString("FalconAction",action().name());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);cooldowns.clear();var c=n.getCompound("FalconCooldowns");for(var k:c.getAllKeys())cooldowns.put(k,c.getLong(k));begin(FalconAction.IDLE);}
}
