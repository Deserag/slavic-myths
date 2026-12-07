package org.slavicmyths.entity.boss.hunt;
import org.slavicmyths.hunt.HuntTarget;
import org.slavicmyths.hunt.ElementRules;
import org.slavicmyths.hunt.DashFacing;
import org.slavicmyths.entity.projectile.hunt.EmberClump;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.core.particles.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.*;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.Difficulty;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.hunt.ElementRules.State;
/** Two additional move sets on the existing HuntMob owner, anchor, boss bar and encounter lifecycle. */
public final class ElementHuntMob extends HuntMob {
 private static final EntityDataAccessor<Integer> MOVE=SynchedEntityData.defineId(ElementHuntMob.class,EntityDataSerializers.INT),SINCE=SynchedEntityData.defineId(ElementHuntMob.class,EntityDataSerializers.INT);
 private final ElementHuntHazards hazards=new ElementHuntHazards(this);private final ElementHuntCombat combat=new ElementHuntCombat(this,hazards);
 public ElementHuntMob(EntityType<? extends ElementHuntMob> t,Level w){super(t,w);xpReward=60;setNoGravity(serpent());}
 @Override protected boolean showsHuntBar(){return morState()==0?super.showsHuntBar():morState()==2&&!mor.hidesBar();}
 public boolean serpent(){return getType()==ModEntities.FIRE_SERPENT.get();}
 @Override public HuntTarget huntTarget(){return serpent()?HuntTarget.FIRE_SERPENT:HuntTarget.PODVEY;}
 @Override public boolean oven(){return false;}
 public static AttributeSupplier.Builder attributes(boolean fire){AttributeSupplier.Builder a=createMobAttributes().add(Attributes.MAX_HEALTH,fire?200:160).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.MOVEMENT_SPEED,fire?.24:.29).add(Attributes.ARMOR,fire?5:4).add(Attributes.KNOCKBACK_RESISTANCE,fire?.35:.75).add(Attributes.FOLLOW_RANGE,fire?40:38);return fire?a.add(Attributes.FLYING_SPEED,.34):a;}
 @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(MOVE,0);builder.define(SINCE,0);}
 public State move(){return State.values()[entityData.get(MOVE)];}public float moveElapsed(float partial){return Math.max(0,(int)level().getGameTime()-entityData.get(SINCE)+partial);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new org.slavicmyths.mor.MorGoal(this));goalSelector.addGoal(1,new FloatGoal(this));goalSelector.addGoal(1,new Fight());goalSelector.addGoal(5,new LookAtPlayerGoal(this,Player.class,16));goalSelector.addGoal(6,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<Player>(this,Player.class,true).setUnseenMemoryTicks(220));}
 @Override public boolean causeFallDamage(float distance,float multiplier,net.minecraft.world.damagesource.DamageSource source){return false;}
 @Override public void travel(Vec3 input){if(!serpent()){super.travel(input);return;}if(isEffectiveAi()){move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().scale(.88));}else super.travel(input);calculateEntityAnimation(false);}
 @Override protected void playStepSound(BlockPos p,net.minecraft.world.level.block.state.BlockState b){}
 @Override protected SoundEvent getAmbientSound(){return morState()!=0?null:serpent()?SoundEvents.BLAZE_AMBIENT:SoundEvents.PHANTOM_FLAP;}
 @Override protected SoundEvent getHurtSound(DamageSource d){return serpent()?SoundEvents.BLAZE_HURT:SoundEvents.PHANTOM_HURT;}
 @Override protected SoundEvent getDeathSound(){return serpent()?SoundEvents.BLAZE_DEATH:SoundEvents.PHANTOM_DEATH;}
 @Override public float getVoicePitch(){return morState()!=0?.8F:serpent()?.7F:.6F;}
 @Override public boolean wetRain(){return level().isRainingAt(blockPosition());}
 void cue(SoundEvent s){playSound(s,.8F,serpent()?.75F:.6F);}
 void syncMove(State s){entityData.set(MOVE,s.ordinal());resetMoveStart();}
 void resetMoveStart(){entityData.set(SINCE,(int)level().getGameTime());}
 boolean valid(LivingEntity p){return p.isAlive()&&!(p instanceof Player&&(((Player)p).isCreative()||p.isSpectator()));}
 List<Player> players(double radius){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius),p->valid(p)&&distanceTo(p)<=radius&&getSensing().hasLineOfSight(p));}
 void hazardParticles(net.minecraft.core.particles.ParticleOptions particle,int count){particles(particle,count);}
 void ring(Vec3 p,double radius,boolean fire,int count){ServerLevel w=(ServerLevel)level();for(int i=0;i<count;i++){double a=i*Math.PI*2/count;w.sendParticles(fire?ParticleTypes.FLAME:ParticleTypes.CLOUD,p.x+Math.cos(a)*radius,p.y+.15,p.z+Math.sin(a)*radius,1,0,0,0,.01);}}
 float fireDamage(float d){return ElementRules.fireDamage(d,wetRain());}
 void fireHit(Player p,float d,int burn,float push){if(p.hurt(org.slavicmyths.combat.MythDamageSources.caused("fire_serpent",this),fireDamage(d))){int duration=dampFire(p,ElementRules.ignite(burn,wetRain()));p.setRemainingFireTicks(Math.max(p.getRemainingFireTicks(),duration));}Vec3 v=p.position().subtract(position()).multiply(1,0,1).normalize();p.knockback(push,-v.x,-v.z);}
 @Override public void tick(){super.tick();if(level().isClientSide)return;setNoGravity(serpent());if(morState()!=0)return;if(!isAlive()){if(serpent())setDeltaMovement(getDeltaMovement().add(0,-.04,0));return;}
  if(serpent()&&isInWater()){if(tickCount%20==0)hurt(damageSources().drown(),4);if(move()!=State.WATER_STUN){combat.waterStun();}}
  hazards.tick();
  if(!serpent()&&tickCount%(level().isThundering()?5:6)==0){ServerLevel w=(ServerLevel)level();w.sendParticles(ParticleTypes.CLOUD,getX(),getY()+.6,getZ(),2,.65,.5,.65,.03);ParticleOptions debris=level().getBiome(blockPosition()).value().getPrecipitationAt(blockPosition())==net.minecraft.world.level.biome.Biome.Precipitation.SNOW?ParticleTypes.ITEM_SNOWBALL:new BlockParticleOption(ParticleTypes.BLOCK,level().getBlockState(blockPosition().below()));w.sendParticles(debris,getX(),getY()+1,getZ(),1,.5,.6,.5,.02);}
 }
 private final class Fight extends Goal {
  Fight(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean requiresUpdateEveryTick(){return true;}
  @Override public boolean canUse(){return morState()==0&&isAlive();}
  @Override public boolean canContinueToUse(){return canUse();}
  @Override public void tick(){combat.tick();}
 }
 @Override public void die(DamageSource d){
  // A combat copy has no kill score, vanilla kill statistic, quest callback, loot or XP.
  // Avoid LivingEntity.die entirely: cancelling only loot events would still award kills.
  if(morClone()){if(dead)return;dead=true;setHealth(0);mor.cleanup();cue(SoundEvents.FIRE_EXTINGUISH);getNavigation().stop();setDeltaMovement(Vec3.ZERO);setPose(Pose.DYING);if(!level().isClientSide)level().broadcastEntityEvent(this,(byte)3);return;}
  boolean before=dead;super.die(d);if(!before&&dead&&!level().isClientSide){cue(serpent()?SoundEvents.FIRE_EXTINGUISH:SoundEvents.ELYTRA_FLYING);if(d.getEntity() instanceof Player)org.slavicmyths.content.accessories.FolkAccessoryItem.award((LivingEntity)d.getEntity(),serpent()?"fire_in_the_sky":"catch_the_wind");}
 }
 @Override protected void tickDeath(){if(!morClone()){super.tickDeath();return;}deathTime++;if(deathTime>=10&&!level().isClientSide){((ServerLevel)level()).sendParticles(org.slavicmyths.mor.MorContent.SPARK.get(),getX(),getY()+.5,getZ(),8,.4,.3,.4,.01);remove(RemovalReason.KILLED);}}
 @Override public void setCustomName(net.minecraft.network.chat.Component name){if(morClone()&&name!=null)return;super.setCustomName(name);}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);combat.write(n);n.putLong("CopiesUntil",hazards.copiesUntil());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);combat.read(n);hazards.restoreCopies(n.getLong("CopiesUntil"));combat.state(serpent()?State.ORBIT:State.HUNT);getAttribute(Attributes.MAX_HEALTH).setBaseValue(serpent()?200:160);getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(serpent()?.24:.29);getAttribute(Attributes.ARMOR).setBaseValue(serpent()?5:4);getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(serpent()?.35:.75);getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(serpent()?40:38);if(morClone()){getAttribute(Attributes.MAX_HEALTH).setBaseValue(30);setHealth(Math.min(getHealth(),30));}}
 // HuntMob's original load resets base serpent attributes after shared spirit load.
 @Override protected net.minecraft.network.chat.Component getTypeName(){return morState()!=0?net.minecraft.network.chat.Component.translatable("entity.slavicmyths.mor_fire_serpent"):super.getTypeName();}
 private static int dampFire(LivingEntity e,int ticks){var holder=e.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FIRE_PROTECTION);int level=net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(holder,e);return level>0?ticks-Mth.floor(ticks*level*.15F):ticks;}
}
