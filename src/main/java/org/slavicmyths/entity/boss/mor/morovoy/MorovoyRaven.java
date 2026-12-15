package org.slavicmyths.entity.boss.mor.morovoy;

import org.slavicmyths.morovoy.MorovoyRavenContent;


import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Server-authoritative phase flight controller. No noclip, teleport recovery, chunk
 * tickets, permanent block edits, or dependence on client animation timing.
 */
public final class MorovoyRaven extends PathfinderMob {
    public static final int CIRCLE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.CIRCLE,HOVER=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.HOVER,PROJECTILE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.PROJECTILE,SUMMON=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.SUMMON,DIVE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.DIVE,RECOVER=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.RECOVER,BEAK=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.BEAK,CLAWS=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.CLAWS,WING=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.WING,PLAGUE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.PLAGUE;
    public static final int LANDING=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.LANDING,GROUND_IDLE=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.GROUND_IDLE,TAKEOFF=org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.TAKEOFF;
    private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(MorovoyRaven.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POSE_START = SynchedEntityData.defineId(MorovoyRaven.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BANK = SynchedEntityData.defineId(MorovoyRaven.class, EntityDataSerializers.FLOAT);
    private final ServerBossEvent bossBar = new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.morovoy_raven"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.GREEN), BossEvent.BossBarOverlay.PROGRESS);
    private BlockPos home;
    private UUID parent;
    private UUID staffOwner;
    private UUID staffTarget;
    private int phaseTicks, attackIndex, quietTicks, activeTicks, minionLife;
    private long nextAttack;
    private double orbitAngle;
    private Vec3 waypoint = Vec3.ZERO;
    private final RavenCombat combat = new RavenCombat(this);
    private final RavenFlight flight = new RavenFlight(this);

    public MorovoyRaven(EntityType<? extends MorovoyRaven> type, Level level) {
        super(type, level);
        setNoGravity(true);
        moveControl = new FlyingMoveControl(this, 24, true);
        xpReward = 0; // Rewards remain deliberately unbalanced/unimplemented (#392).
    }
    @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    public boolean minion() { return getType() == MorovoyRavenContent.MINION.get(); }
    public static AttributeSupplier.Builder attributes(boolean minion) { return org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyAttributes.raven(minion); }
    @Override protected PathNavigation createNavigation(Level world) {
        FlyingPathNavigation path = new FlyingPathNavigation(this, world);
        path.setCanFloat(true);
        path.setCanOpenDoors(false);
        return path;
    }
    @Override protected void registerGoals() { /* A single bounded flight scheduler owns movement. */ }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(POSE, CIRCLE);
        builder.define(POSE_START, 0);
        builder.define(BANK, 0F);
    }
    public int pose() { return entityData.get(POSE); }
    public float bank() { return entityData.get(BANK); }
    public float animationAge(float partial) { return Math.max(0F, tickCount + partial - entityData.get(POSE_START)); }
    public UUID parent() { return parent; }
    /** Player-aligned minion; boss minions keep their original independent AI. */
    public void attachStaff(ServerPlayer player, LivingEntity preferred, int slot) {
        staffOwner=player.getUUID();
        staffTarget=preferred==null?null:preferred.getUUID();
        parent=null;
        minionLife=20*30;
        nextAttack=player.serverLevel().getGameTime()+12+slot*6;
        setNoGravity(true);
        setHealth(getMaxHealth());
    }
    public boolean summonedBy(ServerPlayer player) {return staffOwner!=null&&staffOwner.equals(player.getUUID());}
    public void attach(MorovoyRaven boss, int slot) {
        parent = boss.getUUID();
        home = boss.home;
        minionLife = 20 * 75;
        nextAttack = level().getGameTime() + 35 + slot * 9;
        setHealth(getMaxHealth());
    }
    public void setArenaAnchor(BlockPos anchor) {
        if (anchor != null && home == null && !minion()) home = anchor.immutable();
    }
    private void pose(int next) {
        if (pose() == next) return;
        entityData.set(POSE, next);
        entityData.set(POSE_START, tickCount);
        phaseTicks = 0;
        combat.resetStrike();
    }
    boolean valid(LivingEntity target) { return org.slavicmyths.entity.boss.mor.morovoy.ai.RavenTargeting.valid(this,target); }
    @Override public boolean isAlliedTo(Entity other) {
        if(staffOwner!=null&&(staffOwner.equals(other.getUUID())||other instanceof MorovoyRaven bird&&staffOwner.equals(bird.staffOwner)))return true;
        if (other instanceof MorovoyRaven bird) return (minion() && parent != null && parent.equals(bird.getUUID())) || (!minion() && getUUID().equals(bird.parent)) || (parent != null && parent.equals(bird.parent));
        return super.isAlliedTo(other);
    }
    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (!minion()) bossBar.addPlayer(player);
    }
    @Override public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof ServerLevel world) || !isAlive()) return;
        if (isNoAi()) { setDeltaMovement(Vec3.ZERO); return; } // Isolated true-model QA, no fake AI motion.
        if (home == null && !minion()) home = blockPosition().immutable();
        if (minion()) { if(staffOwner!=null)tickStaffMinion(world);else tickMinion(world); return; }
        bossBar.setProgress(Math.max(0, Math.min(1, getHealth() / getMaxHealth())));
        activeTicks++;
        // Stock Minecraft wing foley only; original boss calls/death audio remain unapproved.
        if (pose() != LANDING && pose() != GROUND_IDLE && tickCount % 28 == 0) playSound(SoundEvents.PHANTOM_FLAP, 2.4F, .73F);
        org.slavicmyths.entity.boss.mor.morovoy.ai.RavenTargeting.refresh(this,world);
        LivingEntity target = getTarget();
        if (!valid(target)) {
            setTarget(null);
            quietTicks++;
            Vec3 landing = landingSpot(world);
            if (pose() == GROUND_IDLE) {
                setNoGravity(false);
                brake();
                return;
            }
            if (landing != null && (pose() == LANDING || quietTicks >= 120)) {
                if (pose() != LANDING) pose(LANDING);
                setNoGravity(false);
                Vec3 approach = new Vec3(landing.x, Math.max(landing.y + .3, getY() - .65), landing.z);
                steer(world, approach, .23);
                double horizontal = (getX() - landing.x) * (getX() - landing.x) + (getZ() - landing.z) * (getZ() - landing.z);
                if (horizontal < 4 && Math.abs(getY() - landing.y) < .65) {
                    setDeltaMovement(Vec3.ZERO);
                    pose(GROUND_IDLE);
                    playSound(SoundEvents.IRON_GOLEM_STEP, 3F, .65F);
                }
                return;
            }
            setNoGravity(true);
            pose(CIRCLE);
            if (home != null && quietTicks % 10 == 0) waypoint = Vec3.atCenterOf(home).add(0, 16, 0);
            steer(world, waypoint, .28);
            return;
        }
        quietTicks = 0;
        if (pose() == LANDING || pose() == GROUND_IDLE) {
            setNoGravity(true);
            pose(TAKEOFF);
            playSound(SoundEvents.PHANTOM_FLAP, 3.5F, .78F);
        }
        phaseTicks++;
        getLookControl().setLookAt(target, 22, 22);
        if (pose() == TAKEOFF) {
            Vec3 lift = Vec3.atCenterOf(home == null ? blockPosition() : home).add(0, 17, 0);
            steer(world, lift, .39);
            if (phaseTicks >= 35 && getY() > lift.y - 7) pose(CIRCLE);
            else if (phaseTicks >= 95) pose(CIRCLE); // bounded recovery if ceiling blocks ascent
            return;
        }
        if (pose() == CIRCLE || pose() == PLAGUE) {
            // Orbit is relative to the persisted arena anchor, not a moving player.
            Vec3 center = home == null ? position() : Vec3.atCenterOf(home);
            // A moving target must not outpace the actual bird: v = radius * angularSpeed.
            // Keep the phase continuous through pose switches and save/reload.
            orbitAngle = (orbitAngle + (pose() == PLAGUE ? .010 : .012)) % (Math.PI * 2);
            double theta = orbitAngle + (getUUID().getLeastSignificantBits() & 7) * .13;
            double radius = pose() == PLAGUE ? 38 : 23;
            waypoint = center.add(Math.cos(theta) * radius, 17 + Math.sin(theta * .75) * 4, Math.sin(theta) * radius);
            steer(world, waypoint, .42);
            if (pose() == PLAGUE && phaseTicks % 9 == 0) combat.placeMiasma(world, position().add(0, -8, 0), 4.8F, 200);
            // 720 ticks at .010 rad/tick is more than a full lap; 165 ticks was only a quarter circle.
            if (pose() == PLAGUE && phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(PLAGUE)) { pose(RECOVER); nextAttack = world.getGameTime() + org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.recoveryCooldown(PLAGUE); }
            else if (pose() == CIRCLE && world.getGameTime() >= nextAttack) pose(HOVER);
        } else if (pose() == HOVER) {
            steer(world, target.position().add(0, 14, 0), .25);
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(HOVER)) {
                pose(org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.attack(attackIndex++));
                if (pose() == DIVE) { waypoint = target.position().add(0, 1.3, 0); playSound(SoundEvents.PHANTOM_SWOOP, 3F, .72F); }
            }
        } else if (pose() == PROJECTILE) {
            brake();
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.release(PROJECTILE,phaseTicks)) combat.shoot(world, target);
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(PROJECTILE)) finishAttack(world, org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.recoveryCooldown(PROJECTILE));
        } else if (pose() == SUMMON) {
            brake();
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.release(SUMMON,phaseTicks)) { playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.6F, .8F); combat.summon(world); }
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(SUMMON)) finishAttack(world, org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.recoveryCooldown(SUMMON));
        } else if (pose() == DIVE) {
            if (phaseTicks < org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.DIVE_WINDUP) { brake(); waypoint = target.position().add(0, .9, 0); }
            else {
                steer(world, waypoint, .72);
                if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.DIVE_STRIKE_START && !combat.strikeDone() && getBoundingBox().inflate(.8, .6, .8).intersects(target.getBoundingBox())) combat.hit(target, 17, .6F);
            }
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.diveEnds(phaseTicks,()->horizontalCollision||verticalCollision)) {
                pose(combat.strikeDone() ? RECOVER : BEAK);
            }
        } else if (pose() == BEAK) {
            steer(world, target.position().add(0, 1.5, 0), .23);
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.release(BEAK,phaseTicks)) combat.hitCone(target, 3.4, .55, 13, .7F);
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(BEAK)) pose(CLAWS);
        } else if (pose() == CLAWS) {
            brake();
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.release(CLAWS,phaseTicks)) combat.hitCone(target, 3.7, .35, 15, .7F);
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(CLAWS)) finishAttack(world, org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.recoveryCooldown(CLAWS));
        } else if (pose() == WING) {
            brake();
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.wingWarning(phaseTicks)) combat.wingTelegraph(world);
            if (org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.release(WING,phaseTicks)) { playSound(SoundEvents.PHANTOM_FLAP, 3.4F, .66F); combat.wingSweep(world); }
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(WING)) finishAttack(world, org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.recoveryCooldown(WING));
        } else if (pose() == RECOVER) {
            Vec3 center = home == null ? position() : Vec3.atCenterOf(home).add(0, 14, 0);
            steer(world, center, .35);
            if (phaseTicks >= org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.duration(RECOVER)) pose(CIRCLE);
        }
    }
    private Vec3 landingSpot(ServerLevel world) { return flight.landingSpot(world); }
    BlockPos flightHome() { return home; }
    private void tickStaffMinion(ServerLevel world){RavenMinionAI.tickStaff(this,world);}
    private void tickMinion(ServerLevel world){RavenMinionAI.tickBoss(this,world);}
    UUID staffOwner(){return staffOwner;}
    UUID staffTarget(){return staffTarget;}
    void setStaffTarget(UUID value){staffTarget=value;}
    int decrementMinionLife(){return --minionLife;}
    long minionNextAttack(){return nextAttack;}
    void setMinionNextAttack(long value){nextAttack=value;}
    void steer(ServerLevel world, Vec3 goal, double speed) { flight.steer(world,goal,speed); }
    private void brake() { flight.brake(); }
    void applyFlightYaw(float yaw) { setYRot(yaw); yBodyRot = yHeadRot = yaw; }
    void setFlightBank(float value) { entityData.set(BANK,value); }
    private void finishAttack(ServerLevel world, int cooldown) { pose(RECOVER); nextAttack = world.getGameTime() + cooldown; }
    @Override public boolean removeWhenFarAway(double distance) { return minion(); }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected void dropAllDeathLoot(ServerLevel world, DamageSource source) { if (!minion() && staffOwner == null && parent == null) { spawnAtLocation(new net.minecraft.world.item.ItemStack(MorovoyRavenContent.FEATHER.get(), 2 + random.nextInt(2))); spawnAtLocation(new net.minecraft.world.item.ItemStack(MorovoyRavenContent.CORE.get())); } }
    @Override public void die(DamageSource cause) { boolean wasDead=dead;super.die(cause);if(!wasDead&&dead&&!minion()&&staffOwner==null&&parent==null)org.slavicmyths.content.runes.SoulRewards.nativeDeath(this,cause,4,false); bossBar.removeAllPlayers(); }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        new org.slavicmyths.entity.boss.mor.morovoy.persistence.RavenSaveData(home,parent,staffOwner,staffTarget,pose(),phaseTicks,attackIndex,minionLife,nextAttack,orbitAngle).write(tag);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if(!minion()){var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==1600D){float old=getHealth();hp.setBaseValue(org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules.BOSS_HP);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,1024D,getMaxHealth()));}}
        var saved=org.slavicmyths.entity.boss.mor.morovoy.persistence.RavenSaveData.read(tag);
        home=saved.home();parent=saved.parent();staffOwner=saved.staffOwner();staffTarget=saved.staffTarget();
        entityData.set(POSE,saved.pose());
        phaseTicks=saved.phaseTicks();
        // Align visible action timing with the restored server phase after a reload.
        entityData.set(POSE_START,tickCount-phaseTicks);
        attackIndex=saved.attackIndex();minionLife=saved.minionLife();
        nextAttack=saved.nextAttack();orbitAngle=saved.orbitAngle();
        if (!minion() && home != null) waypoint = Vec3.atCenterOf(home).add(0, 15, 0);
        if (!minion()) setNoGravity(pose() != GROUND_IDLE && pose() != LANDING);
    }
}
