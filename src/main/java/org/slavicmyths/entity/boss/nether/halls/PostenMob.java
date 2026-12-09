package org.slavicmyths.entity.boss.nether.halls;

import org.slavicmyths.losthalls.BossRewardInbox;
import org.slavicmyths.losthalls.HallsBolt;
import org.slavicmyths.losthalls.HallsMob;
import org.slavicmyths.losthalls.HallsWorldgen;
import org.slavicmyths.losthalls.PostenEncounters;


import java.util.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.losthalls.PostenEncounters.Phase;

/** One controller/body and four stable journal-backed clones, never five health pools. */
public final class PostenMob extends PathfinderMob {
 public static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>,EntityType<PostenMob>> TYPE=ModEntities.ENTITIES.register("posten",org.slavicmyths.entity.registry.NetherEntityRegistry::posten);
 private static final EntityDataAccessor<Integer> MASK=SynchedEntityData.defineId(PostenMob.class,EntityDataSerializers.INT),CAST=SynchedEntityData.defineId(PostenMob.class,EntityDataSerializers.INT),STAGE=SynchedEntityData.defineId(PostenMob.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(PostenMob.class,EntityDataSerializers.LONG);
 private UUID arena,body,lastPlayer;private BlockPos home;private int clone=-1,ending;private boolean registered,manual,modeChecked;private final PostenAttackExecution combat=new PostenAttackExecution(this);
 private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.posten"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
 public PostenMob(EntityType<? extends PostenMob> t,Level w){super(t,w);xpReward=0;}
 public static void init(net.neoforged.bus.api.IEventBus bus){ModItems.ITEMS.register("posten_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(TYPE,0x242032,0x6ac2cf,new Item.Properties()));bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->e.put(TYPE.get(),org.slavicmyths.entity.boss.nether.rules.NetherEntityAttributes.posten().build()));}
 @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 public boolean controller(){return clone<0;}public int mask(){return entityData.get(MASK);}public int stage(){return entityData.get(STAGE);}public int cast(){return entityData.get(CAST);}public float castTime(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
 public void bind(UUID id,BlockPos at){arena=id;body=getUUID();home=at.immutable();manual=false;modeChecked=true;setPersistenceRequired();}
 private void bindManual(ServerLevel world){manual=true;modeChecked=true;arena=PostenEncounterExecution.manualArena(world,getUUID());body=getUUID();home=blockPosition().immutable();setPersistenceRequired();}
 private PostenEncounters journal(ServerLevel world){return manual?PostenEncounters.getManual(world):PostenEncounters.get(world);}
 private boolean canonicalNatural(ServerLevel world){return PostenEncounterExecution.canonicalNatural(world,arena,home,body);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MASK,0);b.define(CAST,0);b.define(STAGE,0);b.define(START,0L);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new LookAtPlayerGoal(this,Player.class,24));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
 @Override protected boolean shouldDespawnInPeaceful(){return true;}
 @Override protected boolean shouldDropLoot(){return false;}
 @Override public boolean doHurtTarget(Entity e){return false;}
 @Override public boolean canAttack(LivingEntity e){return !(e instanceof PostenMob)&&!(e instanceof HallsMob)&&!(e instanceof TamableAnimal a&&a.isTame())&&!e.getType().is(org.slavicmyths.combat.CombatTargeting.PROTECTED)&&!(e instanceof Player p&&(p.isCreative()||p.isSpectator()))&&super.canAttack(e);}
 @Override public boolean isAlliedTo(Entity e){return e instanceof PostenMob||e instanceof HallsMob||super.isAlliedTo(e);}
 @Override public boolean isPickable(){return !(controller()&&stage()==1)&&super.isPickable();}
 @Override public void remove(Entity.RemovalReason r){if(!level().isClientSide)bar.removeAllPlayers();super.remove(r);}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(controller()&&level().getDifficulty()!=Difficulty.PEACEFUL)bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override protected void actuallyHurt(DamageSource source,float amount){
  if(!(level() instanceof ServerLevel s)||arena==null||controller()&&stage()!=0||!controller()&&stage()!=1)return;
  var journal=journal(s);var before=journal.snapshot(arena).orElse(null);if(before==null)return;
  float hp=getHealth();super.actuallyHurt(source,amount);float damage=Math.max(0,hp-getHealth());
  var applied=controller()?journal.damageBody(arena,getUUID(),damage):journal.damageCopy(arena,getUUID(),damage);
  if(applied.defeatedNow()&&!manual&&canonicalNatural(s)&&org.slavicmyths.progression.AdvancementMilestones.combatDeath(source)&&source.getEntity() instanceof ServerPlayer player)org.slavicmyths.progression.RegionalAdvancements.complete(player,"posten");
  if(source.getEntity() instanceof ServerPlayer player){lastPlayer=player.getUUID();if(body!=null&&s.getEntity(body) instanceof PostenMob owner)owner.lastPlayer=lastPlayer;}
  var state=journal.snapshot(arena).orElseThrow();
  if(controller()){setHealth(state.health());if(applied.splitNow()){entityData.set(STAGE,1);setInvisible(true);setTarget(null);entityData.set(CAST,0);}}
  else {float health=state.copies().stream().filter(c->c.entity().equals(getUUID())).findFirst().orElseThrow().health();setHealth(health);}
 }
 @Override public void tick(){
  if(!level().isClientSide&&level().getDifficulty()==Difficulty.PEACEFUL){if(manual&&arena!=null&&body!=null&&level() instanceof ServerLevel w)PostenEncounters.getManual(w).cancelManual(arena,body);discard();return;}
  super.tick();if(level().isClientSide){if(cast()>0&&cast()<5&&tickCount%4==0){double radius=mask()==2?3:1.5;for(int i=0;i<12;i++){double a=i*Math.PI/6;level().addParticle(mask()==1?net.minecraft.core.particles.ParticleTypes.FLAME:mask()==2?net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR:mask()==3?net.minecraft.core.particles.ParticleTypes.WITCH:net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,getX()+Math.cos(a)*radius,getY()+.1,getZ()+Math.sin(a)*radius,0,.015,0);}}return;}if(isRemoved()||!(level() instanceof ServerLevel s))return;
  if(arena==null)bindManual(s);
  if(!modeChecked){modeChecked=true;if(!canonicalNatural(s))manual=true;}
  if(!manual&&!s.dimension().equals(Level.NETHER)){discard();return;}
  if(home==null||body==null){discard();return;}
  var journal=journal(s);
  if(controller()&&!registered){registered=true;if(!journal.register(arena,getUUID())&&journal.snapshot(arena).filter(e->e.body().equals(getUUID())).isEmpty()){discard();return;}}
  var state=journal.snapshot(arena).orElse(null);if(state==null||!body.equals(state.body())){discard();return;}
  if(controller()){
   entityData.set(STAGE,state.phase().ordinal());bar.setProgress(state.health()/PostenEncounters.MAX_HEALTH);setInvisible(state.phase()==Phase.COPIES);
   if(state.phase()==Phase.DEFEATED){bar.removeAllPlayers();if(cast()!=6)begin(6);if(++ending>=80)deliver(s,journal);return;}
   setHealth(state.health());
   if(state.phase()==Phase.COPIES){if(tickCount%20==0)reconcile(s,state);return;}
  }else{
   entityData.set(STAGE,1);var own=state.copies().stream().filter(c->c.entity().equals(getUUID())).findFirst().orElse(null);
   if(state.phase()!=Phase.COPIES||own==null||own.health()<=0){discard();return;}setHealth(own.health());
  }
  combat.tickPassive(s);LivingEntity target=getTarget();
  if(target==null||!target.isAlive()||!canAttack(target)||distanceToSqr(target)>1024){setTarget(null);entityData.set(CAST,0);return;}
  if(lastPlayer==null&&target instanceof ServerPlayer player){lastPlayer=player.getUUID();if(body!=null&&s.getEntity(body) instanceof PostenMob owner&&owner.lastPlayer==null)owner.lastPlayer=lastPlayer;}
  getLookControl().setLookAt(target,25,25);
  if(home!=null&&distanceToSqr(Vec3.atCenterOf(home))>32*32){navigation.moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1);return;}
  combat.tick(s,target,home);
 }
 private void begin(int action){combat.begin(action);}
 void startCast(int action){entityData.set(CAST,action);entityData.set(START,level().getGameTime());}
 void clearCast(){entityData.set(CAST,0);}
 void rotateMask(){entityData.set(MASK,(mask()+1)%4);}
 boolean safe(ServerLevel s,Vec3 at){return combat.safe(s,at);}
 private void reconcile(ServerLevel s,PostenEncounters.Snapshot state){PostenEncounterExecution.reconcile(this,s,state,home,arena,manual);}
 void configureCopy(boolean manual,UUID arena,UUID body,BlockPos home,int clone){this.manual=manual;modeChecked=true;this.arena=arena;this.body=body;this.home=home;this.clone=clone;getAttribute(Attributes.MAX_HEALTH).setBaseValue(PostenEncounters.COPY_HEALTH);entityData.set(MASK,clone);entityData.set(STAGE,1);}
 private void deliver(ServerLevel s,PostenEncounters journal){
  if(manual){discard();return;}
  var state=journal.snapshot(arena).orElseThrow();if(state.rewardsClaimed()){discard();return;}if(lastPlayer==null)return;
  var pin=BossRewardInbox.prepare(s.getServer(),"posten:"+arena,"posten",lastPlayer,0,s.getServer().overworld().getGameTime());if(pin==null)return;
  if(journal.claimRewards(arena,getUUID())){var player=s.getServer().getPlayerList().getPlayer(pin.recipient());if(player!=null)BossRewardInbox.reconcile(player);}discard();
 }
 @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);PostenSaveData.write(t,manual,arena,body,home,lastPlayer,clone,mask(),ending);}
 @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);var armor=getAttribute(Attributes.ARMOR);if(armor!=null&&armor.getBaseValue()==0D)armor.setBaseValue(6D);manual=PostenSaveData.manual(t);modeChecked=false;arena=PostenSaveData.arena(t);body=PostenSaveData.body(t);home=PostenSaveData.home(t);lastPlayer=PostenSaveData.winner(t);clone=PostenSaveData.copy(t);getAttribute(Attributes.MAX_HEALTH).setBaseValue(clone>=0?PostenEncounters.COPY_HEALTH:PostenEncounters.MAX_HEALTH);entityData.set(MASK,PostenSaveData.mask(t));entityData.set(STAGE,controller()?0:1);ending=PostenSaveData.ending(t);registered=false;}
}
