package org.slavicmyths.entity.boss.nether.ritual;

import org.slavicmyths.netherboss.NetherBossCombat;
import org.slavicmyths.netherboss.NetherBossLedger;
import org.slavicmyths.netherboss.NetherBossRewards;
import org.slavicmyths.netherboss.NetherBossSounds;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Server-authoritative ritual boss with persisted attacks and owner-bound encounter rewards. */
public final class NetherSummonBoss extends Monster {
    public static final int MOROVA=0, TRIZNA=1;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COPIES=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRANSITION=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> AIM=SynchedEntityData.defineId(NetherSummonBoss.class,EntityDataSerializers.FLOAT);
    private final int kind;
    private final ServerBossEvent bossBar;
    private int actionTicks=0, actionCooldown=80;
    private boolean actionResolved;
    private final NetherBossCombat combat=new NetherBossCombat(this);
    private net.minecraft.world.phys.Vec3 attackAim=new net.minecraft.world.phys.Vec3(0,0,1);
    public int transitionTicks(){return entityData.get(TRANSITION);}
    public static net.minecraft.core.particles.DustParticleOptions plagueParticle(){return new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.32F,.44F,.31F),1.3F);}
    public int actionTicks(){return actionTicks;}
    public int actionFrame(){return entityData.get(FRAME);}
    public net.minecraft.world.phys.Vec3 attackDirection(){double angle=entityData.get(AIM);return new net.minecraft.world.phys.Vec3(Math.cos(angle),0,Math.sin(angle));}
    public boolean hasCopies(){return entityData.get(COPIES)>0;}
    public void showCopies(){entityData.set(COPIES,120);}
    public NetherSummonBoss(EntityType<? extends NetherSummonBoss> type,Level level,int kind){
        super(type,level);this.kind=kind;
        this.bossBar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable(kind==MOROVA?"entity.slavicmyths.morova_deva":"entity.slavicmyths.trizna_prince"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),kind==MOROVA?BossEvent.BossBarColor.GREEN:BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
        this.xpReward=kind==MOROVA?200:300;setHealth(getMaxHealth());
    }
    @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a){return a.equals(Attributes.MAX_HEALTH)?org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH)):super.getAttributeValue(a);}
    @Override public boolean canChangeDimensions(Level from,Level to){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    public void retainerDied(java.util.UUID id){combat.release(id);}
    public boolean isMorova(){return kind==MOROVA;}
    public int phase(){return entityData.get(PHASE);}
    public int action(){return entityData.get(ACTION);}
    public static AttributeSupplier.Builder attributes(boolean morova){
        return createMonsterAttributes().add(Attributes.MAX_HEALTH,morova?1600:2200)
            .add(Attributes.MOVEMENT_SPEED,morova?0.28:0.235)
            .add(Attributes.ATTACK_DAMAGE,morova?7:15)
            .add(Attributes.ARMOR,morova?10:18)
            .add(Attributes.KNOCKBACK_RESISTANCE,morova?0.45:0.8)
            .add(Attributes.FOLLOW_RANGE,36);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);builder.define(PHASE,1);builder.define(TRANSITION,0);builder.define(ACTION,0);builder.define(COPIES,0);builder.define(FRAME,0);builder.define(AIM,0F);
    }
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        // Scripted hits own damage; vanilla melee must never bypass the windup.
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public void startSeenByPlayer(ServerPlayer player){
        super.startSeenByPlayer(player);bossBar.addPlayer(player);
    }
    @Override public void stopSeenByPlayer(ServerPlayer player){
        super.stopSeenByPlayer(player);bossBar.removePlayer(player);
    }
    @Override public void tick(){
        super.tick();
        if(!level().isClientSide&&transitionTicks()>0)entityData.set(TRANSITION,transitionTicks()-1);
        if(level().isClientSide&&isAlive()&&action()!=0&&tickCount%3==0&&actionFrame()<=(action()==8?36:30)){
            var direction=attackDirection();int length=action()==3?12:action()==8?12:action()==9?6:0;
            for(int distance=2;distance<=length;distance+=2)for(int lane=-1;lane<=1;lane++){
                double spread=action()==3?distance*.7*lane:lane*.35;
                double x=getX()+direction.x*distance-direction.z*spread,z=getZ()+direction.z*distance+direction.x*spread;
                var dust=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(action()==3?.65F:1F,action()==3?.04F:.35F,.08F),1.2F);
                level().addParticle(dust,x,getY()+.2,z,0,.015,0);
            }
        }
        if(level().isClientSide&&isAlive()&&tickCount%8==0){
            for(int i=0;i<phase()*2;i++)level().addParticle(isMorova()?plagueParticle():ParticleTypes.FLAME,
                getX()+(random.nextDouble()-.5)*1.2,getY()+random.nextDouble()*.5,getZ()+(random.nextDouble()-.5)*1.2,0,.015,0);
        }
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(entityData.get(COPIES)>0)entityData.set(COPIES,entityData.get(COPIES)-1);
        combat.tick();
        bossBar.setProgress(Math.max(0,Math.min(1,getHealth()/getMaxHealth())));
        int next=isMorova()?(getHealth()>getMaxHealth()*.7?1:getHealth()>getMaxHealth()*.35?2:3)
                :(getHealth()>getMaxHealth()*.65?1:getHealth()>getMaxHealth()*.3?2:3);
        if(next!=phase()){
            entityData.set(TRANSITION,40);playSound(NetherBossSounds.cue(isMorova(),"phase"),1.2F,1F);
            if(level() instanceof ServerLevel world)world.sendParticles(isMorova()?plagueParticle():ParticleTypes.FLAME,getX(),getY()+1,getZ(),32,.8,.7,.8,.03);
        }
        entityData.set(PHASE,next);
        if(transitionTicks()>0&&actionTicks==0){getNavigation().stop();return;}
        if(actionTicks>0){
            getNavigation().stop();
            actionTicks--;entityData.set(FRAME,entityData.get(FRAME)+1);
            if(actionTicks==12&&!actionResolved){actionResolved=true;resolveAction();}
            if(actionTicks==0)entityData.set(ACTION,0);
            return;
        }
        if(actionCooldown>0){actionCooldown--;if(getTarget()!=null&&action()==0)getNavigation().moveTo(getTarget(),1.0);return;}
        LivingEntity victim=getTarget();
        if(victim==null||!victim.isAlive()||!canAttack(victim)){setTarget(null);actionCooldown=15;return;}
        if(distanceToSqr(victim)>144||!hasLineOfSight(victim)){getNavigation().moveTo(victim,1.15);actionCooldown=10;return;}
        getNavigation().stop();
        getLookControl().setLookAt(victim,30,30);
        entityData.set(ACTION,combat.choose());entityData.set(FRAME,0);
        attackAim=victim.position().subtract(position()).multiply(1,0,1).normalize();entityData.set(AIM,(float)Math.atan2(attackAim.z,attackAim.x));
        actionResolved=false;actionTicks=action()==NetherBossCombat.SPLIT?48:42;actionCooldown=next==3?44:next==2?60:80;
        playSound(NetherBossSounds.cue(isMorova(),"windup"),1.3F,1F);
    }
    private void resolveAction(){combat.resolve(action(),attackAim);}
    @Override protected void dropCustomDeathLoot(ServerLevel world,DamageSource source,boolean recent){super.dropCustomDeathLoot(world,source,recent);NetherBossRewards.grant(this,world,source);}
    @Override public void die(DamageSource source){combat.clear();bossBar.removeAllPlayers();super.die(source);endEncounter();}
    private void endEncounter(){
        if(level() instanceof ServerLevel world){String id=getPersistentData().getString("RiteEncounter");
            if(!id.isEmpty()){var ledger=NetherBossLedger.get(world);ledger.records.getCompound(id).putString("State","ENDED");ledger.flush(world);}}
    }
    @Override public void remove(RemovalReason reason){
        if(reason==RemovalReason.KILLED||reason==RemovalReason.DISCARDED){combat.clear();endEncounter();bossBar.removeAllPlayers();}
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("NetherBossPhase",phase());tag.putInt("BossTransition",transitionTicks());
        tag.putInt("NetherBossAction",action());tag.putInt("NetherBossActionTicks",actionTicks);
        tag.putInt("NetherBossCooldown",actionCooldown);tag.putBoolean("NetherBossResolved",actionResolved);
        tag.putInt("BossCopies",entityData.get(COPIES));tag.putInt("BossFrame",entityData.get(FRAME));
        tag.putDouble("AttackAimX",attackAim.x);tag.putDouble("AttackAimZ",attackAim.z);combat.save(tag);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==(isMorova()?1350D:1800D)){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(isMorova()?1600D:2200D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}var ar=getAttribute(Attributes.ARMOR);if(ar!=null&&ar.getBaseValue()==(isMorova()?8D:17D))ar.setBaseValue(isMorova()?10D:18D);var dmg=getAttribute(Attributes.ATTACK_DAMAGE);if(dmg!=null&&dmg.getBaseValue()==(isMorova()?6D:12D))dmg.setBaseValue(isMorova()?7D:15D);entityData.set(PHASE,Math.max(1,Math.min(3,tag.getInt("NetherBossPhase"))));
        entityData.set(TRANSITION,Math.clamp(tag.getInt("BossTransition"),0,40));
        actionTicks=Math.clamp(tag.getInt("NetherBossActionTicks"),0,48);
        actionCooldown=Math.clamp(tag.getInt("NetherBossCooldown"),0,80);actionResolved=tag.getBoolean("NetherBossResolved");
        entityData.set(ACTION,actionTicks>0?Math.clamp(tag.getInt("NetherBossAction"),0,12):0);
        entityData.set(COPIES,Math.clamp(tag.getInt("BossCopies"),0,120));entityData.set(FRAME,Math.clamp(tag.getInt("BossFrame"),0,48));
        attackAim=new net.minecraft.world.phys.Vec3(tag.getDouble("AttackAimX"),0,tag.getDouble("AttackAimZ")).normalize();entityData.set(AIM,(float)Math.atan2(attackAim.z,attackAim.x));combat.load(tag);
    }
    @Override protected SoundEvent getAmbientSound(){return NetherBossSounds.cue(isMorova(),"ambient");}
    @Override protected SoundEvent getHurtSound(DamageSource source){return NetherBossSounds.cue(isMorova(),"hurt");}
    @Override protected SoundEvent getDeathSound(){return NetherBossSounds.cue(isMorova(),"death");}
}
