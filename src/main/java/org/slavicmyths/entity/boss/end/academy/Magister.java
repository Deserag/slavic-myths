package org.slavicmyths.entity.boss.end.academy;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.registry.ModEffects;
public final class Magister extends PathfinderMob {
    public static final float HP=2400;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Magister.class,EntityDataSerializers.INT),SKILL=SynchedEntityData.defineId(Magister.class,EntityDataSerializers.INT),TICK=SynchedEntityData.defineId(Magister.class,EntityDataSerializers.INT),SCHOOL=SynchedEntityData.defineId(Magister.class,EntityDataSerializers.INT);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final MagisterCombat combat=new MagisterCombat(this);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(Magister.class,EntityDataSerializers.BOOLEAN);
    private BlockPos arena;private UUID provoker,siteId;private int rest=30;
    public Magister(EntityType<? extends Magister> type,Level w){super(type,w);setPersistenceRequired();xpReward=160;setHealth(getMaxHealth());refreshBar();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.ATTACK_DAMAGE,24).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,22).add(Attributes.ARMOR_TOUGHNESS,10).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){goalSelector.addGoal(2,new LookAtPlayerGoal(this,Player.class,14));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(TICK,0);b.define(SCHOOL,0);b.define(ACTIVE,false);}
    public void bind(BlockPos p){arena=p.immutable();}
    void bindSite(UUID id,BlockPos p){siteId=id;bind(p);}
    public UUID siteId(){return siteId;}
    public boolean active(){return entityData.get(ACTIVE);}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public int phase(){return entityData.get(PHASE);}
    public MagisterSkill skill(){return MagisterSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(TICK);}
    public int school(){return entityData.get(SCHOOL);}
    void schoolNext(){entityData.set(SCHOOL,(school()+1)%4);}
    void publish(MagisterSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(TICK,t);}
    boolean eligible(Player p){if(!p.isAlive()||p.isSpectator()||p.isCreative()||p.level()!=level())return false;Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));return Math.abs(d.x)<=19&&Math.abs(d.z)<=30&&d.y>=-2&&d.y<25;}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity() instanceof Magister)return false;
        if(source.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        boolean hit=super.hurt(source,amount);if(hit&&source.getEntity() instanceof Player p&&eligible(p)&&isAlive()){provoker=p.getUUID();setTarget(p);}return hit;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    private void refreshBar(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.academy_magister.phase."+phase())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(arena==null)arena=blockPosition();
        int next=MagisterSkill.phase(getHealth(),getMaxHealth());if(next!=phase()){entityData.set(PHASE,next);combat.cancel();rest=30;getNavigation().stop();setDeltaMovement(Vec3.ZERO);setNoGravity(next==3);w.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,getX(),getY()+1.9,getZ(),80,.8,1.3,.8,.2);playSound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,1.3F,.7F);}
        Player target=null;if(provoker!=null&&w.getDifficulty()!=Difficulty.PEACEFUL){double best=Double.MAX_VALUE;for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){best=distanceToSqr(p);target=p;}}
        setTarget(target);entityData.set(ACTIVE,target!=null);refreshBar();Vec3 home=Vec3.atBottomCenterOf(arena());
        if(target==null){combat.cancel();getNavigation().stop();setNoGravity(false);return;}
        getLookControl().setLookAt(target,30,30);Vec3 d=target.position().subtract(position());if(d.horizontalDistanceSqr()>.01){float wanted=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float yaw=Mth.approachDegrees(yBodyRot,wanted,12);setYRot(yaw);yBodyRot=yaw;}
        if(Math.abs(getX()-home.x)>18||Math.abs(getZ()-home.z)>29||getY()<home.y-3||getY()>home.y+12){if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(home.subtract(position())))){teleportTo(home.x,home.y,home.z);setDeltaMovement(Vec3.ZERO);}combat.cancel();return;}
        if(rest>0){rest--;getNavigation().stop();return;}
        combat.tick(w,target);
        if(combat.casting()){getNavigation().stop();setDeltaMovement(Vec3.ZERO);setNoGravity(next==3);return;}
        if(next==3){getNavigation().stop();setNoGravity(true);Vec3 h=new Vec3(d.x,0,d.z);Vec3 step=h.length()>10?h.normalize().scale(.21):h.length()<5?h.normalize().scale(-.16):Vec3.ZERO;step=step.add(0,Math.clamp((home.y+1.2-getY())*.12,-.1,.1),0);if(w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);else setDeltaMovement(Vec3.ZERO);}
        else{setNoGravity(false);if(distanceToSqr(target)>49)getNavigation().moveTo(target,1.1);else getNavigation().stop();}
    }
    @Override public void die(DamageSource s){combat.cancel();entityData.set(ACTIVE,false);bar.setVisible(false);bar.removeAllPlayers();super.die(s);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(arena!=null)t.putLong("Arena",arena.asLong());if(provoker!=null)t.putUUID("Provoker",provoker);if(siteId!=null)t.putUUID("AcademySite",siteId);t.putInt("School",school());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);arena=t.contains("Arena")?BlockPos.of(t.getLong("Arena")):null;provoker=t.hasUUID("Provoker")?t.getUUID("Provoker"):null;siteId=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(ACTIVE,false);entityData.set(PHASE,MagisterSkill.phase(getHealth(),getMaxHealth()));entityData.set(SCHOOL,Math.floorMod(t.getInt("School"),4));}
}
