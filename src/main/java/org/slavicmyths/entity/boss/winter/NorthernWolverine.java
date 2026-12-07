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
    private Vec3 burrowDestination=Vec3.ZERO;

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
    private float strength(float amount){return org.slavicmyths.entity.boss.winter.rules.WolverineRules.strength(amount,buffTicks);}
    private void strike(float amount,double reach,double arc,float knock){
        if(!(level() instanceof ServerLevel world))return;
        Vec3 facing=getLookAngle().multiply(1,0,1).normalize();
        for(LivingEntity victim:world.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(reach), e->e!=this&&e.isAlive()&&!(e instanceof Player p&&(p.isCreative()||p.isSpectator())))){
            Vec3 to=victim.position().subtract(position()).multiply(1,0,1);
            if(to.lengthSqr()>reach*reach||to.lengthSqr()<.001||facing.dot(to.normalize())<arc||!getSensing().hasLineOfSight(victim))continue;
            if(victim.hurt(damageSources().mobAttack(this),strength(amount))&&knock>0)victim.knockback(knock,getX()-victim.getX(),getZ()-victim.getZ());
        }
    }
    private void roar(){
        if(!(level() instanceof ServerLevel world))return;
        world.sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY()+1.4,getZ(),120,4.5,1.1,4.5,.18);
        for(Player p:world.getEntitiesOfClass(Player.class,getBoundingBox().inflate(12),e->!e.isCreative()&&!e.isSpectator())){
            double distance=Math.sqrt(distanceToSqr(p));
            if(distance>12||!getSensing().hasLineOfSight(p))continue;
            float damage=org.slavicmyths.entity.boss.winter.rules.WolverineRules.roarDamage(distance);
            p.hurt(damageSources().mobAttack(this),damage);
            if(distance<=6)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,distance<=3?70:60,1),this);
            else p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,distance<=9?80:40,0),this);
        }
        buffTicks=200;
        roarCooldown=700;
    }
    private void animateCombat(){
        int age=actionTicks(),a=action();
        if(a==IDLE)return;
        if(a==CLAWS){if(age==11||age==21)strike(10,3.7,.1F,.15F);}
        if(a==BITE&&age==16)strike(15,3.3,.65F,.7F);
        if(a==SWEEP&&age==17)strike(11,4.2,-.3F,.9F);
        if(a==SPIKES&&age==22)strike(14,3.8,-.6F,.85F);
        if(a==GRIP&&age==20)strike(18,2.9,.45F,1.25F);
        if(a==ROAR&&age==30)roar();
        if(a==BURROW){
            if(age==15&&getTarget()!=null)burrowDestination=getTarget().position();
            if(age==24&&level() instanceof ServerLevel world&&burrowDestination!=Vec3.ZERO){
                Vec3 target=burrowDestination;
                double phase=random.nextDouble()*Math.PI*2;
                for(int i=0;i<8;i++){
                    double angle=phase+i*Math.PI/4;
                    Vec3 landing=new Vec3(target.x+Math.cos(angle)*3.1,target.y,target.z+Math.sin(angle)*3.1);
                    net.minecraft.core.BlockPos feet=net.minecraft.core.BlockPos.containing(landing);
                    if(!world.hasChunkAt(feet)||!world.getWorldBorder().isWithinBounds(feet))continue;
                    if(!world.getBlockState(feet.below()).isSolid())continue;
                    if(!world.noCollision(this,getBoundingBox().move(landing.subtract(position()))))continue;
                    teleportTo(landing.x,landing.y,landing.z);
                    world.sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY()+.4,getZ(),70,1.6,.5,1.6,.08);
                    break;
                }
            }
            if(age==30)strike(15,3.6,-.2F,.8F);
        }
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
    @Override public void addAdditionalSaveData(CompoundTag data){super.addAdditionalSaveData(data);data.putInt("WolverineRoar",roarCooldown);data.putInt("WolverineBuff",buffTicks);data.putInt("WolverineAttack",attackCooldown);data.putBoolean("WolverinePhaseTwo",phaseTwo());}
    @Override public void readAdditionalSaveData(CompoundTag data){super.readAdditionalSaveData(data);var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==800D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(org.slavicmyths.entity.boss.winter.rules.WolverineRules.MAX_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}roarCooldown=Math.max(0,data.getInt("WolverineRoar"));buffTicks=Math.max(0,data.getInt("WolverineBuff"));attackCooldown=Math.max(0,data.getInt("WolverineAttack"));entityData.set(PHASE_TWO,data.getBoolean("WolverinePhaseTwo")||org.slavicmyths.entity.boss.winter.rules.WolverineRules.phaseTwo(getHealth(),getMaxHealth()));entityData.set(ACTION,IDLE);}
}
