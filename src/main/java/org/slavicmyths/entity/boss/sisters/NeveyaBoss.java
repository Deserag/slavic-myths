package org.slavicmyths.entity.boss.sisters;

import org.slavicmyths.entity.boss.sisters.rules.SistersEntityAttributes;
import org.slavicmyths.entity.boss.sisters.combat.NeveyaCombat;

import org.slavicmyths.sisters.SistersContent;


import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.registry.ModEffects;

/** 2.5.2 Neveya — two phases, grounded and flight attacks, no natural spawn or rewards. */
public final class NeveyaBoss extends Monster {
    public static final int IDLE=0, COMBO=1, SWEEP=2, MARK=3, HARVEST=4, BOLT=5, CIRCLES=6, DASH=7, DIVE=8, VERDICT=9;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(NeveyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(NeveyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PHASE_TWO=SynchedEntityData.defineId(NeveyaBoss.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLYING=SynchedEntityData.defineId(NeveyaBoss.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.neveya"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.BLUE),BossEvent.BossBarOverlay.PROGRESS);
    private final NeveyaCombat combat=new NeveyaCombat();
    private int cooldown=36,sequence,verdictCooldown=480;
    private Vec3 markedCenter=Vec3.ZERO;
    private boolean transition;
    public NeveyaBoss(EntityType<? extends NeveyaBoss> type,Level level) {
        super(type,level);
        setPersistenceRequired();
        setCustomName(Component.translatable("entity.slavicmyths.neveya"));
        setCustomNameVisible(false);
        setHealth(getMaxHealth());
        xpReward=0;
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
        super.readAdditionalSaveData(tag);
        setCustomNameVisible(false);
    }
    public static AttributeSupplier.Builder attributes() {return SistersEntityAttributes.neveyaBoss();}
    @Override public float getMaxHealth() { return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);b.define(ACTION,IDLE);b.define(FRAME,0);b.define(PHASE_TWO,false);b.define(FLYING,false);
    }
    public int action(){return entityData.get(ACTION);}
    public int actionFrame(){return entityData.get(FRAME);}
    public boolean phaseTwo(){return entityData.get(PHASE_TWO);}
    public boolean flying(){return entityData.get(FLYING);}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new Pursue());
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,24));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    private boolean targetable(LivingEntity p){return p!=null&&p.isAlive()&&org.slavicmyths.combat.CombatTargeting.canAttack(this,p,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE); }
    private void start(int kind,LivingEntity target){
        combat.clear();markedCenter=target.position();
        entityData.set(ACTION,kind);entityData.set(FRAME,0);
        boolean air=kind==DASH||kind==DIVE;entityData.set(FLYING,air);setNoGravity(air);
        getNavigation().stop();setDeltaMovement(Vec3.ZERO);
        playSound(SoundEvents.WITHER_AMBIENT,.9F,1.28F);
    }
    private void finish(){
        entityData.set(ACTION,IDLE);entityData.set(FRAME,0);
        entityData.set(FLYING,false);setNoGravity(false);setDeltaMovement(Vec3.ZERO);
        cooldown=phaseTwo()?18:28;
        combat.clear();
    }
    private int duration(int act){return NeveyaCombat.duration(act);}
    private float hit(LivingEntity p,float amount,int maxHits){return combat.hit(this,p,amount,maxHits,this::targetable);}
    private boolean withinArc(LivingEntity p,double radius){return NeveyaCombat.withinArc(this,p,radius);}
    private void arc(ServerLevel world,float amount,double radius,int maxHits,boolean wither,boolean heal){combat.arc(this,world,amount,radius,maxHits,wither,heal,this::targetable);}
    private void circle(ServerLevel world,Vec3 center,double radius,float damage,int maxHits){combat.circle(this,world,center,radius,damage,maxHits,this::targetable);}
    private Vec3 minorCircle(int wave,int index){return NeveyaCombat.minorCircle(markedCenter,wave,index);}
    private void telegraph(ServerLevel world,Vec3 center,double radius){NeveyaCombat.telegraph(world,center,radius);}
    private void floatToward(LivingEntity target,int frame,boolean dive){NeveyaCombat.floatToward(this,target,frame,dive);}
    private void actionStep(ServerLevel world,LivingEntity target){
        int f=actionFrame()+1,act=action();entityData.set(FRAME,f);
        combat.execute(this,world,target,f,act,this::targetable,()->markedCenter);
        if(f>=duration(act))finish();
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(!(level() instanceof ServerLevel world)||!isAlive())return;
        bar.setProgress(Math.clamp(getHealth()/Math.max(1,getMaxHealth()),0,1));
        if(!phaseTwo()&&getHealth()<=getMaxHealth()*.5F){
            entityData.set(PHASE_TWO,true);transition=true;
            finish();cooldown=55;playSound(SoundEvents.WITHER_SPAWN,1.2F,.9F);
        }
        if(verdictCooldown>0)verdictCooldown--;
        LivingEntity p=targetable(getTarget())?getTarget():null;
        if(p==null){if(action()!=IDLE)finish();return;}
        if(action()!=IDLE){getNavigation().stop();actionStep(world,p);return;}
        getLookControl().setLookAt(p,30,25);
        if(transition){transition=false;return;}
        if(cooldown>0){cooldown--;return;}
        double distance=distanceToSqr(p);
        if(!getSensing().hasLineOfSight(p)){getNavigation().moveTo(p,1.2);return;}
        if(phaseTwo()&&verdictCooldown==0&&distance<650){
            start(VERDICT,p);verdictCooldown=600;return;
        }
        if(distance>250){start(BOLT,p);return;}
        if(distance>64){start(sequence++%2==0?DASH:BOLT,p);return;}
        int choice=sequence++%(phaseTwo()?7:5);
        int kind=phaseTwo()?switch(choice){
            case 0->COMBO;case 1->MARK;case 2->HARVEST;case 3->CIRCLES;
            case 4->DIVE;case 5->SWEEP;default->BOLT;
        }:switch(choice){
            case 0->COMBO;case 1->MARK;case 2->SWEEP;case 3->BOLT;default->DASH;
        };
        start(kind,p);
    }
    @Override public void knockback(double strength,double x,double z){
        if(action()==IDLE)super.knockback(strength,x,z);
    }
    private final class Pursue extends Goal{
        Pursue(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse(){return getTarget()!=null&&getTarget().isAlive();}
        @Override public boolean canContinueToUse(){return canUse();}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            LivingEntity p=getTarget();if(p==null)return;
            if(action()!=IDLE){getNavigation().stop();return;}
            if(distanceToSqr(p)>16)getNavigation().moveTo(p,phaseTwo()?1.24:1.02);
        }
    }
}
