package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.nochnitsa.NochnitsaRules;
import org.slavicmyths.nochnitsa.NochnitsaConfig;
import org.slavicmyths.nochnitsa.NochnitsaContent;
import org.slavicmyths.nochnitsa.NochnitsaHorde;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import org.slavicmyths.underground.OminousAura;
import org.slavicmyths.nochnitsa.NochnitsaRules.State;
import org.slavicmyths.nochnitsa.NochnitsaRules.Event;

public final class NochnitsaEntity extends Monster {
    private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(NochnitsaEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(NochnitsaEntity.class,EntityDataSerializers.LONG);
    public long screamVisualStart=Long.MIN_VALUE/2;
    @Override public void handleEntityEvent(byte event){if(event==61)screamVisualStart=level().getGameTime();else super.handleEntityEvent(event);}
    private final NochnitsaCombat combat=new NochnitsaCombat(this);private final NochnitsaRules.Clock clock=combat.clock;private boolean nightOverride;
    private final org.slf4j.Logger logger=com.mojang.logging.LogUtils.getLogger();
    public NochnitsaEntity(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=8;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(STATE,State.WANDER.ordinal());b.define(START,0L);}
    public State state(){return State.values()[entityData.get(STATE)];}public float age(float partial){return (float)(level().getGameTime()-entityData.get(START))+partial;}public boolean debugNight(){return nightOverride&&NochnitsaConfig.debug;}
    public void debug(String event){if(NochnitsaConfig.debug)logger.info("Nochnitsa {} t={} {}",getUUID(),level().getGameTime(),event);}
    void sync(){if(entityData.get(STATE)!=clock.state.ordinal()||clock.age==0){entityData.set(STATE,clock.state.ordinal());entityData.set(START,level().getGameTime()-clock.age);}}
    private void begin(State s){combat.begin(s);}
    private long secondaryVoiceAfter,hurtVoiceAfter;
    void cue(String name,float volume){
        float pitch=1+(random.nextFloat()-.5F)*.10F; // Preserve the old draw even when an audio cue is suppressed.
        long now=level().getGameTime();
        if((name.equals("ambient")||name.equals("breath"))&&now<secondaryVoiceAfter)return;
        if(name.equals("hurt")&&now<hurtVoiceAfter)return;
        int ticks=switch(name){case "ambient"->20;case "breath"->21;case "target_spotted","scream_release"->22;case "scream_inhale"->14;case "scream_interrupt"->9;case "hurt"->18;case "death"->30;default->0;};
        if(ticks>0)secondaryVoiceAfter=now+ticks;
        if(name.equals("hurt"))hurtVoiceAfter=now+18;
        playSound(NochnitsaContent.sound(name),volume,pitch);
    }
    public boolean valid(LivingEntity target){
        if(target==null||!target.isAlive()||target.level()!=level()||isAlliedTo(target))return false;
        if(getPersistentData().getBoolean("SlavicViySummoned")){
            if(!(level() instanceof ServerLevel world)||!getPersistentData().hasUUID("SlavicViySummonOwner"))return false;
            var owner=world.getServer().getPlayerList().getPlayer(getPersistentData().getUUID("SlavicViySummonOwner"));
            if(owner==null||owner.level()!=level()||target==owner||owner.isAlliedTo(target)||target.isAlliedTo(owner)
                ||target.getPersistentData().getBoolean("SlavicViySummoned"))return false;
            if(target instanceof Player p)return !p.isCreative()&&!p.isSpectator()&&owner.canHarmPlayer(p)
                &&owner.getPersistentData().hasUUID("SlavicViyLastTarget")
                &&owner.getPersistentData().getUUID("SlavicViyLastTarget").equals(p.getUUID());
            return target instanceof Monster;
        }
        if(clock.state==State.DAWN||clock.state==State.DEATH)return false;
        if(target instanceof Player p)return !p.isCreative()&&!p.isSpectator()&&!OminousAura.ignores(this,p);
        return target instanceof Villager||target==getLastHurtByMob()&&target instanceof net.minecraft.world.entity.animal.IronGolem;
    }
    public boolean mayScreamAt(LivingEntity target){return valid(target)&&(target instanceof Player||target instanceof Villager)&&!(target instanceof Player p&&OminousAura.active(p)>=2)&&hasLineOfSight(target)&&distanceToSqr(target)<=24*24;}
    @Override public boolean canAttack(LivingEntity target){return valid(target)&&super.canAttack(target);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new Goal(){ {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}public boolean canUse(){return isAlive()&&(valid(getTarget())||state()!=State.WANDER);}public boolean requiresUpdateEveryTick(){return true;}public void tick(){var t=getTarget();if(valid(t))getLookControl().setLookAt(t,25,15);if((state()==State.PURSUE||getPersistentData().getBoolean("SlavicViySummoned"))&&valid(t)){if(tickCount%12==0)getNavigation().moveTo(t,1.2);}else getNavigation().stop();}});
        goalSelector.addGoal(1,new FloatGoal(this));goalSelector.addGoal(4,new RandomStrollGoal(this,.55));goalSelector.addGoal(5,new LookAtPlayerGoal(this,Player.class,8));goalSelector.addGoal(6,new RandomLookAroundGoal(this));
        targetSelector.addGoal(0,new HurtByTargetGoal(this));targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,10,true,false,this::valid));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Villager.class,10,true,false,t->valid(t)&&distanceToSqr(t)<=400));
    }
    @Override public void aiStep(){if(getPersistentData().getBoolean("SlavicViySummoned")){
        super.aiStep();
        if(!level().isClientSide&&tickCount%20==0&&valid(getTarget())&&distanceToSqr(getTarget())<=2.15*2.15&&hasLineOfSight(getTarget())){
            swing(InteractionHand.MAIN_HAND);
            doHurtTarget(getTarget());
            cue("claw_swing",.65F);
        }
        return;
    }if(!level().isClientSide&&isAlive()&&!debugNight()&&!NochnitsaRules.night(level().getDayTime())&&clock.state!=State.DAWN){setTarget(null);combat.clearCharging();begin(State.DAWN);cue("sunrise_dissolve",.75F);debug("dawn_dissolve");}super.aiStep();if(level().isClientSide||!isAlive())return;
        combat.tick();
    }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState block){if(!level().isClientSide&&onGround()&&!clock.locked())cue("step",.32F);}
    @Override public boolean hurt(DamageSource source,float amount){boolean accepted=super.hurt(source,amount);if(accepted&&isAlive()&&!level().isClientSide&&clock.state!=State.DAWN){boolean interrupted=clock.hurt();combat.clearCharging();sync();getNavigation().stop();cue(interrupted?"scream_interrupt":"hurt",.7F);if(interrupted)debug("scream_abort damage");}return accepted;}
    @Override public void die(DamageSource source){boolean advancementWasDead=dead;begin(State.DEATH);cue("death",.8F);super.die(source);if(!advancementWasDead&&dead&&!nightOverride&&org.slavicmyths.progression.AdvancementMilestones.combatDeath(source)&&source.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)org.slavicmyths.progression.AdvancementMilestones.award(p,"night_watch");}
    @Override protected void tickDeath(){deathTime++;if(deathTime>=24&&!level().isClientSide)remove(RemovalReason.KILLED);}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("NochnitsaScreamCooldown",clock.cooldown);n.putInt("NochnitsaAttackCooldown",clock.attackCooldown);n.putBoolean("NochnitsaLeft",clock.left);if(debugNight())n.putBoolean("NochnitsaDebugNightOverride",true);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);clock.cooldown=Math.clamp(n.getInt("NochnitsaScreamCooldown"),0,600);clock.attackCooldown=Math.clamp(n.getInt("NochnitsaAttackCooldown"),0,24);clock.left=!n.contains("NochnitsaLeft")||n.getBoolean("NochnitsaLeft");nightOverride=NochnitsaConfig.debug&&n.getBoolean("NochnitsaDebugNightOverride");clock.cooldown=Math.max(clock.cooldown,NochnitsaRules.RETRY);clock.begin(State.WANDER);combat.resetTargets();sync();}
}
