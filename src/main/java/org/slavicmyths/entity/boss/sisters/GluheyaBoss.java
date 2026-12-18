package org.slavicmyths.entity.boss.sisters;

import org.slavicmyths.entity.boss.sisters.persistence.SistersPersistence;
import org.slavicmyths.entity.boss.sisters.effect.GluheyaBladeHunt;
import org.slavicmyths.entity.boss.sisters.rules.GluheyaAttackRules;
import org.slavicmyths.entity.boss.sisters.combat.GluheyaBellCombat;
import org.slavicmyths.entity.boss.sisters.effect.GluheyaSilenceField;

import org.slavicmyths.entity.boss.sisters.rules.SistersEntityAttributes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;

/**
 * Gluheya: optional high-level winter encounter.
 * Bell control (phase 1) -> short daggers and inescapable four-blade pull (phase 2).
 * Not registered for natural spawn or world generation; test spawn egg only.
 */
public final class GluheyaBoss extends Monster implements org.slavicmyths.entity.boss.targeting.LivingThreatBoss {
    public static final int IDLE=0, FAST_WAVE=1, LONG_BELL=2, SILENCE_RING=3, SILENCE_FIELD=4,
        BELL_STORM=5, SHIFT=6, COMBO=7, DAGGER_THROW=8, BACKSTAB=9, HUNT=10, PULL=11;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(GluheyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(GluheyaBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SECOND=SynchedEntityData.defineId(GluheyaBoss.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ORBIT=SynchedEntityData.defineId(GluheyaBoss.class,EntityDataSerializers.INT);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,
        Component.translatable("entity.slavicmyths.gluheya"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.BLUE),
        BossEvent.BossBarOverlay.PROGRESS);
    private final GluheyaBladeHunt bladeHunt=new GluheyaBladeHunt();
    private int cooldown=80,sequence,teleportCooldown=180,huntCooldown=200,fieldCooldown=100;
    private int comboHits=0;
    private final GluheyaSilenceField silenceField=new GluheyaSilenceField();
    private Vec3 stormCenter=Vec3.ZERO,lockedAim=Vec3.ZERO;
    private UUID pulledPlayer;



    public GluheyaBoss(EntityType<? extends GluheyaBoss> type,Level level) {
        super(type,level);
        setPersistenceRequired();
        setCustomName(Component.translatable("entity.slavicmyths.gluheya"));
        setCustomNameVisible(false);
        setHealth(getMaxHealth());
        xpReward=0;
    }

    public static AttributeSupplier.Builder attributes() {return SistersEntityAttributes.gluheyaBoss();}
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(ACTION,IDLE);b.define(FRAME,0);b.define(SECOND,false);b.define(ORBIT,0);
    }
    public int action(){return entityData.get(ACTION);}
    public int actionFrame(){return entityData.get(FRAME);}
    public boolean secondPhase(){return entityData.get(SECOND);}
    public int orbitBlades(){return entityData.get(ORBIT);}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}

    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new Pursue());
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,32));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public boolean canPursue(LivingEntity p){
        if(p==null||!p.isAlive()||p.level()!=level()||distanceToSqr(p)>48*48)return false;
        var context=p instanceof Player?org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE:org.slavicmyths.combat.CombatTargeting.Context.RETALIATION;
        return org.slavicmyths.combat.CombatTargeting.canAttack(this,p,context);
    }
    @Override public boolean validThreatTarget(LivingEntity p){return canPursue(p);}
    @Override public boolean acceptThreatTarget(LivingEntity p){if(!canPursue(p))return false;setTarget(p);return getTarget()==p;}
    @Override public boolean threatAttackLocked(){return action()!=IDLE;}
    private boolean valid(LivingEntity p){return canPursue(p);}
    private boolean damage(LivingEntity p,float amount){
        return valid(p)&&p.hurt(damageSources().mobAttack(this),amount);
    }
    private void debuff(LivingEntity p,int ticks,boolean dark){GluheyaBellCombat.debuff(p,ticks,dark);}
    private void nausea(LivingEntity p){GluheyaBellCombat.nausea(p);}
    private void faceAttack(Vec3 target){
        Vec3 delta=target.subtract(position());
        if(delta.horizontalDistanceSqr()<.001)return;
        float desired=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        float yaw=getYRot()+Mth.clamp(Mth.wrapDegrees(desired-getYRot()),-20F,20F);
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }
    private void start(int action,LivingEntity p){
        entityData.set(ACTION,action);entityData.set(FRAME,0);
        getNavigation().stop();
        if(p!=null){lockedAim=p.position();faceAttack(lockedAim);}
        if(action==HUNT){entityData.set(ORBIT,7);bladeHunt.clear();}
        if(action==BELL_STORM)stormCenter=lockedAim;
        if(action==COMBO)comboHits=0;
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.0F,.65F);
    }
    private void finish(){
        setInvisible(false);
        entityData.set(ACTION,IDLE);entityData.set(FRAME,0);entityData.set(ORBIT,0);
        cooldown=secondPhase()?20+random.nextInt(16):85+random.nextInt(40);
        pulledPlayer=null;
    }
    private int length(int action){return GluheyaAttackRules.length(action);}
    private void wave(ServerLevel world,LivingEntity p,float amount,double width,double reach,boolean strong){GluheyaBellCombat.wave(this,world,p,amount,width,reach,strong,()->lockedAim,this::valid,this::damage);}
    private void ring(ServerLevel world,Vec3 center,double radius,float damage){GluheyaBellCombat.ring(world,center,radius,damage,this::valid,this::damage);}
    private Vec3 bellLocation(int i){return GluheyaBellCombat.bellLocation(stormCenter,i);}
    private void storm(ServerLevel world,int frame){GluheyaBellCombat.storm(this,world,frame,()->stormCenter,this::valid,this::damage);}
    private boolean teleportNear(ServerLevel world,LivingEntity p,boolean back){return GluheyaBellCombat.teleportNear(this,world,p,back,random,this::valid);}
    private void launchBlade(ServerLevel world,LivingEntity target){bladeHunt.launch(this,world,target,this::valid);}
    private void updateShots(ServerLevel world){bladeHunt.tick(this,world,this::valid,this::damage,id->{pulledPlayer=id;entityData.set(ACTION,PULL);entityData.set(FRAME,0);entityData.set(ORBIT,0);},()->huntCooldown=800);}
    private void actionStep(ServerLevel world,LivingEntity p){
        int act=action(),f=actionFrame()+1;entityData.set(FRAME,f);
        switch(act){
            case FAST_WAVE->{if(f==17)wave(world,p,8,1.8,25,false);}
            case LONG_BELL->{if(f==1)playSound(SoundEvents.BELL_BLOCK,1.4F,.55F);
                if(f==40)wave(world,p,14,2.1,28,true);}
            case SILENCE_RING->{if(f==24)ring(world,position(),10,10);}
            case SILENCE_FIELD->{if(f==24){silenceField.begin(position());}}
            case BELL_STORM->{storm(world,f);if(f==1){setInvisible(true);}if(f==210)setInvisible(false);}
            case SHIFT->{if(f==1){entityData.set(SECOND,true);var a=getAttribute(Attributes.ARMOR);
                huntCooldown=0;
                if(a!=null)a.setBaseValue(10);var speed=getAttribute(Attributes.MOVEMENT_SPEED);
                if(speed!=null)speed.setBaseValue(.37);}
                if(f==30)playSound(SoundEvents.WITHER_SPAWN,1.4F,1.2F);}
            case COMBO->{if(f==16||f==26||f==38){
                if(p!=null&&distanceToSqr(p)<16&&hasLineOfSight(p)&&damage(p,f==38?7:4))comboHits++;
                if(f==38&&comboHits==3&&p!=null){p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0));
                    p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,120,0));}
            }}
            case DAGGER_THROW->{if(f==16||f==25)launchBlade(world,p);}
            case BACKSTAB->{if(f==16)teleportNear(world,p,true);
                if(f==31&&p!=null&&distanceToSqr(p)<21&&hasLineOfSight(p))damage(p,10);}
            case HUNT->{if(f>=20&&(f-20)%30==0&&f<=200&&p!=null){
                    launchBlade(world,p);entityData.set(ORBIT,Math.max(0,7-(f-20)/30-1));}}
            case PULL->{if(f==22&&pulledPlayer!=null){
                    var victim=world.getEntity(pulledPlayer);
                    if(victim instanceof LivingEntity v&&valid(v)){
                        // Once four blades lodge, there is no interruptible escape step.
                        Vec3 forward=getLookAngle().multiply(1,0,1).normalize();
                        Vec3 dest=position().add(forward.scale(2.4));
                        // Pull to the boss's ground level, including flying attackers; never teleport into a solid block.
                        for(int dy:new int[]{0,1,2,-1}){
                            Vec3 at=dest.add(0,dy,0);BlockPos feet=BlockPos.containing(at);
                            if(world.hasChunkAt(feet)&&world.getWorldBorder().isWithinBounds(feet)&&world.noCollision(v,v.getBoundingBox().move(at.subtract(v.position())))){
                                v.teleportTo(at.x,at.y,at.z);v.setDeltaMovement(Vec3.ZERO);break;
                            }
                        }
                    }}
                if(f==36&&pulledPlayer!=null){
                    var victim=world.getEntity(pulledPlayer);
                    if(victim instanceof LivingEntity v&&valid(v)&&distanceToSqr(v)<36){
                        damage(v,32);
                        bladeHunt.forget(v.getUUID());
                        world.sendParticles(ParticleTypes.SONIC_BOOM,v.getX(),v.getY()+1,v.getZ(),1,0,0,0,0);
                    }}}
            default->{}
        }
        if(f>=length(act))finish();
    }
    private void field(ServerLevel world){silenceField.tick(world,this::valid);}
    @Override public boolean hurt(DamageSource source,float amount){
        boolean hit=super.hurt(source,amount);
        if(hit&&source.getEntity() instanceof LivingEntity attacker&&valid(attacker)&&!secondPhase()){
            if(distanceToSqr(attacker)>100&&teleportCooldown>60)teleportCooldown=60;
        }
        return hit;
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(!(level() instanceof ServerLevel world)||!isAlive())return;
        bar.setProgress(Math.clamp(getHealth()/Math.max(1F,getMaxHealth()),0F,1F));
        updateShots(world);field(world);
        org.slavicmyths.entity.boss.targeting.BossThreat.selectLivingBoss(this);
        if(teleportCooldown>0)teleportCooldown--;
        if(huntCooldown>0)huntCooldown--;
        if(fieldCooldown>0)fieldCooldown--;
        LivingEntity p=valid(getTarget())?getTarget():null;
        if(!secondPhase()&&getHealth()<=getMaxHealth()*.5F&&action()!=SHIFT){
            setInvisible(false);start(SHIFT,p);return;
        }
        if(action()==PULL&&pulledPlayer!=null&&world.getEntity(pulledPlayer) instanceof LivingEntity pulled&&valid(pulled))p=pulled;
        if(action()!=IDLE){
            if(p!=null){
                boolean fixed=action()==FAST_WAVE||action()==LONG_BELL||action()==BELL_STORM;
                faceAttack(fixed?lockedAim:p.position());
                if(!fixed)getLookControl().setLookAt(p,30,30);
            }
            actionStep(world,p);return;
        }
        if(p==null)return;
        if(getNavigation().isDone()){faceAttack(p.position());getLookControl().setLookAt(p,30,30);}
        if(teleportCooldown<=0){
            teleportNear(world,p,secondPhase());
            teleportCooldown=secondPhase()?80+random.nextInt(40):200+random.nextInt(80);
        }
        if(cooldown>0){cooldown--;return;}
        double distance=distanceToSqr(p);
        if(!secondPhase()&&distance>28D*28D)return;
        if(secondPhase()&&distance>36D&&huntCooldown>0){
            if(distance<24D*24D&&hasLineOfSight(p))start(DAGGER_THROW,p);
            return;
        }
        if(!secondPhase()){
            int choice=sequence++%5;
            if(fieldCooldown<=0){start(SILENCE_FIELD,p);fieldCooldown=360;return;}
            start(phaseOneAttack(choice,distance),p);
        }else if(huntCooldown<=0){start(HUNT,p);huntCooldown=800;}
        else if(distance>16D||!hasLineOfSight(p)){
            start(sequence++%2==0?BACKSTAB:DAGGER_THROW,p);
        }else{start(switch(sequence++%4){case 0->COMBO;case 1->DAGGER_THROW;
            case 2->BACKSTAB;default->COMBO;},p);}
    }
    static int phaseOneAttack(int choice,double distanceSquared){return GluheyaAttackRules.phaseOneAttack(choice,distanceSquared);}
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);
        SistersPersistence.writeGluheya(tag,secondPhase(),huntCooldown);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);var balanceHp=getAttribute(Attributes.MAX_HEALTH);if(balanceHp!=null&&(balanceHp.getBaseValue()==1600D||balanceHp.getBaseValue()==1200D)){float previousHealth=getHealth(),previousMax=getMaxHealth();balanceHp.setBaseValue(1400);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(previousHealth,previousMax,getMaxHealth()));}
        boolean second=SistersPersistence.gluheyaSecond(tag);
        entityData.set(SECOND,second);
        var armor=getAttribute(Attributes.ARMOR);
        if(armor!=null)armor.setBaseValue(second?10:8);
        var speed=getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed!=null)speed.setBaseValue(second?.37:.28);
        huntCooldown=SistersPersistence.gluheyaHuntCooldown(tag);
        setInvisible(false);entityData.set(ACTION,IDLE);entityData.set(FRAME,0);entityData.set(ORBIT,0);
    }
    private final class Pursue extends Goal {
        Pursue(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse(){return valid(getTarget());}
        @Override public boolean canContinueToUse(){return canUse();}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            var target=getTarget();if(!valid(target))return;
            if(action()!=IDLE){getNavigation().stop();return;}
            double d=distanceToSqr(target);
            // Reposition around obstructions instead of holding the preferred
            // distance indefinitely while the target is hidden behind a wall.
            if(!hasLineOfSight(target)){
                if(getNavigation().isDone()||tickCount%10==0)getNavigation().moveTo(target,secondPhase()?1.23:.95);
                return;
            }
            if(secondPhase()){
                if(d>9){if(getNavigation().isDone()||tickCount%10==0)getNavigation().moveTo(target,1.23);}
                else getNavigation().stop();
            }else if(d<64){
                if(getNavigation().isDone()||tickCount%10==0){
                    Vec3 away=position().subtract(target.position()).multiply(1,0,1).normalize();
                    getNavigation().moveTo(getX()+away.x*8,getY(),getZ()+away.z*8,1.0);
                }
            }else if(d>324){
                if(getNavigation().isDone()||tickCount%10==0)getNavigation().moveTo(target,.95);
            }else getNavigation().stop();
        }
    }
}
