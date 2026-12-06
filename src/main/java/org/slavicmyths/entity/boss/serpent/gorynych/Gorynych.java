package org.slavicmyths.entity.boss.serpent.gorynych;

import org.slavicmyths.gorynych.GorynychContent;
import org.slavicmyths.gorynych.GorynychLedger;
import org.slavicmyths.gorynych.GorynychPlaces;
import org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychEntityAttributes;
import org.slavicmyths.gorynych.GorynychRewards;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules;
import org.slavicmyths.entity.boss.serpent.gorynych.combat.GorynychGrabAttack;
import org.slavicmyths.entity.boss.serpent.gorynych.combat.GorynychHeadCombat;
import org.slavicmyths.entity.boss.serpent.gorynych.combat.GorynychBodyCombat;
import org.slavicmyths.entity.boss.serpent.gorynych.ai.GorynychMovementAI;
import org.slavicmyths.entity.boss.serpent.gorynych.ai.GorynychTargeting;
import org.slavicmyths.entity.boss.serpent.gorynych.network.GorynychHeadTrackCodec;
import org.slavicmyths.entity.boss.serpent.gorynych.effect.GorynychBreathEffects;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
/** One server health owner, three native multipart heads and bounded attack channels. */
public final class Gorynych extends PathfinderMob implements Enemy {
 private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.INT),CLEAN=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.INT),BODY=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> WINGS=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.BOOLEAN),FLY=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.BOOLEAN),DUCK=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> HP=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<CompoundTag> HEADS=SynchedEntityData.defineId(Gorynych.class,EntityDataSerializers.COMPOUND_TAG);
 public final GorynychHead[] parts=new GorynychHead[3];public UUID instance;public int node;private CompoundTag layout=new CompoundTag();
 private final int[] headAge=new int[3],headAction=new int[3],headRest=new int[3];private final LivingEntity[] headTarget=new LivingEntity[3];private final float[] yaw=new float[3],pitch=new float[3];
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,GorynychContent.text("boss"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
 private final GorynychBreathEffects effects=new GorynychBreathEffects();private final GorynychBodyCombat bodyCombat=new GorynychBodyCombat();private float pendingDamage;private boolean damagePass;private final GorynychMovementAI movementAI=new GorynychMovementAI();private final GorynychTargeting targeting=new GorynychTargeting();private final GorynychGrabAttack grabAttack=new GorynychGrabAttack();
 public Gorynych(EntityType<? extends Gorynych> type,Level level){super(type,level);setPersistenceRequired();xpReward=0;for(int i=0;i<3;i++)parts[i]=new GorynychHead(this,i);setId(ENTITY_COUNTER.getAndAdd(4)+1);}
 public static AttributeSupplier.Builder attributes(){return GorynychEntityAttributes.gorynych();}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(STATE,0);b.define(AGE,0);b.define(CLEAN,0);b.define(BODY,0);b.define(WINGS,false);b.define(FLY,false);b.define(DUCK,false);b.define(HP,GorynychRules.HP);b.define(HEADS,new CompoundTag());}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new Goal(){ {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}@Override public boolean canUse(){return (state()==GorynychRules.GROUND||state()==GorynychRules.AIR&&!flying())&&getTarget()!=null;}@Override public void tick(){var t=getTarget();getLookControl().setLookAt(t,8,8);if(tickCount%20==0&&distanceToSqr(t)>90&&GorynychPlaces.loaded((ServerLevel)level(),getBoundingBox().inflate(40)))getNavigation().moveTo(t,.85);}});}
 public int state(){return entityData.get(STATE);}public int age(){return entityData.get(AGE);}public int cleanMask(){return entityData.get(CLEAN);}public boolean wings(){return entityData.get(WINGS);}public boolean flying(){return entityData.get(FLY);}public boolean ducking(){return entityData.get(DUCK);}public float logicalHealth(){return entityData.get(HP);}public int bodyAction(){return entityData.get(BODY);}public CompoundTag heads(){return entityData.get(HEADS);}
 public boolean fighting(){return state()==GorynychRules.GROUND||state()==GorynychRules.AIR;}
 private void state(int value){entityData.set(STATE,value);entityData.set(AGE,0);getNavigation().stop();setTarget(null);}
 public void configure(UUID id,CompoundTag record){if(GorynychRules.migrate(record,"HP","State")&&level() instanceof ServerLevel w)GorynychLedger.get(w).setDirty();instance=id;layout=record.copy();node=record.getInt("Node");entityData.set(HP,Math.clamp(record.getFloat("HP"),GorynychRules.FLOOR,GorynychRules.HP));entityData.set(CLEAN,record.getInt("Clean")&7);entityData.set(WINGS,record.getBoolean("Wings")||record.getInt("State")>=GorynychRules.AIR);state(record.getInt("State"));if(state()==GorynychRules.TRANSFORM)entityData.set(AGE,record.getInt("Age"));if(state()==GorynychRules.CLEANSING&&cleanMask()==7)entityData.set(AGE,record.getInt("Age"));super.setHealth(1024*logicalHealth()/GorynychRules.HP);}
 @Override public boolean isMultipartEntity(){return true;}@Override public GorynychHead[] getParts(){return parts;}@Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
 @Override public void move(MoverType type,Vec3 delta){if(instance!=null&&level() instanceof ServerLevel w)delta=GorynychMovementAI.constrain(this,w,layout,delta);super.move(type,delta);}
 private void unbound(){var w=(ServerLevel)level();var n=new CompoundTag();n.putLong("Origin",blockPosition().asLong());n.putString("Rotation","NONE");n.putLong("Seed",getUUID().getLeastSignificantBits());var d=GorynychLedger.get(w);d.ensure(getUUID(),n);var row=d.row(getUUID());row.putBoolean("Standalone",true);row.putUUID("Boss",getUUID());configure(getUUID(),row);}
 public boolean candidate(LivingEntity t){return GorynychTargeting.candidate(this,layout,t);}
 private List<LivingEntity> targets(){return targeting.targets(this);}
 private void credit(Entity t){if(instance==null||!(level() instanceof ServerLevel w))return;UUID owner=org.slavicmyths.karachun.NightOwners.owner(t);if(owner!=null)GorynychLedger.get(w).participant(instance,owner);}
 private boolean hit(LivingEntity t,float amount,int type){if(!fighting()||!candidate(t)||!hasLineOfSight(t))return false;boolean ok=t.hurt(org.slavicmyths.combat.MythDamageSources.caused(type==0?"gorynych_mor":type==1?"gorynych_fire":"gorynych_impact",this),amount);if(ok){credit(t);if(type==1)t.igniteForSeconds(3);if(type==0)t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,100));}return ok;}
 @Override public void tick(){super.tick();yBodyRot=getYRot();if(level().isClientSide){positionHeads();return;}if(instance==null)unbound();var w=(ServerLevel)level();entityData.set(AGE,age()+1);if(tickCount%10==0){var overhead=getBoundingBox().move(0,2,0);entityData.set(DUCK,!flying()&&(!layout.getBoolean("Standalone")&&node>=3||GorynychPlaces.loaded(w,overhead)&&!w.noCollision(this,overhead)));}positionHeads();
  if(tickCount%20==0){persist();if(!GorynychPlaces.bounds(layout).contains(position())){var back=GorynychPlaces.node(layout,node);if(GorynychPlaces.safe(w,this,back)){setPos(back);getNavigation().stop();}}
   var choices=targets();for(var p:new ArrayList<>(bar.getPlayers()))if(!candidate(p)||!fighting())bar.removePlayer(p);if(fighting())for(var t:choices)if(t instanceof ServerPlayer p)bar.addPlayer(p);var live=choices.stream().filter(this::hasLineOfSight).toList();setTarget(live.isEmpty()?null:live.get(Math.floorMod(tickCount/120,live.size())));if(state()==GorynychRules.PATROL&&getTarget()!=null){state(GorynychRules.GROUND);sound("roar_ground");}
   if(state()==GorynychRules.PURIFIED)for(String key:GorynychLedger.part(GorynychLedger.get(w).row(instance),"Participants").getAllKeys()){var p=w.getServer().getPlayerList().getPlayer(UUID.fromString(key));if(p!=null&&GorynychPlaces.bounds(layout).contains(p.position()))GorynychRewards.claim(p,instance);}
  }
  bar.setProgress(logicalHealth()/GorynychRules.HP);bar.setName(GorynychContent.text("health",Math.round(logicalHealth()),Math.round(GorynychRules.HP)));
  if(state()==GorynychRules.PATROL||state()==GorynychRules.PURIFIED){patrol();if(tickCount%260==0)sound("ambient_low");return;}
  if(state()==GorynychRules.TRANSFORM){releaseGrab();if(age()>=20&&node>=3&&age()%20==0)surface();if(age()==40){entityData.set(WINGS,true);sound("wings_unfold");}if(age()>=GorynychRules.TRANSFORM_TICKS){surface();entityData.set(WINGS,true);state(GorynychRules.AIR);entityData.set(FLY,false);movementAI.resetAirAge();sound("land");persist();}return;}
  if(state()==GorynychRules.EXHAUSTED||state()==GorynychRules.CLEANSING){releaseGrab();setDeltaMovement(Vec3.ZERO);bar.removeAllPlayers();if(state()==GorynychRules.CLEANSING&&cleanMask()==7){if(tickCount%4==0)particle(2,position().add(0,2,0),18);if(age()>=GorynychRules.CLEANSE_TICKS){state(GorynychRules.PURIFIED);entityData.set(HP,GorynychRules.HP);super.setHealth(1024);entityData.set(WINGS,true);sound("purified_roar");persist();w.getServer().overworld().getDataStorage().save();if(instance!=null&&!layout.getBoolean("Standalone"))for(String key:GorynychLedger.part(GorynychLedger.get(w).row(instance),"Participants").getAllKeys()){var p=w.getServer().getPlayerList().getPlayer(UUID.fromString(key));if(p!=null&&p.serverLevel()==w)org.slavicmyths.progression.AdvancementMilestones.award(p,"defeat_gorynych");}}}return;}
  grabTick();if(state()==GorynychRules.AIR)flight();headTick();bodyTick();
 }
 private void patrol(){movementAI.patrol(this,layout);}
 private boolean surface(){return movementAI.surface(this,layout);}
 private void flight(){movementAI.flight(this,layout,value->entityData.set(FLY,value));}
 private int danger(){int count=bodyAction()==0?0:1;for(int a:headAction)if(a>0)count++;return count;}
 private void headTick(){GorynychHeadCombat.tick(this,headAge,headAction,headRest,headTarget,yaw,pitch,this::targets,this::danger,grabAttack::holding,this::positionHeads,this::shot,this::visible,this::hit,this::grab);if(tickCount%4==0)entityData.set(HEADS,GorynychHeadTrackCodec.encode(this,yaw,pitch,headAction,headAge,bodyCombat::age,bodyCombat.marks()));}
 private boolean visible(Vec3 from,Vec3 to){return level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
 private void bodyTick(){bodyCombat.tick(this,this::targets,this::danger,this::visible,this::hit,this::shot,value->entityData.set(BODY,value),()->{entityData.set(FLY,false);movementAI.resetAirAge();});}
 private void shot(int type,Vec3 aim,Vec3 from){effects.shot(this,type,aim,from);}
 public void cloud(int type,Vec3 p,int uses){effects.cloud(this,type,p,uses);}
 private float[] previousHeadYaw=new float[3],previousHeadPitch=new float[3],currentHeadYaw=new float[3],currentHeadPitch=new float[3];private long poseReceived;private boolean firstPose=true;
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(HEADS)&&level().isClientSide&&currentHeadYaw!=null){float alpha=Math.clamp((level().getGameTime()-poseReceived)/4f,0,1);var n=heads();for(int h=0;h<3;h++){previousHeadYaw[h]=firstPose?n.getFloat("Yaw"+h):Mth.rotLerp(alpha,previousHeadYaw[h],currentHeadYaw[h]);previousHeadPitch[h]=firstPose?n.getFloat("Pitch"+h):Mth.lerp(alpha,previousHeadPitch[h],currentHeadPitch[h]);currentHeadYaw[h]=n.getFloat("Yaw"+h);currentHeadPitch[h]=n.getFloat("Pitch"+h);}firstPose=false;poseReceived=level().getGameTime();}}
 public float visualHeadYaw(int h,float partial){return Mth.rotLerp(Math.clamp((level().getGameTime()-poseReceived+partial)/4f,0,1),previousHeadYaw[h],currentHeadYaw[h]);}
 public float visualHeadPitch(int h,float partial){return Mth.lerp(Math.clamp((level().getGameTime()-poseReceived+partial)/4f,0,1),previousHeadPitch[h],currentHeadPitch[h]);}
 public float visualHeadAge(int h,float partial){var n=heads();return n.getInt("Age"+h)+Math.clamp(level().getGameTime()-n.getLong("At")+partial,0,4);}
 private void positionHeads(){GorynychHeadTrackCodec.positionHeads(this,yaw,pitch,headAction,headAge);}
 private void grab(ServerPlayer p){grabAttack.grab(this,p,headAction,headAge);}
 public void resistGrab(){grabAttack.resist(this,headAction,headAge);}
 private void grabTick(){grabAttack.tick(this,headAction,headAge,this::visible,this::hit);}
 private void releaseGrab(){grabAttack.release(this,headAction,headAge);}
 public void cancelPeacefully(){stopAttacks();persist();discard();}
 public void cancelTarget(Player p){if(grabAttack.holds(p))releaseGrab();for(int h=0;h<3;h++)if(headTarget[h]==p){headTarget[h]=null;headAction[h]=headAge[h]=0;headRest[h]=20;}if(getTarget()==p){setTarget(null);entityData.set(BODY,0);bodyCombat.resetAge();}}
 public boolean grabbed(Player p){return grabAttack.holds(p);}
 @Override public boolean hurt(DamageSource source,float amount){if(level().isClientSide||!Float.isFinite(amount)||amount<=0||state()>=GorynychRules.EXHAUSTED||state()==GorynychRules.TRANSFORM)return false;if(source.getEntity() instanceof Gorynych)return false;if(!layout.getBoolean("Standalone")&&source.getEntity() instanceof LivingEntity attacker&&!candidate(attacker))return false;if(damagePass){boolean nested=super.hurt(source,amount);if(nested)credit(source.getEntity());return nested;}if(state()==GorynychRules.PATROL)state(GorynychRules.GROUND);pendingDamage=0;damagePass=true;super.setHealth(1024);boolean hit=super.hurt(source,amount);damagePass=false;entityData.set(HP,GorynychRules.remaining(logicalHealth(),pendingDamage));super.setHealth(1024*logicalHealth()/GorynychRules.HP);if(hit&&pendingDamage>0){credit(source.getEntity());resistGrab();}if(logicalHealth()<=GorynychRules.FLOOR)exhaust();else if(logicalHealth()<=GorynychRules.TRANSFORM_HP&&!wings()){stopAttacks();state(GorynychRules.TRANSFORM);sound("transform_start");}persist();return hit;}
 @Override public void setHealth(float value){if(damagePass){pendingDamage+=Math.max(0,getHealth()-value);super.setHealth(Math.max(1,value));}else super.setHealth(Math.max(1,value));}
 @Override public void die(DamageSource source){if(!level().isClientSide&&state()<GorynychRules.EXHAUSTED)exhaust();}
 @Override public void kill(){if(!level().isClientSide&&state()<GorynychRules.EXHAUSTED)exhaust();}
 private void exhaust(){stopAttacks();entityData.set(HP,GorynychRules.FLOOR);state(GorynychRules.EXHAUSTED);surface();entityData.set(FLY,false);setNoGravity(false);sound("exhausted");persist();}
 private void stopAttacks(){releaseGrab();getNavigation().stop();setTarget(null);entityData.set(BODY,0);for(int h=0;h<3;h++){headAction[h]=headAge[h]=0;headTarget[h]=null;}if(level() instanceof ServerLevel w){effects.clear(w);}bar.removeAllPlayers();}
 public InteractionResult cleanse(Player player,InteractionHand hand,int head){if(level().isClientSide)return InteractionResult.SUCCESS;if(!(player instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||!GorynychRules.canClean(state(),cleanMask(),head)||parts[head].distanceToSqr(p)>100)return InteractionResult.PASS;if(!layout.getBoolean("Standalone")&&!p.isCreative()&&!org.slavicmyths.serpenthill.HillEvents.protectedPlayer(p)){p.displayClientMessage(org.slavicmyths.serpenthill.HillContent.text("ward_needed"),true);return InteractionResult.FAIL;}var stack=p.getItemInHand(hand);Item required=head==0?org.slavicmyths.quest185.Quest185Content.POWDER.get():org.slavicmyths.sanctuary.SanctuaryContent.ITEMS.get(head==1?"purifying_ash":"purified_water_bottle").get();if(!stack.is(required)){p.displayClientMessage(GorynychContent.text("cleanse_"+head),true);return InteractionResult.FAIL;}stack.shrink(1);if(head==2){var bottle=new ItemStack(Items.GLASS_BOTTLE);if(!p.getInventory().add(bottle))p.drop(bottle,false);}credit(p);entityData.set(CLEAN,GorynychRules.clean(cleanMask(),head));state(GorynychRules.CLEANSING);sound(head==0?"cleanse_mor_head":head==1?"cleanse_fire_head":"cleanse_predator_head");particle(head,parts[head].position(),40);persist();p.getInventory().setChanged();((org.slavicmyths.equipment.mixin.FrostPlayerSaveInvoker)p.server.getPlayerList()).slavicmyths$saveFrost(p);p.serverLevel().getServer().overworld().getDataStorage().save();return InteractionResult.SUCCESS;}
 @Override protected InteractionResult mobInteract(Player p,InteractionHand hand){if(p instanceof ServerPlayer server&&state()==GorynychRules.PURIFIED){GorynychRewards.interact(server,instance);return InteractionResult.SUCCESS;}if(p instanceof ServerPlayer server&&state()>=GorynychRules.EXHAUSTED){server.displayClientMessage(GorynychContent.text("heads_hint"),true);return InteractionResult.SUCCESS;}return super.mobInteract(p,hand);}
 @Override public boolean isAlliedTo(Entity e){return state()>=GorynychRules.EXHAUSTED||super.isAlliedTo(e);}
 @Override public boolean canBeLeashed(){return false;}
 @Override public boolean canUsePortal(boolean allowPassengers){return false;}
 @Override public void checkDespawn(){}
 @Override protected void playStepSound(BlockPos at,net.minecraft.world.level.block.state.BlockState state){if(!flying())sound("step_heavy");}
 public void sound(String s){GorynychContent.sound(level(),blockPosition(),s);}
 public void particle(int type,Vec3 p,int amount){if(level() instanceof ServerLevel w)w.sendParticles(BreathCloud.particle(type),p.x,p.y,p.z,amount,.2,.15,.2,.01);}
 private void persist(){if(instance==null||!(level() instanceof ServerLevel w))return;var d=GorynychLedger.get(w);var n=d.row(instance);n.putUUID("Boss",getUUID());n.putLong("LastPosition",blockPosition().asLong());n.putFloat("HP",logicalHealth());n.putInt(GorynychRules.BALANCE,GorynychRules.BALANCE_VERSION);n.putInt("State",state());n.putInt("Age",age());n.putInt("Clean",cleanMask());n.putBoolean("Wings",wings());n.putInt("Node",node);d.setDirty();effects.prune(w);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(instance!=null){persist();n.putUUID("GorynychInstance",instance);}n.put("GorynychLayout",layout);n.putFloat("GorynychHP",logicalHealth());n.putInt(GorynychRules.BALANCE,GorynychRules.BALANCE_VERSION);n.putInt("GorynychState",state());n.putInt("GorynychClean",cleanMask());n.putInt("GorynychAge",age());n.putBoolean("GorynychWings",wings());n.putInt("GorynychNode",node);}
 @Override public void readAdditionalSaveData(CompoundTag n){n=n.copy();GorynychRules.migrate(n,"GorynychHP","GorynychState");super.readAdditionalSaveData(n);instance=n.hasUUID("GorynychInstance")?n.getUUID("GorynychInstance"):null;layout=n.getCompound("GorynychLayout");node=n.getInt("GorynychNode");entityData.set(HP,n.contains("GorynychHP")?Math.clamp(n.getFloat("GorynychHP"),GorynychRules.FLOOR,GorynychRules.HP):GorynychRules.HP);entityData.set(CLEAN,n.getInt("GorynychClean")&7);entityData.set(WINGS,n.getBoolean("GorynychWings")||n.getInt("GorynychState")>=GorynychRules.AIR);state(n.getInt("GorynychState"));entityData.set(AGE,n.getInt("GorynychAge"));if(instance!=null&&level() instanceof ServerLevel w){var row=GorynychLedger.get(w).row(instance);if(row.contains("Origin"))configure(instance,row);}super.setHealth(1024*logicalHealth()/GorynychRules.HP);stopAttacks();entityData.set(FLY,false);setNoGravity(false);}
 @Override public void remove(RemovalReason reason){if(!level().isClientSide){stopAttacks();if(reason==RemovalReason.UNLOADED_TO_CHUNK)persist();}super.remove(reason);}
}
