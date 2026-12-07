package org.slavicmyths.entity.boss.savanna;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.savanna.SkarapeyaRules;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEffects;
import static org.slavicmyths.savanna.SkarapeyaRules.*;

public final class Skarapeya extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Skarapeya.class,EntityDataSerializers.INT),ACTION=SynchedEntityData.defineId(Skarapeya.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Skarapeya.class,EntityDataSerializers.INT),FIRST=SynchedEntityData.defineId(Skarapeya.class,EntityDataSerializers.INT),SECOND=SynchedEntityData.defineId(Skarapeya.class,EntityDataSerializers.INT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.skarapeya","Скарапея"),BossEvent.BossBarColor.WHITE,BossEvent.BossBarOverlay.PROGRESS);
 private final long[] ready=new long[LENGTH.length];
 private Vec3 home,lastTrail;
 private final SkarapeyaHazards hazards=new SkarapeyaHazards(this,this::near,this::hit,this::poison,this::ring,this::dust);
 private UUID locked;
 private final SkarapeyaAttackExecution combat=new SkarapeyaAttackExecution(this);
 private int recovery,melodyStep,sequence;
 private long nextMode,trailAt;
 public Skarapeya(EntityType<? extends Skarapeya> type,Level w){super(type,w);setPersistenceRequired();xpReward=400;}
    public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.savanna.rules.SavannaBossAttributes.skarapeya();}
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ACTION,0);b.define(AGE,0);b.define(FIRST,0);b.define(SECOND,-1);}
 public int phase(){return entityData.get(PHASE);}public int action(){return entityData.get(ACTION);}public int age(){return entityData.get(AGE);}public int first(){return entityData.get(FIRST);}public int second(){return entityData.get(SECOND);}
 public int weapon(){return phase()==1?0:phase()==3?3:split(action())?2:blade(action())?1:3;}
 @Override public Component getName(){return hasCustomName()?super.getName():Component.translatableWithFallback(getType().getDescriptionId(),"Скарапея");}
 @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){var result=super.finalizeSpawn(w,d,reason,data);setHealth(HP);return result;}
 @Override public boolean canBeAffected(MobEffectInstance e){var t=e.getEffect();return !t.equals(MobEffects.POISON)&&!t.equals(MobEffects.WITHER)&&!t.equals(MobEffects.MOVEMENT_SLOWDOWN)&&!t.equals(MobEffects.WEAKNESS)&&!t.equals(MobEffects.CONFUSION)&&!t.equals(MobEffects.BLINDNESS)&&!t.equals(ModEffects.SKARAPEYA_STONE)&&!t.equals(ModEffects.SKARAPEYA_BLOOD)&&super.canBeAffected(e);}
 private boolean valid(LivingEntity x){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.poisonTarget(this,x,SkarapeyaPoison::valid);}
 @Override public boolean hurt(DamageSource s,float amount){float before=getHealth();boolean hit=super.hurt(s,amount);if(hit&&!level().isClientSide){if(s.getEntity() instanceof LivingEntity x&&valid(x))setTarget(x);combat.rescueDamage(before);}return hit;}
 Vec3 front(){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.forward(getYRot());}
 private static Vec3 flat(Vec3 v){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.flat(v);}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 void face(Vec3 p){float y=org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.yaw(position(),p);setYRot(y);yBodyRot=y;setYHeadRot(y);}
 private List<LivingEntity> targets(ServerLevel w){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.nearby(this,w,this::valid);}
 LivingEntity lookup(ServerLevel w,UUID id){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.resolve(w,id,this::valid);}
 boolean near(LivingEntity x,Vec3 p,double r){return horizontal(x.position(),p)<=r&&Math.abs(x.getY()-p.y)<4;}
 boolean hit(LivingEntity x,float damage,int a,int b,double knock){if(!valid(x)||!hasLineOfSight(x)||!x.hurt(damageSources().mobAttack(this),damage))return false;if(knock>0)x.knockback(knock,getX()-x.getX(),getZ()-x.getZ());poison(x,a,b);return true;}
 private void poison(LivingEntity x,int a,int b){if(a>=0)SkarapeyaPoison.apply(x,a);if(b>=0&&b!=a)SkarapeyaPoison.apply(x,b);}
 void area(List<LivingEntity> xs,double r,double dot,float damage,int a,int b,double kb){for(var x:xs)if(near(x,position(),r)&&front().dot(flat(x.position().subtract(position())))>=dot)hit(x,damage,a,b,kb);}
 private void melody(ServerLevel w,int a,int step){if(a<0)return;int[][] notes={{12,16,19,16},{0,3,0,5},{12,12,7,12},{7,5,3,0},{11,18,10,17},{2,2,9,2},{0,7,0,7}};int n=notes[a][step%4];float pitch=(float)Math.pow(2,(n-12)/12D);w.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_HARP.value(),SoundSource.HOSTILE,1.8F,pitch);}
 private void switchPoisons(ServerLevel w,boolean pair){int a=(first()+1+random.nextInt(6))%7,b=-1;if(pair){do{b=random.nextInt(7);}while(!compatible(a,b));}entityData.set(FIRST,a);entityData.set(SECOND,b);melodyStep=0;nextMode=w.getGameTime()+(phase()==3?120:240);}
 void note(ServerLevel w){melody(w,first(),melodyStep);if(second()>=0)melody(w,second(),melodyStep);melodyStep++;}
 private void dust(ServerLevel w,Vec3 p,int a,int n){int c=COLOR[Math.clamp(a,0,6)];w.sendParticles(new DustParticleOptions(new Vector3f(((c>>16)&255)/255F,((c>>8)&255)/255F,(c&255)/255F),1.25F),p.x,p.y,p.z,n,.08,.08,.08,0);}
 void ring(ServerLevel w,Vec3 p,double r,int a){for(int i=0;i<24;i++){double t=i*Math.PI/12;dust(w,p.add(Math.cos(t)*r,.16,Math.sin(t)*r),a,1);}}
 void zone(ServerLevel w,Vec3 p,double r,int life,int a,int b,float burst){hazards.zone(w,p,r,life,a,b,burst);}
 void wave(Vec3 p,Vec3 d,float damage,int a,int b,double range,boolean radial){hazards.wave(p,d,damage,a,b,range,radial);}
 void bolt(Vec3 from,Vec3 toward,int a,int b,float damage){hazards.bolt(from,toward,a,b,damage);}
 private void start(int a,LivingEntity t){entityData.set(ACTION,a);entityData.set(AGE,0);locked=t==null?null:t.getUUID();combat.aimAt(t);getNavigation().stop();ready[a]=level().getGameTime()+CD[a];combat.resetEscapeDamage();}
 void finish(){entityData.set(ACTION,IDLE);entityData.set(AGE,0);combat.clearCapture();locked=null;recovery=10;}
 private int choose(LivingEntity t){return org.slavicmyths.entity.boss.savanna.ai.SkarapeyaAttackSelection.choose(this,t,a->ready[a],()->sequence,()->sequence++);}
 void retreat(LivingEntity t,double speed){org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.retreat(this,t,speed,()->home,this::front);}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(w.getDifficulty()==Difficulty.PEACEFUL){discard();return;}if(home==null)home=position();if(horizontal(home,position())>64){finish();hazards.clear();getNavigation().moveTo(home.x,home.y,home.z,1.2);return;}
  int next=SkarapeyaRules.phase(getHealth());if(next>phase()){int old=phase();entityData.set(PHASE,next);finish();switchPoisons(w,next==3);if(old==1)start(TRANSFORM,getTarget());}
  bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));var viewers=w.getPlayers(p->p.isAlive()&&distanceToSqr(p)<4096);for(var p:List.copyOf(bar.getPlayers()))if(!viewers.contains(p))bar.removePlayer(p);for(var p:viewers)if(!bar.getPlayers().contains(p))bar.addPlayer(p);
  var xs=targets(w);hazards.tickZones(w,xs);hazards.tickWaves(w,xs);hazards.tickBolts(w,xs);LivingEntity t=getTarget();if(!valid(t)||distanceToSqr(t)>4096){t=xs.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(t);}
  if(phase()==1&&t!=null&&w.getGameTime()>=trailAt&&(lastTrail==null||horizontal(lastTrail,position())>=1.5)){lastTrail=position();trailAt=w.getGameTime()+10;zone(w,position(),1.5,160,0,-1,0);}
  if(phase()>1&&t!=null&&action()!=ULTIMATE){if(w.getGameTime()>=nextMode&&action()==IDLE)switchPoisons(w,phase()==3||random.nextBoolean());if((phase()==3||action()>=HOROVOD||blade(action())&&age()<20)&&tickCount%8==0)note(w);}
  if(action()!=IDLE){advance(w,lookup(w,locked),xs);return;}if(recovery>0)recovery--;if(t==null){getNavigation().stop();return;}face(t.position());if(recovery==0){int a=choose(t);if(a!=IDLE){start(a,t);return;}}
  double d=horizontal(position(),t.position());if(tickCount%8==0){if(phase()==1)getNavigation().moveTo(t,1.3);else if(d<(phase()==3?25:18))retreat(t,phase()==3?1.65:1.3);else if(d>(phase()==3?40:30))getNavigation().moveTo(t,1);else getNavigation().stop();}
 }
 void attackAge(int value){entityData.set(AGE,value);}
 void attackFirst(int value){entityData.set(FIRST,value);}
 void attackSecond(int value){entityData.set(SECOND,value);}
 double attackRandom(){return random.nextDouble();}
 private void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){combat.advance(w,t,xs);}
 @Override public void die(DamageSource s){super.die(s);bar.removeAllPlayers();hazards.clear();combat.clearCapture();}
 @Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putLongArray("SkarapeyaReady",ready);if(home!=null){n.putDouble("SkarapeyaHomeX",home.x);n.putDouble("SkarapeyaHomeY",home.y);n.putDouble("SkarapeyaHomeZ",home.z);}n.putInt("SkarapeyaPhase",phase());n.putInt("SkarapeyaFirst",first());n.putInt("SkarapeyaSecond",second());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var auditHp=getAttribute(Attributes.MAX_HEALTH);if(auditHp!=null&&auditHp.getBaseValue()==2400D){float oldHp=getHealth(),oldMax=getMaxHealth();auditHp.setBaseValue(2200D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(oldHp,oldMax,getMaxHealth()));}long[] a=n.getLongArray("SkarapeyaReady");System.arraycopy(a,0,ready,0,Math.min(a.length,ready.length));if(n.contains("SkarapeyaHomeX"))home=new Vec3(n.getDouble("SkarapeyaHomeX"),n.getDouble("SkarapeyaHomeY"),n.getDouble("SkarapeyaHomeZ"));entityData.set(PHASE,Math.max(SkarapeyaRules.phase(getHealth()),Math.clamp(n.getInt("SkarapeyaPhase"),1,3)));entityData.set(FIRST,Math.clamp(n.getInt("SkarapeyaFirst"),0,6));entityData.set(SECOND,n.contains("SkarapeyaSecond")?Math.clamp(n.getInt("SkarapeyaSecond"),-1,6):-1);finish();}
}
