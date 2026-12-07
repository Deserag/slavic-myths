package org.slavicmyths.entity.boss.hunt;

import org.slavicmyths.volkolak.BadBlood;
import org.slavicmyths.volkolak.VolkolakSounds;
import org.slavicmyths.volkolak.VolkolakStory;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;

/** Independent registry entity: the old hunt Volkolak is deliberately preserved. */
public final class CursedVolkolak extends Monster {
 public enum Move {IDLE(0,0),ALERT(16,0),RISE(16,0),DROP(12,0),CLAW_L(18,18),CLAW_R(20,18),DOUBLE(30,52),TRIPLE(40,85),BITE(21,25),POUNCE(36,90),FLANK(28,55),GRAB(60,260),STAGGER(20,0),ROAR(26,0),SNIFF(18,0),LISTEN(24,0),SNARL(25,0),HOWL_SHORT(42,0),ESCAPE(131,0);
  public final int length,cooldown;Move(int length,int cooldown){this.length=length;this.cooldown=cooldown;}}
 private static final EntityDataAccessor<Integer> MOVE=SynchedEntityData.defineId(CursedVolkolak.class,EntityDataSerializers.INT),START=SynchedEntityData.defineId(CursedVolkolak.class,EntityDataSerializers.INT),PHASE=SynchedEntityData.defineId(CursedVolkolak.class,EntityDataSerializers.INT),HELD=SynchedEntityData.defineId(CursedVolkolak.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> UPRIGHT=SynchedEntityData.defineId(CursedVolkolak.class,EntityDataSerializers.BOOLEAN);
 private final EnumMap<Move,Integer> cooldowns=new EnumMap<>(Move.class);
 private final ServerBossEvent bossbar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.cursed_volkolak"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
 public UUID encounter;public BlockPos home;
 private UUID lockedTarget,alertedTarget;private final CursedVolkolakCombat combat=new CursedVolkolakCombat(this);private final CursedVolkolakCapture captureState=new CursedVolkolakCapture(this);private int cycles,outside,unseen,recovery,stanceLockedUntil;private boolean escapeCommitted;private long nextAmbient,nextHurt,nextIdle;
 public CursedVolkolak(EntityType<? extends CursedVolkolak> type,Level level){super(type,level);xpReward=0;setPersistenceRequired();}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,700).add(Attributes.ATTACK_DAMAGE,15).add(Attributes.MOVEMENT_SPEED,.42).add(Attributes.ARMOR,7).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.6).add(Attributes.STEP_HEIGHT,1);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MOVE,0);b.define(START,0);b.define(PHASE,1);b.define(HELD,-1);b.define(UPRIGHT,false);}
 public Move move(){return Move.values()[Math.clamp(entityData.get(MOVE),0,Move.values().length-1)];}
 public float animationTicks(float partial){return Math.max(0,(int)level().getGameTime()-entityData.get(START)+partial);}
 public int phase(){return entityData.get(PHASE);}public boolean upright(){return entityData.get(UPRIGHT);}public int heldEntity(){return entityData.get(HELD);}
 @Override protected EntityDimensions getDefaultDimensions(Pose pose){return EntityDimensions.scalable(1.65F,upright()?2.8F:1.9F).withEyeHeight(upright()?2.35F:1.55F);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(UPRIGHT))refreshDimensions();}
 boolean canStand(){return !level().getBlockCollisions(this,new AABB(getX()-.825,getY(),getZ()-.825,getX()+.825,getY()+2.9,getZ()+.825)).iterator().hasNext();}
 void stance(boolean value){if(value&&!canStand())return;entityData.set(UPRIGHT,value);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.42*(value?.85:1)*(phase()==3?1.12:1));}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(1,new Fight());goalSelector.addGoal(4,new RandomStrollGoal(this,.6));goalSelector.addGoal(5,new LookAtPlayerGoal(this,Player.class,12));goalSelector.addGoal(6,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,1,true,false,p->p instanceof Player player&&!player.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<=400));}
 @Override public boolean doHurtTarget(Entity target){return false;}
 @Override public boolean removeWhenFarAway(double distance){return false;}
 @Override public boolean canChangeDimensions(Level from,Level to){return encounter==null&&super.canChangeDimensions(from,to);}
 @Override protected SoundEvent getAmbientSound(){return null;}
 @Override protected SoundEvent getHurtSound(DamageSource source){return null;}
 @Override protected SoundEvent getDeathSound(){return VolkolakSounds.get("fake_fall");}
 public void cue(String name,float volume){playSound(VolkolakSounds.get(name),volume,1+(random.nextFloat()-.5F)*.1F);}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bossbar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bossbar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){release();bossbar.removeAllPlayers();super.onRemovedFromLevel();}
 @Override public void die(DamageSource source){release();super.die(source);}
 boolean valid(LivingEntity target){return target!=null&&target.isAlive()&&target.level()==level()&&(!(target instanceof Player p)||!p.isCreative()&&!p.isSpectator())&&!isAlliedTo(target);}
 LivingEntity locked(){return lockedTarget!=null&&level() instanceof ServerLevel w&&w.getEntity(lockedTarget) instanceof LivingEntity e?e:null;}
 void begin(Move m,LivingEntity target){release();navigation.stop();entityData.set(MOVE,m.ordinal());entityData.set(START,(int)level().getGameTime());lockedTarget=target==null?null:target.getUUID();combat.resetHit();captureState.resetClock();getPersistentData().remove("VolkolakLandCue");combat.aimAt(target);cooldowns.put(m,m.cooldown);if(m==Move.CLAW_L||m==Move.CLAW_R){cooldowns.put(Move.CLAW_L,18);cooldowns.put(Move.CLAW_R,18);}if(m==Move.FLANK)combat.planFlank();if(m==Move.GRAB)cue("grab_prepare",.85F);if(m==Move.ALERT)cue("alert",.7F);if(m==Move.ESCAPE)cue("fake_fall",.8F);if(m!=Move.RISE&&m!=Move.DROP&&m!=Move.ALERT&&m!=Move.ROAR&&m!=Move.STAGGER)cycles++;}
 void finish(){release();entityData.set(MOVE,0);entityData.set(START,(int)level().getGameTime());lockedTarget=null;navigation.stop();}
 void turn(LivingEntity target){Vec3 d=target.position().subtract(position());float desired=(float)(Math.atan2(d.z,d.x)*180/Math.PI)-90;float yaw=Mth.approachDegrees(getYRot(),desired,22);setYRot(yaw);setYHeadRot(yaw);yBodyRot=yaw;}
 boolean shield(LivingEntity target){return target.isDamageSourceBlocked(damageSources().mobAttack(this));}
 private Move choose(LivingEntity t){
  double d=distanceTo(t);
  if(d<=3.1){
   if(upright()&&phase()==3&&ready(Move.TRIPLE)&&cycles%3==0)return Move.TRIPLE;
   if(upright()&&ready(Move.GRAB)&&cycles%5==4&&t instanceof ServerPlayer)return Move.GRAB;
   if(upright()&&ready(Move.DOUBLE)&&cycles%3==0)return Move.DOUBLE;
   if(!upright()&&ready(Move.BITE))return Move.BITE;
   if(ready(cycles%2==0?Move.CLAW_L:Move.CLAW_R))return cycles%2==0?Move.CLAW_L:Move.CLAW_R;
   if(ready(Move.BITE))return Move.BITE;
  }
  if(d>3.1&&d<=7&&ready(Move.POUNCE)&&!upright())return Move.POUNCE;
  if(d>3.1&&d<=5&&ready(Move.FLANK))return Move.FLANK;
  return Move.IDLE;
 }
 private void pursue(LivingEntity t){
  if(tickCount%6==0)navigation.moveTo(t,upright()?1.2:1.35);
  // Large ground navigators can finish a path before reaching their target's centre.
  // Continue the last few steps with native MoveControl and collision checks.
  if(navigation.isDone()&&distanceTo(t)>2.2&&distanceTo(t)<6&&!horizontalCollision){
   Vec3 d=t.position().subtract(position()).multiply(1,0,1).normalize();
   if(level().noCollision(this,getBoundingBox().move(d.scale(.25))))getMoveControl().setWantedPosition(t.getX(),t.getY(),t.getZ(),upright()?1.2:1.35);
  }
 }
 private boolean ready(Move m){return cooldowns.getOrDefault(m,0)==0;}
 Vec3 heldFeet(){return position().add(combat.aim().scale(.7)).add(0,.18,0);}
 @Override protected void positionRider(Entity passenger,Entity.MoveFunction move){if(passenger.getId()==heldEntity()){Vec3 anchor=heldFeet();move.accept(passenger,anchor.x,anchor.y,anchor.z);}else super.positionRider(passenger,move);}
 @Override protected boolean canAddPassenger(Entity p){return move()==Move.GRAB&&getPassengers().isEmpty()&&p instanceof ServerPlayer&&lockedTarget!=null&&lockedTarget.equals(p.getUUID());}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger){return passenger.position();}
 @Override protected void removePassenger(Entity passenger){super.removePassenger(passenger);var data=passenger.getPersistentData();if(data.hasUUID("VolkolakHolder")&&data.getUUID("VolkolakHolder").equals(getUUID())){data.remove("VolkolakHolder");data.remove("VolkolakHeldUntil");}if(passenger.getId()==heldEntity())entityData.set(HELD,-1);}
 void capture(LivingEntity t){captureState.capture(t);}
 private void release(){release(false);}
 void release(boolean push){captureState.release(push,combat.hitMask(),combat.aim());}
 void setHeldAndPosition(ServerPlayer p){entityData.set(HELD,p.getId());positionRider(p);}
 void clearHeld(){entityData.set(HELD,-1);}
 void markConnected(){combat.markConnected();}
 public void escape(){if(escapeCommitted)return;escapeCommitted=true;setHealth(Math.max(1,getHealth()));setTarget(null);begin(Move.ESCAPE,null);stance(false);}
 @Override public void tick(){super.tick();if(level().isClientSide)return;if(home==null)home=blockPosition();cooldowns.replaceAll((m,t)->Math.max(0,t-1));recovery=Math.max(0,recovery-1);if(move()!=Move.GRAB&&!getPassengers().isEmpty())release();
  if(heldEntity()>=0){var t=locked();if(!valid(t)||t.getVehicle()!=this||!canStand())release();else if(captureState.expired())release(true);}
  int next=getHealth()<=getMaxHealth()*.25f?3:getHealth()<=getMaxHealth()*.625f?2:1;if(next>phase()&&move()!=Move.ESCAPE){entityData.set(PHASE,next);stance(upright());begin(Move.ROAR,null);}
  bossbar.setVisible(getTarget()!=null&&move()!=Move.ESCAPE);bossbar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));
  if(getTarget()==null&&move()==Move.IDLE&&level().getGameTime()>=nextIdle&&!bossbar.getPlayers().isEmpty()){int choice=random.nextInt(10);begin(choice<5?Move.SNIFF:choice<8?Move.LISTEN:choice==8?Move.SNARL:Move.HOWL_SHORT,null);nextIdle=level().getGameTime()+180+random.nextInt(181);}
  if(getTarget()==null&&move()==Move.IDLE&&level().getGameTime()>=nextAmbient&&!bossbar.getPlayers().isEmpty()){cue("ambient",.45F);nextAmbient=level().getGameTime()+100+random.nextInt(141);}
  if(move()==Move.ESCAPE){int t=(int)animationTicks(0);setTarget(null);if(t<87)navigation.stop();if(t==49)cue("curse_revive",.7F);if(t>=49&&t<87&&t%4==0)((ServerLevel)level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,getX(),getY()+.9,getZ(),2,.3,.5,.3,.01);if(t==87){cue("escape_howl",.8F);combat.setAim(getLookAngle().multiply(1,0,1).normalize());}if(t>=87&&t%10==7)navigation.moveTo(getX()+combat.aim().x*10,getY(),getZ()+combat.aim().z*10,1.5);if(t>=130){VolkolakStory.escaped(this);discard();}}
 }
 @Override public boolean hurt(DamageSource source,float amount){if(move()==Move.ESCAPE)return false;boolean result=super.hurt(source,amount);if(result&&source.getEntity() instanceof LivingEntity attacker&&valid(attacker))setTarget(attacker);if(result&&level() instanceof ServerLevel w&&w.getGameTime()>=nextHurt){cue("hurt",.65F);nextHurt=w.getGameTime()+12;}return result;}
 private final class Fight extends Goal {
  Fight(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
  @Override public boolean requiresUpdateEveryTick(){return true;}
  @Override public boolean canUse(){return move()!=Move.IDLE||getTarget()!=null||home!=null&&home.distToCenterSqr(position())>400;}
  @Override public void stop(){if(move()!=Move.ESCAPE)finish();}
  @Override public void tick(){if(move()==Move.ESCAPE)return;LivingEntity t=getTarget();if(!valid(t)){setTarget(null);t=null;}
   if(home!=null&&(home.distToCenterSqr(position())>55*55||t!=null&&home.distToCenterSqr(t.position())>55*55)){outside++;if(move()!=Move.IDLE)finish();if(outside>=400){setTarget(null);finish();}if(tickCount%10==0)navigation.moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1);return;}outside=0;
   if(t!=null&&!t.getUUID().equals(alertedTarget)){alertedTarget=t.getUUID();cycles=Math.max(1,cycles);begin(Move.ALERT,t);return;}if(t==null)alertedTarget=null;
   if(move()!=Move.IDLE){act();return;}if(t==null){if(upright())begin(Move.DROP,null);else if(home!=null&&tickCount%20==0)navigation.moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,.8);return;}
   if(!hasLineOfSight(t)){if(++unseen>=100){setTarget(null);return;}pursue(t);return;}unseen=0;turn(t);if(recovery>0){pursue(t);return;}
   boolean desired=canStand()&&distanceTo(t)<=3.1&&(phase()==1?cycles%8>=4:cycles%8>=2);
   if(tickCount>=stanceLockedUntil&&desired!=upright()){stanceLockedUntil=tickCount+60;begin(desired?Move.RISE:Move.DROP,t);return;}
   Move chosen=choose(t);if(chosen!=Move.IDLE){begin(chosen,t);return;}pursue(t);
  }
 }
 private void act(){combat.act();}
 void setRecovery(int ticks){recovery=ticks;}
 @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);org.slavicmyths.combat.CreatureHealthBalance.mark(tag);if(home!=null)tag.putLong("VolkolakHome",home.asLong());if(encounter!=null)tag.putUUID("VolkolakEncounter",encounter);tag.putBoolean("VolkolakEscaped",escapeCommitted);tag.putInt("VolkolakPhase",phase());var cd=new CompoundTag();cooldowns.forEach((m,t)->cd.putInt(m.name(),t));tag.put("VolkolakCooldowns",cd);}
 @Override public void readAdditionalSaveData(CompoundTag tag){tag=org.slavicmyths.combat.CreatureHealthBalance.prepare(tag,700,400,false);super.readAdditionalSaveData(tag);home=tag.contains("VolkolakHome")?BlockPos.of(tag.getLong("VolkolakHome")):null;encounter=tag.hasUUID("VolkolakEncounter")?tag.getUUID("VolkolakEncounter"):null;escapeCommitted=tag.getBoolean("VolkolakEscaped");entityData.set(PHASE,Math.clamp(tag.getInt("VolkolakPhase"),1,3));for(Move m:Move.values())cooldowns.put(m,Math.clamp(tag.getCompound("VolkolakCooldowns").getInt(m.name()),0,m.cooldown));finish();stance(false);if(escapeCommitted)discard();}
}
