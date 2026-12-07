package org.slavicmyths.entity.boss.sisters;

import org.slavicmyths.entity.boss.sisters.rules.SistersEntityAttributes;
import org.slavicmyths.entity.boss.sisters.combat.LedeyaArchery;

import java.util.EnumSet;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class LedeyaBoss extends Monster {
    public enum Attack {
        SHOT(28), RAIN(49), RAPID(44);

        public final int duration;
        Attack(int duration) { this.duration = duration; }

        public float draw(float tick) {
            if (tick < 0 || tick >= duration) return 0;
            if (this == RAPID) {
                if (tick < 10) return tick / 10;
                if (tick >= 34) return Math.max(0, 1 - (tick - 34) / 8);
                return (tick - 10) % 6 / 6;
            }
            int release = this == RAIN ? 18 : 16;
            return tick < release ? tick / release : Math.max(0, 1 - (tick - release) / 8);
        }
    }

    private static final double RANGE = 24;
    private static final EntityDataAccessor<Integer> ATTACK_STARTED =
        SynchedEntityData.defineId(LedeyaBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_KIND =
        SynchedEntityData.defineId(LedeyaBoss.class, EntityDataSerializers.INT);
    private int cooldown, turns;
    private final ServerBossEvent bossBar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.ledeya"),
        org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.BLUE),BossEvent.BossBarOverlay.PROGRESS);
    @Override public void startSeenByPlayer(ServerPlayer player){super.startSeenByPlayer(player);bossBar.addPlayer(player);}
    @Override public void stopSeenByPlayer(ServerPlayer player){super.stopSeenByPlayer(player);bossBar.removePlayer(player);}
    @Override public void onRemovedFromLevel(){bossBar.removeAllPlayers();super.onRemovedFromLevel();}

    private Vec3 rainCenter;

    public LedeyaBoss(EntityType<? extends LedeyaBoss> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setHealth(getMaxHealth());
    }

    public static AttributeSupplier.Builder attributes() {return SistersEntityAttributes.ledeyaBoss();}

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_STARTED, -1);
        builder.define(ATTACK_KIND, Attack.SHOT.ordinal());
    }

    public Attack attack() { return Attack.values()[entityData.get(ATTACK_KIND)]; }

    public float attackTicks(float partialTick) {
        int start = entityData.get(ATTACK_STARTED);
        return start == -1 ? -1 : (int)level().getGameTime() - start + partialTick;
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new BowGoal());
        goalSelector.addGoal(5, new RandomStrollGoal(this, .75));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private boolean canShoot(LivingEntity target) {
        return target != null && target.isAlive() && org.slavicmyths.combat.CombatTargeting.canAttack(this,target,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE)
            && distanceToSqr(target) <= RANGE * RANGE
            && getSensing().hasLineOfSight(target);
    }

    private Arrow arrow(Vec3 origin,double damage,boolean tipped){return LedeyaArchery.arrow(this,origin,damage,tipped);}

    private void fireAt(LivingEntity target,boolean rapid){LedeyaArchery.fireAt(this,target,rapid);}

    private boolean clearColumn(Vec3 bottom,Vec3 top){return LedeyaArchery.clearColumn(this,bottom,top);}

    private void warnRain(ServerLevel world){LedeyaArchery.warnRain(world,rainCenter);}

    private void releaseRain(ServerLevel world){LedeyaArchery.releaseRain(this,world,()->rainCenter,this::getSoundSource);}

    @Override public void aiStep() {
        super.aiStep();
        if(!level().isClientSide)bossBar.setProgress(Math.clamp(getHealth()/Math.max(1F,getMaxHealth()),0F,1F));
        if (!(level() instanceof ServerLevel world)) return;
        if (cooldown > 0) cooldown--;
        int tick = (int)attackTicks(0);
        if (tick < 0) return;
        Attack attack = attack();
        LivingEntity target = getTarget();
        if (attack == Attack.RAIN && rainCenter != null && isAlive()) {
            if (tick < 33 && tick % 4 == 0) warnRain(world);
            if (tick == 18) {
                Vec3 origin = position().add(0, 3.55, 0);
                if (onGround() && canShoot(target) && clearColumn(origin, origin.add(0, 6, 0))) {
                    archery.fireSignals(this,world,origin);
                    playSound(SoundEvents.ARROW_SHOOT, 1F, .82F);
                } else rainCenter = null;
            }
            if (tick == 33 && archery.hasSignals()) releaseRain(world);
        } else if (isAlive() && onGround() && canShoot(target)) {
            if (attack == Attack.SHOT && tick == 16) fireAt(target, false);
            if (attack == Attack.RAPID && tick >= 10 && tick <= 34 && (tick - 10) % 6 == 0
                && distanceToSqr(target) >= 6 * 6 && distanceToSqr(target) <= 20 * 20) {
                fireAt(target, true);
            }
        }
        if (tick >= 33) clearSignals();
        if (tick >= attack.duration) finishAttack();
    }

    private final LedeyaArchery archery = new LedeyaArchery();

    private void clearSignals(){archery.clearSignals();}

    private void finishAttack() {
        clearSignals();
        entityData.set(ATTACK_STARTED, -1);
        rainCenter = null;
        cooldown = 24;
    }

    @Override protected SoundEvent getHurtSound(DamageSource damage) { return SoundEvents.GLASS_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GLASS_BREAK; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) {
        super.playStepSound(pos, state);
        playSound(SoundEvents.SNOW_STEP, .2F, .85F);
    }

    private final class BowGoal extends Goal {
        BowGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() {
            getNavigation().stop();
            if (attackTicks(0) >= 0) finishAttack();
        }
        @Override public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().setLookAt(target, 30, 30);
            if (attackTicks(0) >= 0) {
                getNavigation().stop();
            } else if (canShoot(target)) {
                if(distanceToSqr(target)<49&&cooldown>0){Vec3 away=position().subtract(target.position()).multiply(1,0,1).normalize();if(away.lengthSqr()>.01){Vec3 step=position().add(away.scale(4));if(level().hasChunkAt(BlockPos.containing(step))&&level().noCollision(LedeyaBoss.this,getBoundingBox().move(step.subtract(position()))))getNavigation().moveTo(step.x,step.y,step.z,1.3);else getNavigation().stop();}}else getNavigation().stop();
                if (cooldown == 0 && onGround()) {
                    Attack next = Attack.SHOT;
                    double rangeSq = distanceToSqr(target);
                    Vec3 floor = target.position().add(0, .15, 0);
                    if (++turns % 4 == 0 && rangeSq >= 6 * 6 && rangeSq <= 20 * 20) next = Attack.RAPID;
                    if (turns % 4 == 2 && rangeSq >= 6 * 6 && clearColumn(floor, floor.add(0, 8, 0))) {
                        next = Attack.RAIN;
                        rainCenter = floor;
                    }
                    entityData.set(ATTACK_KIND, next.ordinal());
                    entityData.set(ATTACK_STARTED, (int)level().getGameTime());
                    playSound(SoundEvents.CROSSBOW_LOADING_START.value(), .65F, 1.2F);
                }
            } else if (tickCount % 10 == 0) {
                getNavigation().moveTo(target, 1);
            }
        }
    }
    @Override public float getMaxHealth() {
        return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        var health=getAttribute(Attributes.MAX_HEALTH);
        if(health!=null&&health.getBaseValue()==240D){
            float maximum=getMaxHealth(), current=getHealth();
            health.setBaseValue(800D);
            setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(current,maximum,getMaxHealth()));
        }
    }}
