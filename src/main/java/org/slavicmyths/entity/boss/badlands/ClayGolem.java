package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.badlands.ClayGolemBurialPlan;
import org.slavicmyths.badlands.ClayGolemGeometry;
import org.slavicmyths.badlands.ClayGolemPose;
import org.slavicmyths.badlands.ClayGolemRules;
import org.slavicmyths.badlands.ClayTemporaryTile;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.*;
import static org.slavicmyths.badlands.ClayGolemRules.*;

public final class ClayGolem extends Monster {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT),
 AGE=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT), MASK=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT),
 PHASE=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT), DURATION=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT),
 CONTACT=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT),
 SERIAL=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.LONG);
 private static final List<EntityDataAccessor<Float>> FROM=List.of(
  SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),
  SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),
  SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),
  SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT),SynchedEntityData.defineId(ClayGolem.class,EntityDataSerializers.FLOAT));
 private static final float BLEND_TICKS=6;
 private int clientSerial=Integer.MIN_VALUE;
 private float clientPreviousAge,clientAge;
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.clay_ivanushka","Глиняный Иванушка"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
 private final Section[] sections=new Section[12];
 private final float[] partDamage=new float[7];
 private final long[] ready=new long[14];
 private final Set<UUID> hit=new HashSet<>();
 private final List<Set<UUID>> quakeHits=List.of(new HashSet<>(),new HashSet<>(),new HashSet<>());
 private final List<Vec3> marks=new ArrayList<>();
 private final List<Temporary> placed=new ArrayList<>();
 private final List<Trap> traps=new ArrayList<>();
 private final List<Shot> shots=new ArrayList<>();
 private Vec3 home,aim=Vec3.ZERO,dir=Vec3.ZERO;
 private int rest=20,sequence,rebuilds,rebuildPart=-1,lockedMask=ALL;
 private float interrupt;
 private record Temporary(BlockPos pos,long expires){}
 private record Trap(ClayGolemBurialPlan plan,long expires,int phase){}
 private static final class Shot {
  Vec3 pos,velocity;int remaining=50;final float damage;
  Shot(Vec3 p,Vec3 v,float d){pos=p;velocity=v;damage=d;}
 }
 public ClayGolem(EntityType<? extends ClayGolem> type,Level world){
  super(type,world);setPersistenceRequired();xpReward=200;
  for(int i=0;i<sections.length;i++)sections[i]=new Section(this,i);
 }
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes()
  .add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,24).add(Attributes.ARMOR_TOUGHNESS,4)
  .add(Attributes.ATTACK_DAMAGE,40).add(Attributes.MOVEMENT_SPEED,.14)
  .add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);}
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
 @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,net.minecraft.world.DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){
  var result=super.finalizeSpawn(w,d,reason,data);setHealth(getMaxHealth());return result;
 }
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){
  super.defineSynchedData(b);b.define(ACTION,IDLE);b.define(AGE,0);b.define(MASK,ALL);b.define(PHASE,1);b.define(DURATION,40);b.define(CONTACT,0);b.define(SERIAL,0);b.define(START,0L);for(var id:FROM)b.define(id,0F);
 }
 public int action(){return entityData.get(ACTION);}
 public int actionAge(){return entityData.get(AGE);}
 public int mask(){return entityData.get(MASK);}
 public int phase(){return entityData.get(PHASE);}
 public int actionDuration(){return entityData.get(DURATION);}
 public int releaseTick(){return entityData.get(CONTACT);}
 private float serverAnimationAge(){return action()==IDLE?Math.clamp(level().getGameTime()-entityData.get(START),0,1000000000L):actionAge();}
 private void advanceClientAnimation(){
  int serial=entityData.get(SERIAL);
  float authoritative=serverAnimationAge();
  if(clientSerial!=serial){clientSerial=serial;clientPreviousAge=clientAge=action()==IDLE?Math.min(authoritative,BLEND_TICKS):Math.min(authoritative,actionDuration());return;}
  clientPreviousAge=clientAge;
  clientAge=action()==IDLE?Math.min(BLEND_TICKS,clientAge+1):ClayGolemPose.advanceClock(clientAge,authoritative,actionDuration());
 }
 private float animationAge(float partial){
  if(!level().isClientSide||clientSerial!=entityData.get(SERIAL))return serverAnimationAge()+partial;
  return clientPreviousAge+(clientAge-clientPreviousAge)*Math.clamp(partial,0,1);
 }
 public float progress(float partial){return Math.clamp(animationAge(partial)/Math.max(1,actionDuration()),0,1);}
 public ClayGolemPose pose(float partial){
  float age=animationAge(partial);
  ClayGolemPose next=ClayGolemPose.sample(action(),action()==IDLE?((tickCount+partial)%40)/40F:ClayGolemPose.contactProgress(action(),age,actionDuration(),releaseTick()),walkAnimation.position(partial),walkAnimation.speed(partial));
  if(age>=BLEND_TICKS||entityData.get(SERIAL)==0)return next;
  float[] previous=new float[FROM.size()];for(int i=0;i<previous.length;i++)previous[i]=entityData.get(FROM.get(i));
  return ClayGolemPose.from(previous).blend(next,age/BLEND_TICKS);
 }
 private void changeAnimation(int next,int duration,int contact){
  float[] previous=pose(0).channels();for(int i=0;i<previous.length;i++)entityData.set(FROM.get(i),previous[i]);
  entityData.set(START,level().getGameTime());entityData.set(ACTION,next);entityData.set(AGE,0);entityData.set(DURATION,duration);entityData.set(CONTACT,contact);entityData.set(SERIAL,entityData.get(SERIAL)+1);
 }
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public boolean canBeAffected(MobEffectInstance e){return !e.getEffect().equals(MobEffects.POISON)&&super.canBeAffected(e);}
 @Override public Component getName(){return hasCustomName()?super.getName():Component.translatableWithFallback(getType().getDescriptionId(),"Глиняный Иванушка");}
 @Override public boolean isMultipartEntity(){return true;}
 @Override public PartEntity<?>[] getParts(){return sections;}
 @Override public boolean isPickable(){return false;}
 @Override public void setId(int id){super.setId(id);if(sections!=null)for(int i=0;i<sections.length;i++)if(sections[i]!=null)sections[i].setId(id+i+1);}
 public static final class Section extends PartEntity<ClayGolem>{
  private final int index;
  Section(ClayGolem boss,int index){super(boss);this.index=index;noPhysics=true;refreshDimensions();}
  @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
  @Override protected void addAdditionalSaveData(CompoundTag n){}
  @Override protected void readAdditionalSaveData(CompoundTag n){}
  @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(1,1);}
  @Override public boolean isPickable(){return getParent().isAlive()&&(index!=HEAVY&&index!=LIGHT||intact(getParent().mask(),index));}
  @Override public boolean shouldBeSaved(){return false;}
  @Override public boolean is(Entity e){return e==this||e==getParent();}
  @Override public boolean hurt(DamageSource s,float a){return isPickable()&&getParent().hurtZone(index>6?CHEST:index,s,a);}
 }
 private Vec3 forward(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
 private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
 private Vec3 world(float[] p){Vec3 f=forward(),side=new Vec3(-f.z,0,f.x);return position().add(side.scale(p[0])).add(0,p[1],0).add(f.scale(-p[2]));}
 private void updateSections(){
  if(sections[0]==null)return;
  ClayGolemPose.Prepared p=pose(0).prepare();float[] vertex=new float[3];Vec3 f=forward();double sx=-f.z,sz=f.x;double ox=getX(),oy=getY(),oz=getZ();double[][] limits=new double[sections.length][6];
  for(double[] a:limits){Arrays.fill(a,0,3,Double.POSITIVE_INFINITY);Arrays.fill(a,3,6,Double.NEGATIVE_INFINITY);}
  for(float[] b:ClayGolemGeometry.BOXES){
   if(!ClayGolemGeometry.visible(b,mask()))continue;
   int zone=sectionFor(b);
   double[] a=limits[zone];
   int group=ClayGolemPose.resolveGroup((int)b[7],b[0]+b[3]*.5F,b[2]+b[5]*.5F);
   for(int i=0;i<8;i++){p.point(group,b[0]+((i&1)==0?0:b[3]),b[1]+((i&2)==0?0:b[4]),b[2]+((i&4)==0?0:b[5]),vertex);double x=ox+sx*vertex[0]-f.x*vertex[2],y=oy+vertex[1],z=oz+sz*vertex[0]-f.z*vertex[2];
    a[0]=Math.min(a[0],x);a[1]=Math.min(a[1],y);a[2]=Math.min(a[2],z);a[3]=Math.max(a[3],x);a[4]=Math.max(a[4],y);a[5]=Math.max(a[5],z);}
  }
  for(int i=0;i<sections.length;i++){Section s=sections[i];double[] a=limits[i];
   if(!Double.isFinite(a[0])){s.setPos(getX(),getY(),getZ());s.setBoundingBox(new AABB(position(),position()));continue;}
   s.setPos((a[0]+a[3])*.5,a[1],(a[2]+a[5])*.5);s.setBoundingBox(new AABB(a[0],a[1],a[2],a[3],a[4],a[5]).inflate(.04));
  }
 }
 private static int sectionFor(float[] b){
  int g=(int)b[7],z=ClayGolemGeometry.zone(b);
  if(g==11)return HEAD;
  if(g>=2&&g<=5)return 11;
  if(g==6||g==7||g==10)return 10;
  if(g==8||g==17&&z==CHEST){float h=b[2]+b[5]*.5F;return h>=59?7:h<=47?8:b[0]+b[3]*.5F<0?CHEST:9;}
  return z;
 }
 private void armorMask(int m){
  entityData.set(MASK,m&ALL);var a=getAttribute(Attributes.ARMOR);if(a!=null)a.setBaseValue(armor(mask()));
  var speed=getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.setBaseValue(movement(mask()));
 }
 private void breakPart(int zone){
  if(zone==CORE||!intact(mask(),zone))return;armorMask(mask()&~(1<<zone));
  if(level() instanceof ServerLevel w){Vec3 p=sections[zone].position();w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TERRACOTTA.defaultBlockState()),p.x,p.y+.5,p.z,55,.8,.8,.8,.1);playSound(SoundEvents.STONE_BREAK,1.8F,.65F);}
 }
 @Override public boolean hurt(DamageSource s,float amount){return hurtZone(CHEST,s,amount);}
 private boolean hurtZone(int zone,DamageSource s,float amount){
  boolean normal=!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
  if(normal){
   if(s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL))return false;
   if(zone==CORE)amount*=intact(mask(),CHEST)?.8F:1.5F;
   else if(intact(mask(),zone)){
    if(s.is(DamageTypeTags.IS_PROJECTILE))amount*=.6F;
    if(s.getDirectEntity() instanceof LivingEntity l&&l.getMainHandItem().getItem() instanceof PickaxeItem)amount*=1.5F;
    if(s.is(DamageTypeTags.IS_EXPLOSION))amount*=1.25F;
   }
  }
  float before=getHealth();boolean ok=super.hurt(s,amount);
  if(ok&&!level().isClientSide&&normal){float actual=Math.max(0,before-getHealth());
   if(zone!=CORE&&intact(mask(),zone)){partDamage[zone]+=actual;if(partDamage[zone]>=threshold(zone))breakPart(zone);}
   if(action()==REBUILD&&zone==CORE){interrupt+=actual;if(interrupt>=50)finish();}
  }return ok;
 }
 private float phaseHealth(){return org.slavicmyths.dungeon.DungeonGuardians.guardian(this)?getHealth()/getMaxHealth()*HP:getHealth();}
 private boolean valid(ServerPlayer p){return p!=null&&org.slavicmyths.dungeon.DungeonGuardians.canTarget(this,p)&&org.slavicmyths.badlands.workshop.IvanWorkshopRecords.allows(this,p)&&p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()&&distanceToSqr(p)<4096&&(home==null||p.position().distanceToSqr(home)<4096)&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);}
 private boolean face(Vec3 v){Vec3 d=flat(v.subtract(position()));if(d.lengthSqr()<.001)return true;float wanted=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float delta=net.minecraft.util.Mth.wrapDegrees(wanted-getYRot()),yaw=getYRot()+Math.clamp(delta,-8F,8F);setYRot(yaw);yHeadRot=yBodyRot=yaw;return Math.abs(delta)<=8F;}
 private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private void ring(ServerLevel w,Vec3 c,double r){for(int i=0;i<28;i++){double a=i*Math.PI/14;w.sendParticles(ParticleTypes.CRIT,c.x+Math.cos(a)*r,c.y+.12,c.z+Math.sin(a)*r,1,0,0,0,0);}}
 private void dust(ServerLevel w,Vec3 c){w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TERRACOTTA.defaultBlockState()),c.x,c.y+.2,c.z,25,.75,.3,.75,.06);}
 private void start(int a,ServerPlayer p,ServerLevel w){
  lockedMask=mask();changeAnimation(a,duration(a,lockedMask),contact(a,lockedMask,phase()));
  hit.clear();quakeHits.forEach(Set::clear);marks.clear();stop();if(p!=null){face(p.position());aim=p.position();}else aim=position();dir=forward();
  if(a>=SLAM&&a<=BURIAL)ready[a]=w.getGameTime()+cooldown(a,lockedMask,phase());
  if(a==REBUILD){interrupt=0;rebuildPart=-1;for(int z:new int[]{HEAVY,LIGHT,CHEST,HEAD,LEFT_LEG,RIGHT_LEG})if(!intact(mask(),z)){rebuildPart=z;break;}}
  if(a==BURIAL||a==GRAB)w.players().stream().filter(this::valid).filter(q->distanceToSqr(q)<=32*32&&hasLineOfSight(q)).sorted(Comparator.comparingDouble(q->distanceToSqr(q))).limit(a==BURIAL?trapLimit(phase()):3)
   .forEach(q->{Vec3 v=q.position();if(marks.stream().noneMatch(m->ClayGolemBurialPlan.at(m.x,m.y,m.z).overlaps(ClayGolemBurialPlan.at(v.x,v.y,v.z))))marks.add(v);});
  playSound(SoundEvents.RAVAGER_ROAR,1.4F,.57F);
 }
 private void finish(){changeAnimation(IDLE,40,0);marks.clear();hit.clear();rebuildPart=-1;rest=phase()==1?18:11;stop();}
 private void area(ServerLevel w,int a,Vec3 center,double radius,double height,double sector,double knock,boolean ground){
  for(ServerPlayer p:w.players()){Vec3 delta=flat(p.position().subtract(center)),from=flat(p.position().subtract(position()));
   if(!valid(p)||delta.lengthSqr()>radius*radius||Math.abs(p.getY()-center.y)>height||ground&&!p.onGround()||sector>-1&&dir.dot(from.normalize())<sector||!hasLineOfSight(p)||!hit.add(p.getUUID()))continue;
   if(p.hurt(damageSources().mobAttack(this),damage(a,phase()))&&knock>0&&CombatTargeting.canControl(this,p))p.knockback(knock,center.x-p.getX(),center.z-p.getZ());}
 }
 private boolean free(ServerLevel w,BlockPos p){return w.hasChunkAt(p)&&p.getY()>w.getMinBuildHeight()&&p.getY()<w.getMaxBuildHeight()&&w.getBlockState(p).isAir()&&w.getFluidState(p).isEmpty()&&w.getEntities(this,new AABB(p),e->e instanceof LivingEntity&&e.isAlive()).isEmpty();}
 private boolean place(ServerLevel w,BlockPos p,int ticks){
  if(!free(w,p))return false;var b=ModBlocks.CLAY_GOLEM_TEMP.get();if(!w.setBlock(p,b.defaultBlockState(),3))return false;
  if(!(w.getBlockEntity(p) instanceof ClayTemporaryTile tile)){w.removeBlock(p,false);return false;}long expires=w.getGameTime()+ticks;tile.bind(getUUID(),expires);w.scheduleTick(p,b,ticks);placed.add(new Temporary(p.immutable(),expires));return true;
 }
 private void burial(ServerLevel w,Vec3 v){
  ClayGolemBurialPlan plan=ClayGolemBurialPlan.at(v.x,v.y,v.z);if(!plan.valid())return;
  List<BlockPos> shell=plan.shell().stream().map(c->new BlockPos(c.x(),c.y(),c.z())).toList();
  for(BlockPos b:shell)if(!free(w,b))return;
  int duration=trapTicks(phase());List<BlockPos> made=new ArrayList<>();
  for(BlockPos b:shell){if(!place(w,b,duration)){for(BlockPos q:made)removeBlock(w,q);return;}made.add(b);}
  traps.add(new Trap(plan,w.getGameTime()+duration,phase()));
  for(ServerPlayer p:w.players())if(valid(p)&&inside(p,plan))p.hurt(damageSources().mobAttack(this),damage(BURIAL,phase()));
  dust(w,v);playSound(SoundEvents.STONE_PLACE,1.7F,.6F);
 }
 private static boolean inside(ServerPlayer p,ClayGolemBurialPlan c){return new AABB(c.minX(),c.y(),c.minZ(),c.maxX()+1,c.y()+3,c.maxZ()+1).intersects(p.getBoundingBox());}
 private boolean ownsBlock(ServerLevel w,BlockPos p){return w.hasChunkAt(p)&&w.getBlockEntity(p) instanceof ClayTemporaryTile tile&&tile.belongsTo(getUUID());}
 private void removeBlock(ServerLevel w,BlockPos p){if(ownsBlock(w,p))w.removeBlock(p,false);}
 private void cleanup(ServerLevel w){for(Temporary t:placed)removeBlock(w,t.pos());placed.clear();traps.clear();shots.clear();}
 private void effects(ServerLevel w){
  long now=w.getGameTime();placed.removeIf(t->t.expires()<=now||w.hasChunkAt(t.pos())&&!ownsBlock(w,t.pos()));traps.removeIf(t->t.expires()<=now);
  if(now%20==0)for(Trap t:traps){
   boolean closed=t.plan().shell().stream().allMatch(c->ownsBlock(w,new BlockPos(c.x(),c.y(),c.z())));
   if(closed)for(ServerPlayer p:w.players())if(valid(p)&&inside(p,t.plan()))p.hurt(damageSources().mobAttack(this),trapDot(t.phase()));
  }
  Iterator<Shot> it=shots.iterator();while(it.hasNext()){
   Shot s=it.next();Vec3 old=s.pos,next=old.add(s.velocity);s.velocity=s.velocity.add(0,-.045,0);
   if(--s.remaining<=0||!w.hasChunkAt(BlockPos.containing(next))){it.remove();continue;}
   var block=w.clip(new ClipContext(old,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
   boolean impact=block.getType()!=HitResult.Type.MISS;Vec3 at=impact?block.getLocation():next;
   for(ServerPlayer p:w.players())if(valid(p)&&p.getBoundingBox().inflate(.5).clip(old,at).isPresent()){impact=true;at=p.position();break;}
   if(impact){dust(w,at);for(ServerPlayer p:w.players())if(valid(p)&&p.position().distanceToSqr(at)<=9&&w.clip(new ClipContext(at.add(0,.15,0),p.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS)p.hurt(damageSources().mobAttack(this),s.damage);it.remove();}
   else{s.pos=next;w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TERRACOTTA.defaultBlockState()),next.x,next.y,next.z,12,.28,.28,.28,.015);}
  }
 }
 public boolean patchArmor(){if(!isAlive()||phase()!=1)return false;for(int i=0;i<7;i++)if(i!=CORE&&intact(mask(),i)&&partDamage[i]>0){partDamage[i]=Math.max(0,partDamage[i]-35);return true;}return false;}
 private void minions(ServerLevel w){
  long existing=w.getEntitiesOfClass(ClayGolemMinion.class,getBoundingBox().inflate(64),m->m.belongsTo(getUUID())).size();
  int count=(int)Math.min(4,Math.max(0,6-existing));
  for(int i=0;i<count;i++){double a=i*Math.PI/2;Vec3 v=position().add(Math.cos(a)*4,0,Math.sin(a)*4);if(!w.hasChunkAt(BlockPos.containing(v)))continue;
   var m=ModEntities.CLAY_GOLEM_MINION.get().create(w);if(m==null)continue;m.bind(this);m.moveTo(v.x,v.y,v.z,getYRot(),0);if(w.noCollision(m,m.getBoundingBox()))w.addFreshEntity(m);}
 }
 @Override public void tick(){
  super.tick();if(level().isClientSide){advanceClientAnimation();updateSections();return;}updateSections();if(!(level() instanceof ServerLevel w))return;
  if(!isAlive()){bar.removeAllPlayers();return;}if(home==null)home=position();bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
  if(tickCount%20==0){for(var p:List.copyOf(bar.getPlayers()))if(p.isSpectator()||distanceToSqr(p)>4096)bar.removePlayer(p);for(var p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=4096&&!bar.getPlayers().contains(p))bar.addPlayer(p);}
  effects(w);if(isNoAi())return;
  ServerPlayer p=w.players().stream().filter(this::valid).min(Comparator.comparingDouble(q->distanceToSqr(q))).orElse(null);setTarget(p);
  if(phase()==1&&ClayGolemRules.phase(phaseHealth())==2){entityData.set(PHASE,2);breakPart(CHEST);breakPart(HEAD);start(TRANSITION,p,w);}
  if(action()!=IDLE){entityData.set(AGE,actionAge()+1);advance(w,p);updateSections();return;}
  if(p==null){stop();if(position().distanceToSqr(home)>25)getNavigation().moveTo(home.x,home.y,home.z,1);return;}
  if(rest>0){rest--;stop();return;}
  double d=flat(p.position().subtract(position())).length();int[] order={SLAM,SWEEP,SPIKES,THROW,GRAB,QUAKE,BURIAL,MINIONS,REBUILD,WALL,BURST};
  for(int i=0;i<order.length;i++){
   int a=order[Math.floorMod(sequence+i,order.length)];double reach=switch(a){case SLAM,SWEEP->7;case QUAKE->16;case BURST->12;case SPIKES->18;case GRAB->16;case THROW,WALL,BURIAL->32;case MINIONS,REBUILD->24;default->0;};
   if(!allowed(a,phase(),mask(),rebuilds)||ready[a]>w.getGameTime()||d>reach||(!hasLineOfSight(p)&&a!=REBUILD&&a!=MINIONS)||a==THROW&&d<7||a==WALL&&d<10)continue;
   if(!face(p.position())){stop();return;}sequence+=i+1;start(a,p,w);return;
  }
  if(d>5)getNavigation().moveTo(p,1);else{face(p.position());stop();}
 }
 private void advance(ServerLevel w,ServerPlayer target){
  int a=action(),n=actionAge(),c=releaseTick();stop();
  if(a==TRANSITION){if(n==1)dust(w,position());if(n>=actionDuration())finish();return;}
  if(!allowed(a,phase(),mask(),rebuilds)&&a!=REBUILD){finish();return;}if(target==null&&a!=REBUILD){finish();return;}
  if(n<c&&n%5==1){
   if(a==BURIAL||a==GRAB)for(Vec3 v:marks)ring(w,v,1.4);
   else if(a==SLAM)ring(w,position().add(dir.scale(4)),5);
   else if(a==BURST)ring(w,position(),12);
   else if(a==QUAKE)ring(w,position(),16);
   else if(a==REBUILD)w.sendParticles(ParticleTypes.GLOW,getX(),getY()+5,getZ(),8,1,1,1,.03);
  }
  switch(a){
   case SLAM->{if(n==c){Vec3 at=position().add(dir.scale(4));dust(w,at);ring(w,at,5);area(w,a,at,5,3,-1,1.7,false);playSound(SoundEvents.STONE_BREAK,2,.55F);}}
   case SWEEP->{if(n==c)area(w,a,position(),7,4,.1,1.8,false);}
   case SPIKES->{int delta=n-c;if(delta>=0&&delta<=20&&delta%4==0){Vec3 at=position().add(dir.scale(4+delta*.65));BlockPos b=BlockPos.containing(at);for(int y=0;y<3;y++)place(w,b.above(y),60);dust(w,at);area(w,a,at,2.1,3,-1,.8,false);}}
   case THROW->{if(n==c){Vec3 at=world(pose(0).point(16,18,-2,28));Vec3 v=aim.add(0,.8,0).subtract(at);if(v.lengthSqr()>.01)shots.add(new Shot(at,v.normalize().scale(1.05).add(0,.18,0),damage(a,phase())));}}
   case GRAB->{if(n==c)for(Vec3 v:marks){dust(w,v);for(ServerPlayer p:w.players())if(valid(p)&&p.position().distanceToSqr(v)<=4&&hit.add(p.getUUID())){p.hurt(damageSources().mobAttack(this),damage(a,phase()));if(CombatTargeting.canControl(this,p))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,2));}}}
   case QUAKE->{for(int i=0;i<3;i++){int start=c+i*(actionDuration()/3);int dt=n-start,max=scaled(15,lockedMask);if(dt<0||dt>max)continue;if(dt==0){dust(w,position());}double r=1+15.0*dt/max;ring(w,position(),r);for(ServerPlayer p:w.players())if(valid(p)&&p.onGround()&&Math.abs(p.getY()-getY())<1.5&&Math.abs(flat(p.position().subtract(position())).length()-r)<1.2&&hasLineOfSight(p)&&quakeHits.get(i).add(p.getUUID()))p.hurt(damageSources().mobAttack(this),damage(a,phase()));}}
   case MINIONS->{if(n==c)minions(w);}
   case REBUILD->{if(n==c&&phase()==1&&rebuildPart>=0&&rebuilds<MAX_REBUILDS){partDamage[rebuildPart]=0;armorMask(mask()|(1<<rebuildPart));rebuilds++;dust(w,position());}}
   case WALL->{if(n==c){Vec3 side=new Vec3(-dir.z,0,dir.x);BlockPos center=BlockPos.containing(position().add(dir.scale(5)));for(int x=-2;x<=2;x++)for(int y=0;y<3;y++)place(w,BlockPos.containing(Vec3.atBottomCenterOf(center).add(side.scale(x)).add(0,y,0)),100);}if(n==Math.min(actionDuration()-1,c+20)){Vec3 at=position().add(dir.scale(5));for(Temporary t:List.copyOf(placed))if(Vec3.atCenterOf(t.pos()).distanceToSqr(at)<16)removeBlock(w,t.pos());area(w,a,at,4,3,-1,.7,false);}}
   case BURST->{if(n==c){ring(w,position(),12);w.sendParticles(ParticleTypes.FLASH,getX(),getY()+5,getZ(),8,1,1,1,0);area(w,a,position(),12,6,-1,2.3,false);}}
   case BURIAL->{if(n==c)for(Vec3 v:marks)burial(w,v);}
  }
  if(n>=actionDuration())finish();
 }
 @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)cleanup(w);bar.removeAllPlayers();changeAnimation(DEATH,20,0);super.die(s);}
 @Override protected void tickDeath(){entityData.set(AGE,Math.min(20,actionAge()+1));super.tickDeath();}
 @Override public void remove(RemovalReason r){if(level() instanceof ServerLevel w&&r.shouldDestroy())cleanup(w);bar.removeAllPlayers();super.remove(r);}
 @Override public void addAdditionalSaveData(CompoundTag n){
  super.addAdditionalSaveData(n);n.putInt("ClayMask",mask());n.putInt("ClayPhase",phase());n.putInt("ClayRebuilds",rebuilds);n.putLongArray("ClayReady",ready);
  ListTag ds=new ListTag();for(float d:partDamage)ds.add(FloatTag.valueOf(d));n.put("ClayDamage",ds);
  if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
  ListTag blocks=new ListTag();for(Temporary t:placed){CompoundTag q=new CompoundTag();q.putLong("Pos",t.pos().asLong());q.putLong("Until",t.expires());blocks.add(q);}n.put("ClayBlocks",blocks);
  ListTag ts=new ListTag();for(Trap t:traps){CompoundTag q=new CompoundTag();q.putIntArray("Plan",new int[]{t.plan().minX(),t.plan().maxX(),t.plan().minZ(),t.plan().maxZ(),t.plan().y()});q.putLong("Until",t.expires());q.putInt("Phase",t.phase());ts.add(q);}n.put("ClayTraps",ts);
 }
 @Override public void readAdditionalSaveData(CompoundTag n){
  super.readAdditionalSaveData(n);var auditHp=getAttribute(Attributes.MAX_HEALTH);if(auditHp!=null&&auditHp.getBaseValue()==1500D){float oldHp=getHealth(),oldMax=getMaxHealth();auditHp.setBaseValue(1800D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(oldHp,oldMax,getMaxHealth()));}armorMask(n.contains("ClayMask")?n.getInt("ClayMask"):ALL);
  entityData.set(PHASE,Math.max(ClayGolemRules.phase(phaseHealth()),Math.clamp(n.getInt("ClayPhase"),1,2)));if(phase()==2)armorMask(mask()&~(1<<CHEST)&~(1<<HEAD));rebuilds=Math.clamp(n.getInt("ClayRebuilds"),0,MAX_REBUILDS);
  long[] cd=n.getLongArray("ClayReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));
  ListTag ds=n.getList("ClayDamage",5);for(int i=0;i<Math.min(7,ds.size());i++)partDamage[i]=((FloatTag)ds.get(i)).getAsFloat();
  if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));
  placed.clear();for(var v:n.getList("ClayBlocks",10)){CompoundTag q=(CompoundTag)v;if(q.getLong("Until")>level().getGameTime())placed.add(new Temporary(BlockPos.of(q.getLong("Pos")),q.getLong("Until")));}
  traps.clear();for(var v:n.getList("ClayTraps",10)){CompoundTag q=(CompoundTag)v;int[] a=q.getIntArray("Plan");if(a.length==5&&q.getLong("Until")>level().getGameTime()){var p=new ClayGolemBurialPlan(a[0],a[1],a[2],a[3],a[4]);if(p.valid())traps.add(new Trap(p,q.getLong("Until"),Math.clamp(q.getInt("Phase"),1,2)));}}
  finish();
 }
}
