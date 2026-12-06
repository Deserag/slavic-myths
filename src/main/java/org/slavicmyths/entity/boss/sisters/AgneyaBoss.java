package org.slavicmyths.entity.boss.sisters;

import java.util.EnumSet;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Ground-bound Agneya with a telegraphed mace attack; no flight AI or natural spawn. */
public final class AgneyaBoss extends Monster {
    public static final int MACE_ATTACK_TICKS = 26;
    private static final EntityDataAccessor<Integer> ATTACK_STARTED = SynchedEntityData.defineId(AgneyaBoss.class, EntityDataSerializers.INT);
    private int swingTick = -1;
    private int cooldown, attackNumber;
    private static final EntityDataAccessor<Boolean> SHIELD_STRIKE=SynchedEntityData.defineId(AgneyaBoss.class,EntityDataSerializers.BOOLEAN);
    public boolean shieldStrike(){return entityData.get(SHIELD_STRIKE);}
    private final ServerBossEvent bossBar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.agneya"),
        org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.BLUE),BossEvent.BossBarOverlay.PROGRESS);
    @Override public void startSeenByPlayer(ServerPlayer player){super.startSeenByPlayer(player);bossBar.addPlayer(player);}
    @Override public void stopSeenByPlayer(ServerPlayer player){super.stopSeenByPlayer(player);bossBar.removePlayer(player);}
    @Override public void onRemovedFromLevel(){bossBar.removeAllPlayers();super.onRemovedFromLevel();}


    public AgneyaBoss(EntityType<? extends AgneyaBoss> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setHealth(getMaxHealth());
        setNoGravity(false);
    }

    @Override protected PathNavigation createNavigation(Level level) {
        return new GroundPathNavigation(this, level);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_STARTED, -100000);
        builder.define(SHIELD_STRIKE,false);
    }

    /** Elapsed ticks since the server started a real mace wind-up, interpolated for rendering. */
    public float attackPoseTicks(float partialTick) {
        float elapsed = (float)(level().getGameTime() - entityData.get(ATTACK_STARTED)) + Math.max(0F, Math.min(partialTick, 1F));
        return elapsed >= 0F && elapsed < MACE_ATTACK_TICKS ? elapsed : -1F;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 1200)
            .add(Attributes.MOVEMENT_SPEED, .27)
            .add(Attributes.ATTACK_DAMAGE, 14)
            .add(Attributes.ARMOR, 10)
            .add(Attributes.FOLLOW_RANGE, 32)
            .add(Attributes.KNOCKBACK_RESISTANCE, .65);
    }

    private double reachSq(LivingEntity target) {
        double reach = getBbWidth()*.5D + target.getBbWidth()*.5D + 1.65D;
        return reach*reach;
    }

    private void startMaceAttack() {
        if (swingTick >= 0 || cooldown > 0 || level().isClientSide) return;
        swingTick = 0;
        entityData.set(SHIELD_STRIKE,++attackNumber%3==0);
        playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), .65F, .8F);
        entityData.set(ATTACK_STARTED, (int)level().getGameTime());
        getNavigation().stop();
    }

    @Override public void aiStep() {
        super.aiStep();
        if(!level().isClientSide)bossBar.setProgress(Math.clamp(getHealth()/Math.max(1F,getMaxHealth()),0F,1F));
        if (level().isClientSide) return;
        if (cooldown > 0) --cooldown;
        if (swingTick >= 0) {
            if (swingTick == 14) {
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1F, .7F);
                if(level() instanceof net.minecraft.server.level.ServerLevel world){
                    var front=net.minecraft.world.phys.Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();
                    for(var target:world.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(3,1.5,3),p->org.slavicmyths.combat.CombatTargeting.canAttack(this,p,org.slavicmyths.combat.CombatTargeting.Context.AREA))){
                        var delta=target.position().subtract(position()).multiply(1,0,1);if(distanceToSqr(target)>reachSq(target)||delta.lengthSqr()<.001||delta.normalize().dot(front)<(shieldStrike()?.65:.25)||!getSensing().hasLineOfSight(target))continue;
                        if(target.hurt(damageSources().mobAttack(this),shieldStrike()?10F:(float)getAttributeValue(Attributes.ATTACK_DAMAGE))){if(shieldStrike()&&org.slavicmyths.combat.CombatTargeting.canControl(this,target))target.knockback(1.0,getX()-target.getX(),getZ()-target.getZ());playSound(shieldStrike()?SoundEvents.SHIELD_BLOCK:SoundEvents.PLAYER_ATTACK_STRONG,1F,.8F);}
                    }
                }
            }
            if (++swingTick >= MACE_ATTACK_TICKS) {
                swingTick = -1;
                cooldown = 15;
                entityData.set(SHIELD_STRIKE,false);
            }
        }
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new GroundMaceGoal());
        goalSelector.addGoal(5, new RandomStrollGoal(this, .75));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private final class GroundMaceGoal extends Goal {
        GroundMaceGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive() || !org.slavicmyths.combat.CombatTargeting.canAttack(AgneyaBoss.this,target,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE)) return;
            getLookControl().setLookAt(target, 30F, 30F);
            if (swingTick >= 0) {
                getNavigation().stop();
            } else if (distanceToSqr(target) > reachSq(target)||!getSensing().hasLineOfSight(target)) {
                getNavigation().moveTo(target, 1.05D);
            } else {
                getNavigation().stop();
                startMaceAttack();
            }
        }
    }
    @Override public float getMaxHealth() {
        return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        var health=getAttribute(Attributes.MAX_HEALTH);
        if(health!=null&&health.getBaseValue()==300D){
            float maximum=getMaxHealth(), current=getHealth();
            health.setBaseValue(1200D);
            setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(current,maximum,getMaxHealth()));
        }
    }}