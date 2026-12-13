package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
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

public final class Archalchemist extends PathfinderMob {
    public static final float HP=3000;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.INT),SKILL=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.INT),OVERLOAD=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BARREL_PITCH=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.FLOAT),
        BARREL_BEARING=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.FLOAT),
        BARREL_ORIGIN_BEARING=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.BOOLEAN),INSTINCT=SynchedEntityData.defineId(Archalchemist.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent morBar=new ServerBossEvent(Component.translatable("slavicmyths.academy.archalchemist.charge",0),BossEvent.BossBarColor.PINK,BossEvent.BossBarOverlay.NOTCHED_10);
    private final ArchalchemistCombat combat=new ArchalchemistCombat(this);
    private BlockPos arena;private UUID siteId;private int transition,rest=20,modeTime;
    public Archalchemist(EntityType<? extends Archalchemist> t,Level w){super(t,w);setPersistenceRequired();xpReward=190;setHealth(getMaxHealth());refreshBars();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,16).add(Attributes.ARMOR_TOUGHNESS,10).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(AGE,0);b.define(CHARGE,0);b.define(OVERLOAD,0);b.define(ACTIVE,false);b.define(INSTINCT,false);b.define(BARREL_PITCH,0F);b.define(BARREL_BEARING,0F);b.define(BARREL_ORIGIN_BEARING,0F);}
    public int phase(){return entityData.get(PHASE);}
    public int form(){return phase();}
    public int charge(){return entityData.get(CHARGE);}
    public int overload(){return entityData.get(OVERLOAD);}
    public boolean active(){return entityData.get(ACTIVE);}
    public boolean instinct(){return phase()==3||phase()==2&&(entityData.get(INSTINCT)||overload()>0);}
    public ArchalchemistSkill skill(){return ArchalchemistSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(AGE);}
    void publish(ArchalchemistSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(AGE,t);}
    public float barrelPitch(){return entityData.get(BARREL_PITCH);}
    public float barrelBearing(){return entityData.get(BARREL_BEARING);}
    public float barrelOriginBearing(){return entityData.get(BARREL_ORIGIN_BEARING);}
    public float barrelKick(){return Math.max(0,1-Math.abs(skillTick()-18)/5F);}
    void aimBarrel(Vec3 velocity,Vec3 target){
        var from=target.subtract(position());
        entityData.set(BARREL_ORIGIN_BEARING,(float)Math.toDegrees(Math.atan2(-from.x,from.z)));
        entityData.set(BARREL_BEARING,(float)Math.toDegrees(Math.atan2(-velocity.x,velocity.z)));
        entityData.set(BARREL_PITCH,(float)Math.toDegrees(Math.atan2(velocity.y,velocity.horizontalDistance())));
    }
    public void bind(BlockPos p){arena=p.immutable();}
    void bindSite(UUID id,BlockPos p){siteId=id;bind(p);}
    public UUID siteId(){return siteId;}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    Vec3 home(){return Vec3.atBottomCenterOf(arena());}
    boolean eligible(Player p){if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;Vec3 d=p.position().subtract(home());return siteId==null?d.horizontalDistanceSqr()<=32*32&&d.y>=-5&&d.y<=22:Math.abs(d.x)<=10&&Math.abs(d.z)<=12&&d.y>=-1&&d.y<=8;}
    public void addCharge(int n){if(n>0&&overload()==0)entityData.set(CHARGE,Math.min(100,charge()+n));}
    public boolean consumeCharge(){if(charge()<100||overload()>0)return false;entityData.set(CHARGE,0);entityData.set(OVERLOAD,phase()==1?240:phase()==2?300:400);return true;}
    void infect(LivingEntity p){if(VoidBlight.infect(p))addCharge(8);}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&!e.is(net.minecraft.world.effect.MobEffects.POISON)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float a){
        if(s.getEntity()==this||combat.isMinion(s.getEntity()))return false;
        if(s.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        if(transition>0&&!(s.getEntity() instanceof Player p&&p.isCreative())&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        return super.hurt(s,a);
    }
    @Override public EntityDimensions getDefaultDimensions(Pose p){return switch(phase()){case 2->EntityDimensions.scalable(2.4F,4F);case 3->EntityDimensions.scalable(4.4F,4.4F);default->EntityDimensions.scalable(1.7F,3.5F);};}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(PHASE.equals(key))refreshDimensions();}
    private void stats(){getAttribute(Attributes.ARMOR).setBaseValue(phase()==1?16:phase()==2?22:26);getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(phase()==1?22:phase()==2?32:44);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(phase()==1?.29:phase()==2?.32:.38);}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    private void refreshBars(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.academy_archalchemist.phase."+phase())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());morBar.setName(Component.translatable(overload()>0?"slavicmyths.academy.archalchemist.overload":"slavicmyths.academy.archalchemist.charge",overload()>0?(overload()+19)/20:charge()));morBar.setProgress(overload()>0?overload()/(phase()==1?240F:phase()==2?300F:400F):charge()/100F);morBar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBars();bar.addPlayer(p);morBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);morBar.removePlayer(p);}
    boolean inArena(Vec3 at){Vec3 d=at.subtract(home());return siteId==null?d.horizontalDistanceSqr()<=30*30&&d.y>=-5&&d.y<=20:Math.abs(d.x)<=8&&Math.abs(d.z)<=10&&d.y>=-1&&d.y<=7;}
    void face(Player p){Vec3 d=p.position().subtract(position());if(d.horizontalDistanceSqr()>.01){float y=Mth.approachDegrees(yBodyRot,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),18);setYRot(y);yBodyRot=y;setYHeadRot(y);}}
    void approach(ServerLevel w,Player p,boolean retreat,double speed){
        Vec3 d=p.position().subtract(position());Vec3 flat=new Vec3(d.x,0,d.z);if(flat.lengthSqr()<.01){getNavigation().stop();return;}
        if(retreat){Vec3 away=flat.normalize().scale(-5);for(int i=0;i<3;i++){Vec3 move=i==0?away:new Vec3(-away.z,0,away.x).scale(i==1?1:-1);Vec3 at=position().add(move);if(inArena(at)&&w.hasChunkAt(BlockPos.containing(at))&&getNavigation().moveTo(at.x,at.y,at.z,speed))return;}getNavigation().stop();}
        else if(inArena(p.position()))getNavigation().moveTo(p,speed);
        else{Vec3 h=home(),to=p.position();double dx=to.x-h.x,dz=to.z-h.z;if(siteId!=null){dx=Math.clamp(dx,-7,7);dz=Math.clamp(dz,-9,9);}else{double len=Math.hypot(dx,dz);if(len>28){dx*=28/len;dz*=28/len;}}Vec3 at=h.add(dx,0,dz);if(w.hasChunkAt(BlockPos.containing(at)))getNavigation().moveTo(at.x,at.y,at.z,speed);else getNavigation().stop();}
    }
    private void shift(ServerLevel w,int n){combat.cancel(w);getNavigation().stop();setDeltaMovement(Vec3.ZERO);entityData.set(PHASE,n);entityData.set(OVERLOAD,0);stats();transition=ArchalchemistSkill.TRANSFORM.duration;publish(ArchalchemistSkill.TRANSFORM,0);modeTime=0;
        if(!w.noCollision(this,getBoundingBox())&&w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(home().subtract(position()))))teleportTo(home().x,home().y,home().z);
        w.sendParticles(ParticleTypes.PORTAL,getX(),getY()+2,getZ(),80,1.3,1.5,1.3,.25);playSound(SoundEvents.BEACON_ACTIVATE,1.2F,.65F);}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(arena==null)bind(blockPosition());
        int next=ArchalchemistSkill.phase(getHealth(),getMaxHealth());if(next>phase()&&transition==0)shift(w,phase()+1);
        Player p=w.getDifficulty()==Difficulty.PEACEFUL?null:w.players().stream().filter(this::eligible).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        entityData.set(ACTIVE,p!=null);setTarget(p);refreshBars();
        if(transition>0){publish(ArchalchemistSkill.TRANSFORM,ArchalchemistSkill.TRANSFORM.duration-transition);transition--;getNavigation().stop();if(transition==0){publish(ArchalchemistSkill.IDLE,0);rest=12;}return;}
        if(p==null){combat.cancel(w);getNavigation().stop();publish(ArchalchemistSkill.IDLE,0);return;}
        if(!inArena(position())){Vec3 h=home();if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(h.subtract(position())))){teleportTo(h.x,h.y,h.z);setDeltaMovement(Vec3.ZERO);}combat.cancel(w);return;}
        if(overload()>0)entityData.set(OVERLOAD,overload()-1);else{if(tickCount%20==0)addCharge(1);if(consumeCharge()){playSound(SoundEvents.BEACON_POWER_SELECT,1,.6F);w.sendParticles(ParticleTypes.WITCH,getX(),getY()+2,getZ(),60,1,1,1,.08);}}
        if(phase()==2&&--modeTime<=0){entityData.set(INSTINCT,!entityData.get(INSTINCT));modeTime=160+getRandom().nextInt(141);}
        face(p);if(rest>0){rest--;return;}combat.tick(w,p);
    }
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)combat.cancel(w);publish(ArchalchemistSkill.DEATH,0);entityData.set(ACTIVE,false);bar.setVisible(false);bar.removeAllPlayers();morBar.setVisible(false);morBar.removeAllPlayers();super.die(s);}
    @Override protected void tickDeath(){if(!level().isClientSide)publish(ArchalchemistSkill.DEATH,Math.min(80,deathTime+1));if(++deathTime>=80&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();morBar.removeAllPlayers();super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(arena!=null)t.putLong("Arena",arena.asLong());if(siteId!=null)t.putUUID("AcademySite",siteId);t.putInt("Form",phase());t.putInt("MorCharge",charge());t.putInt("Overload",overload());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);arena=t.contains("Arena")?BlockPos.of(t.getLong("Arena")):null;siteId=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(PHASE,Math.max(ArchalchemistSkill.phase(getHealth(),getMaxHealth()),Math.clamp(t.getInt("Form"),1,3)));entityData.set(CHARGE,Math.clamp(t.getInt("MorCharge"),0,100));entityData.set(OVERLOAD,Math.clamp(t.getInt("Overload"),0,phase()==1?240:phase()==2?300:400));entityData.set(ACTIVE,false);stats();refreshDimensions();publish(getHealth()<=0?ArchalchemistSkill.DEATH:ArchalchemistSkill.IDLE,0);}
}
