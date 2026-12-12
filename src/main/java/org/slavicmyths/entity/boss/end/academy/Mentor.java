package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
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

public final class Mentor extends PathfinderMob {
    public static final float HP=2800;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.INT),FORM=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.INT),SKILL=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.INT),TICK=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LIVING=SynchedEntityData.defineId(Mentor.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent morBar=new ServerBossEvent(Component.translatable("slavicmyths.academy.mentor.charge",0),BossEvent.BossBarColor.PINK,BossEvent.BossBarOverlay.NOTCHED_10);
    private final MentorCombat combat=new MentorCombat(this);
    private BlockPos arena;private UUID siteId;private int rest=20;private long rageUntil;private boolean piercing;
    public Mentor(EntityType<? extends Mentor> t,Level w){super(t,w);setPersistenceRequired();xpReward=180;setHealth(getMaxHealth());refreshBars();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.ATTACK_DAMAGE,32).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,30).add(Attributes.ARMOR_TOUGHNESS,14).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(FORM,1);b.define(SKILL,0);b.define(TICK,0);b.define(CHARGE,0);b.define(ACTIVE,false);b.define(LIVING,false);}
    public void bind(BlockPos p){arena=p.immutable();}
    void bindSite(UUID id,BlockPos p){siteId=id;bind(p);}
    public UUID siteId(){return siteId;}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public int phase(){return entityData.get(PHASE);}
    public int form(){return entityData.get(FORM);}
    public int charge(){return entityData.get(CHARGE);}
    public boolean active(){return entityData.get(ACTIVE);}
    public boolean livingBlight(){return entityData.get(LIVING);}
    void livingBlight(boolean active){entityData.set(LIVING,active);}
    public MentorSkill skill(){return MentorSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(TICK);}
    void publish(MentorSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(TICK,t);entityData.set(FORM,s==MentorSkill.ABSOLUTE&&t>=Math.round(s.duration*.055F)&&t<Math.round(s.duration*.9271F)?4:phase());}
    public void addCharge(int n){if(n>0&&!skill().charged())entityData.set(CHARGE,Math.min(100,charge()+n));}
    boolean piercing(){return piercing;}
    boolean spearDamage(Player p,float damage){piercing=true;try{return p.hurt(damageSources().mobAttack(this),damage);}finally{piercing=false;}}
    void infect(LivingEntity p){var before=p.getEffect(ModEffects.VOID_BLIGHT);int prev=before==null?-1:before.getAmplifier();if(VoidBlight.infect(p)){addCharge(6);var after=p.getEffect(ModEffects.VOID_BLIGHT);if(prev>=0&&after!=null&&after.getAmplifier()>prev)addCharge(8);}}
    public boolean consumeCharge(){if(charge()<100)return false;entityData.set(CHARGE,0);return true;}
    void rage(long until){rageUntil=until;}
    boolean raging(){return level().getGameTime()<rageUntil;}
    boolean eligible(Player p){if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));return Math.abs(d.x)<=28&&Math.abs(d.z)<=20&&d.y>=-2&&d.y<=30;}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float amount){
        if(s.getEntity() instanceof Mentor||s.getEntity() instanceof MentorSupport)return false;
        if(s.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        if(!level().isClientSide&&combat.parry(s))return false;
        boolean hit=super.hurt(s,amount);if(hit&&!level().isClientSide)combat.observe(s);return hit;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    private void refreshBars(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.academy_mentor.phase."+form())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());morBar.setName(Component.translatable("slavicmyths.academy.mentor.charge",charge()));morBar.setProgress(charge()/100F);morBar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBars();bar.addPlayer(p);morBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);morBar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(arena==null)arena=blockPosition();
        int next=MentorSkill.phase(getHealth(),getMaxHealth());if(next!=phase()){entityData.set(PHASE,next);combat.cancel();publish(MentorSkill.NONE,0);rest=20;w.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,getX(),getY()+2.1,getZ(),80,1,1.5,1,.2);}
        Player p=null;double best=Double.MAX_VALUE;if(w.getDifficulty()!=Difficulty.PEACEFUL)for(var candidate:w.players())if(eligible(candidate)&&distanceToSqr(candidate)<best){p=candidate;best=distanceToSqr(candidate);}
        setTarget(p);entityData.set(ACTIVE,p!=null);refreshBars();
        if(p==null){combat.cancel();getNavigation().stop();setDeltaMovement(Vec3.ZERO);return;}
        Vec3 home=Vec3.atBottomCenterOf(arena()),d=p.position().subtract(position());
        if(Math.abs(getX()-home.x)>27||Math.abs(getZ()-home.z)>19||getY()<home.y-3||getY()>home.y+12){if(w.hasChunkAt(arena())&&w.noCollision(this,getBoundingBox().move(home.subtract(position())))){teleportTo(home.x,home.y,home.z);setDeltaMovement(Vec3.ZERO);}combat.cancel();return;}
        if(!combat.lockFacing()&&d.horizontalDistanceSqr()>.01){float wanted=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float yaw=Mth.approachDegrees(yBodyRot,wanted,15);setYRot(yaw);yBodyRot=yaw;setYHeadRot(yaw);}
        if(rest>0){rest--;getNavigation().stop();return;}
        if(tickCount%20==0)addCharge(1);combat.tick(w,p);
        if(combat.casting()){getNavigation().stop();return;}
        if(best>25&&d.y<5)getNavigation().moveTo(p,raging()?1.54:1.1);else getNavigation().stop();
    }
    @Override public void die(DamageSource s){combat.cancel();entityData.set(ACTIVE,false);bar.setVisible(false);bar.removeAllPlayers();morBar.setVisible(false);morBar.removeAllPlayers();super.die(s);}
    @Override protected void tickDeath(){if(++deathTime>=76&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(arena!=null)t.putLong("Arena",arena.asLong());if(siteId!=null)t.putUUID("AcademySite",siteId);t.putInt("MorCharge",charge());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);arena=t.contains("Arena")?BlockPos.of(t.getLong("Arena")):null;siteId=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(PHASE,MentorSkill.phase(getHealth(),getMaxHealth()));entityData.set(FORM,phase());entityData.set(CHARGE,Mth.clamp(t.getInt("MorCharge"),0,100));entityData.set(ACTIVE,false);}
}
