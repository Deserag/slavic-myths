package org.slavicmyths.entity.boss.seasonal.maslenitsa;

import org.slavicmyths.maslenitsa.MaslenitsaRules;
import org.slavicmyths.maslenitsa.MaslenitsaScore;
import org.slavicmyths.maslenitsa.MaslenitsaSounds;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.combat.CreatureHealthBalance;
import static org.slavicmyths.maslenitsa.MaslenitsaRules.Skill;

/** Summon-only, server-authoritative phase and telegraph state. */
public final class MaslenitsaBoss extends Monster {
 private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.LONG);
 private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(MaslenitsaBoss.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.maslenitsa","Владычица Пепельного Чучела"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
 private final Set<UUID> ringHits=new HashSet<>();
 private final List<Vec3> marks=new ArrayList<>();
 private Vec3 anchor,origin,aim=new Vec3(0,0,1),skyOrigin,skyAim;
 private UUID aerialTarget;
 private int thirdIndex;
 private static final double MAX_TARGET_RANGE=52;
 private int cooldown=24,transition=0,moveDelay=0,lastSkill=0;
 public MaslenitsaBoss(EntityType<? extends MaslenitsaBoss> type,Level level){super(type,level);setPersistenceRequired();setHealth(getMaxHealth());}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,MaslenitsaRules.MAX_HP).add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.ATTACK_DAMAGE,24).add(Attributes.ARMOR,8).add(Attributes.FOLLOW_RANGE,42).add(Attributes.KNOCKBACK_RESISTANCE,.85);}
 @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?MaslenitsaRules.MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(ATTACK,0);b.define(START,0L);b.define(ACTIVE,false);}
 public int form(){return entityData.get(PHASE);}
 public Skill skill(){return Skill.byId(entityData.get(ATTACK));}
 public boolean active(){return entityData.get(ACTIVE);}
 public double age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 @Override protected Component getTypeName(){return Component.translatableWithFallback("entity.slavicmyths.maslenitsa","Владычица Пепельного Чучела");}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}
 @Override protected void registerGoals(){
  goalSelector.addGoal(0,new FloatGoal(this));
  targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,10,true,false,p->p instanceof Player player&&!player.isCreative()&&!player.isSpectator()));
 }
 private boolean eligible(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);}
 private List<Player> players(double r){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(r,48,r),p->eligible(p)&&horizontal(position(),p.position())<=r&&distanceToSqr(p)<=MAX_TARGET_RANGE*MAX_TARGET_RANGE);}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private static double segment(Vec3 p,Vec3 a,Vec3 d,double length){Vec3 v=flat(p.subtract(a));double along=v.dot(d);return along<0||along>length?Double.POSITIVE_INFINITY:v.subtract(d.scale(along)).length();}
 private void clearAttack(){entityData.set(ATTACK,0);marks.clear();ringHits.clear();aerialTarget=null;skyOrigin=null;skyAim=null;}
 private void begin(Skill a,Player target){
  origin=position();aim=flat(target.position().subtract(origin)).normalize();if(aim.lengthSqr()<.01)aim=flat(getLookAngle()).normalize();
  if(aim.lengthSqr()<.01)aim=new Vec3(0,0,1);
  entityData.set(ATTACK,a.id);entityData.set(START,level().getGameTime());lastSkill=a.id;marks.clear();ringHits.clear();
  aerialTarget=target.getUUID();skyOrigin=position().add(0,3.8,0);skyAim=target.getBoundingBox().getCenter().subtract(skyOrigin).normalize();if(skyAim.lengthSqr()<.01)skyAim=aim;
  if(a==Skill.DANCE||a==Skill.FINALE||a==Skill.ASH_CAGE||a==Skill.ECHO_STORM){for(Player p:players(a==Skill.DANCE?30:48).stream().sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(6).toList()){Vec3 center=a==Skill.DANCE?p.position():p.getBoundingBox().getCenter();marks.add(center);if(a==Skill.FINALE)marks.add(center.add(aim.scale(3)));}}
  if(!a.musical()){faceAim();playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.3F,.7F);}
  else if(level() instanceof ServerLevel w)playCue(w,a,0);
 }
 private void faceAim(){float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 private Skill choose(Player target){
  double distance=horizontal(position(),target.position()),vertical=target.getY()-getY(),range=position().add(0,3.8,0).distanceTo(target.getBoundingBox().getCenter());
  boolean air=MaslenitsaRules.airTarget(vertical,target.isFallFlying()||target.getAbilities().flying);
  if(form()==3&&range<=48){
   // Deterministic exclusive cycle: phase III cannot silently repeat phase II.
   for(int k=0;k<4;k++){Skill s=MaslenitsaRules.thirdSkill(thirdIndex++);if(range<=s.reach)return s;}
  }
  if(air){Skill s=form()==1?Skill.SKY_RIBBON:Skill.SKY_NOTE;return range<=s.reach?s:Skill.NONE;}
  List<Skill> choices=new ArrayList<>();
  for(Skill s:Skill.values())if(s.allowed(form())&&!s.aerial()&&distance<=s.reach&&s.id!=lastSkill){
   if(s==Skill.CHORD&&distance>10||s==Skill.RING&&distance>16)continue;
   choices.add(s);
  }
  if(choices.isEmpty())for(Skill s:Skill.values())if(s.allowed(form())&&!s.aerial()&&distance<=s.reach)choices.add(s);
  if(choices.isEmpty()&&range<=48&&form()>1)return Skill.SKY_NOTE;
  return choices.isEmpty()?Skill.NONE:choices.get(random.nextInt(choices.size()));
 }
 private void retreat(Player target){
  Vec3 away=flat(position().subtract(target.position())).normalize();if(away.lengthSqr()<.01)away=new Vec3(1,0,0);
  for(int i=0;i<5;i++){
   double a=(i==0?0:((i%2==0?1:-1)*((i+1)/2)*.65));
   Vec3 v=new Vec3(away.x*Math.cos(a)-away.z*Math.sin(a),0,away.x*Math.sin(a)+away.z*Math.cos(a));
   Vec3 p=position().add(v.scale(7));if(anchor!=null&&horizontal(anchor,p)>35)continue;
   var path=getNavigation().createPath(BlockPos.containing(p),0);
   if(path!=null&&path.canReach()){getNavigation().moveTo(path,form()==3?1.55:1.35);return;}
  }
  // No teleport through walls: if trapped, keep the player-facing cast instead.
  getNavigation().stop();
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
  if(anchor==null)anchor=position();
  int p=Math.max(form(),MaslenitsaRules.phase(getHealth()));
  if(p!=form()){entityData.set(PHASE,p);clearAttack();thirdIndex=0;transition=18;cooldown=4;playSound(SoundEvents.FIRECHARGE_USE,2,.65F);}
  bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0F,1F));
  bar.setName(CreatureBossBar.healthLabel(getTypeName(),getHealth(),getMaxHealth()).copy().append(" • ").append(Component.translatableWithFallback("maslenitsa.phase."+form(),"Фаза "+form())));
  LivingEntity current=getTarget();Player target=current instanceof Player q&&eligible(q)&&horizontal(q.position(),anchor)<=45&&distanceToSqr(q)<=MAX_TARGET_RANGE*MAX_TARGET_RANGE?q:null;
  if(target==null){target=players(48).stream().filter(q->horizontal(q.position(),anchor)<=45).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(target);}
  entityData.set(ACTIVE,target!=null);
  if(target==null){clearAttack();if(horizontal(anchor,position())>4){if(tickCount%20==0)getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else getNavigation().stop();return;}
  getLookControl().setLookAt(target,40F,30F);
  setYBodyRot(getYRot());
  double distance=horizontal(position(),target.position());
  if(transition>0){transition--;getNavigation().stop();w.sendParticles(ParticleTypes.FLAME,getX(),getY()+3,getZ(),8,1.2,2,1.2,.03);return;}
  Skill a=skill();
  if(a!=Skill.NONE){
   int t=(int)age(0);
   if(t>=a.duration){clearAttack();cooldown=MaslenitsaRules.cooldown(form());return;}
   if(form()>1){if(distance<9){if(--moveDelay<=0){retreat(target);moveDelay=6;}}else getNavigation().stop();}
   else {getNavigation().stop();faceAim();}
   perform(w,a,t);return;
  }
  if(cooldown>0)cooldown--;
  if(--moveDelay<=0){moveDelay=7;if(MaslenitsaRules.retreat(form(),distance))retreat(target);else if(distance>(form()==1?5:MaslenitsaRules.preferred(form()))){if(MaslenitsaRules.airTarget(target.getY()-getY(),target.isFallFlying()||target.getAbilities().flying))getNavigation().moveTo(target.getX(),getY(),target.getZ(),form()==1?1.2:1.05);else getNavigation().moveTo(target,form()==1?1.2:1.05);}else getNavigation().stop();}
  if(cooldown==0&&getSensing().hasLineOfSight(target)){
   Skill s=choose(target);if(s!=Skill.NONE)begin(s,target);
  }
 }
 private void line(ServerLevel w,Vec3 start,Vec3 dir,double range,double width,boolean ash){
  Vec3 perpendicular=new Vec3(-dir.z,0,dir.x);
  for(double x=1;x<=range;x+=2)for(double side:new double[]{-width,0,width}){
   Vec3 p=start.add(dir.scale(x)).add(perpendicular.scale(side));w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,p.x,p.y+.25,p.z,1,.04,.05,.04,0);
  }
 }
 private void circle(ServerLevel w,Vec3 center,double radius,boolean ash){
  int n=Math.min(48,Math.max(12,(int)(radius*5)));
  for(int i=0;i<n;i++){double a=i*Math.PI*2/n;w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,center.x+Math.cos(a)*radius,center.y+.25,center.z+Math.sin(a)*radius,1,.04,.08,.04,0);}
 }
 private void arc(ServerLevel w,Vec3 center,Vec3 dir,double radius){
  double heading=Math.atan2(dir.z,dir.x);
  for(int i=0;i<=24;i++){double a=heading-1.42+2.84*i/24;w.sendParticles(ParticleTypes.FLAME,center.x+Math.cos(a)*radius,center.y+.25,center.z+Math.sin(a)*radius,1,.04,.05,.04,0);}
 }
 private boolean hit(Player p,float damage,boolean burn,boolean ash,double knock){
  if(!eligible(p)||!getSensing().hasLineOfSight(p)||!p.hurt(damageSources().mobAttack(this),damage))return false;
  if(burn)p.igniteForSeconds(form()==3?5:3);
  if(ash){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),this);p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0),this);}
  if(knock>0&&CombatTargeting.canControl(this,p)){Vec3 d=flat(p.position().subtract(position())).normalize();p.push(d.x*knock,.22,d.z*knock);p.hurtMarked=true;}
  return true;
 }
 private void playCue(ServerLevel w,Skill a,int t){
  boolean played=false;
  for(var note:MaslenitsaScore.cue(a))if(note.tick()==t){played=true;w.playSound(null,getX(),getY()+3,getZ(),MaslenitsaSounds.cue(a),SoundSource.HOSTILE,2.4F*note.strength(),MaslenitsaScore.pitch(note.midi(),64));}
  // Different motifs also have different audible low-string/percussive accents.
  if(played&&(a==Skill.ASH_WAVE||a==Skill.ASH_CAGE||a==Skill.FINALE||a==Skill.CHORD))
   w.playSound(null,getX(),getY()+3,getZ(),MaslenitsaSounds.BASS.get(),SoundSource.HOSTILE,1.1F,a==Skill.ASH_CAGE?.72F:a==Skill.CHORD?1.2F:.9F);
  if(played&&(a==Skill.RING||a==Skill.ECHO_STORM||a==Skill.DANCE||a==Skill.FINALE)&&t%2==0)
   w.playSound(null,getX(),getY()+3,getZ(),MaslenitsaSounds.DRUM.get(),SoundSource.HOSTILE,.82F,a==Skill.ECHO_STORM?.72F:1F);
 }
 private void perform(ServerLevel w,Skill a,int t){
  float damage=MaslenitsaRules.damage(a,form());
  if(a.musical()&&t>0)playCue(w,a,t);
  if(a.aerial()){performAerial(w,a,t,damage);return;}
  if(t<a.impact&&t%4==0){
   switch(a){
    case SWEEP -> arc(w,origin,aim,7);
    case SPIN,CHORD,RING -> circle(w,origin,a==Skill.SPIN?7:a==Skill.CHORD?11:3,false);
    case RIBBON,FIRE_NOTE,ASH_WAVE -> line(w,origin,aim,a.reach,a==Skill.ASH_WAVE?3.2:1.35,a==Skill.ASH_WAVE);
    case DANCE,FINALE -> {for(Vec3 pos:marks)circle(w,pos,a==Skill.FINALE?3:2.5,true);}
    default -> {}
   }
  }
  if(a==Skill.RING&&t>=a.impact&&t<a.impact+18){double r=2+(t-a.impact)*.76;circle(w,origin,r,false);for(Player p:players(20))if(Math.abs(p.getY()-origin.y)<3&&MaslenitsaRules.ring(horizontal(origin,p.position()),r)&&!ringHits.contains(p.getUUID())&&hit(p,damage,true,false,.8))ringHits.add(p.getUUID());return;}
  if(a==Skill.DANCE||a==Skill.FINALE){
   int pulse=a==Skill.FINALE?10:9;
   if(t>=a.impact&&(t-a.impact)%pulse==0){for(Vec3 pos:marks){w.sendParticles(ParticleTypes.FLAME,pos.x,pos.y+1,pos.z,28,.8,1.4,.8,.05);for(Player p:players(35))if(horizontal(pos,p.position())<= (a==Skill.FINALE?3:2.5)&&Math.abs(p.getY()-pos.y)<3&&ringHits.add(p.getUUID()))hit(p,damage,true,a==Skill.FINALE,.45);}ringHits.clear();}return;
  }
  if(a==Skill.FIRE_NOTE||a==Skill.ASH_WAVE){
   if(t<a.impact)return;
   double width=a==Skill.ASH_WAVE?3.2:1.35,travel=a.reach/(a.duration-a.impact),front=Math.min(a.reach,travel*(t-a.impact+1)),back=Math.max(0,front-travel);
   Vec3 side=new Vec3(-aim.z,0,aim.x);
   for(double d=back;d<=front;d+=.65)for(double q=-width;q<=width;q+=Math.max(.5,width/2)){
    Vec3 p=origin.add(aim.scale(d)).add(side.scale(q));w.sendParticles(a==Skill.ASH_WAVE?ParticleTypes.ASH:ParticleTypes.FLAME,p.x,p.y+(a==Skill.ASH_WAVE?.35:1.15),p.z,1,.06,.12,.06,.025);
   }
   for(Player p:players(a.reach+12)){Vec3 delta=flat(p.position().subtract(origin));double along=delta.dot(aim);if(along>=back-.8&&along<=front+.8&&delta.subtract(aim.scale(along)).length()<=width&&Math.abs(p.getY()-origin.y)<4&&!ringHits.contains(p.getUUID())&&hit(p,damage,a==Skill.FIRE_NOTE,a==Skill.ASH_WAVE,.35))ringHits.add(p.getUUID());}
   return;
  }
  if(t!=a.impact)return;
  for(Player p:players(a.reach+7)){double d=horizontal(origin,p.position());if(Math.abs(p.getY()-origin.y)>3)continue;boolean inside=switch(a){
   case SWEEP -> d<=a.reach&&(d<2||flat(p.position().subtract(origin)).normalize().dot(aim)>.15);
   case RIBBON,FIRE_NOTE -> segment(p.position(),origin,aim,a.reach)<=1.35;
   case ASH_WAVE -> segment(p.position(),origin,aim,a.reach)<=3.2;
   case SPIN,CHORD -> d<=a.reach;
   default -> false;};
   if(inside)hit(p,damage,a!=Skill.ASH_WAVE,a==Skill.ASH_WAVE,a==Skill.CHORD?1.65:a==Skill.SPIN?.85:.35);
  }
  w.sendParticles(a==Skill.ASH_WAVE?ParticleTypes.ASH:ParticleTypes.FLAME,origin.x,origin.y+2,origin.z,22,1.2,1,1.2,.08);
 }
 // True three-dimensional telegraphs/hit volumes. No forced landing and no fire/armour bypass.
 private void beam(ServerLevel w,Vec3 start,Vec3 d,double from,double to,double radius,boolean ash){
  Vec3 side=d.cross(new Vec3(0,1,0));if(side.lengthSqr()<.01)side=new Vec3(1,0,0);else side=side.normalize();
  Vec3 up=d.cross(side).normalize();
  for(double along=from;along<=to+.01;along+=Math.max(.7,(to-from)/35)){
   Vec3 p=start.add(d.scale(along));
   w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.CRIT,p.x,p.y,p.z,2,.10,.10,.10,.01);
   if(radius>.1)for(Vec3 off:new Vec3[]{side.scale(radius),side.scale(-radius),up.scale(radius),up.scale(-radius)}){
    Vec3 q=p.add(off);w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,q.x,q.y,q.z,1,.04,.04,.04,0);
   }
  }
 }
 private void sphere(ServerLevel w,Vec3 p,double radius,boolean burst){
  for(int ring=0;ring<3;ring++)for(int i=0;i<20;i++){double a=i*Math.PI/10,x=Math.cos(a)*radius,y=Math.sin(a)*radius;Vec3 q=p.add(ring==0?x:ring==1?x:0,ring==0?0:ring==1?y:x,ring==0?y:ring==1?0:y);
   w.sendParticles(burst?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.ASH,q.x,q.y,q.z,1,.04,.04,.04,0);
  }
 }
 private void performAerial(ServerLevel w,Skill a,int t,float damage){
  if(a==Skill.ASH_CAGE||a==Skill.ECHO_STORM||a==Skill.FINALE){
   int step=a==Skill.ASH_CAGE?100:a==Skill.ECHO_STORM?14:12;
   int count=a==Skill.ASH_CAGE?1:a==Skill.ECHO_STORM?3:3;
   double radius=a==Skill.ASH_CAGE?4.6:a==Skill.ECHO_STORM?3.5:4.2;
   // Each storm pulse has its own new marked position and full 12-tick visual warning.
   for(int pulse=0;pulse<count;pulse++){
    int impact=a.impact+pulse*step;
    if(pulse>0&&t==impact-12){
     marks.clear();for(Player p:players(48).stream().sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(6).toList())marks.add(p.getBoundingBox().getCenter().add(p.getDeltaMovement().scale(3)));
    }
    if(t>= (pulse==0?0:impact-12)&&t<impact&&(t==impact-12||t%4==0))for(Vec3 p:marks)sphere(w,p,radius,false);
    if(t==impact){ringHits.clear();for(Vec3 center:marks){sphere(w,center,radius,true);w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,center.x,center.y,center.z,22,.65,.65,.65,.06);for(Player p:players(48))if(p.getBoundingBox().getCenter().distanceToSqr(center)<=radius*radius&&ringHits.add(p.getUUID()))hit(p,damage,false,true,.65);}ringHits.clear();}
   }
   return;
  }
  if(skyOrigin==null||skyAim==null)return;
  // Aim follows during the first third of wind-up, then locks; beam is dodgeable.
  if(t<a.impact/3&&aerialTarget!=null&&w.getEntity(aerialTarget) instanceof Player p&&eligible(p)&&getSensing().hasLineOfSight(p)){
   Vec3 lead=p.getBoundingBox().getCenter().add(p.getDeltaMovement().scale(3));
   Vec3 d=lead.subtract(skyOrigin);if(d.lengthSqr()>.01)skyAim=d.normalize();
  }
  double radius=a==Skill.ASH_LANCE?2.15:a==Skill.SKY_RIBBON?1.75:1.45;
  if(t<a.impact){if(t%4==0)beam(w,skyOrigin,skyAim,1,a.reach,radius,a==Skill.ASH_LANCE);return;}
  double travel=a.reach/(a.duration-a.impact),front=Math.min(a.reach,travel*(t-a.impact+1)),back=Math.max(0,front-travel);
  beam(w,skyOrigin,skyAim,back,front,radius,a==Skill.ASH_LANCE);
  for(Player p:players(48)){
   Vec3 delta=p.getBoundingBox().getCenter().subtract(skyOrigin);double along=delta.dot(skyAim);
   if(along>=back-1&&along<=front+1&&delta.subtract(skyAim.scale(along)).lengthSqr()<=radius*radius&&!ringHits.contains(p.getUUID())&&hit(p,damage,false,a==Skill.ASH_LANCE,.75))ringHits.add(p.getUUID());
  }
 }
 @Override public void die(net.minecraft.world.damagesource.DamageSource source){
  if(dead)return;clearAttack();entityData.set(ACTIVE,false);getNavigation().stop();setTarget(null);bar.setProgress(0);bar.setName(CreatureBossBar.healthLabel(getTypeName(),0,getMaxHealth()));bar.removeAllPlayers();playSound(net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,2,.55F);super.die(source);
 }
 public float deathAge(float partial){return deathTime+partial;}
 @Override protected void tickDeath(){
  deathTime++;setDeltaMovement(0,getDeltaMovement().y,0);
  if(level() instanceof ServerLevel w){
   if(deathTime>=14&&deathTime%3==0){double spread=deathTime/84.0;w.sendParticles(ParticleTypes.ASH,getX(),getY()+3*(1-spread)+.5,getZ(),20,1.2,1.0,1.2,.06);if(deathTime>48)w.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,getX(),getY()+.8,getZ(),8,1,.45,1,.035);}
   if(deathTime>=MaslenitsaRules.DEATH_TICKS)remove(RemovalReason.KILLED);
  }
 }
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("MaslenitsaPhase",form());n.putInt("ThirdIndex",thirdIndex);if(anchor!=null){n.putDouble("RitualX",anchor.x);n.putDouble("RitualY",anchor.y);n.putDouble("RitualZ",anchor.z);}}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PHASE,Math.max(MaslenitsaRules.phase(getHealth()),Math.clamp(n.getInt("MaslenitsaPhase"),1,3)));clearAttack();cooldown=30;thirdIndex=Math.floorMod(n.getInt("ThirdIndex"),4);if(n.contains("RitualX"))anchor=new Vec3(n.getDouble("RitualX"),n.getDouble("RitualY"),n.getDouble("RitualZ"));}
}
