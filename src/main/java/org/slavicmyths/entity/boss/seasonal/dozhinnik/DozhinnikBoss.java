package org.slavicmyths.entity.boss.seasonal.dozhinnik;

import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.dozhinnik.DozhinnikTerrain;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.wolf.WolfBleeding;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

/** Server-authoritative encounter with two real collision sizes and a distinct action set per phase. */
public final class DozhinnikBoss extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Integer> GROW=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(DozhinnikBoss.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.dozhinnik","Дожинник — Хранитель последнего снопа"),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS);
 private Vec3 anchor,origin,aim=new Vec3(0,0,1);
 private final List<Vec3> marks=new ArrayList<>();
 private final Set<UUID> waveHits=new HashSet<>();
 private UUID locked;
 private int cooldown=25,moveDelay,phaseCursor,lastSkill,noTargetTicks;
 public DozhinnikBoss(EntityType<? extends DozhinnikBoss> t,Level w){super(t,w);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,MAX_HP).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.ATTACK_DAMAGE,14).add(Attributes.FOLLOW_RANGE,TARGET_RANGE).add(Attributes.KNOCKBACK_RESISTANCE,1);}
 @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ATTACK,0);b.define(START,0L);b.define(GROW,0);b.define(ACTIVE,false);}
 public int form(){return entityData.get(PHASE);}
 public Skill skill(){return Skill.byId(entityData.get(ATTACK));}
 public boolean active(){return entityData.get(ACTIVE);}
 public int growth(){return entityData.get(GROW);}
 public double age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 public float deathAge(float partial){return deathTime+partial;}
 public Vec3 arenaCenter(){return anchor==null?position():anchor;}
 @Override protected EntityDimensions getDefaultDimensions(Pose p){if(form()>1)return EntityDimensions.scalable(4.3F,7.5F).withEyeHeight(6.6F);float t=Math.clamp((growth()-20)/40F,0,1);t=t*t*(3-2*t);return EntityDimensions.scalable(1.05F+3.25F*t,1.5F+6F*t).withEyeHeight(1.23F+5.37F*t);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(PHASE)||key.equals(GROW))refreshDimensions();}
 @Override protected Component getTypeName(){return Component.translatableWithFallback("entity.slavicmyths.dozhinnik","Дожинник — Хранитель последнего снопа");}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){if(level() instanceof ServerLevel w)DozhinnikTerrain.get(w).end(w,getUUID());bar.removeAllPlayers();super.onRemovedFromLevel();}
 public boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA)&&distanceToSqr(p)<=TARGET_RANGE*TARGET_RANGE&&p.position().distanceToSqr(arenaCenter())<=ARENA_RANGE*ARENA_RANGE;}
 private List<Player> players(){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(TARGET_RANGE),this::eligible);}
 private Player resolve(UUID id){return id!=null&&level() instanceof ServerLevel w&&w.getEntity(id) instanceof Player p&&eligible(p)?p:null;}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private void face(Vec3 v){Vec3 d=flat(v).normalize();if(d.lengthSqr()<.001)return;aim=d;float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 private void clear(){entityData.set(ATTACK,0);locked=null;marks.clear();waveHits.clear();getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 private void stats(){getAttribute(Attributes.ARMOR).setBaseValue(form()==1?8:form()==2?20:24);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(form()==1?.34:form()==2?.22:.27);}
 private boolean fullSizeSpace(ServerLevel w,Vec3 p){
  if(p.y+7.5>=w.getMaxBuildHeight())return false;
  AABB box=new AABB(p.x-2.15,p.y,p.z-2.15,p.x+2.15,p.y+7.5,p.z+2.15);
  for(double x:new double[]{box.minX,box.maxX})for(double z:new double[]{box.minZ,box.maxZ}){
   BlockPos cell=BlockPos.containing(x,p.y,z);if(!w.hasChunkAt(cell)||!w.getWorldBorder().isWithinBounds(cell))return false;
  }
  return w.noCollision(this,box)&&w.getEntitiesOfClass(LivingEntity.class,box,e->e!=this&&e.isAlive()&&!e.isSpectator()).isEmpty();
 }
 private boolean seekClearance(ServerLevel w){
  for(int radius=2;radius<=12;radius+=2)for(int i=0;i<8;i++){
   double a=i*Math.PI/4;BlockPos ground=DozhinnikTerrain.ground(w,getX()+Math.cos(a)*radius,getZ()+Math.sin(a)*radius,getY()+2,5);
   if(ground==null)continue;Vec3 p=Vec3.atBottomCenterOf(ground);
   if(p.distanceToSqr(arenaCenter())>ARENA_RANGE*ARENA_RANGE||!fullSizeSpace(w,p))continue;
   var path=getNavigation().createPath(ground,0);if(path!=null&&path.canReach()){getNavigation().moveTo(path,1.15);return true;}
  }return false;
 }
 private void transform(ServerLevel w){
  int g=growth();
  if(g==0&&skill()!=Skill.NONE)clear();
  if(!fullSizeSpace(w,position())){
   if(g>0){entityData.set(GROW,0);DozhinnikTerrain.get(w).end(w,getUUID());}
   // Do not stop a previously accepted path each tick. No wall destruction or forced teleport.
   if(tickCount%10==0)seekClearance(w);
   return;
  }
  getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);
  if(g==0){clear();DozhinnikTerrain.get(w).end(w,getUUID());entityData.set(GROW,1);return;}
  if(g<TRANSFORM){entityData.set(GROW,g+1);if(g%5==0){w.sendParticles(ParticleTypes.POOF,getX(),getY()+g*.08,getZ(),24,1.2,1.1,1.2,.055);if(g%15==0)playSound(SoundEvents.WOOD_BREAK,1.4F,.7F);}return;}
  entityData.set(PHASE,2);entityData.set(GROW,0);stats();phaseCursor=0;cooldown=28;playSound(SoundEvents.STONE_BREAK,2.4F,.5F);
  w.sendParticles(ParticleTypes.POOF,getX(),getY()+3,getZ(),70,2,2.3,2,.07);
 }
 private Skill choose(Player p){
  boolean airborne=air(p.getY()-getY(),p.isFallFlying()||p.getAbilities().flying);
  if(airborne&&form()>1){Skill sky=form()==2?Skill.SKY_GRAB:Skill.SKY_HARVEST;return distanceTo(p)<=sky.reach?sky:Skill.NONE;}
  if(form()==1&&airborne)return distanceTo(p)<=Skill.ROOT_TRAP.reach?Skill.ROOT_TRAP:Skill.NONE;
  double d=flat(p.position().subtract(position())).length();
  var options=new ArrayList<Skill>();
  for(Skill s:Skill.values())if(s.available(form())&&!s.aerial()&&s.id!=lastSkill&&d<=s.reach)options.add(s);
  if(options.isEmpty())for(Skill s:Skill.values())if(s.available(form())&&!s.aerial()&&d<=s.reach)options.add(s);
  if(options.isEmpty())return Skill.NONE;
  if(form()==3)return options.get(Math.floorMod(phaseCursor++,options.size()));
  return options.get(random.nextInt(options.size()));
 }
 private void begin(ServerLevel w,Skill a,Player p){
  origin=position();face(p.position().subtract(origin));locked=p.getUUID();lastSkill=a.id;marks.clear();waveHits.clear();
  if(a==Skill.ROOT_DOMINION||a==Skill.SKY_HARVEST||a==Skill.WOOD_MAZE||a==Skill.FINAL_REAP){
   players().stream().filter(q->distanceTo(q)<=a.reach&&(a!=Skill.SKY_HARVEST||air(q.getY()-getY(),q.isFallFlying()||q.getAbilities().flying))).sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(a==Skill.SKY_HARVEST?4:5).forEach(q->marks.add(q.position()));
  }
  if(marks.isEmpty())marks.add(p.position());
  getNavigation().stop();entityData.set(ATTACK,a.id);entityData.set(START,w.getGameTime());
  playSound(a==Skill.LOG_WALL||a==Skill.WOOD_MAZE||a==Skill.WOOD_AMBUSH?SoundEvents.WOOD_PLACE:SoundEvents.PLAYER_ATTACK_SWEEP,1.3F,form()==1?1.2F:.65F);
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(anchor==null)anchor=position();
  bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0F,1F));
  bar.setName(CreatureBossBar.healthLabel(getTypeName(),getHealth(),getMaxHealth()).copy().append(" • ").append(Component.translatableWithFallback("dozhinnik.phase."+form(),"Фаза "+form())));
  Player current=getTarget() instanceof Player p&&eligible(p)?p:null;
  if(current==null){current=players().stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(current);}
  entityData.set(ACTIVE,current!=null);
  if(current==null){
   if(noTargetTicks++==0){clear();entityData.set(GROW,0);DozhinnikTerrain.get(w).end(w,getUUID());}
   if(position().distanceToSqr(arenaCenter())>16){if(tickCount%15==0)getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else getNavigation().stop();
   return;
  }
  noTargetTicks=0;
  if(form()==1&&DozhinnikRules.phase(getHealth())>1){transform(w);return;}
  if(form()==2&&DozhinnikRules.phase(getHealth())==3&&skill()==Skill.NONE&&cooldown<=0){clear();entityData.set(PHASE,3);stats();phaseCursor=0;cooldown=24;}
  Skill a=skill();
  if(a!=Skill.NONE){
   int t=(int)age(0);if(t>=a.duration){clear();cooldown=DozhinnikRules.cooldown(form());return;}
   perform(w,a,t);return;
  }
  getLookControl().setLookAt(current,35,30);if(cooldown>0)cooldown--;
  if(--moveDelay<=0){moveDelay=7;double d=flat(current.position().subtract(position())).length();
   if(d>(form()==1?2.3:6.5)){if(air(current.getY()-getY(),current.isFallFlying()))getNavigation().moveTo(current.getX(),getY(),current.getZ(),form()==1?1.25:1);else getNavigation().moveTo(current,form()==1?1.25:1);}else getNavigation().stop();}
  if(cooldown==0&&getSensing().hasLineOfSight(current)){Skill s=choose(current);if(s!=Skill.NONE)begin(w,s,current);}
 }
 private boolean hit(Player p,float damage,boolean bleed){
  if(!eligible(p)||!getSensing().hasLineOfSight(p)||!p.hurt(MythDamageSources.caused("dozhinnik_strike",this),damage))return false;
  if(bleed&&p instanceof ServerPlayer sp)WolfBleeding.apply(this,sp);return true;
 }
 private void slash(float damage,double reach,double angle,boolean low){
  for(Player p:players()){
   Vec3 v=flat(p.position().subtract(position()));double dy=p.getBoundingBox().getCenter().y-getY();
   if(dy<-.8||dy>(form()==1?(low?1.8:3.1):(low?3:7.8))||!arc(v.length(),v.normalize().dot(aim),reach,angle))continue;
   if(hit(p,damage,true)&&CombatTargeting.canControl(this,p)){Vec3 n=v.normalize();p.push(n.x*.25,.14,n.z*.25);p.hurtMarked=true;}
  }playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.5F,form()==1?1.1F:.58F);
 }
 private BlockPos ground(ServerLevel w,Vec3 v){return DozhinnikTerrain.ground(w,v.x,v.z,Math.min(v.y+2,arenaCenter().y+8),18);}
 private void column(ServerLevel w,Vec3 at,Material m,int h){
  BlockPos pos=ground(w,at);if(pos==null)return;var data=DozhinnikTerrain.get(w);for(int y=0;y<h;y++)if(!data.place(w,this,pos.above(y),m))break;
 }
 private void wall(ServerLevel w,Vec3 at,int width,int h,boolean gap){
  Vec3 side=new Vec3(-aim.z,0,aim.x);for(int i=-width;i<=width;i++){if(gap&&i==0)continue;column(w,at.add(side.scale(i)),Material.LOG,h-(Math.abs(i)==width?1:0));}
 }
 private void roots(ServerLevel w,Vec3 center,int radius,int duration,float damage){
  BlockPos g=ground(w,center);if(g==null)return;var data=DozhinnikTerrain.get(w);Vec3 pos=Vec3.atBottomCenterOf(g);
  var created=new ArrayList<AABB>();
  for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)if(x*x+z*z<=radius*radius){
   BlockPos q=ground(w,pos.add(x,0,z));if(q!=null&&data.place(w,this,q,Material.VINE)){
    created.add(new AABB(q).inflate(.12));if(data.place(w,this,q.above(),Material.VINE))created.add(new AABB(q.above()).inflate(.12));
   }
  }
  // Existing vines are handled by the terrain contact tick. A failed placement cannot
  // produce an invisible root attack, even if the global lease budget is exhausted.
  for(Player p:players())if(created.stream().anyMatch(a->a.intersects(p.getBoundingBox()))&&getSensing().hasLineOfSight(p)){
   if(damage<=0||hit(p,damage,false))DozhinnikRoot.apply(this,p,duration);
  }
 }
 private void spike(ServerLevel w,Vec3 at,int h,float damage){
  BlockPos g=ground(w,at);if(g==null)return;Vec3 c=Vec3.atBottomCenterOf(g);
  for(Player p:players())if(flat(p.position().subtract(c)).length()<=1.55&&Math.abs(p.getY()-c.y)<2.8&&waveHits.add(p.getUUID())&&hit(p,damage,false)){p.push(0,.65,0);p.hurtMarked=true;}
  column(w,c,Material.STONE,h);
 }
 private void rift(ServerLevel w,int step,float damage){
  Vec3 p=origin.add(aim.scale(3+step*4));Vec3 side=new Vec3(-aim.z,0,aim.x);
  for(int j=-1;j<=1;j++)spike(w,p.add(side.scale(j*1.1)),2+step%2,damage);
 }
 private void quake(ServerLevel w,int step,float damage){
  waveHits.clear();double r=5+step*6;for(int i=0;i<16;i++){double a=i*Math.PI/8;spike(w,origin.add(Math.cos(a)*r,0,Math.sin(a)*r),2+(i%3),damage);}
 }
 private void sky(ServerLevel w,Vec3 mark,int duration,float damage){
  // A fixed marked landing volume, physical vine column limited to 48 blocks; no tracking through ceilings.
  BlockPos g=ground(w,new Vec3(mark.x,arenaCenter().y,mark.z));if(g==null)return;
  var data=DozhinnikTerrain.get(w);int height=(int)Math.clamp(Math.ceil(mark.y-g.getY()+2),2,48);
  int made=0;for(int y=0;y<height;y++){if(!data.place(w,this,g.above(y),Material.VINE))break;made++;}
  if(made<1)return;AABB volume=new AABB(g.getX()-.65,g.getY(),g.getZ()-.65,g.getX()+1.65,g.getY()+made,g.getZ()+1.65);
  for(Player p:players())if(volume.intersects(p.getBoundingBox())&&getSensing().hasLineOfSight(p)&&hit(p,damage,false)&&DozhinnikRoot.apply(this,p,duration)){p.stopFallFlying();Vec3 v=p.getDeltaMovement();p.setDeltaMovement(v.x,Math.min(v.y,-.35),v.z);p.hurtMarked=true;}
 }
 private void warning(ServerLevel w,Skill a,int t){
  if(t%5!=0)return;
  if(a.aerial()||a==Skill.ROOT_TRAP||a==Skill.ROOT_DOMINION||a==Skill.RISE||a==Skill.WOOD_MAZE)for(Vec3 mark:marks){w.sendParticles(ParticleTypes.HAPPY_VILLAGER,mark.x,mark.y+.3,mark.z,10,.65,.3,.65,0);BlockPos g=ground(w,new Vec3(mark.x,Math.min(mark.y,arenaCenter().y+2),mark.z));if(g!=null)w.sendParticles(ParticleTypes.POOF,g.getX()+.5,g.getY()+.2,g.getZ()+.5,8,.6,.1,.6,.01);}
  else{double r=a==Skill.EARTH_RIFT?12:a==Skill.QUAKE?14:form()==1?3:9;double heading=Math.atan2(aim.z,aim.x);for(int i=0;i<12;i++){double d=heading-1.3+i*2.6/11;w.sendParticles(ParticleTypes.POOF,origin.x+Math.cos(d)*r,origin.y+.2,origin.z+Math.sin(d)*r,1,.05,.05,.05,0);}}
 }
 private void perform(ServerLevel w,Skill a,int t){
  Player p=resolve(locked);if(t<a.first)warning(w,a,t);if(a!=Skill.WOOD_AMBUSH||t<20||t>=36)getNavigation().stop();
  if(a==Skill.LEAP&&p!=null&&t>=9&&t<24&&getSensing().hasLineOfSight(p)){Vec3 v=flat(p.position().subtract(position())).normalize();if(t==9)setDeltaMovement(v.x*.75,.52,v.z*.75);else if(distanceTo(p)>2.1)setDeltaMovement(v.x*.73,getDeltaMovement().y,v.z*.73);}
  if(a==Skill.WOOD_AMBUSH&&p!=null&&t>=20&&t<36){if(t%5==0){Vec3 side=new Vec3(-aim.z,0,aim.x);Vec3 dest=p.position().add(side.scale(2));getNavigation().moveTo(dest.x,dest.y,dest.z,1.25);}if(t==31)face(p.position().subtract(position()));}
  if(a==Skill.EARTH_CONSUME&&t>=22&&t<44&&t%4==0)for(Player q:players())if(flat(q.position().subtract(origin)).length()<=18&&Math.abs(q.getY()-origin.y)<=7&&getSensing().hasLineOfSight(q)&&CombatTargeting.canControl(this,q)){Vec3 v=flat(position().subtract(q.position())).normalize();q.push(v.x*.23,.02,v.z*.23);q.hurtMarked=true;}
  if(!a.impacts.contains(t))return;int i=a.impacts.indexOf(t);
  switch(a){
   case DOUBLE_REAP -> slash(14,3,120,false);
   case LOW_CUT -> {slash(18,3,130,true);for(Player q:players())if(distanceTo(q)<3&&getSensing().hasLineOfSight(q))q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),this);}
   case LEAP -> {if(p!=null)face(p.position().subtract(position()));slash(26,3.8,130,false);}
   case STRAW_SPIN -> slash(10,3.6,360,false);
   case ROOT_TRAP -> {if(marks.getFirst().y-arenaCenter().y>3.5)sky(w,marks.getFirst(),40,8);else roots(w,marks.getFirst(),1,40,8);}
   case WOOD_AMBUSH -> {if(i==0){wall(w,origin.add(aim.scale(3)),1,2,true);}else slash(24,3.4,110,false);}
   case GREAT_REAP -> slash(Skill.GREAT_REAP.damage,9,150,false);
   case EARTH_RIFT -> rift(w,i,32);
   case LOG_WALL -> wall(w,marks.getFirst().subtract(aim.scale(3)),3,5,true);
   case ROOT_DOMINION -> {for(Vec3 mark:marks)roots(w,mark,1,60,8);}
   case SKY_GRAB -> sky(w,marks.getFirst(),60,24);
   case QUAKE -> quake(w,i,22);
   case WOOD_MAZE -> {for(Vec3 mark:marks){wall(w,mark.add(aim.scale(3)),3,4,true);Vec3 keep=aim;aim=new Vec3(-aim.z,0,aim.x);wall(w,mark.add(keep.scale(-3)),2,3,true);aim=keep;}}
   case EARTH_CONSUME -> {if(i==0)for(Vec3 mark:marks)roots(w,mark,1,60,0);else slash(Skill.EARTH_CONSUME.damage,9,360,false);}
   case RISE -> {for(Vec3 mark:marks){BlockPos g=ground(w,mark);if(g==null)continue;for(Player q:players())if(flat(q.position().subtract(Vec3.atBottomCenterOf(g))).length()<3.2&&Math.abs(q.getY()-g.getY())<3&&waveHits.add(q.getUUID())&&hit(q,30,false)){q.push(0,.65,0);q.hurtMarked=true;}for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)column(w,Vec3.atBottomCenterOf(g).add(x,0,z),Material.EARTH,1+(2-Math.max(Math.abs(x),Math.abs(z))));}}
   case SKY_HARVEST -> {for(Vec3 mark:marks)sky(w,mark,60,34);}
   case FINAL_REAP -> {if(i==0){rift(w,1,28);for(Vec3 mark:marks)roots(w,mark,1,60,0);}else slash(28,9,220,false);}
   default -> {}
  }
 }
 @Override public boolean hurt(DamageSource source,float amount){if(source.is(DamageTypes.FALL))return false;return super.hurt(source,amount);}
 @Override public void die(DamageSource source){if(dead)return;if(level() instanceof ServerLevel w)DozhinnikTerrain.get(w).end(w,getUUID());clear();entityData.set(ACTIVE,false);bar.removeAllPlayers();super.die(source);}
 @Override protected void tickDeath(){deathTime++;setDeltaMovement(0,getDeltaMovement().y,0);if(level() instanceof ServerLevel w){if(deathTime%4==0)w.sendParticles(ParticleTypes.POOF,getX(),getY()+getBbHeight()*.45,getZ(),12,getBbWidth()*.4,getBbHeight()*.3,getBbWidth()*.4,.04);if(deathTime>=60)remove(RemovalReason.KILLED);}}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("DozhinnikPhase",form());n.putInt("DozhinnikGrowth",growth());if(anchor!=null){n.putDouble("AnchorX",anchor.x);n.putDouble("AnchorY",anchor.y);n.putDouble("AnchorZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PHASE,Math.clamp(n.getInt("DozhinnikPhase"),1,3));entityData.set(GROW,Math.clamp(n.getInt("DozhinnikGrowth"),0,TRANSFORM));if(n.contains("AnchorX"))anchor=new Vec3(n.getDouble("AnchorX"),n.getDouble("AnchorY"),n.getDouble("AnchorZ"));stats();clear();}
}
