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
import net.neoforged.neoforge.entity.PartEntity;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.registry.ModEffects;

public final class Bookworm extends PathfinderMob {
    public static final float HP=2600;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT),SKILL=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT),VISIBLE=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT),DIRECTION=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> ANCHOR=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.BLOCK_POS),MARK=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.BLOCK_POS),ENTRY=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(Bookworm.class,EntityDataSerializers.BOOLEAN);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent morBar=new ServerBossEvent(Component.translatable("slavicmyths.academy.bookworm.charge",0),BossEvent.BossBarColor.PINK,BossEvent.BossBarOverlay.NOTCHED_10);
    private final Section[] sections=new Section[BookwormPose.PARTS];
    private final BookwormCombat combat=new BookwormCombat(this);
    private UUID siteId;private boolean bound;private int rest=20;
    public Bookworm(EntityType<? extends Bookworm> t,Level w){super(t,w);setPersistenceRequired();setNoGravity(true);noPhysics=true;xpReward=170;for(int i=0;i<sections.length;i++)sections[i]=new Section(this,i);setHealth(getMaxHealth());refreshBars();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,28).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,22).add(Attributes.ARMOR_TOUGHNESS,10).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(AGE,0);b.define(CHARGE,0);b.define(VISIBLE,16383);b.define(DIRECTION,1);b.define(ANCHOR,BlockPos.ZERO);b.define(MARK,BlockPos.ZERO);b.define(ENTRY,BlockPos.ZERO);b.define(ACTIVE,false);}
    public void bind(BlockPos p){bound=true;entityData.set(ANCHOR,p.immutable());}
    void bindSite(UUID id,BlockPos p){siteId=id;bind(p);}
    public UUID siteId(){return siteId;}
    public BlockPos arena(){return entityData.get(ANCHOR);}
    public Vec3 origin(){return Vec3.atBottomCenterOf(arena());}
    public int phase(){return entityData.get(PHASE);}
    public int form(){return skill()==BookwormSkill.FUSION?4:phase();}
    public int charge(){return entityData.get(CHARGE);}
    public boolean active(){return entityData.get(ACTIVE);}
    public BookwormSkill skill(){return BookwormSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(AGE);}
    public boolean exposed(int i){return (entityData.get(VISIBLE)&1<<i)!=0;}
    public Vec3 mark(){return Vec3.atBottomCenterOf(entityData.get(MARK));}
    public Vec3 entry(){return Vec3.atBottomCenterOf(entityData.get(ENTRY));}
    public Vec3 normal(){var d=net.minecraft.core.Direction.from3DDataValue(entityData.get(DIRECTION));return new Vec3(d.getStepX(),d.getStepY(),d.getStepZ());}
    public BookwormPose.Pose pose(float partial){return BookwormPose.compute(skill(),skillTick()+partial,mark().subtract(origin()),entry().subtract(origin()),normal(),skillTick()+partial);}
    void publish(BookwormSkill s,int t){entityData.set(SKILL,s.ordinal());entityData.set(AGE,t);}
    void aim(BlockPos m,BlockPos e,net.minecraft.core.Direction d){entityData.set(MARK,m.immutable());entityData.set(ENTRY,e.immutable());entityData.set(DIRECTION,d.get3DDataValue());}
    public void addCharge(int n){if(n>0&&skill()!=BookwormSkill.FUSION)entityData.set(CHARGE,Math.min(100,charge()+n));}
    public boolean consumeCharge(){if(charge()<100)return false;entityData.set(CHARGE,0);return true;}
    void fireBook(Vec3 at,Player p){combat.fire(at,p);}
    boolean bookHit(Player p,float damage){return combat.hit(p,damage,4,true,true);}
    void infect(LivingEntity p){var old=p.getEffect(ModEffects.VOID_BLIGHT);int prev=old==null?-1:old.getAmplifier();if(VoidBlight.infect(p)){addCharge(8);var now=p.getEffect(ModEffects.VOID_BLIGHT);if(prev>=0&&now!=null&&now.getAmplifier()>prev)addCharge(4);}}
    boolean eligible(Player p){if(!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;Vec3 d=p.position().subtract(origin());return Math.abs(d.x)<=23&&Math.abs(d.z)<=29&&Math.abs(d.x)+Math.abs(d.z)<=47&&d.y>=-1&&d.y<=72;}
    boolean exposedAt(Vec3 p){if(!(level() instanceof ServerLevel w))return true;Vec3 local=p.subtract(origin());double x=Math.abs(local.x),z=Math.abs(local.z);if(local.y<0||x>24||z>30||x+z>48)return false;double roof=siteId==null?74:51+24*Math.sqrt(Math.max(0,1-x*x/576-z*z/900));if(local.y>roof)return false;BlockPos at=BlockPos.containing(p);return w.hasChunkAt(at)&&!w.isOutsideBuildHeight(at)&&w.getBlockState(at).getCollisionShape(w,at).isEmpty();}
    private boolean sectionExposed(BookwormPose.Frame f,double r){Vec3 at=origin().add(f.o());if(exposedAt(at))return true;for(Vec3 axis:new Vec3[]{f.x(),f.y(),f.z()})if(exposedAt(at.add(axis.scale(r*.65)))||exposedAt(at.subtract(axis.scale(r*.65))))return true;return false;}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean isMultipartEntity(){return true;}
    @Override public PartEntity<?>[] getParts(){return sections;}
    @Override public void setId(int id){super.setId(id);if(sections!=null)for(int i=0;i<sections.length;i++)if(sections[i]!=null)sections[i].setId(id+i+1);}
    @Override public boolean hurt(DamageSource s,float amount){
        if(s.getEntity() instanceof Bookworm||s.getEntity() instanceof ArchiveBook)return false;
        if(s.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        if(entityData.get(VISIBLE)==0&&!(s.getEntity() instanceof Player p&&p.isCreative())&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        return super.hurt(s,amount);
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    private void refreshBars(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatable("entity.slavicmyths.academy_bookworm.phase."+form())));bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());morBar.setName(Component.translatable("slavicmyths.academy.bookworm.charge",charge()));morBar.setProgress(charge()/100F);morBar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBars();bar.addPlayer(p);morBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);morBar.removePlayer(p);}
    private void updateSections(){
        if(sections[0]==null)return;var pose=pose(0);int mask=0;
        for(int i=0;i<sections.length;i++){Vec3 at=origin().add(pose.body()[i].o());double r=BookwormPose.radius(i);sections[i].setPos(at.x,at.y-r*.65,at.z);
            if(level().isClientSide?exposed(i):sectionExposed(pose.body()[i],r))mask|=1<<i;}
        if(!level().isClientSide)entityData.set(VISIBLE,mask);
    }
    @Override public void tick(){
        super.tick();setDeltaMovement(Vec3.ZERO);setNoGravity(true);noPhysics=true;
        if(level().isClientSide){updateSections();return;}if(!(level() instanceof ServerLevel w))return;
        if(!bound)bind(blockPosition());Vec3 anchor=siteId==null?origin():origin().add(8,0,0);if(position().distanceToSqr(anchor)>.01)setPos(anchor.x,anchor.y,anchor.z);if(!isAlive()){updateSections();return;}if(isNoAi()){updateSections();return;}
        int next=BookwormSkill.phase(getHealth(),getMaxHealth());if(next!=phase()){entityData.set(PHASE,next);if(skill()!=BookwormSkill.FUSION){combat.cancel();rest=20;}w.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,getX(),getY()+2,getZ(),60,2,2,2,.15);}
        Player p=null;double best=Double.MAX_VALUE;if(w.getDifficulty()!=Difficulty.PEACEFUL)for(var candidate:w.players())if(eligible(candidate)&&candidate.position().distanceToSqr(origin())<best){p=candidate;best=candidate.position().distanceToSqr(origin());}
        setTarget(p);entityData.set(ACTIVE,p!=null);
        if(p==null){combat.cancel();publish(BookwormSkill.IDLE,(skillTick()+1)%1000000);}
        else if(rest>0){rest--;publish(BookwormSkill.IDLE,(skillTick()+1)%1000000);}
        else{if(tickCount%20==0)addCharge(1);combat.tick(w,p);}
        updateSections();refreshBars();
    }
    @Override public void die(DamageSource s){combat.cancel();publish(BookwormSkill.DEATH,0);entityData.set(ACTIVE,false);bar.setVisible(false);bar.removeAllPlayers();morBar.setVisible(false);morBar.removeAllPlayers();super.die(s);}
    @Override protected void tickDeath(){if(!level().isClientSide)publish(BookwormSkill.DEATH,Math.min(100,deathTime+1));if(++deathTime>=100&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();morBar.removeAllPlayers();super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(bound)t.putLong("Arena",arena().asLong());if(siteId!=null)t.putUUID("AcademySite",siteId);t.putInt("MorCharge",charge());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.contains("Arena"))bind(BlockPos.of(t.getLong("Arena")));siteId=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;entityData.set(PHASE,BookwormSkill.phase(getHealth(),getMaxHealth()));entityData.set(CHARGE,Mth.clamp(t.getInt("MorCharge"),0,100));entityData.set(ACTIVE,false);publish(getHealth()<=0?BookwormSkill.DEATH:BookwormSkill.IDLE,0);}
    public static final class Section extends PartEntity<Bookworm>{
        private final int index;
        Section(Bookworm parent,int i){super(parent);index=i;noPhysics=true;refreshDimensions();}
        @Override public EntityDimensions getDimensions(Pose p){float r=(float)BookwormPose.radius(index);return EntityDimensions.scalable(r*2,r*1.6F);}
        @Override public boolean isPickable(){return getParent().isAlive()&&getParent().exposed(index);}
        @Override public boolean is(Entity other){return other==this||other==getParent();}
        @Override public boolean hurt(DamageSource s,float a){return isPickable()&&getParent().hurt(s,index==0?a:a*.85F);}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
        @Override protected void addAdditionalSaveData(CompoundTag t){}
        @Override protected void readAdditionalSaveData(CompoundTag t){}
        @Override public boolean shouldBeSaved(){return false;}
    }
}
