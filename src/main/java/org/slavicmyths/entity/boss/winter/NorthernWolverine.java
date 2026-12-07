package org.slavicmyths.entity.boss.winter;

import org.slavicmyths.wolverine.WolverineContent;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.trophy.TrophyHeads;

public final class NorthernWolverine extends Monster {
    public static final int IDLE=org.slavicmyths.entity.boss.winter.rules.WolverineRules.IDLE, CLAWS=org.slavicmyths.entity.boss.winter.rules.WolverineRules.CLAWS, BITE=org.slavicmyths.entity.boss.winter.rules.WolverineRules.BITE, SWEEP=org.slavicmyths.entity.boss.winter.rules.WolverineRules.SWEEP, SPIKES=org.slavicmyths.entity.boss.winter.rules.WolverineRules.SPIKES, BURROW=org.slavicmyths.entity.boss.winter.rules.WolverineRules.BURROW, GRIP=org.slavicmyths.entity.boss.winter.rules.WolverineRules.GRIP, ROAR=org.slavicmyths.entity.boss.winter.rules.WolverineRules.ROAR, RECOVERY=org.slavicmyths.entity.boss.winter.rules.WolverineRules.RECOVERY;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(NorthernWolverine.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(NorthernWolverine.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PHASE_TWO=SynchedEntityData.defineId(NorthernWolverine.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this, Component.translatable("entity.slavicmyths.northern_wolverine"),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
    private int attackCooldown=35,roarCooldown=120,buffTicks=0;
    private boolean hitA,hitB;
    private final WolverineCombat combat=new WolverineCombat(this);

    public NorthernWolverine(EntityType<? extends NorthernWolverine> type,Level level) {
        super(type,level);
        setPersistenceRequired();
        setHealth(getMaxHealth());
        xpReward=100;
    }
    public static AttributeSupplier.Builder attributes() { return org.slavicmyths.entity.boss.winter.rules.WinterBossAttributes.wolverine(); }
    /** Fixed axis-aligned envelope avoids collision changes when the boss turns. */
    @Override protected net.minecraft.world.phys.AABB makeBoundingBox(){
        double radius=2.25;
        return new net.minecraft.world.phys.AABB(getX()-radius,getY(),getZ()-radius,
            getX()+radius,getY()+2.8,getZ()+radius);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(ACTION,IDLE);builder.define(CLOCK,0);builder.define(PHASE_TWO,false);
    }
    public int action(){return entityData.get(ACTION);}
    public int actionTicks(){return Math.max(0,(int)level().getGameTime()-entityData.get(CLOCK));}
    public boolean phaseTwo(){return entityData.get(PHASE_TWO);}
    public boolean empowered(){return buffTicks>0;}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new MeleeAttackGoal(this,1.0,false));
        goalSelector.addGoal(6,new RandomStrollGoal(this,.7));
        goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,16));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    private void begin(int kind){
        entityData.set(ACTION,kind);
        entityData.set(CLOCK,(int)level().getGameTime());
        hitA=hitB=false;
        getNavigation().stop();
        playSound(kind==ROAR?SoundEvents.RAVAGER_ROAR:SoundEvents.POLAR_BEAR_WARNING,1.4F,kind==ROAR?.68F:.85F);
    }
    float strength(float amount){return org.slavicmyths.entity.boss.winter.rules.WolverineRules.strength(amount,buffTicks);}
    void roarCompleted(){buffTicks=200;roarCooldown=700;}
    private void animateCombat(){
        int age=actionTicks(),a=action();
        if(a==IDLE)return;
        if(a==CLAWS){if(age==11||age==21)combat.strike(10,3.7,.1F,.15F);}
        if(a==BITE&&age==16)combat.strike(15,3.3,.65F,.7F);
        if(a==SWEEP&&age==17)combat.strike(11,4.2,-.3F,.9F);
        if(a==SPIKES&&age==22)combat.strike(14,3.8,-.6F,.85F);
        if(a==GRIP&&age==20)combat.strike(18,2.9,.45F,1.25F);
        if(a==ROAR&&age==30)combat.roar();
        if(a==BURROW)combat.burrow(age);
        int duration=org.slavicmyths.entity.boss.winter.rules.WolverineRules.duration(a);
        if(age>=duration){
            entityData.set(ACTION,IDLE);
            attackCooldown=org.slavicmyths.entity.boss.winter.rules.WolverineRules.recovery(phaseTwo(),buffTicks);
        }
    }
    @Override public void tick(){
        super.tick();
        setBoundingBox(makeBoundingBox());
        if(level().isClientSide||!isAlive())return;
        bar.setProgress(getHealth()/getMaxHealth());
        if(!phaseTwo()&&org.slavicmyths.entity.boss.winter.rules.WolverineRules.phaseTwo(getHealth(),getMaxHealth())){entityData.set(PHASE_TWO,true);attackCooldown=35;playSound(SoundEvents.POLAR_BEAR_WARNING,2F,.6F);}
        if(buffTicks>0)buffTicks--;
        if(roarCooldown>0)roarCooldown--;
        if(attackCooldown>0)attackCooldown--;
        if(action()!=IDLE){getNavigation().stop();animateCombat();return;}
        LivingEntity target=getTarget();
        if(target==null||!target.isAlive())return;
        double distance=distanceTo(target);
        int selected=org.slavicmyths.entity.boss.winter.rules.WolverineRules.choose(this::phaseTwo,roarCooldown,attackCooldown,distance,random::nextInt);
        if(selected!=IDLE)begin(selected);
    }
    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity victim){return false;}
    @Override public void startSeenByPlayer(ServerPlayer player){super.startSeenByPlayer(player);bar.addPlayer(player);}
    @Override public void stopSeenByPlayer(ServerPlayer player){super.stopSeenByPlayer(player);bar.removePlayer(player);}
    @Override public void die(DamageSource source){
        if(!level().isClientSide&&getHealth()<=0)spawnAtLocation(TrophyHeads.ITEMS.get(TrophyHeads.Kind.NORTH_WOLVERINE).get());
        super.die(source);
        bar.removeAllPlayers();
    }
    @Override public void addAdditionalSaveData(CompoundTag data){super.addAdditionalSaveData(data);org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.writeWolverine(data,roarCooldown,buffTicks,attackCooldown,phaseTwo());}
    @Override public void readAdditionalSaveData(CompoundTag data){super.readAdditionalSaveData(data);var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==800D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(org.slavicmyths.entity.boss.winter.rules.WolverineRules.MAX_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}roarCooldown=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.wolverineRoar(data);buffTicks=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.wolverineBuff(data);attackCooldown=org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.wolverineAttack(data);entityData.set(PHASE_TWO,org.slavicmyths.entity.boss.winter.persistence.WinterBossSaveData.wolverinePhase(data)||org.slavicmyths.entity.boss.winter.rules.WolverineRules.phaseTwo(getHealth(),getMaxHealth()));entityData.set(ACTION,IDLE);}
}
