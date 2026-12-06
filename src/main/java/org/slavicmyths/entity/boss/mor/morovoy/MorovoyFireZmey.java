package org.slavicmyths.entity.boss.mor.morovoy;

import org.slavicmyths.morovoy.MorovoyFireZmeyContent;
import org.slavicmyths.morovoy.MorovoyZmeyRules;
import org.slavicmyths.morovoy.PurpleFlameVisuals;


import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 2-head / 2-tail independent telegraph scheduler; all hits are server-authoritative. */
public final class MorovoyFireZmey extends Monster {
 public static final float EFFECTIVE_HP=MorovoyZmeyRules.EFFECTIVE_HP;public static final int SLEEPING=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.SLEEPING,WAKING=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.WAKING,PHASE_I=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.PHASE_I,PHASE_II=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.PHASE_II,DYING=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.DYING;
 public static final int IDLE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.IDLE,MOR_BOLT=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.MOR_BOLT,FIRE_BOLT=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.FIRE_BOLT,MOR_BREATH=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.MOR_BREATH,FIRE_BREATH=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.FIRE_BREATH,DOUBLE_BOLT=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.DOUBLE_BOLT,MOR_TAIL=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.MOR_TAIL,FIRE_TAIL=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.FIRE_TAIL,BITE_MOR=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.BITE_MOR,BITE_FIRE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.BITE_FIRE,CLAW=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.CLAW,DIVE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.DIVE,WING_STREAK=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.WING_STREAK;
 private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> STATE_AGE=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ACTION_AGE=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> AIRBORNE=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> LOOK_YAW=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Float> LOOK_PITCH=SynchedEntityData.defineId(MorovoyFireZmey.class,EntityDataSerializers.FLOAT);
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.morovoy_fire_zmey"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
 private Vec3 anchor;private int idleTicks=60,orbitTicks;private int turn=0;
 private final ZmeyCombat combat=new ZmeyCombat(this);
 Vec3 anchor(){return anchor;}
 public MorovoyFireZmey(EntityType<? extends MorovoyFireZmey> type,Level level){super(type,level);moveControl=new net.minecraft.world.entity.ai.control.FlyingMoveControl(this,20,true);setPersistenceRequired();xpReward=0;}
 @Override public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor world,net.minecraft.world.DifficultyInstance difficulty,net.minecraft.world.entity.MobSpawnType reason,net.minecraft.world.entity.SpawnGroupData data){var result=super.finalizeSpawn(world,difficulty,reason,data);if(reason==net.minecraft.world.entity.MobSpawnType.SPAWN_EGG){anchor=position();nextState(WAKING);}return result;}
 @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level){net.minecraft.world.entity.ai.navigation.FlyingPathNavigation nav=new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this,level);nav.setCanOpenDoors(false);nav.setCanFloat(true);return nav;}
 @Override protected void registerGoals(){super.registerGoals();goalSelector.addGoal(1,new ZmeyBreathAttackGoal(this));}
 public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyAttributes.zmey();}
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(STATE,SLEEPING);builder.define(STATE_AGE,0);builder.define(ACTION,IDLE);builder.define(ACTION_AGE,0);builder.define(AIRBORNE,false);builder.define(LOOK_YAW,0f);builder.define(LOOK_PITCH,0f);}
 public int state(){return entityData.get(STATE);}public int stateAge(){return entityData.get(STATE_AGE);}public int action(){return entityData.get(ACTION);}public int actionAge(){return entityData.get(ACTION_AGE);}public boolean flying(){return entityData.get(AIRBORNE);}
 public float lookYaw(){return entityData.get(LOOK_YAW);}public float lookPitch(){return entityData.get(LOOK_PITCH);}
 public boolean canDamage(LivingEntity target){return org.slavicmyths.entity.boss.mor.morovoy.ai.ZmeyTargeting.canDamage(this,target);}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 private void nextState(int value){entityData.set(STATE,value);entityData.set(STATE_AGE,0);entityData.set(ACTION,IDLE);entityData.set(ACTION_AGE,0);combat.clearGrab();if(value==WAKING||value==DYING){setDeltaMovement(Vec3.ZERO);entityData.set(AIRBORNE,false);setNoGravity(false);}}
 private void act(int value){entityData.set(ACTION,value);entityData.set(ACTION_AGE,0);}
 @Override public boolean hurt(DamageSource source,float amount){if(state()==DYING)return false;if(state()==SLEEPING&&source.getEntity() instanceof Player)nextState(WAKING);return super.hurt(source,amount*getMaxHealth()/EFFECTIVE_HP);}
 @Override public void die(DamageSource source){if(state()!=DYING){nextState(DYING);setHealth(1);bar.setProgress(0);return;}super.die(source);}
 @Override public void tick(){super.tick();if(level().isClientSide)return;
  if(anchor==null)anchor=position();int age=stateAge()+1;entityData.set(STATE_AGE,age);
  bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0f,1f));
  if(state()==DYING){setDeltaMovement(Vec3.ZERO);if(age>=65&&!dead){setHealth(0);super.die(damageSources().genericKill());}return;}
  if(state()==SLEEPING){setDeltaMovement(Vec3.ZERO);setNoGravity(false);if(tickCount%30==0){passiveMor();for(ServerPlayer p:((ServerLevel)level()).players())if(p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&MorovoyZmeyRules.shouldWake(p.distanceToSqr(position().add(0,1,0)))){nextState(WAKING);break;}}return;}
  if(state()==WAKING){setDeltaMovement(Vec3.ZERO);if(age==10)particles(0,position().add(0,2,0),24);if(age==40)particles(1,position().add(0,3,0),32);if(age>=60){nextState(PHASE_I);idleTicks=45;setDeltaMovement(0,.35,0);setNoGravity(true);entityData.set(AIRBORNE,true);}return;}
  if(state()==PHASE_I&&MorovoyZmeyRules.secondPhase(getHealth(),getMaxHealth())){nextState(PHASE_II);particles(1,position().add(0,2,0),90);idleTicks=55;return;}
  if(tickCount%10==0){LivingEntity target=selectTarget();setTarget(target);if(target==null){act(IDLE);moveInAir(null,false);return;}}
  LivingEntity target=getTarget();if(target==null||!canDamage(target)){moveInAir(null,false);return;}
  float desired=(float)Math.toDegrees(Math.atan2(target.getZ()-getZ(),target.getX()-getX()))-90;yBodyRot=Mth.rotLerp(.22f,yBodyRot,desired);setYRot(yBodyRot);
  Vec3 aim=target.getEyePosition().subtract(getEyePosition());float relativeYaw=Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(aim.z,aim.x))-90-getYRot());float relativePitch=-(float)Math.toDegrees(Math.atan2(aim.y,Math.sqrt(aim.x*aim.x+aim.z*aim.z)));entityData.set(LOOK_YAW,Mth.rotLerp(.24F,lookYaw(),Mth.clamp(relativeYaw,-78F,78F)));entityData.set(LOOK_PITCH,Mth.lerp(.24F,lookPitch(),Mth.clamp(relativePitch,-55F,55F)));
  int old=actionAge();entityData.set(ACTION_AGE,old+1);
  if(combat.grabbing())combat.tickGrab();
  if(action()==IDLE){if(--idleTicks<=0){chooseAttack(target);idleTicks=state()==PHASE_II?14:24;}else moveInAir(target,false);return;}
  int a=actionAge();
  if(action()!=DIVE&&action()!=WING_STREAK)moveInAir(target,false);
  executeAttackWindow(target,a);
  if(a>=duration(action()))act(IDLE);
 }
 private void executeAttackWindow(LivingEntity target,int age){combat.execute(target,age);}
 private LivingEntity selectTarget(){return org.slavicmyths.entity.boss.mor.morovoy.ai.ZmeyTargeting.select(this,()->anchor);}
 private int duration(int a){return org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.duration(a);}
 private void chooseAttack(LivingEntity target){double d=distanceToSqr(target);act(org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.choose(state(),d,turn++));}
 Vec3 mouth(int element){return org.slavicmyths.entity.boss.mor.morovoy.geometry.ZmeyCombatGeometry.mouth(getYRot(),position(),element);}
 private void passiveMor(){if(!(level() instanceof ServerLevel world))return;particles(0,position().add(0,.25,0),5);if(tickCount%90==0)MorovoyZmeyField.spawn(world,this,0,anchor,45);}
 void particles(int element,Vec3 pos,int count){if(!(level() instanceof ServerLevel world))return;if(element!=0){PurpleFlameVisuals.burst(world,pos,count);return;}world.sendParticles(new DustParticleOptions(new Vector3f(.12f,.85f,.18f),1.1f),pos.x,pos.y,pos.z,count,.75,.45,.75,.04);}
 void moveInAir(LivingEntity target,boolean dive) {
  if(!(level() instanceof ServerLevel world))return;
  if(anchor==null)anchor=position();
  entityData.set(AIRBORNE,true);
  setNoGravity(true);
  orbitTicks++;
  double angle=orbitTicks*.022+(getId()%9),radius=dive&&target!=null?3.5:13;
  Vec3 focus=dive&&target!=null?target.position().add(0,2,0):anchor.add(Math.cos(angle)*radius,state()==PHASE_II?12:9,Math.sin(angle)*radius);
  Vec3 offset=focus.subtract(position());
  Vec3 desired=offset.lengthSqr()>1?offset.normalize().scale(dive?.47:.26):Vec3.ZERO;
  Vec3 velocity=getDeltaMovement().scale(.84).add(desired.scale(.16));
  if(velocity.lengthSqr()>.25)velocity=velocity.normalize().scale(.5);
  Vec3 next=position().add(velocity);
  if(next.distanceToSqr(anchor)>70*70||!world.hasChunkAt(BlockPos.containing(next)))velocity=Vec3.ZERO;
  if(!world.noCollision(this,getBoundingBox().expandTowards(velocity))){
   Vec3 lift=new Vec3(0,.24,0);
   velocity=world.noCollision(this,getBoundingBox().expandTowards(lift))?lift:Vec3.ZERO;
  }
  float desiredYaw=(float)Math.toDegrees(Math.atan2(velocity.z,velocity.x))-90;
  if(velocity.horizontalDistanceSqr()>.0001)setYRot(Mth.rotLerp(.12f,getYRot(),desiredYaw));
  setDeltaMovement(velocity);
  hasImpulse=true;
 }

 @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("BossState",state());tag.putInt("StateAge",stateAge());tag.putInt("Action",action());tag.putInt("ActionAge",actionAge());tag.putInt("Turn",turn);tag.putInt("Rest",idleTicks);tag.putInt("Orbit",orbitTicks);if(anchor!=null){tag.putDouble("AnchorX",anchor.x);tag.putDouble("AnchorY",anchor.y);tag.putDouble("AnchorZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(STATE,Math.clamp(tag.getInt("BossState"),SLEEPING,DYING));entityData.set(STATE_AGE,Math.max(0,tag.getInt("StateAge")));entityData.set(ACTION,Math.clamp(tag.getInt("Action"),IDLE,WING_STREAK));entityData.set(ACTION_AGE,Math.max(0,tag.getInt("ActionAge")));turn=Math.max(0,tag.getInt("Turn"));idleTicks=Math.max(10,tag.getInt("Rest"));orbitTicks=Math.max(0,tag.getInt("Orbit"));if(tag.contains("AnchorX"))anchor=new Vec3(tag.getDouble("AnchorX"),tag.getDouble("AnchorY"),tag.getDouble("AnchorZ"));combat.clearGrab();entityData.set(AIRBORNE,false);setNoGravity(false);}
 @Override public boolean removeWhenFarAway(double distance){return false;}
}
