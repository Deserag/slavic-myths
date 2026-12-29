package org.slavicmyths.entity.boss.winter.captain;

import org.slavicmyths.winterboss.ShipCaptainCombat;
import org.slavicmyths.winterboss.ShipCaptainContent;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.registry.ModSounds;
import org.slavicmyths.wolf.WolfBleeding;

public final class ShipCaptain extends Monster {
    public static final float MAX_HP=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.MAX_HP, AXE_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.AXE_DAMAGE, DOUBLE_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.DOUBLE_DAMAGE, THROW_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.THROW_DAMAGE,
        SPIN_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.SPIN_DAMAGE, SLAM_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.SLAM_DAMAGE, VOLLEY_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.VOLLEY_DAMAGE, DASH_DAMAGE=org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.DASH_DAMAGE;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(ShipCaptain.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(ShipCaptain.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AXES=SynchedEntityData.defineId(ShipCaptain.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> AIM=SynchedEntityData.defineId(ShipCaptain.class,EntityDataSerializers.FLOAT);
    private final ShipCaptainCombat combat=new ShipCaptainCombat();
    private final java.util.Random selection=new java.util.Random();
    private final CaptainAttackExecution execution=new CaptainAttackExecution(this);
    private final ServerBossEvent bar;
    private boolean hadTarget;
    public ShipCaptain(EntityType<? extends ShipCaptain> type,Level level){
        super(type,level);xpReward=200;setHealth(getMaxHealth());
        bar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.ship_captain"),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
    }
    public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.captain(); }
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> attribute){return attribute.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(attribute)):super.getAttributeValue(attribute);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(FRAME,0);b.define(AXES,3);b.define(AIM,0F);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.75));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    public int action(){return entityData.get(ACTION);}
    public int actionFrame(){return entityData.get(FRAME);}
    public int axes(){return entityData.get(AXES);}
    public float attackYaw(){return entityData.get(AIM);}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public void startSeenByPlayer(ServerPlayer player){super.startSeenByPlayer(player);bar.addPlayer(player);}
    @Override public void stopSeenByPlayer(ServerPlayer player){super.stopSeenByPlayer(player);bar.removePlayer(player);}
    public boolean eligible(LivingEntity entity){return entity instanceof ServerPlayer p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!isAlliedTo(p)&&!p.isInvulnerable();}
    void cue(String key){if(key!=null)playSound(ModSounds.boss(key.startsWith("ship_captain.")?key:"ship_captain."+key),1.15F,1F);}
    @Override protected SoundEvent getAmbientSound(){return ModSounds.boss("ship_captain.ambient");}
    @Override protected SoundEvent getHurtSound(DamageSource source){return ModSounds.boss("ship_captain.hurt");}
    @Override protected SoundEvent getDeathSound(){return ModSounds.boss("ship_captain.death");}
    @Override public boolean canFreeze(){return false;}
    @Override public void tick(){
        super.tick();
        if(!level().isClientSide&&isAlive())bar.setProgress(getHealth()/getMaxHealth());
    }
    @Override protected void playStepSound(BlockPos pos,net.minecraft.world.level.block.state.BlockState state){playSound(ModSounds.boss("ship_captain.step"),.65F,.9F);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(!(level() instanceof ServerLevel world)||!isAlive())return;
        execution.tickAxes();
        var target=getTarget();boolean valid=target!=null&&eligible(target)&&distanceToSqr(target)<=32*32;
        if(valid&&!hadTarget)cue("aggro");hadTarget=valid;
        if(!valid&&target!=null)setTarget(null);
        for(var event:combat.tick())execution.resolve(world,event);
        var attack=combat.active();
        entityData.set(ACTION,attack==null?0:attack.ordinal()+1);
        entityData.set(FRAME,combat.frame());
        if(attack!=null){
            execution.tickActive(world,attack,combat,valid,target);
            return;
        }
        if(!valid){getNavigation().stop();return;}
        double distance=distanceTo(target);
        var next=combat.choose(distance,Integer.bitCount(axes()),hasLineOfSight(target),selection);
        if(next==null){if(distance>3.1)getNavigation().moveTo(target,1.0);else getNavigation().stop();return;}
        execution.aimAt(target);
        for(var event:combat.start(next,distance,Integer.bitCount(axes()),hasLineOfSight(target)))execution.resolve(world,event);
        entityData.set(ACTION,next.ordinal()+1);entityData.set(FRAME,0);getNavigation().stop();
    }
    void setAxes(int mask){entityData.set(AXES,mask);}
    void setAttackAim(float aim){entityData.set(AIM,aim);setYRot(aim);setYBodyRot(aim);}
    boolean projectileHit(ShipCaptainAxe axe,ServerPlayer p,boolean volley){return execution.projectileHit(axe,p,volley);}
    public Vec3 hand(int slot){return execution.hand(slot);}
    boolean ownsAxe(int slot,UUID id){return execution.ownsAxe(slot,id);}
    void returnAxe(int slot,UUID id){execution.returnAxe(slot,id);}
    @Override public void die(DamageSource source){bar.removeAllPlayers();combat.cancel();super.die(source);}
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);CreatureHealthBalance.mark(tag);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeCaptain(tag,combat);}
    @Override public void readAdditionalSaveData(CompoundTag tag){tag=CreatureHealthBalance.prepare(tag,MAX_HP,900,true);super.readAdditionalSaveData(tag);if(getAttribute(Attributes.MAX_HEALTH).getBaseValue()==2400D||getAttribute(Attributes.MAX_HEALTH).getBaseValue()==1800D||getAttribute(Attributes.MAX_HEALTH).getBaseValue()==1100D){float oldHealth=getHealth();float oldMax=getMaxHealth();getAttribute(Attributes.MAX_HEALTH).setBaseValue(MAX_HP);setHealth(CreatureHealthBalance.proportional(oldHealth,oldMax,getMaxHealth()));}getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(AXE_DAMAGE);combat.cancel();org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.readCaptain(tag,combat);entityData.set(ACTION,0);entityData.set(FRAME,0);entityData.set(AXES,3);}
}
