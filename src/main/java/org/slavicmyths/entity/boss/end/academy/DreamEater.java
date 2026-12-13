package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import org.slavicmyths.registry.ModSounds;

public final class DreamEater extends PathfinderMob {
    public static final float HP=2400;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.INT),SKILL=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.INT),OVERLOAD=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(DreamEater.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent morBar=new ServerBossEvent(Component.translatable("slavicmyths.academy.dream_eater.charge",0),BossEvent.BossBarColor.PINK,BossEvent.BossBarOverlay.NOTCHED_10);
    private final DreamEaterCombat combat=new DreamEaterCombat(this);
    private BlockPos arena;private UUID siteId;private int rest=20;
    public DreamEater(EntityType<? extends DreamEater> t,Level w){super(t,w);setId(ENTITY_COUNTER.getAndAdd(skirtEdges.length+1)+1);setPersistenceRequired();setNoGravity(true);xpReward=180;setHealth(getMaxHealth());refreshBars();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,18).add(Attributes.ARMOR_TOUGHNESS,10).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    private final SkirtEdge[] skirtEdges={new SkirtEdge(this),new SkirtEdge(this)};

    @Override public boolean isMultipartEntity(){return true;}
    @Override public SkirtEdge[] getParts(){return skirtEdges;}
    @Override public void setId(int id){
        super.setId(id);
        if(skirtEdges!=null)for(int i=0;i<skirtEdges.length;i++)skirtEdges[i].setId(id+i+1);
    }
    @Override public void tick(){
        super.tick();
        float drift=DreamEaterVisualPose.drift(getX()-xo,getZ()-zo);
        for(int i=0;i<skirtEdges.length;i++){
            Vec3 offset=DreamEaterVisualPose.skirtEdge(i==0,tickCount,drift,hurtTime,phase(),overload(),yBodyRot);
            skirtEdges[i].setPos(getX()+offset.x,getY()+offset.y,getZ()+offset.z);
        }
    }

    public static final class SkirtEdge extends net.neoforged.neoforge.entity.PartEntity<DreamEater> {
        private SkirtEdge(DreamEater owner){super(owner);refreshDimensions();}
        @Override public EntityDimensions getDimensions(Pose pose){return EntityDimensions.scalable(.34F,.89F);}
        @Override public boolean isPickable(){return getParent().isAlive();}
        @Override public boolean is(Entity other){return other==this||other==getParent();}
        @Override public boolean hurt(DamageSource source,float amount){return isPickable()&&getParent().hurt(source,amount);}
        @Override public boolean shouldBeSaved(){return false;}
        @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
        @Override protected void readAdditionalSaveData(CompoundTag tag){}
        @Override protected void addAdditionalSaveData(CompoundTag tag){}
    }

    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(AGE,0);b.define(CHARGE,0);b.define(OVERLOAD,0);b.define(ACTIVE,false);}
    public int phase(){return entityData.get(PHASE);}
    public int form(){return phase();}
    public int charge(){return entityData.get(CHARGE);}
    public int overload(){return entityData.get(OVERLOAD);}
    public boolean active(){return entityData.get(ACTIVE);}
    public DreamEaterSkill skill(){return DreamEaterSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(AGE);}
    void publish(DreamEaterSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(AGE,t);}
    public void bind(BlockPos p){arena=p.immutable();}
    void bindSite(UUID id,BlockPos p){siteId=id;bind(p);}
    public UUID siteId(){return siteId;}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    Vec3 home(){return Vec3.atBottomCenterOf(arena());}
    boolean eligible(Player p){if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;Vec3 d=p.position().subtract(home());return siteId==null?d.horizontalDistanceSqr()<=36*36&&d.y>=-5&&d.y<=30:Math.abs(d.x)<=18&&Math.abs(d.z)<=26&&d.y>=-1&&d.y<=38;}
    boolean inArena(Vec3 at){Vec3 d=at.subtract(home());return siteId==null?d.horizontalDistanceSqr()<30*30&&d.y>=-2&&d.y<=20:Math.abs(d.x)<=14&&Math.abs(d.z)<=23&&d.y>=-1&&d.y<=13;}
    public void addCharge(int n){if(n>0&&overload()==0)entityData.set(CHARGE,Math.min(100,charge()+n));}
    public boolean consumeCharge(){if(charge()<100||overload()>0)return false;entityData.set(CHARGE,0);entityData.set(OVERLOAD,300);return true;}
    void infect(LivingEntity p){if(VoidBlight.infect(p))addCharge(8);}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&!e.is(ModEffects.DROWSINESS)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float a){if(s.getEntity()==this||s.getEntity() instanceof DreamMirror)return false;if(s.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;return super.hurt(s,a);}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    private void refreshBars(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.academy_dream_eater.phase."+phase())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());morBar.setName(Component.translatable(overload()>0?"slavicmyths.academy.dream_eater.overload":"slavicmyths.academy.dream_eater.charge",overload()>0?(overload()+19)/20:charge()));morBar.setProgress(overload()>0?overload()/300F:charge()/100F);morBar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBars();bar.addPlayer(p);morBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);morBar.removePlayer(p);}
    void face(Player p){Vec3 d=p.position().subtract(position());if(d.horizontalDistanceSqr()>.01){float y=Mth.approachDegrees(yBodyRot,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),12);setYRot(y);yBodyRot=y;setYHeadRot(y);}}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(arena==null)bind(blockPosition());setNoGravity(true);getNavigation().stop();
        int n=Math.max(phase(),DreamEaterSkill.phase(getHealth(),getMaxHealth()));if(n!=phase()){entityData.set(PHASE,n);combat.cancel(w);rest=35;w.sendParticles(ParticleTypes.WITCH,getX(),getY()+4,getZ(),80,1.4,2,1.4,.15);playSound(ModSounds.DREAM_PHASE.get(),1,1);}
        Player p=w.getDifficulty()==Difficulty.PEACEFUL?null:w.players().stream().filter(this::eligible).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        entityData.set(ACTIVE,p!=null);setTarget(p);refreshBars();
        if(p==null){combat.cancel(w);setDeltaMovement(Vec3.ZERO);publish(DreamEaterSkill.IDLE,0);return;}
        if(!inArena(position())){Vec3 h=home();if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(h.subtract(position()))))teleportTo(h.x,h.y,h.z);setDeltaMovement(Vec3.ZERO);return;}
        face(p);if(overload()>0)entityData.set(OVERLOAD,overload()-1);else{if(tickCount%20==0)addCharge(1);if(consumeCharge())playSound(ModSounds.DREAM_PHASE.get(),1,.8F);}
        if(rest>0){rest--;setDeltaMovement(Vec3.ZERO);return;}combat.tick(w,p);
        Vec3 d=p.position().subtract(position()),flat=new Vec3(d.x,0,d.z);double r=flat.length();Vec3 step=r>15?flat.normalize().scale(.17):r<7?flat.normalize().scale(-.16):Vec3.ZERO;
        double y=Math.clamp((home().y+Math.clamp(d.y+getY()-home().y-2,0,9)-getY())*.08,-.14,.14);
        if(skill()!=DreamEaterSkill.IDLE)step=Vec3.ZERO;step=step.add(0,y,0);
        if(inArena(position().add(step))&&w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);else setDeltaMovement(Vec3.ZERO);
    }
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)combat.cancel(w);publish(DreamEaterSkill.DEATH,0);entityData.set(ACTIVE,false);bar.setVisible(false);bar.removeAllPlayers();morBar.setVisible(false);morBar.removeAllPlayers();playSound(ModSounds.DREAM_END.get(),1,1);super.die(s);}
    @Override protected void tickDeath(){if(!level().isClientSide)publish(DreamEaterSkill.DEATH,Math.min(100,deathTime+1));if(++deathTime>=100&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();morBar.removeAllPlayers();super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(arena!=null)t.putLong("Arena",arena.asLong());if(siteId!=null)t.putUUID("AcademySite",siteId);t.putInt("Phase",phase());t.putInt("MorCharge",charge());t.putInt("Overload",overload());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);arena=t.contains("Arena")?BlockPos.of(t.getLong("Arena")):null;siteId=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(PHASE,Math.max(DreamEaterSkill.phase(getHealth(),getMaxHealth()),Math.clamp(t.getInt("Phase"),1,3)));entityData.set(CHARGE,Math.clamp(t.getInt("MorCharge"),0,100));entityData.set(OVERLOAD,Math.clamp(t.getInt("Overload"),0,300));entityData.set(ACTIVE,false);publish(DreamEaterSkill.IDLE,0);}
}
