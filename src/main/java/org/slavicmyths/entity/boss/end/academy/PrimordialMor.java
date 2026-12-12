package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.registry.ModEffects;

public final class PrimordialMor extends PathfinderMob {
    public static final float HP=6000;
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(PrimordialMor.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(PrimordialMor.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(PrimordialMor.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(PrimordialMor.class,EntityDataSerializers.BOOLEAN),HALF=SynchedEntityData.defineId(PrimordialMor.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent morBar=new ServerBossEvent(Component.translatable("slavicmyths.academy.primordial_mor.charge",0),BossEvent.BossBarColor.PINK,BossEvent.BossBarOverlay.NOTCHED_10);
    private final PrimordialMorCombat combat=new PrimordialMorCombat(this);
    private BlockPos arena;private UUID site;private int scan=0;private Vec3 wander;
    public PrimordialMor(EntityType<? extends PrimordialMor> t,Level w){super(t,w);setPersistenceRequired();xpReward=400;setHealth(getMaxHealth());refreshBars();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,26).add(Attributes.ARMOR_TOUGHNESS,10).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.MOVEMENT_SPEED,.14).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(SKILL,0);b.define(AGE,0);b.define(CHARGE,0);b.define(ACTIVE,false);b.define(HALF,false);}
    public int charge(){return entityData.get(CHARGE);} public boolean half(){return entityData.get(HALF);} public boolean active(){return entityData.get(ACTIVE);}
    public PrimordialMorSkill skill(){return PrimordialMorSkill.byId(entityData.get(SKILL));} public int skillTick(){return entityData.get(AGE);}
    void publish(PrimordialMorSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(AGE,t);}
    public void addCharge(int n){if(n>0&&skill()!=PrimordialMorSkill.SPLIT)entityData.set(CHARGE,Math.min(100,charge()+n));}
    public int nextThreshold(){return PrimordialMorSkill.nextThreshold(charge(),half());}
    void beginMajor(PrimordialMorSkill s){if(s==PrimordialMorSkill.INFECTION)entityData.set(HALF,true);}
    void finishMajor(PrimordialMorSkill s){if(s==PrimordialMorSkill.SPLIT){entityData.set(CHARGE,0);entityData.set(HALF,false);}}
    public void bind(BlockPos p){arena=p.immutable();} void bindSite(UUID id,BlockPos p){site=id;bind(p);} public UUID siteId(){return site;}
    public BlockPos arena(){return arena==null?blockPosition():arena;} Vec3 home(){return Vec3.atBottomCenterOf(arena());}
    public boolean unlocked(){return site==null||level() instanceof ServerLevel w&&AcademyProgress.get(w).complete(site);}
    boolean inHall(Vec3 at,double pad){Vec3 d=at.subtract(home());return site==null?d.horizontalDistanceSqr()<Math.pow(32-pad,2)&&d.y>=-3&&d.y<=12:Math.abs(d.x)<=34-pad&&d.z>=-18+pad&&d.z<=38-pad&&Math.abs(d.x)+Math.abs(d.z-10)<=58-pad&&d.y>=-.2&&d.y<=10;}
    boolean eligible(LivingEntity e){return e!=this&&AcademyMorFaction.enemy(e)&&e.level()==level()&&inHall(e.position(),0);}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&!e.is(ModEffects.DROWSINESS)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float a){if(AcademyMorFaction.member(s.getEntity())||s.getEntity()==this)return false;if(s.getEntity() instanceof Player p&&p.isCreative())return super.hurt(s,a);if(!unlocked()&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;if(s.getEntity() instanceof LivingEntity e&&!eligible(e))return false;return super.hurt(s,a);}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    private void refreshBars(){bar.setName(getDisplayName());bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());morBar.setName(Component.translatable("slavicmyths.academy.primordial_mor.charge",charge()));morBar.setProgress(charge()/100F);morBar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);morBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);morBar.removePlayer(p);}
    void face(Vec3 at){Vec3 d=at.subtract(position());if(d.horizontalDistanceSqr()<.01)return;float y=Mth.approachDegrees(yBodyRot,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),2.5F);setYRot(y);yBodyRot=y;setYHeadRot(y);}
    boolean step(ServerLevel w,Vec3 at,double speed){Vec3 d=at.subtract(position());Vec3 step=new Vec3(d.x,0,d.z).normalize().scale(speed);Vec3 next=position().add(step);if(inHall(next,7)&&w.hasChunkAt(BlockPos.containing(next))&&w.getBlockState(BlockPos.containing(next).below()).isFaceSturdy(w,BlockPos.containing(next).below(),net.minecraft.core.Direction.UP)&&w.noCollision(this,getBoundingBox().move(step))){setDeltaMovement(step.x,getDeltaMovement().y,step.z);return true;}setDeltaMovement(0,getDeltaMovement().y,0);return false;}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(arena==null)bind(blockPosition());getNavigation().stop();
        if(!inHall(position(),4)){if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(home().subtract(position()))))teleportTo(home().x,home().y,home().z);setDeltaMovement(Vec3.ZERO);combat.cancel(w);return;}
        if(!unlocked()||w.getDifficulty()==Difficulty.PEACEFUL){setTarget(null);entityData.set(ACTIVE,false);combat.cancel(w);setDeltaMovement(Vec3.ZERO);refreshBars();return;}
        if(--scan<=0){scan=10;setTarget(w.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(45,12,45),this::eligible).stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null));}
        LivingEntity target=getTarget();if(!eligible(target)){target=null;setTarget(null);}
        entityData.set(ACTIVE,target!=null);if(target!=null&&tickCount%20==0)addCharge(2);
        if(target!=null){face(target.position());combat.tick(w,target);}
        else{combat.cancel(w);if(wander==null||tickCount%120==0||position().distanceToSqr(wander)<4)wander=home().add(getRandom().nextInt(41)-20,0,getRandom().nextInt(31)-10);face(wander);if(!step(w,wander,.09))wander=null;}
        refreshBars();
    }
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)combat.cancel(w);publish(PrimordialMorSkill.DEATH,0);entityData.set(ACTIVE,false);bar.removeAllPlayers();morBar.removeAllPlayers();super.die(s);}
    @Override protected void tickDeath(){if(!level().isClientSide)publish(PrimordialMorSkill.DEATH,Math.min(100,deathTime+1));if(++deathTime>=100&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();morBar.removeAllPlayers();super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(arena!=null)t.putLong("Arena",arena.asLong());if(site!=null)t.putUUID("AcademySite",site);t.putInt("Charge",charge());t.putBoolean("Half",half());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);arena=t.contains("Arena")?BlockPos.of(t.getLong("Arena")):null;site=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(CHARGE,Math.clamp(t.getInt("Charge"),0,100));entityData.set(HALF,t.getBoolean("Half"));publish(PrimordialMorSkill.IDLE,0);}
}
