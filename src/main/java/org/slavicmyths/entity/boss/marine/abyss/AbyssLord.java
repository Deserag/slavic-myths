package org.slavicmyths.entity.boss.marine.abyss;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;

public final class AbyssLord extends Monster {
    public static final float HP=2200F;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(AbyssLord.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(AbyssLord.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(AbyssLord.class,EntityDataSerializers.INT);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
    final DepthPressure pressure=new DepthPressure(this);
    final AbyssCombat combat=new AbyssCombat(this);
    private BlockPos arena;
    private int rest=30;
    public AbyssLord(EntityType<? extends AbyssLord> type,Level world){super(type,world);setPersistenceRequired();xpReward=180;setHealth(getMaxHealth());}
    public static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,20)
        .add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.ATTACK_DAMAGE,18).add(Attributes.KNOCKBACK_RESISTANCE,1)
        .add(Attributes.FOLLOW_RANGE,64).add(Attributes.MOVEMENT_SPEED,.26);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)&&getAttribute(a)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(CLOCK,0);}
    @Override protected void registerGoals(){}
    public int phase(){return entityData.get(PHASE);}
    public AbyssSkill skill(){return AbyssSkill.values()[Math.clamp(entityData.get(SKILL),0,AbyssSkill.values().length-1)];}
    public int skillTick(){return Math.max(0,(int)level().getGameTime()-entityData.get(CLOCK));}
    void publish(AbyssSkill skill){entityData.set(SKILL,skill.ordinal());entityData.set(CLOCK,(int)level().getGameTime());}
    public void bind(BlockPos p){arena=p.immutable();}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public Vec3 center(){return position().add(0,3.8,0);}
    public boolean eligible(Player p){return insideArena(p)&&!p.isCreative();}
    boolean insideArena(Player p){
        if(p==null||!p.isAlive()||p.isSpectator()||p.level()!=level())return false;
        Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));
        return d.horizontalDistanceSqr()<=36*36&&d.y>=-8&&d.y<=45&&distanceToSqr(p)<=64*64;
    }
    @Override protected int decreaseAirSupply(int air){return getMaxAirSupply();}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    @Override public boolean canBeAffected(MobEffectInstance effect){return !effect.is(MobEffects.POISON)&&!effect.is(MobEffects.WITHER)&&super.canBeAffected(effect);}
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity() instanceof AbyssLord||source.getEntity()!=null&&source.getEntity().getPersistentData().hasUUID("AbyssSummoner"))return false;
        if(source.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        return super.hurt(source,amount);
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);pressure.detach(p);}
    void showHealth(ServerPlayer p){bar.addPlayer(p);}
    private void refreshBar(){bar.setName(getDisplayName());bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void travel(Vec3 input){
        if(isEffectiveAi()&&isInWater()){move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().scale(.84));}
        else super.travel(input);
    }
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(arena==null)arena=blockPosition();
        refreshBar();pressure.tick(w);
        int next=AbyssSkill.phase(getHealth(),getMaxHealth());
        if(next!=phase()){entityData.set(PHASE,next);combat.cancel();rest=32;playSound(net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_CURSE,1.3F,.7F);}
        Player target=null;double best=Double.MAX_VALUE;
        if(w.getDifficulty()!=Difficulty.PEACEFUL)for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){target=p;best=distanceToSqr(p);}
        setTarget(target);setNoGravity(isInWater());
        if(target==null){combat.cancel();setDeltaMovement(getDeltaMovement().scale(.6));return;}
        getLookControl().setLookAt(target,30,30);
        org.slavicmyths.entity.boss.marine.ai.MarineMovement.oceanFaceTarget(this,target);
        if(rest>0)rest--;else combat.tick(w,target);
        if(skill()!=AbyssSkill.NONE){setDeltaMovement(getDeltaMovement().scale(.45));getNavigation().stop();return;}
        Vec3 h=Vec3.atBottomCenterOf(arena());Vec3 goal=target.position().add(0,-2,0);
        Vec3 d=goal.subtract(h);
        if(d.horizontalDistanceSqr()>14*14){Vec3 flat=d.multiply(1,0,1).normalize().scale(14);goal=h.add(flat.x,Math.clamp(d.y,0,16),flat.z);}
        goal=new Vec3(goal.x,Math.clamp(goal.y,h.y,h.y+16),goal.z);
        if(isInWater()){
            Vec3 delta=goal.subtract(position());
            Vec3 step=delta.lengthSqr()>16?delta.normalize().scale(.20+.025*phase()):Vec3.ZERO;
            if(!w.hasChunkAt(BlockPos.containing(position().add(step)))||!w.noCollision(this,getBoundingBox().move(step)))step=Vec3.ZERO;
            setDeltaMovement(getDeltaMovement().scale(.45).add(step.scale(.55)));
        }else if(tickCount%10==0)getNavigation().moveTo(goal.x,goal.y,goal.z,1);
    }
    @Override public void die(DamageSource source){combat.cancel();combat.clearSummons();pressure.clear();bar.removeAllPlayers();bar.setVisible(false);super.die(source);}
    @Override public void remove(RemovalReason reason){if(!level().isClientSide){pressure.clear();bar.removeAllPlayers();if(reason==RemovalReason.KILLED||reason==RemovalReason.DISCARDED)combat.clearSummons();}super.remove(reason);}
    @Override protected void tickDeath(){if(++deathTime==60&&!level().isClientSide){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);if(arena!=null)tag.putLong("Arena",arena.asLong());combat.save(tag);CreatureHealthBalance.mark(tag);}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);arena=tag.contains("Arena")?BlockPos.of(tag.getLong("Arena")):null;entityData.set(PHASE,AbyssSkill.phase(getHealth(),getMaxHealth()));combat.load(tag);rest=30;}
}
