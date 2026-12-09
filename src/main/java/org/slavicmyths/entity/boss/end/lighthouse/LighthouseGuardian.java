package org.slavicmyths.entity.boss.end.lighthouse;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.world.dimensions.end.LighthouseCoreBlock;

/** Neutral resident until provoked. The encounter never forces chunks or regenerates health. */
public final class LighthouseGuardian extends PathfinderMob {
    public static final float HP=2700F;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAIN=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAIN_TICK=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HALO=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HALO_TICK=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> HALO_POSITIONS=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLY=SynchedEntityData.defineId(LighthouseGuardian.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.PURPLE),BossEvent.BossBarOverlay.PROGRESS);
    private final GuardianCombat combat=new GuardianCombat(this);
    private BlockPos home,core;
    private UUID provoker;
    private int rest=35;

    public LighthouseGuardian(EntityType<? extends LighthouseGuardian> type,Level world){
        super(type,world);setPersistenceRequired();xpReward=0;setHealth(getMaxHealth());bar.setVisible(true);refreshBar();
    }
    public static AttributeSupplier.Builder attributes(){
        return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.26)
            .add(Attributes.FLYING_SPEED,.28).add(Attributes.ATTACK_DAMAGE,18).add(Attributes.FOLLOW_RANGE,64)
            .add(Attributes.ARMOR,8).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.KNOCKBACK_RESISTANCE,.9);
    }
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> attribute){return attribute.equals(Attributes.MAX_HEALTH)&&getAttribute(attribute)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(attribute)):super.getAttributeValue(attribute);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(2,new LookAtPlayerGoal(this,Player.class,14));
        goalSelector.addGoal(3,new RandomLookAroundGoal(this));
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(PHASE,1);b.define(MAIN,0);b.define(MAIN_TICK,0);
        b.define(HALO,0);b.define(HALO_TICK,0);b.define(HALO_POSITIONS,new CompoundTag());b.define(ACTIVE,false);b.define(FLY,false);
    }
    public void bind(BlockPos arena,BlockPos heart){home=arena.immutable();core=heart.immutable();}
    public BlockPos home(){return home==null?blockPosition():home;}
    public boolean bound(){return core!=null;}
    public int phase(){return entityData.get(PHASE);}
    public boolean fighting(){return entityData.get(ACTIVE);}
    public boolean flying(){return entityData.get(FLY);}
    public GuardianSkill skill(boolean halo){return GuardianSkill.byId(entityData.get(halo?HALO:MAIN));}
    public int skillTick(boolean halo){return entityData.get(halo?HALO_TICK:MAIN_TICK);}
    void publish(boolean halo,GuardianSkill skill,int tick){
        entityData.set(halo?HALO:MAIN,skill.ordinal());entityData.set(halo?HALO_TICK:MAIN_TICK,tick);
        if(halo&&skill==GuardianSkill.NONE)haloPositions(new int[0]);
    }
    public int[] haloPositions(){return entityData.get(HALO_POSITIONS).getIntArray("Positions");}
    void haloPositions(int[] positions){
        if(java.util.Arrays.equals(haloPositions(),positions))return;
        var tag=new CompoundTag();tag.putIntArray("Positions",positions);entityData.set(HALO_POSITIONS,tag);
    }
    public void opticalMode(int mode){
        if(core==null||!(level() instanceof ServerLevel w)||!w.hasChunkAt(core))return;
        if(w.getBlockEntity(core) instanceof LighthouseCoreBlock.Tile tile)tile.opticalMode(mode);
    }
    boolean eligible(Player p){
        if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;
        Vec3 h=Vec3.atBottomCenterOf(home());Vec3 d=p.position().subtract(h);
        return d.horizontalDistanceSqr()<=32*32&&d.y>=-5&&d.y<=30;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(level() instanceof ServerLevel w&&w.getDifficulty()==Difficulty.PEACEFUL&&source.getEntity() instanceof Player)return false;
        if(source.getEntity() instanceof LighthouseGuardian)return false;
        if(source.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p)&&bound())return false;
        if(source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)){
            if(combat.guarding())amount*=.55F;
            else if(fighting()&&source.getEntity() instanceof Player p&&distanceToSqr(p)>18*18)amount*=.75F;
        }
        boolean hit=super.hurt(source,amount);
        if(hit&&level() instanceof ServerLevel&&source.getEntity() instanceof Player p&&eligible(p)&&isAlive()){
            provoker=p.getUUID();setTarget(p);entityData.set(ACTIVE,true);
        }
        return hit;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    private void refreshBar(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.lighthouse_guardian.phase."+phase())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&isAlive())refreshBar();}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(home==null)home=blockPosition();
        int previous=phase(),next=GuardianSkill.phase(getHealth(),getMaxHealth());
        if(previous!=next){entityData.set(PHASE,next);combat.cancel();rest=32;playSound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,1.3F,next==3?.7F:1F);}
        Player target=null;
        if(w.getDifficulty()!=Difficulty.PEACEFUL&&provoker!=null){
            var e=w.getEntity(provoker);
            if(e instanceof Player p&&eligible(p))target=p;
        }
        if(target==null&&provoker!=null&&w.getDifficulty()!=Difficulty.PEACEFUL){
            double best=Double.MAX_VALUE;
            for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){target=p;best=distanceToSqr(p);}
        }
        boolean active=target!=null;entityData.set(ACTIVE,active);setTarget(target);
        refreshBar();
        if(!active){
            combat.cancel();entityData.set(FLY,false);setNoGravity(false);
            if(tickCount%20==0&&distanceToSqr(Vec3.atBottomCenterOf(home()))>16)getNavigation().moveTo(home().getX()+.5,home().getY(),home().getZ()+.5,.9);
            return;
        }
        getLookControl().setLookAt(target,30,30);
        Vec3 focus=combat.focus(target).subtract(position());
        if(focus.horizontalDistanceSqr()>.01){float wanted=(float)Math.toDegrees(Math.atan2(-focus.x,focus.z));float yaw=Mth.approachDegrees(yBodyRot,wanted,10F);setYRot(yaw);yBodyRot=yaw;}
        boolean fly=next>=2;entityData.set(FLY,fly);setNoGravity(fly);
        if(rest>0){rest--;return;}
        combat.tick(w,target);
        Vec3 h=Vec3.atBottomCenterOf(home());
        // Keep the resident in the shaft/entrance arena, not on the distant spiral.
        if(fly){
            getNavigation().stop();
            Vec3 delta=target.position().subtract(position());
            Vec3 horizontal=new Vec3(delta.x,0,delta.z);
            double distance=horizontal.length();
            Vec3 goal=distance>12?horizontal.normalize().scale(.19):distance<5?horizontal.normalize().scale(-.13):new Vec3(-horizontal.z,0,horizontal.x).normalize().scale(.08);
            if(combat.casting())goal=goal.scale(.25);
            double y=Mth.clamp(target.getY()+2,home().getY()+1.0,home().getY()+9.0);
            Vec3 step=new Vec3(goal.x,Mth.clamp((y-getY())*.07,-.15,.15),goal.z);
            if(position().add(step).subtract(h).horizontalDistanceSqr()>15*15)step=h.subtract(position()).normalize().scale(.17);
            if(!w.hasChunkAt(BlockPos.containing(position().add(step)))||!w.noCollision(this,getBoundingBox().move(step)))step=Vec3.ZERO;
            setDeltaMovement(getDeltaMovement().scale(.3).add(step.scale(.7)));
        }else if(combat.casting())getNavigation().stop();
        else if(distanceToSqr(target)>16&&target.position().subtract(h).horizontalDistanceSqr()<20*20)getNavigation().moveTo(target,1.05);
        else getNavigation().stop();
        if(position().subtract(h).horizontalDistanceSqr()>24*24||getY()<home().getY()-8||getY()>home().getY()+35){
            if(w.hasChunkAt(home())&&w.noCollision(this,getBoundingBox().move(h.subtract(position())))){teleportTo(h.x,h.y,h.z);setDeltaMovement(Vec3.ZERO);}
        }
    }
    @Override public void die(DamageSource source){combat.cancel();opticalMode(0);bar.setVisible(false);bar.removeAllPlayers();super.die(source);}
    @Override protected void tickDeath(){
        ++deathTime;
        if(deathTime==65&&!level().isClientSide){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);CreatureHealthBalance.mark(tag);if(home!=null)tag.putLong("Arena",home.asLong());if(core!=null)tag.putLong("Heart",core.asLong());
        if(provoker!=null)tag.putUUID("Provoker",provoker);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        // Upgrade only the former default, preserving custom bases, modifiers and the HP fraction.
        var healthAttribute=getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute!=null&&healthAttribute.getBaseValue()==2000D){
            float oldHealth=getHealth(),oldMaximum=getMaxHealth();
            healthAttribute.setBaseValue(HP);
            setHealth(CreatureHealthBalance.proportional(oldHealth,oldMaximum,getMaxHealth()));
        }
        home=tag.contains("Arena")?BlockPos.of(tag.getLong("Arena")):null;
        core=tag.contains("Heart")?BlockPos.of(tag.getLong("Heart")):null;provoker=tag.hasUUID("Provoker")?tag.getUUID("Provoker"):null;
        entityData.set(PHASE,GuardianSkill.phase(getHealth(),getMaxHealth()));rest=35;
    }
}
