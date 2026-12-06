package org.slavicmyths.entity.boss.sisters;

import org.slavicmyths.entity.boss.sisters.rules.SistersEntityAttributes;
import org.slavicmyths.entity.boss.sisters.combat.SisterPairCombat;
import org.slavicmyths.entity.boss.sisters.encounter.SisterSummons;
import org.slavicmyths.entity.boss.sisters.rules.SisterAttackRules;

import org.slavicmyths.sisters.SistersContent;
import org.slavicmyths.sisters.SistersLedger;
import org.slavicmyths.sisters.TryaseyaSounds;


import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.combat.CreatureHealthBalance;

/** First cooperative encounter. No ordinary health threshold phases; rage only on a recorded death. */
public final class SisterBoss extends Monster implements RangedAttackMob {
    public static final int IDLE=0,HEAVY=1,SLAM=2,WALL=3,PULL=4,SPIKES=5,FEVER=6,FLASH=7,SPIRITS=8,ZONE=9,EVADE=10;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(SisterBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(SisterBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RAGE=SynchedEntityData.defineId(SisterBoss.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar;
    private UUID encounter,partner;
    private int cooldown=70,attackNumber,actionLength;
    private boolean impactDone,deathRecorded;
    private Vec3 lockedTarget=Vec3.ZERO;

    public SisterBoss(EntityType<? extends SisterBoss> type,Level level) {
        super(type,level);
        if (isTryaseya()) {
            setNoGravity(true);
            moveControl = new FlyingMoveControl(this,20,true);
        } else {
            setNoGravity(false);
        }
        bar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.literal(isTryaseya()?"Трясея":"Гнетея"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),isTryaseya()?BossEvent.BossBarColor.PURPLE:BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
        xpReward=0; // Rewards intentionally deferred to a separate approved patch.
        setPersistenceRequired();
        setHealth(getMaxHealth());
    }
    @Override protected SoundEvent getAmbientSound() { return isTryaseya() ? TryaseyaSounds.AMBIENT.get() : super.getAmbientSound(); }
    @Override protected SoundEvent getHurtSound(DamageSource damage) { return isTryaseya() ? TryaseyaSounds.HURT.get() : super.getHurtSound(damage); }
    @Override protected SoundEvent getDeathSound() { return isTryaseya() ? TryaseyaSounds.DEATH.get() : super.getDeathSound(); }
    public boolean isTryaseya() { return getType()==SistersContent.TRYASEYA.get(); }
    public boolean enraged() { return entityData.get(RAGE); }
    public int action() { return entityData.get(ACTION); }
    public int actionFrame() { return entityData.get(FRAME); }
    public UUID encounterId() { return encounter; }
    public UUID partnerId() { return partner; }
    public void link(UUID encounterId,UUID partnerId) { encounter=encounterId;partner=partnerId; }
    @Override public float getMaxHealth() { return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)); }
    public static AttributeSupplier.Builder attributes(boolean tryaseya) {return SistersEntityAttributes.sisterBoss(tryaseya);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION,0);builder.define(FRAME,0);builder.define(RAGE,false);
    }
    @Override protected PathNavigation createNavigation(Level world) {
        if (isTryaseya()) {
            FlyingPathNavigation nav=new FlyingPathNavigation(this,world);
            nav.setCanFloat(true);return nav;
        }
        return super.createNavigation(world);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        if (isTryaseya()) goalSelector.addGoal(2,new RangedAttackGoal(this,1.12,42,20F));
        else goalSelector.addGoal(2,new MeleeAttackGoal(this,1.25,true));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,24));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true,p -> p instanceof Player player && player.isAlive() && !player.isCreative() && !player.isSpectator()));
    }
    @Override public void startSeenByPlayer(ServerPlayer player) {super.startSeenByPlayer(player);bar.addPlayer(player);}
    @Override public void stopSeenByPlayer(ServerPlayer player) {super.stopSeenByPlayer(player);bar.removePlayer(player);}
    @Override public boolean removeWhenFarAway(double distance) {return false;}

    private SisterBoss loadedPartner(ServerLevel world) {
        if (partner==null) return null;
        return world.getEntity(partner) instanceof SisterBoss sister && sister.isAlive() && encounter!=null && encounter.equals(sister.encounter) ? sister : null;
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel world) || !isAlive()) return;
        if (!isTryaseya() && isNoGravity()) setNoGravity(false);
        if (encounter!=null && !enraged() && SistersLedger.get(world).partnerDied(encounter,isTryaseya())) { entityData.set(RAGE,true); if (isTryaseya()) world.playSound(null,blockPosition(),TryaseyaSounds.ENRAGE.get(),SoundSource.HOSTILE,1.35F,.86F); }
        bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0,1));
        SisterBoss ally=loadedPartner(world);
        LivingEntity victim=valid(getTarget())?getTarget():null;
        if(victim==null&&ally!=null&&valid(ally.getTarget())){victim=ally.getTarget();setTarget(victim);}
        if (victim==null) { if (action()!=IDLE) resetAttack();return; }
        if (ally!=null && valid(ally.getTarget()) && distanceToSqr(ally.getTarget())<distanceToSqr(victim)) victim=ally.getTarget();
        if (action()!=IDLE) {
            getNavigation().stop();
            int frame=actionFrame()+1;
            entityData.set(FRAME,frame);
            telegraph(world,frame);
            if (!impactDone && frame==impactFrame()) { impactDone=true;resolve(world,victim,ally); if (isTryaseya()) world.playSound(null,blockPosition(),TryaseyaSounds.IMPACT.get(),SoundSource.HOSTILE,1.3F,.94F); }
            if (frame>=actionLength) { resetAttack();cooldown=enraged()?34:55; }
            return;
        }
        double d=distanceToSqr(victim);
        if (isTryaseya()) {
            // RangedAttackGoal owns approach/aiming; retreat at 12 blocks and
            // keep a preferred annulus of 12-20 blocks without melee pursuit.
            double horizontal=position().subtract(victim.position()).multiply(1,0,1).length();
            if (horizontal<12) {
                Vec3 away=position().subtract(victim.position()).multiply(1,0,1).normalize();
                if (away.lengthSqr()>.001) {
                    Vec3 retreat=position().add(away.scale(6));
                    if (world.hasChunkAt(BlockPos.containing(retreat))) getNavigation().moveTo(retreat.x,Math.max(victim.getY()+1.5,getY()),retreat.z,1.4);
                }
            } else if (horizontal<=20) getNavigation().stop();
        } else {
            // MeleeAttackGoal handles charging and melee hits.
            if (ally!=null && ally.isTryaseya() && valid(ally.getTarget()) && distanceToSqr(ally.getTarget())<900 && !(getLastHurtByMob()==victim)) setTarget(ally.getTarget());
        }
        if (cooldown>0) {cooldown--;return;}
        if (d>900 || !getSensing().hasLineOfSight(victim)) return;
        int next=SisterAttackRules.choose(this::isTryaseya,()->attackNumber++,()->ally!=null,()->ally.action(),d);
        begin(next,victim);
    }
    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity target){return action()==IDLE&&target instanceof LivingEntity living&&valid(living)&&super.doHurtTarget(target);}
    @Override public void performRangedAttack(LivingEntity target,float distanceFactor) {
        if (!isTryaseya() || !(level() instanceof ServerLevel world) || !target.isAlive() || action()!=IDLE || !clearSight(target)) return;
        SisterBolt bolt=SistersContent.BOLT.get().create(world);
        if (bolt==null) return;
        Vec3 start=lanternOrigin();
        Vec3 direction=target.getEyePosition().subtract(start).normalize();
        bolt.setPos(start.x,start.y,start.z);
        bolt.configure(this,(enraged()?9F:7F));
        bolt.shoot(direction.x,direction.y,direction.z,1.25F,1.2F);
        world.addFreshEntity(bolt);
    }
    private void begin(int next,LivingEntity victim) {
        entityData.set(ACTION,next);
        if (isTryaseya() && !level().isClientSide()) level().playSound(null,blockPosition(),TryaseyaSounds.CAST.get(),SoundSource.HOSTILE,1.2F,.94F);
        entityData.set(FRAME,0);
        lockedTarget=victim.position();
        impactDone=false;
        actionLength=SisterAttackRules.length(next);
        getNavigation().stop();
        getLookControl().setLookAt(victim,30,30);
    }
    private int impactFrame(){return SisterAttackRules.impactFrame(this::action);}
    private void resetAttack() {entityData.set(ACTION,IDLE);entityData.set(FRAME,0);actionLength=0;impactDone=false;}
    private void telegraph(ServerLevel world,int frame) {
        if (frame%6!=0 || frame>impactFrame()) return;
        Vector3f hue=isTryaseya()?new Vector3f(.55F,.19F,.78F):new Vector3f(.72F,.65F,.53F);
        world.sendParticles(new DustParticleOptions(hue,1.5F),getX(),getY()+Math.min(3,getBbHeight()*.55),getZ(),5,.7,.6,.7,.015);
        if (action()==WALL || action()==SPIKES || action()==ZONE) world.sendParticles(new DustParticleOptions(hue,1.1F),lockedTarget.x,lockedTarget.y+.07,lockedTarget.z,7,1.3,.02,1.3,.01);
    }
    private boolean clearSight(LivingEntity target){return SisterPairCombat.clearSight(this,target);}
    private boolean valid(LivingEntity p) {return p!=null && p!=this && !(p instanceof SisterBoss) && !(p instanceof FeverSpirit) && p.isAlive() && org.slavicmyths.combat.CombatTargeting.canAttack(this,p,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE); }
    private void resolve(ServerLevel world,LivingEntity target,SisterBoss ally){SisterPairCombat.resolve(this,world,target,ally,this::valid,()->lockedTarget);}
    private void createWall(ServerLevel world,LivingEntity target){SisterSummons.createWall(this,world,target);}
    /** Corresponds to the swinging modeled lantern attached to the right hand. */
    private Vec3 lanternOrigin(){return SisterPairCombat.lanternOrigin(this);}
    private void summonSpirits(ServerLevel world,LivingEntity target){SisterSummons.summonSpirits(this,world,target);}
    private void evadeMovement(ServerLevel world,LivingEntity target,SisterBoss ally){SisterPairCombat.evadeMovement(this,world,target,ally);}
    private void spectralEvasion(ServerLevel world,LivingEntity target,SisterBoss ally){SisterPairCombat.spectralEvasion(this,world,target,ally);}
    @Override public void die(DamageSource source) {
        if(!deathRecorded && level() instanceof ServerLevel world) {deathRecorded=true;SistersLedger.get(world).recordDeath(encounter,isTryaseya());}
        super.die(source);
        bar.removeAllPlayers();
    }
    @Override public void remove(RemovalReason reason) {if(reason==RemovalReason.KILLED||reason==RemovalReason.DISCARDED)bar.removeAllPlayers();super.remove(reason);}
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if(encounter!=null)tag.putUUID("SistersEncounter",encounter);
        if(partner!=null)tag.putUUID("SistersPartner",partner);
        tag.putBoolean("SistersRage",enraged());tag.putInt("SistersAction",action());tag.putInt("SistersFrame",actionFrame());
        tag.putInt("SistersLength",actionLength);tag.putInt("SistersCooldown",cooldown);tag.putInt("SistersCounter",attackNumber);
        tag.putBoolean("SistersHit",impactDone);tag.putBoolean("SistersDeath",deathRecorded);
        tag.putDouble("SistersTargetX",lockedTarget.x);tag.putDouble("SistersTargetY",lockedTarget.y);tag.putDouble("SistersTargetZ",lockedTarget.z);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // Migrate the former default balance without healing wounded bosses or
        // replacing custom maximum-health values from existing worlds.
        var healthAttribute = getAttribute(Attributes.MAX_HEALTH);
        double legacyBase = isTryaseya() ? 900D : 1400D;
        if (healthAttribute != null && healthAttribute.getBaseValue() == legacyBase) {
            float oldMaximum = getMaxHealth();
            float oldHealth = getHealth();
            healthAttribute.setBaseValue(isTryaseya() ? 800D : 1200D);
            setHealth(CreatureHealthBalance.proportional(oldHealth, oldMaximum, getMaxHealth()));
        }
        setNoGravity(isTryaseya());
        encounter=tag.hasUUID("SistersEncounter")?tag.getUUID("SistersEncounter"):null;
        partner=tag.hasUUID("SistersPartner")?tag.getUUID("SistersPartner"):null;
        entityData.set(RAGE,tag.getBoolean("SistersRage"));
        entityData.set(ACTION,Math.clamp(tag.getInt("SistersAction"),0,10));
        entityData.set(FRAME,Math.clamp(tag.getInt("SistersFrame"),0,54));
        actionLength=Math.clamp(tag.getInt("SistersLength"),0,54);
        cooldown=Math.clamp(tag.getInt("SistersCooldown"),0,200);
        attackNumber=Math.max(0,tag.getInt("SistersCounter"));impactDone=tag.getBoolean("SistersHit");deathRecorded=tag.getBoolean("SistersDeath");
        lockedTarget=new Vec3(tag.getDouble("SistersTargetX"),tag.getDouble("SistersTargetY"),tag.getDouble("SistersTargetZ"));
        if(action()==IDLE || actionLength==0)resetAttack();
    }
}
