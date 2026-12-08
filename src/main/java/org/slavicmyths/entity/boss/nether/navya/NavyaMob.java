package org.slavicmyths.entity.boss.nether.navya;

import org.slavicmyths.combat.NativeBiomeCombatIntent;
import org.slavicmyths.combat.CombatTargeting.Intent;
import org.slavicmyths.navya.NavyaContent;
import org.slavicmyths.navya.NavyaSounds;
import org.slavicmyths.navya.NavyaTiming;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.navya.NavyaContent.Kind;

/** Shared protocol, distinct attack selection and movement for each inhabitant. */
public final class NavyaMob extends PathfinderMob implements NativeBiomeCombatIntent {
    @Override public Intent biomeCombatIntent() {
        return kind==Kind.WISP?Intent.PEACEFUL:Intent.HOSTILE;
    }

    public enum Action { IDLE,MELEE,SHOT,ROOTS,DASH,THROW,SUMMON,PHASE }
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(NavyaMob.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(NavyaMob.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> SECOND=SynchedEntityData.defineId(NavyaMob.class,EntityDataSerializers.BOOLEAN);
    public final Kind kind;
    private final NavyaCombatSchedule schedule=new NavyaCombatSchedule(this);
    private final NavyaAttackExecution combat=new NavyaAttackExecution(this);
    private final NavyaSummons summons=new NavyaSummons(this);
    private BlockPos home;
    private final ServerBossEvent bossbar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,net.minecraft.network.chat.Component.translatable("entity.slavicmyths.grove_guardian"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
    public NavyaMob(EntityType<? extends NavyaMob> type,Level world,Kind kind) {
        super(type,world);this.kind=kind;xpReward=kind==Kind.GUARDIAN?50:kind==Kind.WISP?0:12;
        if(flying()) { setNoGravity(true);moveControl=new FlyingMoveControl(this,20,true);navigation=new FlyingPathNavigation(this,world); }
    }
    public static AttributeSupplier.Builder attributes(Kind kind) {return org.slavicmyths.entity.boss.nether.rules.NetherEntityAttributes.navya(kind);}
    public boolean flying() { return kind==Kind.NAVKA || kind==Kind.WISP; }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new CombatGoal());
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,10));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    // registerGoals is called by Mob's constructor, before our kind is assigned.
    @Override public void setTarget(LivingEntity target) { super.setTarget(kind==Kind.WISP?null:target); }
    @Override public boolean canAttack(LivingEntity target) { return kind!=Kind.WISP && !(target instanceof NavyaMob)
            && !target.getType().is(org.slavicmyths.combat.CombatTargeting.PROTECTED)
            && !org.slavicmyths.combat.CombatTargeting.sceneProtected(target) && super.canAttack(target); }
    @Override public boolean isAlliedTo(Entity entity) { return entity instanceof NavyaMob || super.isAlliedTo(entity); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { super.defineSynchedData(builder);builder.define(ACTION,0);builder.define(START,0L);builder.define(SECOND,false); }
    public Action action() { return Action.values()[Math.min(Action.values().length-1,Math.max(0,entityData.get(ACTION)))]; }
    public float actionTime(float partial) { return Math.max(0,level().getGameTime()-entityData.get(START)+partial); }
    public boolean secondPhase() { return entityData.get(SECOND); }
    public boolean summoned() { return summons.summoned(); }
    public int windup(Action action) { return NavyaTiming.windup(kind,action); }
    public int duration(Action action) { return NavyaTiming.duration(kind,action); }
    void begin(Action action) {
        entityData.set(ACTION,action.ordinal());entityData.set(START,level().getGameTime());combat.begin(action);
        getNavigation().stop();
        playSound(NavyaSounds.get(action==Action.PHASE?"phase":action==Action.THROW?"trunk_lift":action==Action.SUMMON?"summon":NavyaContent.NAMES.get(kind)+".warn"),.6F,1);
    }
    @Override public void tick() {
        super.tick();
        if(level().isClientSide) return;
        NavyaMovement.idleFlight(this);
        schedule.tick();
        if(kind==Kind.GUARDIAN) {
            bossbar.setProgress(getHealth()/getMaxHealth());
            if(!secondPhase() && getHealth()<=getMaxHealth()*.5F && isAlive()) { entityData.set(SECOND,true);begin(Action.PHASE); }
            if(tickCount%40==0 && isAlive()) for(Player p:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(6),p->canAttack(p)&&!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<=36&&hasLineOfSight(p)))
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0));
        }
        summons.tick();
        if(action()!=Action.IDLE) {
            combat.tick();
        }
    }
    void completeAttack(){entityData.set(ACTION,0);entityData.set(START,level().getGameTime());schedule.complete();}
    void summon(ServerLevel server){summons.summon(server);}
    NavyaSummons summonState(){return summons;}
    @Override protected boolean shouldDropLoot() { return !summons.summoned() && kind!=Kind.WISP && super.shouldDropLoot(); }
    @Override protected int getBaseExperienceReward() { return summons.summoned()?0:super.getBaseExperienceReward(); }
    @Override public void die(DamageSource source) {
        super.die(source);
        summons.onDeath();
    }
    @Override public boolean hurt(DamageSource source,float amount) { return super.hurt(source,kind==Kind.GUARDIAN && secondPhase()?amount*.8F:amount); }
    @Override protected SoundEvent getAmbientSound() { return NavyaSounds.get(NavyaContent.NAMES.get(kind)+".idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return NavyaSounds.get(NavyaContent.NAMES.get(kind)+".hurt"); }
    @Override protected SoundEvent getDeathSound() { return NavyaSounds.get(NavyaContent.NAMES.get(kind)+".death"); }
    @Override public int getAmbientSoundInterval() { return kind==Kind.WISP?300:220; }
    @Override protected float getSoundVolume() { return kind==Kind.WISP?.13F:.6F; }
    @Override public net.minecraft.sounds.SoundSource getSoundSource() { return kind==Kind.WISP?net.minecraft.sounds.SoundSource.AMBIENT:net.minecraft.sounds.SoundSource.HOSTILE; }
    @Override protected void playStepSound(BlockPos pos,net.minecraft.world.level.block.state.BlockState state) {
        if(!flying())playSound(NavyaSounds.get(NavyaContent.NAMES.get(kind)+".step"),kind==Kind.GUARDIAN?.55F:.25F,1);
    }
    @Override public boolean removeWhenFarAway(double distance) { return kind!=Kind.GUARDIAN && !summons.summoned(); }
    @Override protected boolean shouldDespawnInPeaceful() { return kind!=Kind.WISP; }
    @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source) { return !flying() && super.causeFallDamage(distance,multiplier,source); }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player);if(kind==Kind.GUARDIAN)bossbar.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player);bossbar.removePlayer(player); }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);tag.putBoolean("NavyaPhase2",secondPhase());
        summons.write(tag);
        schedule.write(tag);
        if(home!=null)tag.putLong("NavyaHome",home.asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);if(kind==Kind.GUARDIAN){var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==700D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(1000D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}var armor=getAttribute(Attributes.ARMOR);if(armor!=null&&armor.getBaseValue()==0D)armor.setBaseValue(8D);var damage=getAttribute(Attributes.ATTACK_DAMAGE);if(damage!=null&&damage.getBaseValue()==14D)damage.setBaseValue(17D);}entityData.set(SECOND,tag.getBoolean("NavyaPhase2")||kind==Kind.GUARDIAN&&getHealth()<=getMaxHealth()*.5F);
        summons.read(tag);
        schedule.read(tag);
        home=tag.contains("NavyaHome")?BlockPos.of(tag.getLong("NavyaHome")):null;
        if(home!=null)restrictTo(home,24);
        // Cancel an interrupted telegraph on reload; never replay its damage.
        entityData.set(ACTION,0);entityData.set(START,level().getGameTime());schedule.afterLoad();
    }
    @Override protected void dropCustomDeathLoot(ServerLevel level,DamageSource source,boolean hit){
        super.dropCustomDeathLoot(level,source,hit);if(kind!=Kind.GUARDIAN)return;
        ServerPlayer winner=source.getEntity() instanceof ServerPlayer p?p:getKillCredit() instanceof ServerPlayer p?p:null;
        if(winner!=null)org.slavicmyths.losthalls.BossRewardInbox.prepare(level.getServer(),"guardian:"+getUUID(),"guardian_head",winner.getUUID(),0,level.getServer().overworld().getGameTime());
        else spawnAtLocation(org.slavicmyths.trophy.TrophyHeads.ITEMS.get(org.slavicmyths.trophy.TrophyHeads.Kind.GROVE_GUARDIAN).get());
    }
    public void home(BlockPos pos) { home=pos.immutable();restrictTo(home,24);setPersistenceRequired(); }
    private final class CombatGoal extends Goal {
        CombatGoal() { setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK)); }
        @Override public boolean canUse() { return kind!=Kind.WISP && getTarget()!=null && getTarget().isAlive(); }
        @Override public void tick() {
            var target=getTarget();if(target==null)return;
            getLookControl().setLookAt(target,15,15);
            if(action()!=Action.IDLE)return;
            double distance=distanceTo(target);
            if(home!=null && distanceToSqr(Vec3.atCenterOf(home))>32*32){getNavigation().moveTo(home.getX(),home.getY(),home.getZ(),1);return;}
            schedule.chooseOrPursue(target,distance);
        }
    }
}
