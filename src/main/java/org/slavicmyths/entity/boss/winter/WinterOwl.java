package org.slavicmyths.entity.boss.winter;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.winter.morozko.FrostHazard;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;


import org.slavicmyths.owl.WinterOwlContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.morozko.*;

public final class WinterOwl extends Monster {
 public static final int ORBIT=org.slavicmyths.entity.boss.winter.rules.OwlRules.ORBIT,LOW=org.slavicmyths.entity.boss.winter.rules.OwlRules.LOW,LAND=org.slavicmyths.entity.boss.winter.rules.OwlRules.LAND,GROUND=org.slavicmyths.entity.boss.winter.rules.OwlRules.GROUND,TAKEOFF=org.slavicmyths.entity.boss.winter.rules.OwlRules.TAKEOFF,TRAIL=org.slavicmyths.entity.boss.winter.rules.OwlRules.TRAIL,ICICLES=org.slavicmyths.entity.boss.winter.rules.OwlRules.ICICLES,DIVE=org.slavicmyths.entity.boss.winter.rules.OwlRules.DIVE,FEATHERS=org.slavicmyths.entity.boss.winter.rules.OwlRules.FEATHERS,GUST=org.slavicmyths.entity.boss.winter.rules.OwlRules.GUST,RUNES=org.slavicmyths.entity.boss.winter.rules.OwlRules.RUNES,SCREAM=org.slavicmyths.entity.boss.winter.rules.OwlRules.SCREAM,GRAB=org.slavicmyths.entity.boss.winter.rules.OwlRules.GRAB,BLIZZARD=org.slavicmyths.entity.boss.winter.rules.OwlRules.BLIZZARD,SUMMON=org.slavicmyths.entity.boss.winter.rules.OwlRules.SUMMON,TORNADO=org.slavicmyths.entity.boss.winter.rules.OwlRules.TORNADO,MULTI_DIVE=org.slavicmyths.entity.boss.winter.rules.OwlRules.MULTI_DIVE,AWAKEN=org.slavicmyths.entity.boss.winter.rules.OwlRules.AWAKEN;
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.INT),FRAME=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> SECOND_PHASE=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> BANK=SynchedEntityData.defineId(WinterOwl.class,EntityDataSerializers.FLOAT);
 private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.winter_owl"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
 
 private final List<Patch> patches=new ArrayList<>();
 private final Set<UUID> spirits=new HashSet<>(),struck=new HashSet<>();
 private record Patch(Vec3 pos,long until){}
 private UUID parent,grabbed;
 private int life=600,combatAge,nextAttack=35,cursor,groundDue=260,lowDue=130;
 private Vec3 aim=Vec3.ZERO,landing;
 public WinterOwl(EntityType<? extends WinterOwl> type,Level level){super(type,level);setPersistenceRequired();setNoGravity(true);setHealth(getMaxHealth());xpReward=0;}
 public static AttributeSupplier.Builder attributes(boolean spirit) { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.owl(spirit); }
 @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 public boolean spirit(){return getType()==WinterOwlContent.SPIRIT.get();}
 public boolean secondPhase(){return !spirit()&&(entityData.get(SECOND_PHASE)||org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()));}
 public int action(){return entityData.get(ACTION);}
 public int frame(){return entityData.get(FRAME);}
 public float bank(){return entityData.get(BANK);}
 public int belly(){return action()==TRAIL?1:action()==ICICLES?2:0;}
 public static int attackAt(boolean phase,int index){return org.slavicmyths.entity.boss.winter.rules.OwlRules.attackAt(phase,index);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,ORBIT);b.define(FRAME,0);b.define(BANK,0F);b.define(SECOND_PHASE,false);}
 @Override protected void registerGoals(){}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(!spirit())bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void onRemovedFromLevel(){bar.removeAllPlayers();release();cleanup();super.onRemovedFromLevel();}
 @Override public void die(DamageSource s){release();cleanup();bar.removeAllPlayers();super.die(s);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof WinterOwl||super.isAlliedTo(e);}
 private boolean valid(LivingEntity p){return p instanceof Player player&&!player.isCreative()&&!player.isSpectator()&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.NATIVE_DAMAGE);}
 private List<Player> players(ServerLevel w,Vec3 p,double r,double h){return w.getEntitiesOfClass(Player.class,new AABB(p,p).inflate(r,h,r),e->valid(e)&&e.position().subtract(p).horizontalDistanceSqr()<=r*r);}
 void begin(int a,LivingEntity p){entityData.set(ACTION,a);entityData.set(FRAME,0);struck.clear();if(p!=null)aim=p.position();if(a!=GROUND&&a!=LAND)setNoGravity(true);}
 private void finish(){release();begin(ORBIT,getTarget());nextAttack=combatAge+(secondPhase()?25:45);}
 private void release(){if(grabbed!=null&&level() instanceof ServerLevel w&&w.getEntity(grabbed) instanceof LivingEntity p&&p.getVehicle()==this)p.stopRiding();grabbed=null;}
 @Override protected void positionRider(Entity passenger,Entity.MoveFunction move){
  if(!hasPassenger(passenger))return;
  Vec3 ahead=getLookAngle().multiply(1,0,1).normalize().scale(.8);
  double drop=Mth.clamp((frame()-24)/12F,0,1)*1.6;
  Vec3 at=position().add(ahead).add(0,.25-drop,0);
  if(!level().noCollision(passenger,passenger.getBoundingBox().move(at.subtract(passenger.position()))))at=position().add(ahead.scale(1.5)).add(0,.4,0);
  move.accept(passenger,at.x,at.y,at.z);
 }
 @Override protected boolean canAddPassenger(Entity passenger){return action()==GRAB&&getPassengers().isEmpty()&&passenger instanceof Player;}
 private void cleanup(){patches.clear();if(level() instanceof ServerLevel w)for(UUID id:spirits){Entity e=w.getEntity(id);if(e!=null)e.discard();}spirits.clear();}
 private void face(Vec3 d){if(d.horizontalDistanceSqr()<.0001)return;float desired=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float turn=Mth.clamp(Mth.wrapDegrees(desired-getYRot()),-12F,12F);setYRot(getYRot()+turn);setYBodyRot(getYRot());setYHeadRot(getYRot());entityData.set(BANK,turn*.035F);}
 private boolean clear(ServerLevel w,Vec3 step){BlockPos p=BlockPos.containing(position().add(step));return w.hasChunkAt(p)&&w.getWorldBorder().isWithinBounds(p)&&w.noCollision(this,getBoundingBox().move(step))&&!w.containsAnyLiquid(getBoundingBox().move(step));}
 private void steer(ServerLevel w,Vec3 dest,double speed){Vec3 d=dest.subtract(position());Vec3 desired=d.lengthSqr()<.08?Vec3.ZERO:d.normalize().scale(Math.min(speed,d.length()));Vec3 v=getDeltaMovement().scale(.45).add(desired.scale(.55));if(!clear(w,v)){Vec3 up=new Vec3(0,.25,0);v=clear(w,up)&&action()!=LAND&&action()!=LOW?up:Vec3.ZERO;}setDeltaMovement(v);face(v);}
 private Vec3 floor(ServerLevel w,Vec3 p,double below){if(!w.hasChunkAt(BlockPos.containing(p)))return null;var h=w.clip(new ClipContext(p,p.add(0,-below,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));return h.getType()==HitResult.Type.BLOCK?h.getLocation().add(0,.05,0):null;}
 private Vec3 findLanding(ServerLevel w,LivingEntity p){for(int i=0;i<9;i++){double a=i*Math.PI/4;Vec3 at=p.position().add(i==0?0:Math.cos(a)*4,0,i==0?0:Math.sin(a)*4);Vec3 safe=FrostWorld.safe(w,at,getBbWidth(),getBbHeight(),2);if(safe!=null)return safe;}return null;}
 private void orbit(ServerLevel w,LivingEntity p,double height,double radius,double speed){double angle=combatAge*.035+(getUUID().getLeastSignificantBits()&7);steer(w,p.position().add(Math.cos(angle)*radius,height,Math.sin(angle)*radius),speed);}
 private void hit(LivingEntity p,float damage,int cold){if(valid(p)&&p.hurt(damageSources().mobAttack(this),damage))FrostCold.add(p,cold);}
 private void pulse(ServerLevel w,Vec3 pos,double r,double h,float damage,boolean push){for(Player p:players(w,pos,r,h)){if(!hasLineOfSight(p))continue;hit(p,damage,12);if(push&&CombatTargeting.canControl(this,p)){Vec3 v=p.position().subtract(pos).multiply(1,0,1).normalize();p.push(v.x*1.2,.28,v.z*1.2);}}}
 private void trail(ServerLevel w){Vec3 pos=floor(w,position(),30);if(pos==null)return;if(patches.size()>=80)patches.removeFirst();patches.add(new Patch(pos,w.getGameTime()+100));}
 private void tickPatches(ServerLevel w){long now=w.getGameTime();patches.removeIf(p->p.until<=now||!w.hasChunkAt(BlockPos.containing(p.pos)));if(tickCount%10!=0)return;Set<UUID> affected=new HashSet<>();for(Patch patch:patches){FrostVisuals.ring(w,patch.pos,2.3,.05,8);for(Player p:players(w,patch.pos,2.3,.8))if(affected.add(p.getUUID())&&p.onGround()&&!p.hasEffect(org.slavicmyths.registry.ModEffects.AUKA_FROST_BLOOD)){p.addEffect(new MobEffectInstance(org.slavicmyths.registry.ModEffects.AUKA_FROST,80),this);FrostCold.add(p,4);}}}
 private void icicle(ServerLevel w){double a=random.nextDouble()*Math.PI*2,r=1.5+random.nextDouble()*3;Vec3 at=position().add(Math.cos(a)*r,1.6,Math.sin(a)*r);Vec3 ground=floor(w,at,35);if(ground!=null&&w.noCollision(new AABB(at,at).inflate(.25)))FrostHazard.falling(this,at,10,ground.y);}
 private void summon(ServerLevel w,LivingEntity p){spirits.removeIf(id->w.getEntity(id)==null);for(int i=0;i<3&&spirits.size()<3;i++){double a=i*Math.PI*2/3;Vec3 at=position().add(Math.cos(a)*3,0,Math.sin(a)*3);if(!w.hasChunkAt(BlockPos.containing(at))||!w.noCollision(new AABB(at,at.add(.7,1.4,.7))))continue;WinterOwl s=WinterOwlContent.SPIRIT.get().create(w);if(s==null)continue;s.parent=getUUID();s.moveTo(at);s.setTarget(p);if(w.addFreshEntity(s))spirits.add(s.getUUID());}}
 private void spiritTick(ServerLevel w){if(--life<=0||parent==null||!(w.getEntity(parent) instanceof WinterOwl boss)||!boss.isAlive()){discard();return;}LivingEntity p=boss.getTarget();if(!valid(p)){steer(w,boss.position().add(0,2,0),.4);return;}combatAge++;orbit(w,p,1.1,2.5,.63);if(tickCount%25==0&&distanceToSqr(p)<16&&hasLineOfSight(p))hit(p,5,5);if(distanceToSqr(boss)>1600)discard();}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(!spirit()&&org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()))entityData.set(SECOND_PHASE,true);if(isNoAi()){setDeltaMovement(Vec3.ZERO);return;}if(spirit()){spiritTick(w);return;}bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));LivingEntity p=getTarget();if(grabbed!=null&&w.getEntity(grabbed) instanceof LivingEntity held&&valid(held))p=held;if(!valid(p)||distanceToSqr(p)>6400){p=players(w,position(),64,40).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(p);}
 if(!valid(p)){release();patches.clear();if(action()!=GROUND)begin(GROUND,null);setNoGravity(false);setDeltaMovement(getDeltaMovement().multiply(.6,1,.6));return;}
 combatAge++;tickPatches(w);int act=action(),f=frame()+1;entityData.set(FRAME,f);
 if(act!=GROUND&&act!=LAND&&tickCount%28==0)playSound(SoundEvents.PHANTOM_FLAP,1.7F,.75F);
 if(act==GROUND){setNoGravity(false);face(p.position().subtract(position()));if(onGround()&&distanceToSqr(p)>16&&distanceToSqr(p)<144){Vec3 step=p.position().subtract(position()).multiply(1,0,1).normalize().scale(.17);if(clear(w,step))setDeltaMovement(step.x,getDeltaMovement().y,step.z);}if(f%35==20&&distanceToSqr(p)<36)pulse(w,position(),5,3,12,true);if(f>=140){begin(TAKEOFF,p);groundDue=combatAge+260;lowDue=combatAge+125;}return;}
 if(act==TAKEOFF){steer(w,p.position().add(0,9,0),.48);if(f>=35)finish();return;}
 if(act==LAND){if(landing==null){begin(LOW,p);return;}setNoGravity(true);steer(w,landing,.38);if(position().distanceToSqr(landing)<.4||onGround()){begin(GROUND,p);setNoGravity(false);setDeltaMovement(Vec3.ZERO);}else if(f>=90){landing=null;begin(LOW,p);}return;}
 if(act==LOW){orbit(w,p,.8,2.7,.23);if(f%35==22)pulse(w,position(),4,3,10,false);if(f>=100){landing=findLanding(w,p);if(landing!=null&&combatAge>=groundDue)begin(LAND,p);else{groundDue=combatAge+110;lowDue=combatAge+120;finish();}}return;}
 if(act==ORBIT){if(combatAge>=groundDue){landing=findLanding(w,p);begin(landing==null?LOW:LAND,p);return;}if(combatAge>=lowDue){lowDue=combatAge+180;begin(LOW,p);return;}orbit(w,p,9,10,.5);if(combatAge>=nextAttack){begin(attackAt(secondPhase(),cursor++),p);playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,.7F);}return;}
 switch(act){
 case TRAIL->{orbit(w,p,5,6,.48);if(f>=18&&f%5==0)trail(w);if(f>=110)finish();}
 case ICICLES->{orbit(w,p,9,7,.46);if(f>=18&&f%7==0)icicle(w);if(f>=105)finish();}
 case DIVE,MULTI_DIVE,GRAB->{int cycle=org.slavicmyths.entity.boss.winter.rules.OwlRules.diveCycle(act,f);if(cycle<=14){aim=p.position();steer(w,p.position().add(0,7,0),.42);if(cycle==14)struck.clear();}else if(cycle<=32){steer(w,aim.add(0,.6,0),.8);if(getBoundingBox().inflate(.7).intersects(p.getBoundingBox())&&hasLineOfSight(p)&&struck.add(p.getUUID())){hit(p,act==GRAB?8:15,6);if(act==GRAB&&grabbed==null&&CombatTargeting.canControl(this,p)&&!p.isPassenger()&&p.startRiding(this,true))grabbed=p.getUUID();}}else steer(w,p.position().add(0,8,0),.52);if(act==GRAB&&grabbed!=null&&f>=35){steer(w,aim.add(0,9,0),.48);if(f==65)release();}if(f>=org.slavicmyths.entity.boss.winter.rules.OwlRules.diveDuration(act)){release();landing=findLanding(w,p);begin(landing!=null?LAND:LOW,p);}}
 case FEATHERS->{steer(w,p.position().add(0,6,0),.33);if(f==18||f==30||f==42){Vec3 side=p.position().subtract(position()).multiply(1,0,1).normalize().yRot(Mth.HALF_PI);for(int i=-2;i<=2;i++)FrostShard.launch(this,p.getEyePosition().add(side.scale(i*1.6)),7,5,null);}if(f>=54)finish();}
 case GUST,SCREAM->{steer(w,p.position().add(0,1.5,0),.26);if(f==22){playSound(act==GUST?SoundEvents.PHANTOM_FLAP:SoundEvents.PHANTOM_AMBIENT,2,.65F);FrostVisuals.ring(w,position(),8,1,32);pulse(w,position(),8,5,act==GUST?9:11,act==GUST);if(act==SCREAM)for(Player v:players(w,position(),8,5))if(hasLineOfSight(v))v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,0));}if(f>=44)finish();}
 case RUNES->{orbit(w,p,6,6,.28);if(f==18||f==40)for(Player v:players(w,p.position(),14,8)){Vec3 at=FrostWorld.safe(w,v.position(),.7F,2.5F,1);if(at!=null)FrostHazard.spike(this,at,24,10,8,null);}if(f>=82)finish();}
 case BLIZZARD->{orbit(w,p,8,9,.38);if(f>=20&&f%10==0){FrostVisuals.storm(w,aim,14);for(Player v:players(w,aim,14,8)){FrostCold.add(v,4);v.addEffect(new MobEffectInstance(MobEffects.DARKNESS,25));}}if(f>=150)finish();}
 case SUMMON->{steer(w,p.position().add(0,6,0),.25);if(f==30)summon(w,p);if(f>=55)finish();}
 case TORNADO->{orbit(w,p,6,8,.35);if(f>=18&&f%4==0)for(int i=0;i<3;i++){double a=i*Math.PI*2/3+f*.035;Vec3 c=aim.add(Math.cos(a)*5,0,Math.sin(a)*5);FrostVisuals.storm(w,c,2);for(Player v:players(w,c,3,3)){if(!CombatTargeting.canControl(this,v)||!hasLineOfSight(v))continue;Vec3 pull=c.subtract(v.position()).multiply(1,0,1).normalize();v.push(pull.x*.18,.04,pull.z*.18);if(f%20==0)hit(v,5,6);}}if(f>=110)finish();}
 case AWAKEN->{steer(w,p.position().add(0,1.5,0),.25);if(f<35&&f%5==0)FrostVisuals.ring(w,position(),4+f*.15,.2,24);if(f==36){FrostHazard.wave(this,13,14,12,null);pulse(w,position(),6,4,10,true);}if(f>=58){landing=findLanding(w,p);begin(landing!=null?LAND:LOW,p);}}
 default->finish();
 }}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeOwl(n,cursor,secondPhase());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var balanceHp=getAttribute(Attributes.MAX_HEALTH);if(!spirit()&&balanceHp!=null&&(balanceHp.getBaseValue()==2000D||balanceHp.getBaseValue()==1000D)){float previousHealth=getHealth(),previousMax=getMaxHealth();balanceHp.setBaseValue(org.slavicmyths.entity.boss.winter.rules.OwlRules.BOSS_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(previousHealth,previousMax,getMaxHealth()));}cursor=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.owlCursor(n);entityData.set(SECOND_PHASE,org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.owlPhase(n)||org.slavicmyths.entity.boss.winter.rules.OwlRules.phaseTwo(getHealth(),getMaxHealth()));}
}