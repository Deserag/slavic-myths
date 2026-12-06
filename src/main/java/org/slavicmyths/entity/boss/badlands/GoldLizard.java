package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.badlands.GoldLizardRules;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import static org.slavicmyths.badlands.GoldLizardRules.*;

public final class GoldLizard extends net.minecraft.world.entity.monster.Monster {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(GoldLizard.class,EntityDataSerializers.INT), AGE=SynchedEntityData.defineId(GoldLizard.class,EntityDataSerializers.INT), PHASE=SynchedEntityData.defineId(GoldLizard.class,EntityDataSerializers.INT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.gold_lizard","Золотоносный ящер"),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
 private final long[] ready=new long[11];
 private final Set<UUID> hit=new HashSet<>();
 private Vec3 home,aim,dir=Vec3.ZERO;
 private int rest=20,sequence;
 public GoldLizard(EntityType<? extends GoldLizard> type,Level level){super(type,level);setPersistenceRequired();xpReward=100;}
 public static AttributeSupplier.Builder attributes(){return net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1);}
 @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
 @Override public Component getName(){return hasCustomName()?super.getName():Component.translatableWithFallback(getType().getDescriptionId(),"Золотоносный ящер");}
 @Override public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor w,net.minecraft.world.DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){var result=super.finalizeSpawn(w,d,reason,data);setHealth(HP);return result;}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,IDLE);b.define(AGE,0);b.define(PHASE,1);}
 public int action(){return entityData.get(ACTION);}
 public int actionAge(){return entityData.get(AGE);}
 public int phase(){return entityData.get(PHASE);}
 public boolean underground(){return action()==BURROW&&actionAge()>=22&&actionAge()<54;}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public boolean canBeAffected(MobEffectInstance effect){return !effect.getEffect().equals(MobEffects.POISON)&&super.canBeAffected(effect);}
 @Override public boolean hurt(DamageSource source,float amount){
  if(!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
   if(underground()||source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL))return false;
   if(action()!=STUN){amount*=1-protection(phase());if(action()==CHARGE&&actionAge()>=12&&actionAge()<=44&&source.is(DamageTypeTags.IS_PROJECTILE))amount*=.5F;}
  }
  return super.hurt(source,amount);
 }
 private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
 private Vec3 forward(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
 private void face(Vec3 v){Vec3 d=flat(v.subtract(position()));if(d.lengthSqr()<.001)return;float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));setYRot(yaw);yHeadRot=yBodyRot=yaw;}
 private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private float phaseHealth(){return org.slavicmyths.dungeon.DungeonGuardians.guardian(this)?getHealth()/getMaxHealth()*HP:getHealth();}
 private boolean valid(ServerPlayer p){return p!=null&&org.slavicmyths.dungeon.DungeonGuardians.canTarget(this,p)&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()&&distanceToSqr(p)<4096&&(home==null||p.position().distanceToSqr(home)<4096);}
 private void start(int a,ServerPlayer p){entityData.set(ACTION,a);entityData.set(AGE,0);hit.clear();stop();if(p!=null){face(p.position());aim=p.position();}else aim=position();dir=forward();if(a>=BITE&&a<=RIFT){ready[a]=level().getGameTime()+cooldown(a,phase());playSound(SoundEvents.RAVAGER_ROAR,1.3F,.7F);}}
 private void finish(){entityData.set(ACTION,IDLE);entityData.set(AGE,0);hit.clear();rest=phase()==3?10:18;stop();}
 private void ring(ServerLevel w,Vec3 c,double r){for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(ParticleTypes.CLOUD,c.x+Math.cos(a)*r,c.y+.15,c.z+Math.sin(a)*r,1,0,0,0,0);}}
 private void dust(ServerLevel w,Vec3 c){w.sendParticles(ParticleTypes.CLOUD,c.x,c.y+.2,c.z,24,1.5,.25,1.5,.02);}
 private void area(ServerLevel w,int a,Vec3 at,double r,double h,double dot,double kb,boolean ground){
  for(ServerPlayer p:w.players()){
   Vec3 d=flat(p.position().subtract(at)),from=flat(p.position().subtract(position()));
   if(!valid(p)||d.lengthSqr()>r*r||Math.abs(p.getY()-at.y)>h||forward().dot(from.normalize())<dot||ground&&!p.onGround()||!hasLineOfSight(p)||!CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA)||!hit.add(p.getUUID()))continue;
   if(p.hurt(damageSources().mobAttack(this),damage(a,phase()))&&kb>0)p.knockback(kb,at.x-p.getX(),at.z-p.getZ());
  }
 }
 private Vec3 surface(ServerLevel w,Vec3 near){
  BlockPos b=BlockPos.containing(near);
  for(int r=0;r<=6;r+=2)for(int i=0;i<(r==0?1:8);i++)for(int dy=2;dy>=-4;dy--){
   double a=i*Math.PI/4;BlockPos p=b.offset((int)Math.round(r*Math.cos(a)),dy,(int)Math.round(r*Math.sin(a)));
   if(!w.hasChunkAt(p)||p.getY()<=w.getMinBuildHeight()||p.getY()+5>=w.getMaxBuildHeight()||!w.getFluidState(p).isEmpty()||!w.getBlockState(p.below()).isFaceSturdy(w,p.below(),Direction.UP))continue;
   Vec3 v=Vec3.atBottomCenterOf(p);
   if(home!=null&&v.distanceToSqr(home)>3600)continue;
   if(w.noCollision(this,getBoundingBox().move(v.subtract(position()))))return v;
  }return null;
 }
 @Override public void tick(){
  super.tick();if(!(level() instanceof ServerLevel w))return;if(!isAlive()){bar.removeAllPlayers();return;}if(home==null)home=position();
  bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
  if(tickCount%20==0){for(var p:List.copyOf(bar.getPlayers()))if(p.isSpectator()||distanceToSqr(p)>4096)bar.removePlayer(p);for(var p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=4096&&!bar.getPlayers().contains(p))bar.addPlayer(p);}
  if(isNoAi())return;
  ServerPlayer p=w.players().stream().filter(this::valid).min(Comparator.comparingDouble(q->distanceToSqr(q))).orElse(null);setTarget(p);
  int next=GoldLizardRules.phase(phaseHealth());if(next>phase()){entityData.set(PHASE,next);start(TRANSITION,p);}
  if(action()!=IDLE){entityData.set(AGE,actionAge()+1);advance(w,p);return;}
  if(p==null){stop();if(position().distanceToSqr(home)>25)getNavigation().moveTo(home.x,home.y,home.z,1);return;}
  if(rest>0){rest--;stop();return;}
  double d=flat(p.position().subtract(position())).length();int[] order={BITE,TAIL,CHARGE,QUAKE,BURROW,SCALES,RIFT};
  for(int i=0;i<order.length;i++){int a=order[Math.floorMod(sequence+i,order.length)];double reach=switch(a){case BITE->6;case TAIL->7;case CHARGE->24;case QUAKE->12;case BURROW->28;case SCALES->20;case RIFT->18;default->0;};
   if(allowed(a,phase())&&ready[a]<=w.getGameTime()&&d<=reach&&(a==BURROW||hasLineOfSight(p))&&(a!=CHARGE||d>5)&&(a!=SCALES||d>6)){sequence+=i+1;start(a,p);return;}}
  getNavigation().moveTo(p,speed(phase()));
 }
 private void advance(ServerLevel w,ServerPlayer p){
  int a=action(),n=actionAge();stop();
  if(a==TRANSITION||a==STUN){if(n==1)dust(w,position());if(n>=duration(a))finish();return;}if(p==null){finish();return;}
  if(n<Math.max(1,contact(a)-5)&&a!=BURROW&&a!=CHARGE)face(p.position());if(n==1)ring(w,position(),a==TAIL?7:a==QUAKE?12:3);
  switch(a){
   case BITE->{if(n==contact(a))area(w,a,position().add(forward().scale(3)),3.5,4,.35,.7,false);}
   case TAIL->{if(n==contact(a)){area(w,a,position(),7,4,-1,1.8,false);ring(w,position(),7);}}
   case CHARGE->{if(n==10){face(p.position());dir=forward();ring(w,position().add(dir.scale(8)),2);}
    if(n>=18&&n<=43){Vec3 v=dir.scale(.92*speed(phase()));if(horizontalCollision||!w.hasChunkAt(BlockPos.containing(position().add(v)))||!w.noCollision(this,getBoundingBox().expandTowards(v))){start(STUN,p);return;}setDeltaMovement(v.x,getDeltaMovement().y,v.z);dust(w,position());area(w,a,position(),3.5,3,-1,1.8,false);}}
   case BURROW->{if(n==22)dust(w,position());if(n==42){Vec3 v=surface(w,p.position());aim=v==null?position():v;ring(w,aim,4);}if(n>=42&&n<54&&n%3==0)dust(w,aim);
    if(n==54){Vec3 v=surface(w,aim);if(v!=null){setPos(v.x,v.y,v.z);dust(w,v);area(w,a,v,4,4,-1,1.5,false);for(ServerPlayer q:w.players())if(hit.contains(q.getUUID()))q.setDeltaMovement(q.getDeltaMovement().add(0,.7,0));}}}
   case QUAKE->{if(n>=25&&n<=49){double radius=(n-24)*.48;ring(w,position(),radius);area(w,a,position(),radius,1.2,-1,.7,true);}}
   case SCALES->{if(n==contact(a)){w.sendParticles(ParticleTypes.CRIT,getX(),getY()+2,getZ(),80,4,1,4,.3);area(w,a,position(),20,6,-1,.4,false);}}
   case RIFT->{if(n==15){face(p.position());dir=forward();}if(n>=22&&n<=50&&n%3==1){Vec3 at=position().add(dir.scale((n-19)*.6));w.sendParticles(ParticleTypes.CRIT,at.x,at.y+1,at.z,18,.4,1,.4,.05);area(w,a,at,2.1,3,-1,.9,false);}}
   default->{}
  }if(n>=duration(a))finish();
 }
 @Override public void die(DamageSource s){bar.removeAllPlayers();entityData.set(ACTION,DEATH);entityData.set(AGE,0);super.die(s);}
 @Override protected void tickDeath(){entityData.set(AGE,Math.min(duration(DEATH),actionAge()+1));super.tickDeath();}
 @Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("GoldLizardPhase",phase());n.putLongArray("GoldLizardReady",ready);if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PHASE,Math.max(GoldLizardRules.phase(phaseHealth()),Math.clamp(n.getInt("GoldLizardPhase"),1,3)));long[] cd=n.getLongArray("GoldLizardReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));finish();}
}
