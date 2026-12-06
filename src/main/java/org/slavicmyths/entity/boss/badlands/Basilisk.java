package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.badlands.BasiliskGeometry;
import org.slavicmyths.badlands.BasiliskPose;
import org.slavicmyths.badlands.BasiliskRules;
import org.slavicmyths.badlands.BasiliskStone;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import org.slavicmyths.registry.ModSounds;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.badlands.BasiliskRules.*;

public final class Basilisk extends Monster {
 public static final int IDLE=0, TRANSITION=13, DEATH=14;
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Basilisk.class,EntityDataSerializers.INT),
    AGE=SynchedEntityData.defineId(Basilisk.class,EntityDataSerializers.INT),
    PHASE=SynchedEntityData.defineId(Basilisk.class,EntityDataSerializers.INT),
    SERIAL=SynchedEntityData.defineId(Basilisk.class,EntityDataSerializers.INT);
 private static final List<EntityDataAccessor<Float>> FROM=new ArrayList<>();
 static {for(int i=0;i<18;i++)FROM.add(SynchedEntityData.defineId(Basilisk.class,EntityDataSerializers.FLOAT));}
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.basilisk","Василиск"),BossEvent.BossBarColor.WHITE,BossEvent.BossBarOverlay.PROGRESS);
 private final Section[] sections=new Section[12];
 private final long[] ready=new long[12];
 private final List<Vec3> marks=new ArrayList<>();
 private final List<Puddle> puddles=new ArrayList<>();
 private final List<Shot> shots=new ArrayList<>();
 private Vec3 home,aim=Vec3.ZERO;
 private int rest=20,sequence,clientSerial=-1;
 private float clientAge,clientPreviousAge;
 private boolean scaled;
 private record Puddle(Vec3 position,long until){}
 private static final class Shot{Vec3 pos,vel;int life=32;Shot(Vec3 p,Vec3 v){pos=p;vel=v;}}
 public Basilisk(EntityType<? extends Basilisk> type,Level world){super(type,world);setPersistenceRequired();xpReward=250;setHealth(getMaxHealth());for(int i=0;i<sections.length;i++)sections[i]=new Section(this);}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes()
    .add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,ARMOR).add(Attributes.ARMOR_TOUGHNESS,TOUGHNESS)
    .add(Attributes.ATTACK_DAMAGE,BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,SPEED_I)
    .add(Attributes.KNOCKBACK_RESISTANCE,KNOCKBACK_RESISTANCE).add(Attributes.FOLLOW_RANGE,FOLLOW_RANGE).add(Attributes.STEP_HEIGHT,1);}
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
 @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){var result=super.finalizeSpawn(w,d,reason,data);setHealth(getMaxHealth());return result;}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(SERIAL,0);for(var id:FROM)b.define(id,0F);}
 public int action(){return entityData.get(ACTION);}
 public int age(){return entityData.get(AGE);}
 public int phase(){return entityData.get(PHASE);}
 private static int id(Attack a){return a.ordinal()+1;}
 private Attack attack(){return action()>0&&action()<=12?Attack.values()[action()-1]:null;}
 private int duration(){return action()==TRANSITION?68:action()==DEATH?DEATH_TICKS:attack()!=null?attack().duration:Integer.MAX_VALUE;}
 private float animationAge(float partial){if(!level().isClientSide||clientSerial!=entityData.get(SERIAL))return age()+partial;return clientPreviousAge+(clientAge-clientPreviousAge)*Math.clamp(partial,0,1);}
 private void updateClientClock(){float target=age();if(clientSerial!=entityData.get(SERIAL)){clientSerial=entityData.get(SERIAL);clientAge=clientPreviousAge=target;return;}clientPreviousAge=clientAge;clientAge=Math.min(duration(),clientAge+Math.clamp(1+(target-clientAge-1)*.25F,.2F,1.8F));}
 private static float[] channels(BasiliskPose p){return new float[]{(float)p.neck(),(float)p.yaw(),(float)p.jaw(),(float)p.wing(),(float)p.tail(),(float)p.pitch(),(float)p.roll(),(float)p.lift(),(float)p.travel(),(float)p.leftStride(),(float)p.rightStride(),(float)p.leftLift(),(float)p.rightLift(),(float)p.glow(),(float)p.stone(),(float)p.spin(),(float)p.collapse(),(float)p.tailRelax()};}
 private BasiliskPose previous(){float[] p=new float[18];for(int i=0;i<p.length;i++)p[i]=entityData.get(FROM.get(i));return new BasiliskPose(p[0],p[1],p[2],p[3],p[4],p[5],p[6],p[7],p[8],p[9],p[10],p[11],p[12],p[13],p[14],p[15],p[16],p[17]);}
 public BasiliskPose pose(float partial){
  double t=Math.min(duration(),animationAge(partial));
  BasiliskPose next=action()==DEATH?BasiliskPose.death(t,phase()):action()==TRANSITION?BasiliskPose.transition(t):attack()!=null?BasiliskPose.attack(attack(),t,phase()):BasiliskPose.rest(tickCount+partial,getDeltaMovement().horizontalDistanceSqr()>.002,phase());
  if(action()==IDLE&&hurtTime>0){double h=Math.clamp((10-hurtTime+partial)/10.0,0,1);next=BasiliskPose.blend(next,BasiliskPose.hurt(h*24,phase()),Math.sin(Math.PI*h));}
  if(t<6&&entityData.get(SERIAL)!=0)next=BasiliskPose.blend(previous(),next,t/6);
  if(attack()==Attack.JUMP&&!onGround())next=new BasiliskPose(next.neck(),next.yaw(),next.jaw(),next.wing(),next.tail(),next.pitch(),next.roll(),0,next.travel(),next.leftStride(),next.rightStride(),next.leftLift(),next.rightLift(),next.glow(),next.stone(),next.spin(),next.collapse(),next.tailRelax());
  return next;
 }
 private void change(int action){float[] p=channels(pose(0));p[15]=(p[15]%360+360)%360;if(p[15]>180)p[15]-=360;for(int i=0;i<p.length;i++)entityData.set(FROM.get(i),p[i]);entityData.set(ACTION,action);entityData.set(AGE,0);entityData.set(SERIAL,entityData.get(SERIAL)+1);}
 @Override protected SoundEvent getAmbientSound(){return ModSounds.BASILISK_GROWL.get();}
 @Override protected SoundEvent getHurtSound(DamageSource s){return ModSounds.BASILISK_GROWL.get();}
 @Override protected SoundEvent getDeathSound(){return ModSounds.BASILISK_COLLAPSE.get();}
 @Override public boolean canBeAffected(MobEffectInstance e){return !e.getEffect().equals(MobEffects.POISON)&&super.canBeAffected(e);}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
 @Override public boolean isPickable(){return false;}
 @Override public boolean isMultipartEntity(){return true;}
 @Override public PartEntity<?>[] getParts(){return sections;}
 @Override public void setId(int id){super.setId(id);if(sections!=null)for(int i=0;i<sections.length;i++)if(sections[i]!=null)sections[i].setId(id+i+1);}
 public static final class Section extends PartEntity<Basilisk>{
  private float width=1,height=1;
  Section(Basilisk parent){super(parent);noPhysics=true;refreshDimensions();}
  @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
  @Override protected void addAdditionalSaveData(CompoundTag n){}
  @Override protected void readAdditionalSaveData(CompoundTag n){}
  @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(width,height);}
  @Override public boolean isPickable(){return getParent().isAlive();}
  @Override public boolean shouldBeSaved(){return false;}
  @Override public boolean is(Entity e){return e==this||e==getParent();}
  @Override public boolean hurt(DamageSource s,float a){return getParent().hurt(s,a);}
  void fit(double[] a){if(!Double.isFinite(a[0]))return;float w=(float)Math.max(.16,Math.max(a[3]-a[0],a[5]-a[2])),h=(float)Math.max(.16,a[4]-a[1]);if(Math.abs(width-w)>.02||Math.abs(height-h)>.02){width=w;height=h;refreshDimensions();}setPos((a[0]+a[3])/2,a[1],(a[2]+a[5])/2);setBoundingBox(new AABB(a[0],a[1],a[2],a[3],a[4],a[5]).inflate(.04));}
 }
 private int zone(BasiliskGeometry.Face f){int g=f.group();if(g==BasiliskGeometry.TAIL){double y=0;for(var v:f.points())y+=v.y()/f.points().length;return y<48?4:y<72?9:y<90?10:11;}return g;}
 private void updateSections(){
  if(sections[0]==null)return;var prepared=new BasiliskGeometry.Prepared(pose(0));Vec3 f=forward(),side=new Vec3(-f.z,0,f.x);
  double[][] a=new double[12][6];for(double[] t:a){Arrays.fill(t,0,3,Double.POSITIVE_INFINITY);Arrays.fill(t,3,6,Double.NEGATIVE_INFINITY);}
  for(var face:BasiliskGeometry.FACES){int zone=zone(face);for(var v:face.points()){var q=prepared.point(v,face.group());Vec3 world=position().add(side.scale(q.x())).add(0,q.y(),0).add(f.scale(-q.z()));double[] t=a[zone];t[0]=Math.min(t[0],world.x);t[1]=Math.min(t[1],world.y);t[2]=Math.min(t[2],world.z);t[3]=Math.max(t[3],world.x);t[4]=Math.max(t[4],world.y);t[5]=Math.max(t[5],world.z);}}
  for(int i=0;i<sections.length;i++)sections[i].fit(a[i]);
 }
 private Vec3 forward(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
 private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
 private void face(Vec3 v){Vec3 d=flat(v.subtract(position()));if(d.lengthSqr()<.001)return;float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));setYRot(yaw);yHeadRot=yBodyRot=yaw;}
 private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private boolean valid(ServerPlayer p){return p!=null&&org.slavicmyths.dungeon.DungeonGuardians.canTarget(this,p)&&org.slavicmyths.badlands.temple.BasiliskTempleRecords.allows(this,p)&&p!=null&&p.level()==level()&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<=48*48&&(home==null||p.position().distanceToSqr(home)<=64*64)&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);}
 private List<ServerPlayer> players(ServerLevel w){return w.players().stream().filter(this::valid).toList();}
 private void scale(ServerLevel w){if(scaled)return;scaled=true;double old=getMaxHealth();float hp=getHealth();getAttribute(Attributes.MAX_HEALTH).setBaseValue(healthForPlayers(players(w).size()));setHealth(CreatureHealthBalance.proportional(hp,old,getMaxHealth()));}
 @Override public boolean hurt(DamageSource s,float amount){if(level() instanceof ServerLevel w&&s.getEntity() instanceof ServerPlayer p&&valid(p)){scale(w);setTarget(p);}return super.hurt(s,amount);}
 private boolean los(ServerLevel w,Vec3 origin,ServerPlayer p){return w.clip(new ClipContext(origin,p.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
 private Vec3 mouth(){var q=new BasiliskGeometry.Prepared(pose(0)).point(new BasiliskGeometry.V(0,-62,61),BasiliskGeometry.HEAD);Vec3 f=forward();return position().add(new Vec3(-f.z,0,f.x).scale(q.x())).add(0,q.y(),0).add(f.scale(-q.z()));}
 private boolean inCone(ServerLevel w,ServerPlayer p,Vec3 origin,Vec3 direction,double radius,double dot){Vec3 d=p.getEyePosition().subtract(origin);return d.lengthSqr()<=radius*radius&&flat(direction).normalize().dot(flat(d).normalize())>=dot&&los(w,origin,p);}
 private void hurtPlayer(ServerPlayer p,float damage,double knockback){if(!valid(p)||damage<=0)return;if(p.hurt(damageSources().mobAttack(this),damage)&&knockback>0)p.knockback(knockback,getX()-p.getX(),getZ()-p.getZ());}
 private void expose(ServerPlayer p,double gain){if(valid(p)&&CombatTargeting.canControl(this,p))BasiliskStone.expose(p,gain);}
 private void area(ServerLevel w,Vec3 pos,double r,double h,double dot,float damage,double kb){for(var p:players(w))if(flat(p.position().subtract(pos)).lengthSqr()<=r*r&&Math.abs(p.getY()-pos.y)<=h&&flat(p.position().subtract(position())).normalize().dot(forward())>=dot&&los(w,pos.add(0,1,0),p))hurtPlayer(p,damage,kb);}
 private void ring(ServerLevel w,Vec3 pos,double radius){for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(ParticleTypes.CLOUD,pos.x+Math.cos(a)*radius,pos.y+.15,pos.z+Math.sin(a)*radius,1,0,0,0,0);}}
 private void coneFX(ServerLevel w,Vec3 o,Vec3 d,double length,boolean poison){for(int i=1;i<=5;i++){Vec3 q=o.add(d.scale(length*i/5));w.sendParticles(poison?ParticleTypes.HAPPY_VILLAGER:ParticleTypes.END_ROD,q.x,q.y,q.z,3,.3,.3,.3,.01);}}
 private boolean ready(Attack a,ServerPlayer p){if(!a.allowed(phase())||ready[a.ordinal()]>level().getGameTime())return false;double d=flat(p.position().subtract(position())).length();double max=switch(a){case BEAK,CLAWS->4.5;case TAIL->7;case WINGS->8;case JUMP->15;case SPIT->24;case GAZE->22;case BREATH->14;case SCREAM->18;default->32;};return d<=max&&Math.abs(p.getY()-getY())<8&&hasLineOfSight(p);}
 private void start(Attack a,ServerPlayer p,boolean turn){if(turn)face(p.position());aim=p.position();marks.clear();stop();change(id(a));ready[a.ordinal()]=level().getGameTime()+a.cooldown;playSound(switch(a){case SCREAM,ULTIMATE,STATUES,GAZE->ModSounds.BASILISK_SCREAM.get();case SPIT,BREATH->ModSounds.BASILISK_VENOM.get();default->ModSounds.BASILISK_GROWL.get();},1.5F,a==Attack.TAIL?.8F:1F);if(a==Attack.SPIKES&&level() instanceof ServerLevel w)for(var target:players(w))if(distanceToSqr(target)<=32*32)marks.add(target.position());}
 private void finish(){change(IDLE);rest=phase()==2?10:18;marks.clear();}
 private void choose(ServerLevel w,ServerPlayer p){
  if(rest>0){rest--;stop();return;}
  if(flat(p.position().subtract(position())).normalize().dot(forward())<-.35&&ready(Attack.TAIL,p)){start(Attack.TAIL,p,false);return;}
  for(int i=0;i<12;i++){Attack a=Attack.values()[Math.floorMod(sequence+i,12)];if(ready(a,p)){sequence+=i+1;start(a,p,true);return;}}
  if(distanceToSqr(p)>9)getNavigation().moveTo(p,1);else stop();
 }
 private void shoot(Vec3 target){Vec3 o=mouth();Vec3 d=target.add(0,1,0).subtract(o).normalize();if(shots.size()<8)shots.add(new Shot(o,d.scale(.85)));}
 private void splash(ServerLevel w,Vec3 pos){if(puddles.size()>=8)puddles.removeFirst();puddles.add(new Puddle(pos,w.getGameTime()+160));ring(w,pos,3);}
 private void poison(ServerPlayer p,int ticks){p.addEffect(new MobEffectInstance(MobEffects.POISON,ticks,0));}
 private void tickHazards(ServerLevel w){
  var iterator=shots.iterator();while(iterator.hasNext()){Shot s=iterator.next();Vec3 end=s.pos.add(s.vel);
   if(!w.hasChunkAt(BlockPos.containing(end))){iterator.remove();continue;}
   var block=w.clip(new ClipContext(s.pos,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));double distance=block.getType()==HitResult.Type.MISS?Double.POSITIVE_INFINITY:s.pos.distanceToSqr(block.getLocation());ServerPlayer hit=null;
   for(var p:players(w)){var clip=p.getBoundingBox().inflate(.3).clip(s.pos,end);if(clip.isPresent()&&s.pos.distanceToSqr(clip.get())<distance){hit=p;distance=s.pos.distanceToSqr(clip.get());}}
   if(hit!=null){hurtPlayer(hit,14,0);poison(hit,100);expose(hit,SPIT_STONE);splash(w,hit.position());iterator.remove();continue;}
   if(block.getType()!=HitResult.Type.MISS){splash(w,block.getLocation());iterator.remove();continue;}
   w.sendParticles(ParticleTypes.HAPPY_VILLAGER,end.x,end.y,end.z,4,.1,.1,.1,.01);s.pos=end;s.vel=s.vel.add(0,-.015,0);if(--s.life<=0)iterator.remove();
  }
  puddles.removeIf(p->w.getGameTime()>=p.until);
  if(tickCount%10==0)for(Puddle q:puddles){ring(w,q.position,3);for(var p:players(w))if(flat(p.position().subtract(q.position)).lengthSqr()<9&&Math.abs(p.getY()-q.position.y)<2&&los(w,q.position.add(0,.15,0),p))poison(p,60);}
 }
 private void summon(ServerLevel w){
  int count=w.getEntitiesOfClass(BasiliskGuard.class,getBoundingBox().inflate(64),g->g.belongsTo(getUUID())).size(),want=Math.min(MAX_GUARDS-count,2+random.nextInt(2));
  for(int i=0;i<24&&want>0;i++){double a=i*Math.PI/6;Vec3 p=position().add(Math.cos(a)*5,0,Math.sin(a)*5);if(!w.hasChunkAt(BlockPos.containing(p)))continue;
   var g=ModEntities.BASILISK_GUARD.get().create(w);if(g==null)continue;g.moveTo(p.x,p.y,p.z,getYRot(),0);BlockPos pos=BlockPos.containing(p);if(!w.noCollision(g,g.getBoundingBox())||!w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),net.minecraft.core.Direction.UP))continue;g.bind(this);if(w.addFreshEntity(g))want--;
  }
 }
 private void advance(ServerLevel w,ServerPlayer target){
  int n=age();Attack a=attack();if(action()==TRANSITION){stop();if(n%5==0)w.sendParticles(ParticleTypes.CLOUD,getX(),getY()+3,getZ(),12,1,1,1,.04);if(n>=68)finish();return;}
  if(a==null){finish();return;}
  if(a!=Attack.JUMP||n<11||n>36)stop();
  if(n<8&&a!=Attack.TAIL&&a!=Attack.ULTIMATE&&a!=Attack.SPIKES)face(target.position());
  if(a==Attack.JUMP){if(n==10){aim=target.position();ring(w,aim,4);}if(n==11){Vec3 d=flat(aim.subtract(position()));double speed=Math.min(.85,d.length()/18);Vec3 v=d.normalize().scale(speed);setDeltaMovement(v.x,.73,v.z);}if(n>11&&n<36&&onGround())stop();}
  if(a==Attack.SPIKES&&n<26&&n%5==1)for(Vec3 p:marks)ring(w,p,2);
  if(a.contact(n))switch(a){
   case BEAK->area(w,position().add(forward().scale(1.7)),3,3,.4,a.damage,.3);
   case CLAWS->area(w,position().add(forward().scale(1)),4,3,.1,a.damage,.4);
   case TAIL->area(w,position(),7,3,-1,a.damage,1.3);
   case SPIT->shoot(aim);
   case JUMP->{area(w,position(),4,3,-1,a.damage,1);ring(w,position(),4);}
   case WINGS->{area(w,position(),8,4,-1,a.damage,1.8);ring(w,position(),8);}
   case SCREAM->{for(var p:players(w))if(distanceToSqr(p)<18*18&&los(w,mouth(),p)){hurtPlayer(p,a.damage,.4);p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0));expose(p,SCREAM_STONE);}ring(w,position(),18);}
   case SPIKES->{Set<UUID> hit=new HashSet<>();for(Vec3 mark:marks){ring(w,mark,2);w.sendParticles(ParticleTypes.POOF,mark.x,mark.y+1,mark.z,18,.4,1,.4,.01);for(var p:players(w))if(flat(p.position().subtract(mark)).lengthSqr()<4&&Math.abs(p.getY()-mark.y)<3&&los(w,mark.add(0,.15,0),p)&&hit.add(p.getUUID()))hurtPlayer(p,a.damage,.8);}}
   case STATUES->summon(w);
   default->{}
  }
  if(gazeActive(a,n)){var visual=pose(0);double spin=visual.spin()+visual.yaw();Vec3 d=Vec3.directionFromRotation(0,(float)(getYRot()+spin));Vec3 o=mouth();if(n%4==0)coneFX(w,o,d,22,false);for(var p:players(w))if(inCone(w,p,o,d,22,Math.cos(Math.toRadians(27.5)))&&BasiliskStone.canReceiveGaze(p,o,a==Attack.ULTIMATE))expose(p,a==Attack.ULTIMATE?ULTIMATE_PER_TICK:gazePerTick(phase()));}
  if(a==Attack.BREATH&&breathActive(n)){Vec3 d=Vec3.directionFromRotation(0,(float)(getYRot()+BasiliskPose.attack(a,n,phase()).yaw()));Vec3 o=mouth();if(n%4==0)coneFX(w,o,d,14,true);if((n-24)%20==0)for(var p:players(w))if(inCone(w,p,o,d,14,.7)){hurtPlayer(p,a.damage,0);poison(p,80);}}
  if(n>=a.duration)finish();
 }
 @Override public void tick(){
  super.tick();if(level().isClientSide){updateClientClock();updateSections();return;}if(!(level() instanceof ServerLevel w))return;
  if(!isAlive()){bar.removeAllPlayers();return;}if(home==null)home=position();if(org.slavicmyths.badlands.temple.BasiliskTempleRecords.bound(this)&&position().distanceToSqr(home)>48*48){stop();setPos(home.x,home.y,home.z);change(IDLE);}if(isNoAi()){updateSections();return;}
  if(tickCount%20==1){for(var p:List.copyOf(bar.getPlayers()))if(p.isSpectator()||distanceToSqr(p)>48*48)bar.removePlayer(p);for(var p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=48*48)bar.addPlayer(p);}
  bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
  var list=players(w);ServerPlayer p=getTarget() instanceof ServerPlayer t&&valid(t)?t:null;
  if(p==null||action()==IDLE&&tickCount%100==0){p=list.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(p);}
  if(p!=null)scale(w);tickHazards(w);
  if(phase()==1&&BasiliskRules.phase(getHealth(),getMaxHealth())==2){change(TRANSITION);entityData.set(PHASE,2);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(SPEED_II);playSound(ModSounds.BASILISK_SCREAM.get(),2,.85F);}
  if(action()!=IDLE){entityData.set(AGE,age()+1);if(action()==TRANSITION)advance(w,p);else if(p==null)finish();else advance(w,p);}
  else {entityData.set(AGE,Math.min(1000000000,age()+1));if(p!=null)choose(w,p);else if(position().distanceToSqr(home)>9)getNavigation().moveTo(home.x,home.y,home.z,1);else stop();}
  updateSections();
 }
 @Override public void die(DamageSource s){bar.removeAllPlayers();getNavigation().stop();puddles.clear();shots.clear();if(level() instanceof ServerLevel w)for(var guard:w.getEntitiesOfClass(BasiliskGuard.class,getBoundingBox().inflate(64),g->g.belongsTo(getUUID())))guard.discard();change(DEATH);super.die(s);}
 @Override protected void tickDeath(){entityData.set(AGE,Math.min(DEATH_TICKS,age()+1));deathTime++;if(deathTime>=DEATH_TICKS&&!level().isClientSide){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
 @Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}
 @Override public void addAdditionalSaveData(CompoundTag n){
  super.addAdditionalSaveData(n);n.putBoolean("BasiliskScaled",scaled);n.putInt("BasiliskPhase",phase());n.putLongArray("BasiliskReady",ready);
  if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
  ListTag zones=new ListTag();for(Puddle p:puddles){CompoundTag t=new CompoundTag();t.putDouble("X",p.position.x);t.putDouble("Y",p.position.y);t.putDouble("Z",p.position.z);t.putLong("Until",p.until);zones.add(t);}n.put("BasiliskPuddles",zones);n.putInt("BasiliskSequence",sequence);
 }
 @Override public void readAdditionalSaveData(CompoundTag n){
  super.readAdditionalSaveData(n);var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()>=1200&&hp.getBaseValue()<=3000&&(hp.getBaseValue()-1200)%360==0){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(healthForPlayers(1+(int)((hp.getBaseValue()-1200)/360)));setHealth(CreatureHealthBalance.proportional(old,max,getMaxHealth()));}scaled=n.getBoolean("BasiliskScaled");entityData.set(PHASE,Math.max(BasiliskRules.phase(getHealth(),getMaxHealth()),Math.clamp(n.getInt("BasiliskPhase"),1,2)));getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(phase()==2?SPEED_II:SPEED_I);
  long[] data=n.getLongArray("BasiliskReady");System.arraycopy(data,0,ready,0,Math.min(data.length,ready.length));if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));puddles.clear();for(var v:n.getList("BasiliskPuddles",10)){CompoundTag t=(CompoundTag)v;if(puddles.size()<8)puddles.add(new Puddle(new Vec3(t.getDouble("X"),t.getDouble("Y"),t.getDouble("Z")),t.getLong("Until")));}sequence=n.getInt("BasiliskSequence");change(getHealth()<=0?DEATH:IDLE);
 }
}
