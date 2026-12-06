package org.slavicmyths.entity.boss.sisters;

import org.slavicmyths.entity.boss.sisters.rules.SistersEntityAttributes;
import org.slavicmyths.entity.boss.sisters.ai.SistersAttackSelection;
import org.slavicmyths.entity.boss.sisters.combat.LomeyaCombat;

import org.slavicmyths.sisters.FractureHooks;


import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;

/** Version 2.5.1 boss. Separate real attack windows and phase-II two-handed warhammer. */
public final class LomeyaBoss extends Monster {
    public static final int IDLE=0, COMBO=1, GRAB=2, SLAM=3, GIANT_WINDUP=4, GIANT_STRIKE=5;
    private static final EntityDataAccessor<Integer> MOVE=SynchedEntityData.defineId(LomeyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(LomeyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PHASE_TWO=SynchedEntityData.defineId(LomeyaBoss.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bossBar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.lomeya"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
    private final LomeyaCombat combat=new LomeyaCombat();
    private int cooldown=35, cycle;
    private Vec3 lockedPosition=Vec3.ZERO;

    public LomeyaBoss(EntityType<? extends LomeyaBoss> type,Level level) {
        super(type,level);
        setPersistenceRequired();
        setCustomName(Component.translatable("entity.slavicmyths.lomeya"));
        setCustomNameVisible(false);
        xpReward=0;
        setHealth(getMaxHealth());
    }
    @Override public float getMaxHealth() {
        return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.readAdditionalSaveData(tag);
        setCustomNameVisible(false);
    }
    public static AttributeSupplier.Builder attributes() {return SistersEntityAttributes.lomeyaBoss();}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(MOVE,IDLE);b.define(FRAME,0);b.define(PHASE_TWO,false);
    }
    public int action() { return entityData.get(MOVE); }
    public int actionFrame() { return entityData.get(FRAME); }
    public boolean phaseTwo() { return entityData.get(PHASE_TWO); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossBar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossBar.removePlayer(p); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new HuntGoal());
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,24));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    private boolean canHit(LivingEntity p) { return p != null && p.isAlive() && org.slavicmyths.combat.CombatTargeting.canAttack(this,p,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE); }
    private void begin(int action,LivingEntity target) {
        combat.clear();
        Vec3 forward=Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();
        lockedPosition=position().add(forward.scale(3.2));
        entityData.set(MOVE,action);entityData.set(FRAME,0);
        getNavigation().stop();
    }
    private int duration(int action){return LomeyaCombat.duration(action);}
    private void damage(LivingEntity p,float amount,boolean fracture){combat.damage(this,p,amount,fracture,this::canHit);}
    private boolean forward(LivingEntity p,double reach){return LomeyaCombat.forward(this,p,reach);}
    private void sweep(ServerLevel world,float amount,double radius){combat.sweep(this,world,amount,radius,this::canHit);}
    private void area(ServerLevel world,float amount,double radius){combat.area(this,world,amount,radius,this::canHit,()->lockedPosition);}
    private void updateMove(ServerLevel world,LivingEntity target) {
        int frame=actionFrame()+1,action=action();
        entityData.set(FRAME,frame);
        combat.execute(this,world,target,frame,action,this::canHit,()->lockedPosition);
        if(frame>=duration(action)) {
            entityData.set(MOVE,IDLE);entityData.set(FRAME,0);
            cooldown=phaseTwo()?27:22;
        }
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel world) || !isAlive()) return;
        bossBar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0,1));
        if (!phaseTwo() && getHealth()<=getMaxHealth()*.5F) {
            entityData.set(PHASE_TWO,true);
            entityData.set(MOVE,IDLE);entityData.set(FRAME,0);
            cooldown=45;
            combat.clear();
            playSound(SoundEvents.IRON_GOLEM_REPAIR,1.5F,.55F);
        }
        LivingEntity target=canHit(getTarget())?getTarget():null;
        if (target==null) { if(action()!=IDLE) {entityData.set(MOVE,IDLE);entityData.set(FRAME,0);} return; }
        getLookControl().setLookAt(target,25,25);
        if(action()!=IDLE) {getNavigation().stop();updateMove(world,target);return;}
        if(cooldown>0) {cooldown--;return;}
        if(distanceToSqr(target)>50) {getNavigation().moveTo(target,phaseTwo()?1.02:1.1);return;}
        int choice=cycle++%3;
        double reach=distanceToSqr(target);if(Math.abs(target.getY()-getY())>3||!getSensing().hasLineOfSight(target)){getNavigation().moveTo(target,1.1);return;}if(reach>25&&!phaseTwo()){getNavigation().moveTo(target,1.1);return;}begin(SistersAttackSelection.lomeya(phaseTwo(),choice,reach),target);
    }
    private final class HuntGoal extends Goal {
        HuntGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse() {return getTarget()!=null && getTarget().isAlive();}
        @Override public boolean canContinueToUse() {return canUse();}
        @Override public boolean requiresUpdateEveryTick() {return true;}
        @Override public void tick() {
            LivingEntity target=getTarget();
            if(target!=null && action()==IDLE && distanceToSqr(target)>25)
                getNavigation().moveTo(target,1.0);
        }
    }
}
